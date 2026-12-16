# 生成 v1 调音文件：在 speaker_volume_low 这一段 tuning 内做定点修改
# 用法: powershell -File tools\make-dax.ps1
# 输入: pad-audio-config\dax-default.stock.xml（原厂，sha256 2bd1656...）
# 输出: audio-lab\defaults\dax-default.xml

$ErrorActionPreference = 'Stop'

$root  = Split-Path -Parent $PSScriptRoot
$src   = Join-Path $root 'pad-audio-config\dax-default.stock.xml'
$dst   = Join-Path $root 'audio-lab\defaults\dax-default.xml'

# 只改这一段：低音量专用 tuning
$blockStart = '<tuning name="speaker_volume_low"'
$blockEnd   = '</tuning>'

# 修改表：@('原值', '新值', '说明')
$edits = @(
    @('<band_optimizer frequency="47" gain_left="0" gain_right="0"/>',
      '<band_optimizer frequency="47" gain_left="30" gain_right="30"/>',
      '47Hz  0.0dB -> +3.0dB'),
    @('<band_optimizer frequency="141" gain_left="0" gain_right="0"/>',
      '<band_optimizer frequency="141" gain_left="24" gain_right="24"/>',
      '141Hz 0.0dB -> +2.4dB'),
    @('<band_optimizer frequency="234" gain_left="-68" gain_right="-68"/>',
      '<band_optimizer frequency="234" gain_left="-48" gain_right="-48"/>',
      '234Hz -6.8dB -> -4.8dB'),
    @('<band_optimizer frequency="328" gain_left="-44" gain_right="-44"/>',
      '<band_optimizer frequency="328" gain_left="-36" gain_right="-36"/>',
      '328Hz -4.4dB -> -3.6dB'),
    @('<virtual-bass-harmgains value="-1452,48,48,48"/>',
      '<virtual-bass-harmgains value="-624,64,80,96"/>',
      '虚拟低音谐波增益抬到横屏档水平')
)

$text = [IO.File]::ReadAllText($src)
$lf   = $text -split "`n"
$startIdx = -1
$endIdx   = -1
for ($i = 0; $i -lt $lf.Count; $i++) {
    if ($startIdx -lt 0 -and $lf[$i].Contains($blockStart)) { $startIdx = $i }
    elseif ($startIdx -ge 0 -and $lf[$i].Contains($blockEnd)) { $endIdx = $i; break }
}
if ($startIdx -lt 0 -or $endIdx -lt 0) { throw "找不到 speaker_volume_low 段" }
Write-Host ("定位: speaker_volume_low = 第 {0}..{1} 行" -f ($startIdx + 1), ($endIdx + 1))

$applied = 0
foreach ($e in $edits) {
    $hit = $false
    for ($i = $startIdx; $i -le $endIdx; $i++) {
        if ($lf[$i].Contains($e[0])) {
            $lf[$i] = $lf[$i].Replace($e[0], $e[1])
            $hit = $true
            $applied++
            Write-Host ("  [OK] 行{0}: {1}" -f ($i + 1), $e[2])
            break
        }
    }
    if (-not $hit) { throw "未命中: $($e[0])" }
}

# 还原为 LF、无 BOM 写回
$out = ($lf -join "`n")
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[IO.File]::WriteAllText($dst, $out, $utf8NoBom)

# 结构校验
$xml = New-Object System.Xml.XmlDocument
$xml.Load($dst)
Write-Host ("XML 解析通过, tuning 数 = {0}, 修改 {1} 处" -f $xml.SelectNodes('//tuning').Count, $applied)
Write-Host ("输出: {0} ({1} bytes)" -f $dst, (Get-Item -LiteralPath $dst).Length)
