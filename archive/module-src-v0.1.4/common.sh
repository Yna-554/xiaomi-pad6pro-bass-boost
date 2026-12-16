# Audio Lab 公共函数
# 被 post-fs-data.sh / apply.sh / restore.sh / uninstall.sh 引用
# 设计原则：任何异常都「保持原厂」而不是「挂一个坏文件上去」

AL_BASE=/data/adb/audio-lab
AL_STATE=$AL_BASE/state
AL_PARAMS=$AL_BASE/params
AL_LOG=$AL_BASE/log/boot.log

# 两份必须同时覆盖，内容一致；只覆盖一份可能被后加载的那份盖回去
AL_TARGETS="/vendor/etc/dolby/dax-default.xml /odm/etc/dolby/dax-default.xml"

al_log() {
    echo "$(date '+%m-%d %H:%M:%S') $*" >> "$AL_LOG" 2>/dev/null
}

# 结构校验：大小、关键节点、tuning 数量、尖括号配对
al_validate() {
    f="$1"
    [ -s "$f" ] || { al_log "validate: 空文件"; return 1; }

    sz=$(wc -c < "$f" 2>/dev/null)
    case "$sz" in '' | *[!0-9]*) al_log "validate: 取大小失败"; return 1 ;; esac
    if [ "$sz" -le 90000 ] || [ "$sz" -ge 130000 ]; then
        al_log "validate: 大小异常 $sz"
        return 1
    fi

    grep -q '<device_data' "$f" || { al_log "validate: 缺 device_data"; return 1; }
    grep -q '</device_data>' "$f" || { al_log "validate: 缺闭合标签"; return 1; }
    grep -q 'tuning name="speaker_volume_low"' "$f" || { al_log "validate: 缺关键 tuning"; return 1; }

    n=$(grep -c '<tuning ' "$f" 2>/dev/null)
    if [ "$n" != "6" ]; then
        al_log "validate: tuning 数异常 $n"
        return 1
    fi

    a=$(tr -cd '<' < "$f" | wc -c)
    b=$(tr -cd '>' < "$f" | wc -c)
    if [ "$a" != "$b" ]; then
        al_log "validate: 尖括号不配对 $a/$b"
        return 1
    fi

    return 0
}

al_is_mounted() {
    awk -v t="$1" '$2 == t { found = 1 } END { exit !found }' /proc/mounts 2>/dev/null
}

# 摘单个挂载：普通 umount 被 DMS/audioserver 占用时会失败（EBUSY），
# 旧版把错误静默丢弃 → 「恢复原厂」后挂载还在、声音不变。
# 现在失败自动懒卸载（umount -l，立即摘掉挂载点），并如实返回结果。
al_try_umount() {
    t="$1"
    al_is_mounted "$t" || return 0
    if umount "$t" 2>/dev/null; then
        al_log "umount $t"
        return 0
    fi
    if umount -l "$t" 2>/dev/null; then
        al_log "umount -l $t (busy)"
        return 0
    fi
    al_log "umount 失败 $t"
    return 1
}

al_mount_one() {
    src="$1"
    dst="$2"
    [ -f "$dst" ] || { al_log "target 不存在: $dst"; return 1; }

    # 已挂过就先摘掉；摘不掉就绝不叠挂（叠挂会让恢复原厂永远差一层）
    if al_is_mounted "$dst"; then
        al_try_umount "$dst"
    fi
    if al_is_mounted "$dst"; then
        al_log "跳过挂载（旧挂载未摘除）$dst"
        return 1
    fi

    mount --bind "$src" "$dst" 2>>"$AL_LOG"
    if al_is_mounted "$dst"; then
        al_log "mounted $dst"
        return 0
    fi
    al_log "mount 失败 $dst"
    return 1
}

al_mount_all() {
    src="$1"
    # SELinux 标签必须和原厂一致（vendor_configs_file）。
    # bind-mount 不改 inode 标签：源文件留在 /data/adb 时是 adb_data_file，
    # DMS(HAL) 读它会被 SELinux 拒绝（已实测 avc denied getattr），
    # 表现为「改了参数但完全没变化」。
    chcon u:object_r:vendor_configs_file:s0 "$src" 2>/dev/null && al_log "chcon vendor_configs_file $src"
    rc=0
    for t in $AL_TARGETS; do
        al_mount_one "$src" "$t" || rc=1
    done
    return $rc
}

# DAX 运行时配置实际存放在 /data/vendor/dolby/dax_sqlite3.db，
# DMS 仅在该库缺失时才会从 dax-default.xml 重新导入。
# 所以改完 XML 必须作废旧库并重启 DMS，否则听感永远是旧参数。
al_invalidate_dax_db() {
    db=/data/vendor/dolby/dax_sqlite3.db
    if [ -f "$db" ]; then
        mv -f "$db" "$db.old" 2>/dev/null && al_log "dax db 已作废 -> $db.old" && return 0
        rm -f "$db" 2>/dev/null && al_log "dax db 已删除（mv 失败兜底）" && return 0
        al_log "dax db 作废失败（被占用？）"
        return 1
    fi
    al_log "dax db 不存在（重建中或已作废），跳过"
    return 0
}

al_restart_dms() {
    setprop ctl.restart dms-hal-2-0 2>/dev/null
    al_log "DMS 已重启（触发 dax db 重建）"
}

# DMS 重启后异步重建 dax_sqlite3.db；等它出现 = 重导 XML 完成。
# 不等就返回会出现「连续两次 apply」时第二次作废扑空 + 杀掉重建进程的竞态
# （boot.log 19:03:02/19:03:04 实录），表现为改了参数时灵时不灵。
al_wait_dax_db() {
    db=/data/vendor/dolby/dax_sqlite3.db
    i=0
    while [ $i -lt 15 ]; do
        if [ -s "$db" ]; then
            al_log "dax db 已重建（$(wc -c < "$db" 2>/dev/null) B）"
            return 0
        fi
        sleep 1
        i=$((i + 1))
    done
    al_log "等待 dax db 重建超时"
    return 1
}

al_umount_all() {
    rc=0
    for t in $AL_TARGETS; do
        al_try_umount "$t" || rc=1
    done
    return $rc
}

al_restart_audio() {
    [ "$(getprop sys.boot_completed)" = "1" ] || return 0
    setprop ctl.restart audioserver
    al_log "audioserver 已重启"
}

# apply/restore 并发锁：mkdir 原子建锁，20 秒过期自动接管（防死锁）
al_lock() {
    mkdir -p "$AL_STATE" 2>/dev/null
    if mkdir "$AL_STATE/lock" 2>/dev/null; then
        date +%s > "$AL_STATE/lock/ts" 2>/dev/null
        return 0
    fi
    old=$(cat "$AL_STATE/lock/ts" 2>/dev/null)
    now=$(date +%s 2>/dev/null)
    case "$old$now" in '' | *[!0-9]*) return 1 ;; esac
    if [ $((now - old)) -gt 20 ]; then
        al_log "锁已过期，强制接管"
        rm -rf "$AL_STATE/lock" 2>/dev/null
        mkdir "$AL_STATE/lock" 2>/dev/null && date +%s > "$AL_STATE/lock/ts" 2>/dev/null && return 0
    fi
    return 1
}

al_unlock() {
    rm -rf "$AL_STATE/lock" 2>/dev/null
}
