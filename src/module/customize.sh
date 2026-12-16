#!/system/bin/sh
# Audio Lab — 安装收尾：刷入时立即装内置调音台 APK（best-effort）
# 注意：本脚本可能被安装器以「源入」方式执行，绝不能 exit；
# 失败静默返回即可，service.sh 会在下次开机兜底重试（install-apk.sh 幂等）

if [ "$BOOTMODE" = "true" ] || [ "$(getprop sys.boot_completed)" = "1" ]; then
    [ -f "$MODPATH/install-apk.sh" ] && sh "$MODPATH/install-apk.sh"
fi
true
