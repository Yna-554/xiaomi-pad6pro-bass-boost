# 构建 AudioLab Bass Boost Hook APK（libxposed API 102 模块）
# 复用 debug.jks 以保证与已安装旧版同签名，可覆盖安装并保留 Vector/LSPosed 激活状态
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$jdk = 'D:\java\zulu17.58.21-ca-jdk17.0.15-win_x64'
$bt = 'D:\AIout\_sdk\android-sdk\build-tools\35.0.0'
$androidJar = 'D:\AIout\_sdk\android-sdk\platforms\android-35\android.jar'
$build = Join-Path $root 'build'
if (Test-Path $build) { Remove-Item -Recurse -Force $build }
foreach ($d in @('stub-classes', 'classes', 'dex')) { New-Item -ItemType Directory -Force -Path (Join-Path $build $d) | Out-Null }

# 1. 先编 API 桩（不进 APK）
$stubFiles = Get-ChildItem -Path (Join-Path $root 'stub') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
& "$jdk\bin\javac.exe" -encoding UTF-8 --release 8 -cp $androidJar -d "$build\stub-classes" @stubFiles
if ($LASTEXITCODE -ne 0) { throw 'javac stub failed' }

# 2. 编译 HookEntry
& "$jdk\bin\javac.exe" -encoding UTF-8 --release 8 -cp "$androidJar;$build\stub-classes" -d "$build\classes" (Join-Path $root 'src\com\audiolab\dualboost\HookEntry.java')
if ($LASTEXITCODE -ne 0) { throw 'javac HookEntry failed' }

# 3. d8 -> classes.dex（只打包 HookEntry 及其内部类）
$classFiles = Get-ChildItem -Path "$build\classes" -Recurse -Filter '*.class' | ForEach-Object { $_.FullName }
& "$bt\d8.bat" --min-api 33 --lib $androidJar --output "$build\dex" @classFiles
if ($LASTEXITCODE -ne 0) { throw 'd8 failed' }

# 4. aapt2 link 生成 base.apk
& "$bt\aapt2.exe" link -I $androidJar --manifest (Join-Path $root 'AndroidManifest.xml') -o "$build\base.apk"
if ($LASTEXITCODE -ne 0) { throw 'aapt2 link failed' }

# 5. 合并 base.apk + classes.dex + META-INF/xposed
Add-Type -AssemblyName System.IO.Compression.FileSystem
$merged = Join-Path $build 'merged.apk'
$zip = [IO.Compression.ZipFile]::Open($merged, 'Create')
try {
    $base = [IO.Compression.ZipFile]::OpenRead("$build\base.apk")
    try {
        foreach ($e in $base.Entries) {
            $in = $e.Open()
            # Android 11+ 要求 resources.arsc 必须未压缩，否则 INSTALL_FAILED_INVALID_APK (-124)
            $level = if ($e.FullName -eq 'resources.arsc') { [IO.Compression.CompressionLevel]::NoCompression } else { [IO.Compression.CompressionLevel]::Optimal }
            $out = $zip.CreateEntry($e.FullName, $level).Open()
            $in.CopyTo($out)
            $out.Close(); $in.Close()
        }
    } finally { $base.Dispose() }
    [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$build\dex\classes.dex", 'classes.dex', [IO.Compression.CompressionLevel]::Optimal)
    $metaRoot = Join-Path $root 'meta\META-INF\xposed'
    foreach ($f in Get-ChildItem $metaRoot -File) {
        [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $f.FullName, ('META-INF/xposed/' + $f.Name), [IO.Compression.CompressionLevel]::Optimal)
    }
} finally { $zip.Dispose() }

# 6. zipalign + apksigner
& "$bt\zipalign.exe" -f 4 $merged "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw 'zipalign failed' }
& "$bt\apksigner.bat" sign --ks "$root\debug.jks" --ks-pass pass:android --key-pass pass:android --ks-key-alias androiddebugkey --out "$root\dualboost-hook.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw 'apksigner failed' }
& "$bt\apksigner.bat" verify --print-certs "$root\dualboost-hook.apk"
Write-Output ("built: " + (Join-Path $root 'dualboost-hook.apk') + " " + (Get-Item "$root\dualboost-hook.apk").Length + " bytes")