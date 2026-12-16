#!/system/bin/sh
# Audio Lab — 一键回滚到原厂
# 用法（需要 root）：sh /data/adb/modules/audio_lab/restore.sh
# 输出（供 App 解析）：restored mounts=0 db=ok / failed: 原因
# 效果：摘两份挂载（失败懒卸载兜底）+ 重建 DAX 库 + 置 stock 标记
#       （重启后不再自动挂载）；不删参数文件，方便再次 apply

MODDIR=${0%/*}
[ -f "$MODDIR/common.sh" ] || { echo "failed: common.sh 缺失"; exit 1; }
. "$MODDIR/common.sh"

if ! al_lock; then
    echo "failed: 上一次操作还在进行中，请 2 秒后重试"
    exit 9
fi

al_umount_all
al_invalidate_dax_db
# stock 标记：post-fs-data 见到它就跳过挂载，保证「恢复原厂」跨重启有效
touch "$AL_STATE/stock" 2>/dev/null && al_log "restore: 已置 stock 标记（重启后保持原厂）"
al_restart_dms
db=ok
al_wait_dax_db || db=timeout
al_restart_audio

# 终检：确认挂载真的摘干净了（dax 两份 + 电平补偿两份）
n=0
for t in $AL_TARGETS $AL_SV_TARGETS; do
    al_is_mounted "$t" && n=$((n + 1))
done
al_unlock

if [ "$n" = "0" ]; then
    al_log "restore: 已恢复原厂 db=$db"
    echo "restored mounts=0 db=$db"
    exit 0
fi
al_log "restore: 残留挂载 $n 处"
echo "failed: 摘挂载残留 $n 处（stock 标记已置，重启后保持原厂）"
exit 3
