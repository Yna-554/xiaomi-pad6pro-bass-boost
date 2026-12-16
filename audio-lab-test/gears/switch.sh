#!/system/bin/sh
# Audio Lab 挡位切换（按「列表序号」或「名称前缀」）
# 用法: su
#       sh /data/adb/audio-lab/gears/switch.sh        # 列出全部挡位（第 1 列是序号，* = 当前生效）
#       sh /data/adb/audio-lab/gears/switch.sh 7      # 切到列表里序号为 7 的挡位
#       sh /data/adb/audio-lab/gears/switch.sh h1     # 也可以直接写名字前缀（h1 / k2 / m1 ...）
G=/data/adb/audio-lab/gears
P=/data/adb/audio-lab/params/dax-default.xml
DB=/data/vendor/dolby/dax_sqlite3.db
LIST=$G/.list

# 生成固定顺序的挡位清单（g → h → k → m，同前缀按名称排序；隐藏文件不会进 glob）
: > "$LIST"
for pat in g h k m n; do
    for f in "$G"/$pat*.xml; do
        [ -f "$f" ] && echo "$f" >> "$LIST"
    done
done

cur=$(md5sum "$P" 2>/dev/null | cut -d' ' -f1)

print_list() {
    n=0
    echo "序号 挡位（* = 当前生效）:"
    while IFS= read -r f; do
        n=$((n + 1))
        [ -f "$f" ] || continue
        m=$(md5sum "$f" | cut -d' ' -f1)
        if [ "$m" = "$cur" ]; then mark="*"; else mark=" "; fi
        printf "%s %2d  %s\n" "$mark" "$n" "$(basename "$f" .xml)"
    done < "$LIST"
}

arg="$1"
if [ -z "$arg" ]; then print_list; exit 0; fi

# 纯数字 = 列表序号；其它 = 名称前缀
case "$arg" in
    ''|*[!0-9]*) f=$(ls "$G"/"$arg"*.xml 2>/dev/null | head -n 1) ;;
    *)           f=$(sed -n "${arg}p" "$LIST" 2>/dev/null) ;;
esac

if [ -z "$f" ] || [ ! -f "$f" ]; then
    echo "找不到挡位: $arg （不带参数可查看带序号的列表）"
    exit 1
fi

cp -f "$f" "$P" || { echo "写入参数失败"; exit 1; }
chmod 644 "$P"
chcon u:object_r:vendor_configs_file:s0 "$P" 2>/dev/null
echo "切换 -> $(basename "$f" .xml)"

sh /data/adb/modules/audio_lab/apply.sh
echo "params md5: $(md5sum "$P" | cut -d' ' -f1)"
echo "gear   md5: $(md5sum "$f" | cut -d' ' -f1)"

# dax_sqlite3.db 在「有声音播放、DMS 真正下发参数」时才会从 XML 重建
i=0
while [ $i -lt 6 ]; do
    [ -s "$DB" ] && break
    sleep 1
    i=$((i + 1))
done
if [ -s "$DB" ]; then
    sleep 1
    setprop ctl.restart audioserver
    echo "dax db 已重建；audioserver 已重启，等 2 秒后试听"
else
    echo "参数已挂好（当前未播放，dax db 将在你开始播放时自动重建，直接点播放试听即可）"
fi