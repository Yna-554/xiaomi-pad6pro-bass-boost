#!/system/bin/sh
# 一次性脚本：把模块整体替换为 v0.1.4 旧版并用旧版种子热生效
# 带路径校验，防止变量异常导致误删

MOD=/data/adb/modules/audio_lab
SRC=/data/local/tmp/old-v014
PARAMS=/data/adb/audio-lab/params

# ---- 校验：源变量非空、规范化后必须在预期范围 ----
if [ -z "$MOD" ] || [ -z "$SRC" ] || [ -z "$PARAMS" ]; then
    echo "FAIL: 变量为空"; exit 1
fi
if [ "$MOD" != "/data/adb/modules/audio_lab" ]; then
    echo "FAIL: MOD 路径异常 [$MOD]"; exit 1
fi
if [ "$SRC" != "/data/local/tmp/old-v014" ]; then
    echo "FAIL: SRC 路径异常 [$SRC]"; exit 1
fi
if [ ! -d "$MOD" ]; then
    echo "FAIL: 模块目录不存在 [$MOD]"; exit 1
fi
if [ ! -d "$SRC" ] || [ ! -f "$SRC/module.prop" ]; then
    echo "FAIL: 源目录无效 [$SRC]"; exit 1
fi
if [ ! -d "$PARAMS" ]; then
    echo "FAIL: params 目录不存在 [$PARAMS]"; exit 1
fi

# ---- 清空模块目录（仅限 MOD 下的直接条目）----
for f in "$MOD"/*; do
    [ -e "$f" ] || continue
    rm -rf "$f"
done

# ---- 铺入旧版文件 ----
cp -rf "$SRC"/. "$MOD"/ || { echo "FAIL: 复制失败"; exit 1; }
chmod 755 "$MOD"/*.sh "$MOD"/META-INF/com/google/android/update-binary 2>/dev/null
chmod 644 "$MOD"/module.prop 2>/dev/null

# ---- 清状态标记（定点删除，不带通配）----
rm -f /data/adb/audio-lab/state/stock
rm -f /data/adb/audio-lab/state/disable

# ---- 旧版种子参数就位 ----
if [ ! -f "$MOD/defaults/dax-default.xml" ]; then
    echo "FAIL: 旧版种子缺失"; exit 1
fi
cp -f "$MOD/defaults/dax-default.xml" "$PARAMS/dax-default.xml" || { echo "FAIL: 参数复制失败"; exit 1; }
chmod 644 "$PARAMS/dax-default.xml"

# ---- 热生效 ----
sh "$MOD/apply.sh"
echo "REPLACE-DONE"
