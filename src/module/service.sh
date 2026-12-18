#!/system/bin/sh
# Audio Lab — late_start service
# 职责：确认系统起来 → 清零启动计数（证明这次启动成功）→ 标记 OEM extra 就绪
#       → 无界面触发 DMS 建库/下发设备 → 音频健康检查 → 安装内置 APK

MODDIR=${0%/*}
BASE=/data/adb/audio-lab
STATE=$BASE/state
LOG=$BASE/log/boot.log

mkdir -p "$STATE" "$BASE/log" 2>/dev/null

log() {
    echo "$(date '+%m-%d %H:%M:%S') [svc] $*" >> "$LOG" 2>/dev/null
}

# 等启动完成，最多 3 分钟
i=0
while [ "$(getprop sys.boot_completed)" != "1" ] && [ $i -lt 90 ]; do
    sleep 2
    i=$((i + 1))
done

if [ "$(getprop sys.boot_completed)" = "1" ]; then
    echo 0 > "$STATE/boot_count" 2>/dev/null
    log "boot ok, counter reset"
    # 双杜比：OEM extra 可用性标记（Hook 靠 Settings.Global 判断是否注入 Bass Boost）
    if [ -f "$STATE/stock" ] || [ ! -s /data/vendor/dolby/dax-extra.xml ] || ! grep -q 'speaker_bb_low' /data/vendor/dolby/dax-extra.xml 2>/dev/null; then
        settings put global audio_lab_bb_ready 0 2>/dev/null
        log "bb_ready=0（stock 或无有效 extra）"
    else
        settings put global audio_lab_bb_ready 1 2>/dev/null
        log "bb_ready=1（OEM extra 就绪）"
        # 开机后确保 DMS 已建库并下发当前设备（无界面，不拉起 MiSound）
        if [ -f "$MODDIR/common.sh" ]; then
            . "$MODDIR/common.sh"
            sleep 3
            bbg=$(settings get global audio_lab_bassboost 2>/dev/null | tr -d ' \r\n')
            if [ "$bbg" = "1" ]; then bmode=auto; else bmode=none; fi
            al_trigger_dms "$bmode" 12000 && log "boot trigger 完成 mode=$bmode"
        fi
    fi
else
    log "等待启动完成超时，保留计数"
    exit 0
fi

# 音频健康检查：audioserver 起不来就自动回滚到原厂
if [ "$(getprop init.svc.audioserver)" != "running" ]; then
    sleep 5
    if [ "$(getprop init.svc.audioserver)" != "running" ]; then
        log "audioserver 异常，自动回滚"
        sh "$MODDIR/restore.sh"
    fi
fi

# 内置调音台 APK 兜底安装（幂等；customize.sh 刷入时装过则自动跳过）
sh "$MODDIR/install-apk.sh"

exit 0