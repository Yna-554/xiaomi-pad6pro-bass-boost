#!/system/bin/sh
# Audio Lab — 热生效（双杜比版）
# 用法（需要 root）：sh /data/adb/modules/audio_lab/apply.sh
# 输出（供 App 解析）：applied extra=ok db=ok / failed: 原因
# 流程：锁 → 校验参数 → 钳制硬上限 → 摘掉 dax-default 挂载（保持原厂）→
#       把调音同步成 /data/vendor/dolby/dax-extra.xml 的 4 个 speaker_bb* tuning →
#       作废 DAX 库 → 重启 DMS → 无界面触发客户端注册并等库重建 → 重启 audioserver → 终检
# 说明：原厂杜比走未被覆盖的 dax-default.xml；Bass Boost 走 extra 里的 OEM tuning。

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

# 双杜比：原厂 dax-default.xml 一律不覆盖（摘掉旧版挂载），保持原厂杜比原汁原味
for t in $AL_TARGETS; do al_try_umount "$t"; done

# 把当前调音同步为 OEM 额外 tuning
if ! al_sync_extra "$DST"; then
    al_log "apply: extra 生成失败，保持旧参数"
    echo "failed: OEM extra 生成失败（未生效）"
    al_unlock
    exit 5
fi
# extra 已同步成功：Hook 可注入/使用 Bass Boost（DB 若重建失败会回退为 0）
settings put global audio_lab_bb_ready 1 2>/dev/null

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
# 取消 stock 标记：用户显式 apply = 退出原厂模式（Bass Boost 通道可用）
rm -f "$AL_STATE/stock" 2>/dev/null

# 先重启 audioserver（让 stream_volumes 电平补偿挂载生效），再作废旧库并重启 DMS
al_restart_audio
al_invalidate_dax_db

# 用户当前选中 Bass Boost 才需要重新下发 speaker_bb 设备；否则只重建库
bbg=$(settings get global audio_lab_bassboost 2>/dev/null | tr -d ' \r\n')
if [ "$bbg" = "1" ]; then tmode=auto; else tmode=none; fi

dbs=timeout
try=1
while [ $try -le 3 ]; do
    al_restart_dms
    sleep 2
    # 无界面工具创建 Dolby AudioEffect 客户端 → DMS 注册 → 重建 dax_sqlite3.db 并下发设备
    if al_trigger_dms "$tmode" 12000; then
        dbs=ok
        break
    fi
    al_log "apply: 第 $try 次触发后未等到库重建"
    al_invalidate_dax_db
    try=$((try + 1))
done
if [ "$dbs" = "ok" ]; then
    al_wait_dax_stable
fi

# 终检：原厂 dax-default 无挂载（n=0）+ extra 有效；电平补偿若启用则两处一致
n=0
for t in $AL_TARGETS; do
    al_is_mounted "$t" && n=$((n + 1))
done
m=0
for t in $AL_SV_TARGETS; do
    al_is_mounted "$t" && m=$((m + 1))
done
ex=0
if [ -f "$AL_EXTRA" ] && al_validate_extra "$AL_EXTRA"; then
    ex=1
fi
hx=$(sha256sum "$AL_EXTRA" 2>/dev/null | cut -c1-16)
s1=$(sha256sum "$SV" 2>/dev/null | cut -c1-16)
s2=$(sha256sum /vendor/etc/audio_policy_engine_stream_volumes.xml 2>/dev/null | cut -c1-16)
al_unlock

ok=0
if [ "$n" = "0" ] && [ "$ex" = "1" ]; then
    if [ "$use_sv" = "1" ]; then
        [ "$m" = "2" ] && [ -n "$s1" ] && [ "$s1" = "$s2" ] && ok=1
    else
        [ "$m" = "0" ] && ok=1
    fi
fi

if [ "$ok" = "1" ] && [ "$dbs" = "ok" ]; then
    settings put global audio_lab_bb_ready 1 2>/dev/null
    al_log "apply: 完成(双杜比) mounts=$n extra=$ex sv=$m db=$dbs ready=1 hash=$hx"
    echo "applied mounts=0 extra=ok sv=$m db=$dbs"
    exit 0
fi
if [ "$ok" = "1" ]; then
    settings put global audio_lab_bb_ready 0 2>/dev/null
    al_log "apply: extra 正常但 DAX 库重建失败 db=$dbs（热生效未完成） hash=$hx"
    echo "failed: extra 已写入但 DAX 库重建超时（热生效未完成，请再点一次应用，仍无效请重启）"
    exit 4
fi
settings put global audio_lab_bb_ready 0 2>/dev/null
al_log "apply: 异常 dax=$n extra=$ex sv=$m hash=$hx / $s1 vs $s2 db=$dbs"
echo "failed: 终检异常 dax=$n extra=$ex sv=$m db=$dbs"
exit 3