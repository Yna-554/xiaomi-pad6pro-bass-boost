#!/system/bin/sh
# Audio Lab — 内置调音台 APK 安装器（幂等，可重复调用）
# 调用方：customize.sh（刷入时立即装）/ service.sh（每次开机兜底）
# 原则：任何失败只记录日志，绝不影响开机与模块其余功能

MODDIR=${0%/*}
BASE=/data/adb/audio-lab
LOG=$BASE/log/boot.log
MARK=$BASE/state/apk.md5
PKG=com.audiolab.tuner
APK=$MODDIR/apk/audiolab-tuner.apk
TMP=/data/local/tmp/al-tuner.apk

mkdir -p "$BASE/state" "$BASE/log" 2>/dev/null

log() {
    echo "$(date '+%m-%d %H:%M:%S') [apk] $*" >> "$LOG" 2>/dev/null
}

if [ ! -f "$APK" ]; then
    log "内置 APK 缺失，跳过"
    exit 0
fi

NEW=$(md5sum "$APK" 2>/dev/null | cut -d' ' -f1)

# 幂等：已装且与内置 APK 同 md5 则直接跳过
if pm path "$PKG" >/dev/null 2>&1 && [ -f "$MARK" ] && [ "$(cat "$MARK" 2>/dev/null)" = "$NEW" ]; then
    exit 0
fi

# 等 package manager 就绪，最多 30 秒
i=0
while [ $i -lt 6 ]; do
    pm list packages >/dev/null 2>&1 && break
    sleep 5
    i=$((i + 1))
done

# MIUI/HyperOS 拦 shell 直装；模块脚本为 root，且先拷到 /data/local/tmp 供 installd 读取
cp -f "$APK" "$TMP" 2>/dev/null
chmod 644 "$TMP" 2>/dev/null

OUT=$(pm install -r -d "$TMP" 2>&1)
rm -f "$TMP" 2>/dev/null

case "$OUT" in
    *Success*)
        echo "$NEW" > "$MARK" 2>/dev/null
        log "调音台 APK 安装成功 md5=$NEW"
        ;;
    *)
        log "调音台 APK 安装失败: $OUT"
        ;;
esac
exit 0
