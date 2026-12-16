#!/bin/sh
# Audio Lab 校验逻辑自测（本地 WSL/Git Bash 即可跑，不碰设备）
# 用法: bash tools/selftest.sh

set -u
DIR="$(cd "$(dirname "$0")/.." && pwd)"
GOOD="$DIR/audio-lab/defaults/dax-default.xml"
STOCK="$DIR/pad-audio-config/dax-default.stock.xml"

. "$DIR/audio-lab/common.sh"
AL_LOG=/tmp/audio-lab-selftest.log
: > "$AL_LOG"

pass=0
fail=0
check() { # name expected_rc file
    name=$1; want=$2; f=$3
    al_validate "$f" >/dev/null 2>&1
    got=$?
    if [ "$got" = "$want" ]; then
        echo "PASS  $name (rc=$got)"
        pass=$((pass + 1))
    else
        echo "FAIL  $name (want rc=$want, got rc=$got)"
        fail=$((fail + 1))
    fi
}

# 1. 调音后的正式文件必须通过
check "v1 调音文件" 0 "$GOOD"

# 2. 原厂文件也必须通过（说明校验不会误杀）
check "原厂文件" 0 "$STOCK"

# 3. 空文件
: > /tmp/al_empty.xml
check "空文件" 1 /tmp/al_empty.xml

# 4. 截断（大小异常）
head -c 5000 "$GOOD" > /tmp/al_trunc.xml
check "截断文件" 1 /tmp/al_trunc.xml

# 5. 少一个 tuning
grep -v 'tuning name="headphone"' "$GOOD" > /tmp/al_notuning.xml
check "缺 headphone tuning" 1 /tmp/al_notuning.xml

# 6. 尖括号不配对
sed 's|</device_data>||' "$GOOD" > /tmp/al_unbalanced.xml
check "尖括号不配对" 1 /tmp/al_unbalanced.xml

# 7. 关键 tuning 被改名
sed 's|speaker_volume_low|speaker_volume_lowX|' "$GOOD" > /tmp/al_nokey.xml
check "关键 tuning 缺失" 1 /tmp/al_nokey.xml

echo "----"
echo "通过 $pass / 失败 $fail"
[ "$fail" = 0 ] || exit 1
