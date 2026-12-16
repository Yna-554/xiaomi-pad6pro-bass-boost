#!/system/bin/sh
# 小音量电平补偿（临时 bind-mount 覆盖 audio_policy_engine_stream_volumes.xml，重启后自动恢复原厂）
# 用法: su
#       sh /data/adb/audio-lab/gears/lift.sh status    # 查看是否已挂载
#       sh /data/adb/audio-lab/gears/lift.sh 12        # 套用 +12dB 小音量补偿（可选 6 / 12 / 18）
#       sh /data/adb/audio-lab/gears/lift.sh off       # 撤销，恢复原厂曲线
G=/data/adb/audio-lab/gears
T1=/vendor/etc/audio_policy_engine_stream_volumes.xml
T2=/odm/etc/audio_policy_engine_stream_volumes.xml
DB=/data/vendor/dolby/dax_sqlite3.db

mounted() { awk -v t="$1" '$2 == t { f = 1 } END { exit !f }' /proc/mounts 2>/dev/null; }

case "$1" in
    status)
        if mounted "$T1" || mounted "$T2"; then
            echo "电平补偿: 已挂载 ($(cat "$G/.lift_current" 2>/dev/null))"
        else
            echo "电平补偿: 未挂载（原厂音量曲线）"
        fi
        exit 0
        ;;
    off|0)
        for t in $T1 $T2; do mounted "$t" && umount "$t" 2>/dev/null; done
        rm -f "$G/.lift_current"
        setprop ctl.restart audioserver
        echo "已撤销电平补偿，恢复原厂音量曲线（audioserver 已重启，约 1 秒静音）"
        exit 0
        ;;
    6|06|12|18) ;;
    *)
        echo "用法: sh $0 [status | 6 | 12 | 18 | off]"
        exit 1
        ;;
esac

L=$1
case "$L" in 6|06) L=06 ;; esac
f="$G/stream-vol-$L.xml"
[ -f "$f" ] || { echo "找不到 $f"; exit 1; }

chcon u:object_r:vendor_configs_file:s0 "$f" 2>/dev/null
ok=0
for t in $T1 $T2; do
    mounted "$t" && umount "$t" 2>/dev/null
    mount --bind "$f" "$t" 2>/dev/null
    if mounted "$t"; then ok=$((ok + 1)); else echo "挂载失败: $t"; fi
done
echo "电平补偿 +${L}dB（小音量段），已挂 $ok/2 处" > "$G/.lift_current"
setprop ctl.restart audioserver
echo "已套用 +${L}dB 小音量补偿；audioserver 已重启（约 1 秒静音）"
echo "提示: 同一滑块位置会比之前响，试听前先把音量调低一点"