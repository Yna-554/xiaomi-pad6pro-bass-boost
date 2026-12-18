#!/system/bin/sh
# Audio Lab — post-fs-data
# 职责：1) 启动计数 + 自禁用（防无限重启）
#       2) 校验后同步 OEM extra tuning（不改原厂 dax-default）+ bind-mount 电平补偿
# 原则：任何一步失败都直接退出，绝不阻塞开机；不改 /vendor，只做挂载

MODDIR=${0%/*}
BASE=/data/adb/audio-lab
STATE=$BASE/state
PARAMS=$BASE/params
LOGD=$BASE/log
LOG=$LOGD/boot.log

mkdir -p "$STATE" "$PARAMS" "$LOGD" 2>/dev/null

log() {
    echo "$(date '+%m-%d %H:%M:%S') [pfd] $*" >> "$LOG" 2>/dev/null
}

# ---------- 1. 总开关 ----------
# 放在最前面：模块已被自禁用时，连计数都不再累加
if [ -f "$STATE/disable" ]; then
    log "kill switch 生效，跳过挂载"
    exit 0
fi

# ---------- 1b. stock 标记 ----------
# restore.sh 置了 stock 标记 = 用户要求保持原厂，重启也不自动挂载；
# App 再次「保存并生效」（apply.sh）会清除该标记
if [ -f "$STATE/stock" ]; then
    rm -f /data/vendor/dolby/dax-extra.xml 2>/dev/null
    log "stock 模式（用户已恢复原厂），跳过挂载并清除 OEM extra"
    exit 0
fi

# ---------- 2. 启动计数 / 自禁用 ----------
# service.sh 在系统起来后把计数清零；清不掉就说明这次启动没走完
CNT=0
[ -f "$STATE/boot_count" ] && CNT=$(cat "$STATE/boot_count" 2>/dev/null)
case "$CNT" in '' | *[!0-9]*) CNT=0 ;; esac
CNT=$((CNT + 1))
echo "$CNT" > "$STATE/boot_count" 2>/dev/null
log "boot_count=$CNT"

if [ "$CNT" -ge 3 ]; then
    log "GUARD: 连续 ${CNT} 次启动未完成，自禁用模块"
    # 双保险：框架级停用 + 自身 kill switch
    # 即使框架不认 disable 文件，kill switch 也会让本模块下次开机什么都不做
    touch /data/adb/modules/audio_lab/disable 2>/dev/null
    touch "$STATE/disable" 2>/dev/null
    exit 0
fi

# ---------- 3. 播种 / 种子升级 ----------
# 首次运行播种默认参数；模块更新（seed.version 变大）时升级种子：
#   旧参数先备份到 params/backup/ 再覆盖，防止旧版残留 EQ 污染新调音。
DST="$PARAMS/dax-default.xml"
SRC="$MODDIR/defaults/dax-default.xml"
SVER="$MODDIR/defaults/seed.version"
PVER="$STATE/seed.version"
CUR_SVER=$(cat "$SVER" 2>/dev/null)
OLD_PVER=$(cat "$PVER" 2>/dev/null)
case "$CUR_SVER" in '' | *[!0-9]*) CUR_SVER=0 ;; esac
case "$OLD_PVER" in '' | *[!0-9]*) OLD_PVER=0 ;; esac

if [ ! -f "$DST" ] && [ -f "$SRC" ]; then
    cp -f "$SRC" "$DST" 2>/dev/null
    chmod 644 "$DST" 2>/dev/null
    echo "$CUR_SVER" > "$PVER" 2>/dev/null
    log "seed 默认参数 (seed v$CUR_SVER)"
elif [ -f "$DST" ] && [ -f "$SRC" ] && [ "$CUR_SVER" -gt "$OLD_PVER" ]; then
    mkdir -p "$PARAMS/backup" 2>/dev/null
    cp -f "$DST" "$PARAMS/backup/dax-default.v${OLD_PVER}.$(date '+%m%d%H%M%S').xml" 2>/dev/null
    cp -f "$SRC" "$DST" 2>/dev/null
    chmod 644 "$DST" 2>/dev/null
    echo "$CUR_SVER" > "$PVER" 2>/dev/null
    log "seed 升级 v${OLD_PVER} -> v${CUR_SVER}（旧参数已备份到 params/backup/）"
fi

if [ ! -f "$DST" ]; then
    log "无参数文件，保持原厂"
    exit 0
fi

# 小音量电平补偿（可选）：不在这里直接播种，
# 统一交给 common.sh 的 al_sv_prepare 按 params/sv.mode（std/low/off）选模板，
# 避免开机把用户选的档位覆盖回默认。
DST_SV="$PARAMS/stream_volumes.xml"

# ---------- 4. 校验后挂载 ----------
if [ ! -f "$MODDIR/common.sh" ]; then
    log "common.sh 缺失，放弃挂载"
    exit 0
fi
. "$MODDIR/common.sh"

# 硬性单元上限：越界值钳回安全范围（与 apply.sh 同一套逻辑）
al_guard "$DST"

if ! al_validate "$DST"; then
    log "校验失败，放弃挂载，保持原厂"
    exit 0
fi

# 双杜比：不覆盖原厂 dax-default.xml（清掉可能残留的旧挂载），
# 把当前调音同步成 OEM extra tuning（speaker_bb*），让 Bass Boost 通道生效。
for t in $AL_TARGETS; do al_try_umount "$t"; done
if ! al_sync_extra "$DST"; then
    log "extra 同步失败，保持旧 extra（或原厂）"
fi

# 小音量电平补偿：按档位准备模板，存在且校验通过才挂
al_sv_prepare
if [ -f "$DST_SV" ] && al_validate_sv "$DST_SV"; then
    al_mount_sv "$DST_SV"
else
    log "无有效 stream_volumes.xml，跳过电平补偿"
fi
# 开机阶段 DMS 尚未启动/导入：作废旧库，让 DMS 本次开机从新 XML 建库
al_invalidate_dax_db
log "post-fs-data 完成"
exit 0