#!/system/bin/sh
# Audio Lab — 热生效
# 用法（需要 root）：sh /data/adb/modules/audio_lab/apply.sh
# 输出（供 App 解析）：applied mounts=N db=ok / failed: 原因
# 流程：锁 → 校验参数 → 重挂两份 dax-default.xml → 作废 DAX 库 →
#       重启 DMS → 等库重建完成 → 重启 audioserver（约 1 秒静音）→ 终检

MODDIR=${0%/*}
[ -f "$MODDIR/common.sh" ] || { echo "failed: common.sh 缺失"; exit 1; }
. "$MODDIR/common.sh"

if ! al_lock; then
    echo "failed: 上一次调音还在生效中，请 2 秒后重试"
    exit 9
fi

DST="$AL_PARAMS/dax-default.xml"
if [ ! -f "$DST" ]; then
    al_log "apply: 无参数文件"
    echo "failed: 无参数文件"
    al_unlock
    exit 1
fi

if ! al_validate "$DST"; then
    al_log "apply: 校验失败，未挂载"
    echo "failed: 参数校验未通过（未挂载）"
    al_unlock
    exit 2
fi

al_mount_all "$DST"
# 取消 stock 标记：用户显式 apply = 退出原厂模式
rm -f "$AL_STATE/stock" 2>/dev/null
# DAX 真正的运行时参数在 dax_sqlite3.db：作废旧库 + 重启 DMS 强制从 XML 重导
al_invalidate_dax_db
al_restart_dms
db=ok
al_wait_dax_db || db=timeout
al_restart_audio

# 终检：两处挂载都在 + 挂载内容与参数一致
n=0
for t in $AL_TARGETS; do
    al_is_mounted "$t" && n=$((n + 1))
done
h1=$(sha256sum "$DST" 2>/dev/null | cut -c1-16)
h2=$(sha256sum /vendor/etc/dolby/dax-default.xml 2>/dev/null | cut -c1-16)
al_unlock

if [ "$n" = "2" ] && [ -n "$h1" ] && [ "$h1" = "$h2" ]; then
    al_log "apply: 完成 mounts=$n db=$db hash=$h1"
    echo "applied mounts=$n db=$db"
    exit 0
fi
al_log "apply: 异常 mounts=$n hash $h1 vs $h2 db=$db"
echo "failed: 挂载 $n/2 哈希不一致 db=$db"
exit 3
