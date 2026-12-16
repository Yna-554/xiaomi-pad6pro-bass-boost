#!/system/bin/sh
# Audio Lab — late_start service
# 职责：确认系统起来 → 清零启动计数（证明这次启动成功）→ 音频健康检查
# 这一步不挂载、不改文件，只做兜底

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
