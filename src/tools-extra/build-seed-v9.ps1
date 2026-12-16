$ErrorActionPreference = 'Stop'
$root = 'D:\APP\audio-lab'
$src  = Join-Path $root 'params\params-v8-protect.xml'
$out  = Join-Path $root 'params\params-v9-zone180.xml'
$txt  = Get-Content -LiteralPath $src -Raw

# 平衡档：180 Hz 以下全交给虚拟低音
$targets = @('speaker_landscape','speaker_portrait','speaker_volume_low')

function Set-Zone180([string]$block) {
  $b = $block
  $b = $b -replace '<virtual-bass-src-freqs frequency_low="\d+" frequency_high="\d+"/>', '<virtual-bass-src-freqs frequency_low="30" frequency_high="180"/>'
  $b = $b -replace '<virtual-bass-mix-freqs frequency_low="\d+" frequency_high="\d+"/>', '<virtual-bass-mix-freqs frequency_low="180" frequency_high="540"/>'
  $b = $b -replace '<virtual-bass-mix-frequency value="[^"]*"/>', '<virtual-bass-mix-frequency value="180,360"/>'
  $b = $b -replace '<virtual-bass-harmgains value="[^"]*"/>', '<virtual-bass-harmgains value="-320,112,128,144"/>'
  $b = $b -replace '<virtual-bass-overall-gain value="[^"]*"/>', '<virtual-bass-overall-gain value="60"/>'
  # 低频 EQ 收敛：低于 180 Hz 的 EQ 段归零（47 / 141）
  $b = $b -replace '<band_optimizer frequency="47" gain_left="[-\d]+" gain_right="[-\d]+"/>', '<band_optimizer frequency="47" gain_left="0" gain_right="0"/>'
  $b = $b -replace '<band_optimizer frequency="141" gain_left="[-\d]+" gain_right="[-\d]+"/>', '<band_optimizer frequency="141" gain_left="0" gain_right="0"/>'
  return $b
}

$rx = [regex]'<tuning name="([^"]+)"[^>]*>[\s\S]*?</tuning>'
$sb = New-Object System.Text.StringBuilder
$pos = 0
foreach ($m in $rx.Matches($txt)) {
  [void]$sb.Append($txt.Substring($pos, $m.Index - $pos))
  $name = $m.Groups[1].Value
  $block = $m.Value
  if ($targets -contains $name) { $block = Set-Zone180 $block }
  [void]$sb.Append($block)
  $pos = $m.Index + $m.Length
}
[void]$sb.Append($txt.Substring($pos))
$new = $sb.ToString()

[System.IO.File]::WriteAllText($out, $new, (New-Object System.Text.UTF8Encoding($false)))
Copy-Item -LiteralPath $out -Destination (Join-Path $root 'src\module\defaults\dax-default.xml') -Force

$enc = [System.Text.Encoding]::UTF8.GetBytes($new)
$md5 = [System.Security.Cryptography.MD5]::Create().ComputeHash($enc)
Write-Output ("size=" + $enc.Length)
Write-Output ("md5=" + (($md5 | ForEach-Object { $_.ToString('x2') }) -join ''))
