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

# 硬性单元上限：不论 App/手改写了什么，越界值在这里钳一道（保单元）
al_guard "$DST"

al_mount_all "$DST"
# 小音量电平补偿（可选）：按 params/sv.mode 选模板（std/low/off），off 时不留挂载
al_sv_prepare
SV="$AL_PARAMS/stream_volumes.xml"
use_sv=0
if [ -f "$SV" ] && al_validate_sv "$SV"; then
    al_mount_sv "$SV"
    use_sv=1
else
    for t in $AL_SV_TARGETS; do al_try_umount "$t"; done
fi
# 取消 stock 标记：用户显式 apply = 退出原厂模式
rm -f "$AL_STATE/stock" 2>/dev/null
# DAX 真正的运行时参数在 dax_sqlite3.db：作废旧库 + 重启 DMS 强制从 XML 重导
# v0.3.6：DMS 偶发重启后 15s 内不重建库（boot.log 18:38:07 db=timeout），
# 旧逻辑仍继续重启 audioserver 并报 applied → 表面成功、实际还是旧声音。
# 现在：未等到库就重试（最多 3 次）；库出现后等写稳；audioserver 重启后校验 pid 变化。
al_invalidate_dax_db
db=timeout
try=1
while [ $try -le 3 ]; do
    al_restart_dms
    if al_wait_dax_db; then
        db=ok
        break
    fi
    al_log "apply: 第 $try 次 DMS 重启后未等到库重建"
    al_invalidate_dax_db
    try=$((try + 1))
done
if [ "$db" = "ok" ]; then
    al_wait_dax_stable
fi
al_restart_audio

# 终检：dax 两处挂载都在 + 挂载内容与参数一致；若启用电平补偿，其两处也要一致
n=0
for t in $AL_TARGETS; do
    al_is_mounted "$t" && n=$((n + 1))
done
m=0
for t in $AL_SV_TARGETS; do
    al_is_mounted "$t" && m=$((m + 1))
done
h1=$(sha256sum "$DST" 2>/dev/null | cut -c1-16)
h2=$(sha256sum /vendor/etc/dolby/dax-default.xml 2>/dev/null | cut -c1-16)
s1=$(sha256sum "$SV" 2>/dev/null | cut -c1-16)
s2=$(sha256sum /vendor/etc/audio_policy_engine_stream_volumes.xml 2>/dev/null | cut -c1-16)
al_unlock

ok=0
if [ "$n" = "2" ] && [ -n "$h1" ] && [ "$h1" = "$h2" ]; then
    if [ "$use_sv" = "1" ]; then
        [ "$m" = "2" ] && [ -n "$s1" ] && [ "$s1" = "$s2" ] && ok=1
    else
        [ "$m" = "0" ] && ok=1
    fi
fi

if [ "$ok" = "1" ] && [ "$db" = "ok" ]; then
    al_log "apply: 完成 mounts=$n sv=$m db=$db hash=$h1"
    echo "applied mounts=$n sv=$m db=$db"
    exit 0
fi
if [ "$ok" = "1" ]; then
    al_log "apply: 挂载正常但 DAX 库重建失败 db=$db（热生效未完成） hash=$h1"
    echo "failed: 挂载已写入但 DAX 库重建超时（热生效未完成，请再点一次应用，仍无效请重启）"
    exit 4
fi
al_log "apply: 异常 dax=$n sv=$m hash $h1 vs $h2 / $s1 vs $s2 db=$db"
echo "failed: 挂载 dax=$n/2 sv=$m/2 哈希不一致 db=$db"
exit 3
