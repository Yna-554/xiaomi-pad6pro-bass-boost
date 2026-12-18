# Audio Lab 公共函数
# 被 post-fs-data.sh / apply.sh / restore.sh / uninstall.sh 引用
# 设计原则：任何异常都「保持原厂」而不是「挂一个坏文件上去」

AL_BASE=/data/adb/audio-lab
AL_STATE=$AL_BASE/state
AL_PARAMS=$AL_BASE/params
AL_LOG=$AL_BASE/log/boot.log
# 模块目录（common.sh 是被 source 的，$0 是调用方脚本；调用方一般已设 MODDIR）
AL_MODDIR=${MODDIR:-${0%/*}}

# 两份必须同时覆盖，内容一致；只覆盖一份可能被后加载的那份盖回去
AL_TARGETS="/vendor/etc/dolby/dax-default.xml /odm/etc/dolby/dax-default.xml"

# 小音量电平补偿（v0.1.8+）：music-SPEAKER 音量曲线，同样两份一起覆盖
AL_SV_TARGETS="/vendor/etc/audio_policy_engine_stream_volumes.xml /odm/etc/audio_policy_engine_stream_volumes.xml"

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

# 小音量电平补偿文件校验：大小、根节点、music 组 SPEAKER 曲线、point 数量
al_validate_sv() {
    f="$1"
    [ -s "$f" ] || { al_log "validate_sv: 空文件"; return 1; }
    sz=$(wc -c < "$f" 2>/dev/null)
    case "$sz" in '' | *[!0-9]*) al_log "validate_sv: 取大小失败"; return 1 ;; esac
    if [ "$sz" -le 15000 ] || [ "$sz" -ge 30000 ]; then
        al_log "validate_sv: 大小异常 $sz"
        return 1
    fi
    grep -q '<volumeGroups>' "$f" || { al_log "validate_sv: 缺 volumeGroups"; return 1; }
    grep -q '</volumeGroups>' "$f" || { al_log "validate_sv: 缺闭合标签"; return 1; }
    grep -q '<name>music</name>' "$f" || { al_log "validate_sv: 缺 music 组"; return 1; }
    grep -q 'DEVICE_CATEGORY_SPEAKER' "$f" || { al_log "validate_sv: 缺 SPEAKER 曲线"; return 1; }
    n=$(grep -c '<point>' "$f" 2>/dev/null)
    case "$n" in '' | *[!0-9]*) al_log "validate_sv: point 数读取失败"; return 1 ;; esac
    if [ "$n" -lt 100 ]; then
        al_log "validate_sv: point 数异常 $n"
        return 1
    fi
    a=$(tr -cd '<' < "$f" | wc -c)
    b=$(tr -cd '>' < "$f" | wc -c)
    if [ "$a" != "$b" ]; then
        al_log "validate_sv: 尖括号不配对 $a/$b"
        return 1
    fi
    return 0
}

# 挂载小音量电平补偿（可选功能：params/stream_volumes.xml 存在才挂）
al_mount_sv() {
    src="$1"
    chcon u:object_r:vendor_configs_file:s0 "$src" 2>/dev/null && al_log "chcon vendor_configs_file $src"
    rc=0
    for t in $AL_SV_TARGETS; do
        al_mount_one "$src" "$t" || rc=1
    done
    return $rc
}

# ── 双杜比 OEM extra tuning（旁路通道，不改原厂 dax-default.xml）──────────
# 把当前调音 dax-default.xml 里的 4 个扬声器 tuning 复制成 speaker_bb* 写进
# /data/vendor/dolby/dax-extra.xml，由 DMS 当作额外 tuning 加载：
#   speaker_landscape   -> speaker_bb          （横屏/默认）
#   speaker_portrait    -> speaker_bb_portrait （竖屏）
#   speaker_volume_low  -> speaker_bb_low      （低音量）
#   speaker_volume_high -> speaker_bb_high     （高音量）
AL_EXTRA=/data/vendor/dolby/dax-extra.xml

al_validate_extra() {
    exf="$1"
    [ -s "$exf" ] || { al_log "validate_extra: 空文件"; return 1; }
    grep -q '<device_data' "$exf" || { al_log "validate_extra: 缺 device_data"; return 1; }
    grep -q '</device_data>' "$exf" || { al_log "validate_extra: 缺闭合"; return 1; }
    for exnm in speaker_bb speaker_bb_portrait speaker_bb_high speaker_bb_low; do
        grep -q "tuning name=\"$exnm\"" "$exf" || { al_log "validate_extra: 缺 $exnm"; return 1; }
    done
    exn=$(grep -c '<tuning ' "$exf" 2>/dev/null)
    if [ "$exn" != "4" ]; then
        al_log "validate_extra: tuning 数异常 $exn"
        return 1
    fi
    exa=$(tr -cd '<' < "$exf" | wc -c)
    exb=$(tr -cd '>' < "$exf" | wc -c)
    if [ "$exa" != "$exb" ]; then
        al_log "validate_extra: 尖括号不配对 $exa/$exb"
        return 1
    fi
    return 0
}

al_sync_extra() {
    src="$1"
    [ -s "$src" ] || { al_log "extra: 源文件不存在"; return 1; }
    mkdir -p /data/vendor/dolby 2>/dev/null
    out="$AL_EXTRA.tmp"
    awk '
    BEGIN {
      m["speaker_landscape"]="speaker_bb";
      m["speaker_portrait"]="speaker_bb_portrait";
      m["speaker_volume_high"]="speaker_bb_high";
      m["speaker_volume_low"]="speaker_bb_low";
      print "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
      print "<device_data xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\">";
      print "  <format_version major=\"3\" minor=\"3\" maintenance=\"0\"/>";
      print "  <tool_version major=\"3\" minor=\"5\" maintenance=\"0\"/>";
    }
    /<tuning name="/ {
      split($0, q, "\"");
      srcn = q[2];
      if (srcn in m) {
        tgt = m[srcn]; inb = 1;
        line = $0;
        sub("name=\"" srcn "\"", "name=\"" tgt "\"", line);
        print line;
        print "    <device_id id=\"" tgt "\" endpoint_port=\"internal_speaker\"/>";
      } else { inb = 0 }
      next;
    }
    inb {
      if ($0 ~ /<\/tuning>/) { print; inb = 0; next }
      if ($0 ~ /<device_id/) next;
      print;
      next;
    }
    END {
      print "  <authorized_technologies sku_name=\"DAX3 Android\" device=\"dax3_android\" bundle=\"DAP MOBILE v1.3\" format=\"2\">";
      print "    <global_setting virtual_bass_process=\"1\"/>";
      print "  </authorized_technologies>";
      print "</device_data>";
    }
    ' "$src" > "$out" 2>>"$AL_LOG"

    if ! al_validate_extra "$out"; then
        al_log "extra: 生成校验失败，保留旧 extra"
        rm -f "$out" 2>/dev/null
        return 1
    fi
    chown media:media "$out" 2>/dev/null
    chmod 660 "$out" 2>/dev/null
    chcon u:object_r:vendor_data_file:s0 "$out" 2>/dev/null
    mv -f "$out" "$AL_EXTRA" 2>/dev/null || cp -f "$out" "$AL_EXTRA" 2>/dev/null
    rm -f "$out" 2>/dev/null
    chown media:media "$AL_EXTRA" 2>/dev/null
    chmod 660 "$AL_EXTRA" 2>/dev/null
    al_log "extra: 已同步 $(wc -c < "$AL_EXTRA" 2>/dev/null) B（4 个 speaker_bb* tuning）"
    return 0
}

# 无界面触发 DMS 客户端注册并等待 DAX 库重建（替代之前拉起 MiSound 页面再按返回键的做法，
# 避免每次写入调音都自动跳转到音质音效页）。
# mode: none = 只重建库；auto = 重建后按当前媒体音量下发 speaker_bb_low / speaker_bb_high
# Android 17 上 app_process 必须用 -Djava.class.path 指定 jar，环境变量 CLASSPATH 不生效。
al_trigger_dms() {
    tmode="${1:-none}"
    tto="${2:-12000}"
    tjar="${MODDIR:-$AL_MODDIR}/tools/dolby-trigger.jar"
    [ -f "$tjar" ] || { al_log "trigger: 缺少 $tjar"; return 1; }
    tout=$(app_process -Djava.class.path="$tjar" /system/bin com.audiolab.trigger.TriggerMain "$tmode" "$tto" 2>&1)
    al_log "trigger($tmode): $tout"
    case "$tout" in
        *"db=ok"*) return 0 ;;
        *) return 1 ;;
    esac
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

# 等 DAX 库写稳：大小连续两次（间隔 1s）一致且 >0，再多等 1s 让 DMS 落盘完成。
# 只看到文件出现就重启 audioserver 时，偶发库还没写完 → 新参数没被加载（热生效率时灵时不灵）。
al_wait_dax_stable() {
    sdbf=/data/vendor/dolby/dax_sqlite3.db
    p=0
    i=0
    while [ $i -lt 6 ]; do
        c=$(wc -c < "$sdbf" 2>/dev/null | tr -d ' \r\n')
        case "$c" in '' | *[!0-9]*) c=0 ;; esac
        if [ "$c" -gt 0 ] && [ "$c" = "$p" ]; then
            sleep 1
            al_log "dax db 已稳定（$c B）"
            return 0
        fi
        p=$c
        sleep 1
        i=$((i + 1))
    done
    al_log "dax db 大小未稳定（继续）"
    return 0
}

# DMS 重启后异步重建 dax_sqlite3.db；等它出现 = 重导 XML 完成。
# 不等就返回会出现「连续两次 apply」时第二次作废扑空 + 杀掉重建进程的竞态
# （boot.log 19:03:02/19:03:04 实录），表现为改了参数时灵时不灵。
al_wait_dax_db() {
    wdbf=/data/vendor/dolby/dax_sqlite3.db
    i=0
    while [ $i -lt 15 ]; do
        if [ -s "$wdbf" ]; then
            al_log "dax db 已重建（$(wc -c < "$wdbf" 2>/dev/null) B）"
            return 0
        fi
        sleep 1
        i=$((i + 1))
    done
    al_log "等待 dax db 重建超时"
    return 1
}

# ── 硬性单元上限（单元保护的地板）────────────────────────────
# 不论 App 或手改写了什么（包括把「单元保护」开关关掉），挂载前都在这里钳一道：
#   EQ  ≤150Hz ≤ +20.0dB / 150~500Hz ≤ +18.0dB / 500Hz~1kHz ≤ +12.0dB / >1kHz ≤ +12.0dB（原厂 11k/13.8k 有 +7.6dB，需放行）
#   bass-enhancer-boost ≤ 384、cutoff ≤ 250Hz、width ≤ 28
#   regulator-stress-amount 前两值 ≤ 432、后两值 ≤ 224（高音量档 384 / 192）
#   volume-modeler-calibration ≤ 400、virtual-bass-overall-gain ≤ 80
#   高音量档强制 失真保护 + MBDrc = true（大音量不允许裸奔）
# 原厂值（EQ 0/-6.8…、应力 240,240,96,96、boost 192/cutoff 200/width 16、cal 0）
# 全在限值内，正常调音不受影响。改动前的文件留一份 backup/dax-default.pre-guard.xml。
al_guard() {
    f="$1"
    [ -s "$f" ] || { al_log "guard: 空文件"; return 1; }

    # 先看有没有越界：没有就完全不碰文件（保留用户原始参数与哈希）
    out=$(awk '
    function fcap(f) { if (f <= 150) return 200; if (f <= 500) return 180; if (f <= 1000) return 120; return 120 }
    {
      line = $0
      if (line ~ /<tuning name="/) { split(line, q, "\""); blk = q[2]; insp = (blk ~ /^speaker/); hi = (blk == "speaker_volume_high"); next }
      if (line ~ /<\/tuning>/) { insp = 0; hi = 0; next }
      if (!insp) next
      if (line ~ /<band_optimizer frequency=/) { split(line, q, "\""); c = fcap(q[2] + 0); if (q[4] + 0 > c || q[6] + 0 > c) { n++ } next }
      if (line ~ /<(bass-enhancer-boost|bass-enhancer-cutoff-frequency|bass-enhancer-width|volume-modeler-calibration|virtual-bass-overall-gain) value=/) {
        split(line, q, "\""); v = q[2] + 0
        if ((line ~ /bass-enhancer-boost/ && v > 384) || (line ~ /bass-enhancer-cutoff/ && v > 250) ||
            (line ~ /bass-enhancer-width/ && v > 28) || (line ~ /volume-modeler-calibration/ && v > 400) ||
            (line ~ /virtual-bass-overall-gain/ && v > 80)) { n++ }
        next
      }
      if (line ~ /<regulator-stress-amount value=/) {
        split(line, q, "\""); split(q[2], s, ",")
        c1 = hi ? 384 : 432; c2 = hi ? 192 : 224
        if ((s[1] + 0) > c1 || (s[2] + 0) > c1 || (s[3] + 0) > c2 || (s[4] + 0) > c2) { n++ }
        next
      }
      if (hi && (line ~ /<regulator-speaker-dist-enable value="false"/ || line ~ /<bass-mbdrc-enable value="false"/)) { n++; next }
    }
    END { printf "%d", n + 0 }
    ' "$f" 2>/dev/null)

    case "$out" in
    '' | *[!0-9]*) al_log "guard: 扫描失败，跳过钳制"; return 0 ;;
    0) return 0 ;;
    esac

    mkdir -p "$AL_PARAMS/backup" 2>/dev/null
    cp -f "$f" "$AL_PARAMS/backup/dax-default.pre-guard.xml" 2>/dev/null

    tmp="$f.guard.tmp"
    awk '
    function fcap(f) { if (f <= 150) return 200; if (f <= 500) return 180; if (f <= 1000) return 120; return 120 }
    function cl(v, c) { return (v > c) ? c : v }
    {
      line = $0
      if (line ~ /<tuning name="/) { split(line, q, "\""); blk = q[2]; insp = (blk ~ /^speaker/); hi = (blk == "speaker_volume_high"); print line; next }
      if (line ~ /<\/tuning>/) { insp = 0; hi = 0; print line; next }
      if (!insp) { print line; next }

      if (line ~ /<band_optimizer frequency=/) {
        split(line, q, "\""); f = q[2] + 0; g1 = q[4] + 0; g2 = q[6] + 0; c = fcap(f)
        n1 = cl(g1, c); n2 = cl(g2, c)
        if (n1 != g1 || n2 != g2) {
          ind = substr(line, 1, index(line, "<") - 1)
          printf "%s<band_optimizer frequency=\"%s\" gain_left=\"%d\" gain_right=\"%d\"/>\n", ind, q[2], n1, n2
        } else print line
        next
      }
      if (line ~ /<bass-enhancer-boost value=/) { split(line, q, "\""); if (q[2] + 0 > 384) sub(/value="[0-9]+"/, "value=\"384\"", line); print line; next }
      if (line ~ /<bass-enhancer-cutoff-frequency value=/) { split(line, q, "\""); if (q[2] + 0 > 250) sub(/value="[0-9]+"/, "value=\"250\"", line); print line; next }
      if (line ~ /<bass-enhancer-width value=/) { split(line, q, "\""); if (q[2] + 0 > 28) sub(/value="[0-9]+"/, "value=\"28\"", line); print line; next }
      if (line ~ /<volume-modeler-calibration value=/) { split(line, q, "\""); if (q[2] + 0 > 400) sub(/value="[0-9]+"/, "value=\"400\"", line); print line; next }
      if (line ~ /<virtual-bass-overall-gain value=/) { split(line, q, "\""); if (q[2] + 0 > 80) sub(/value="[0-9]+"/, "value=\"80\"", line); print line; next }
      if (line ~ /<regulator-stress-amount value=/) {
        split(line, q, "\""); split(q[2], s, ",")
        c1 = hi ? 384 : 432; c2 = hi ? 192 : 224
        a1 = cl(s[1] + 0, c1); a2 = cl(s[2] + 0, c1); a3 = cl(s[3] + 0, c2); a4 = cl(s[4] + 0, c2)
        if (a1 != s[1] + 0 || a2 != s[2] + 0 || a3 != s[3] + 0 || a4 != s[4] + 0) {
          sub(/value="[^"]*"/, "value=\"" a1 "," a2 "," a3 "," a4 "\"", line)
        }
        print line; next
      }
      if (hi && (line ~ /<regulator-speaker-dist-enable value="false"/ || line ~ /<bass-mbdrc-enable value="false"/)) {
        sub(/value="false"/, "value=\"true\"", line); print line; next
      }
      print line
    }
    ' "$f" > "$tmp" 2>/dev/null

    if [ -s "$tmp" ] && al_validate "$tmp"; then
        # 注意：al_validate 会把全局变量 f 改成它收到的参数，所以这里用 "$1" 回指原文件
        if mv -f "$tmp" "$1" 2>/dev/null; then
            al_log "guard: 已按单元硬上限钳制 $out 处越界（原始文件在 params/backup/）"
            return 0
        fi
        al_log "guard: 覆盖原文件失败，保持用户原参数"
        rm -f "$tmp" 2>/dev/null
        return 1
    fi
    rm -f "$tmp" 2>/dev/null
    al_log "guard: 钳制结果异常，保持用户原参数"
    return 1
}

# ── 小音量电平补偿档位（off / low / std）─────────────────────
# App 写 params/sv.mode 后调 apply.sh，这里按档位把模板拷进 params/stream_volumes.xml；
# off = 删掉该文件，apply 阶段自然摘掉挂载（最低音量回到原厂）。
al_sv_mode() {
    m=$(cat "$AL_PARAMS/sv.mode" 2>/dev/null | tr -d ' \r\n')
    case "$m" in off | low | std) echo "$m" ;; *) echo std ;; esac
}

al_sv_prepare() {
    md=${MODDIR:-$AL_MODDIR}
    m=$(al_sv_mode)
    case "$m" in
    off)
        rm -f "$AL_PARAMS/stream_volumes.xml" 2>/dev/null
        al_log "sv mode=off（不挂电平补偿，最低音量回原厂）"
        return 1
        ;;
    low) src="$md/defaults/stream_volumes-low.xml" ;;
    *) src="$md/defaults/stream_volumes.xml" ;;
    esac
    [ -f "$src" ] || { al_log "sv 模板缺失 $src"; return 1; }
    cp -f "$src" "$AL_PARAMS/stream_volumes.xml" 2>/dev/null
    chmod 644 "$AL_PARAMS/stream_volumes.xml" 2>/dev/null
    al_log "sv mode=$m -> stream_volumes.xml"
    return 0
}

al_umount_all() {
    rc=0
    for t in $AL_TARGETS; do
        al_try_umount "$t" || rc=1
    done
    for t in $AL_SV_TARGETS; do
        al_try_umount "$t" || rc=1
    done
    return $rc
}

al_restart_audio() {
    [ "$(getprop sys.boot_completed)" = "1" ] || return 0
    old=$(pidof audioserver 2>/dev/null)
    setprop ctl.restart audioserver 2>/dev/null
    i=0
    while [ $i -lt 8 ]; do
        sleep 1
        new=$(pidof audioserver 2>/dev/null)
        if [ -n "$new" ] && [ "$new" != "$old" ]; then
            al_log "audioserver 已重启（pid ${old:-?} -> $new）"
            return 0
        fi
        i=$((i + 1))
    done
    if [ -n "$old" ]; then
        kill -9 $old 2>/dev/null
        sleep 2
        new=$(pidof audioserver 2>/dev/null)
        al_log "audioserver 强制重启（pid $old -> ${new:-?}）"
    else
        al_log "audioserver 重启未确认（pid 未知）"
    fi
    return 0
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
