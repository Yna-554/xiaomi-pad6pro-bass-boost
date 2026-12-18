#!/system/bin/sh
# Audio Lab — 卸载时由 Magisk 调用
# 摘掉挂载；参数目录保留在 /data/adb/audio-lab/params 便于排查，重装后会重新播种

MODDIR=${0%/*}
if [ -f "$MODDIR/common.sh" ]; then
    . "$MODDIR/common.sh"
    al_umount_all
    al_log "uninstall: 已卸载挂载"
fi
exit 0
