# 生成模块用资源：stream_volumes 三档（stock / +3dB / +6dB）与 dax 种子 v8（v7 + 大音量档回到原厂保护）
$ErrorActionPreference = 'Stop'
$ref = 'D:\APP\audio-lab\reference\pad-audio-config'
$outDir = 'D:\APP\audio-lab\src\module\defaults'

function Set-MusicSpeaker([string]$text, [int]$liftMb) {
    $g = $text.IndexOf('<name>music</name>')
    $ge = $text.IndexOf('</volumeGroup>', $g)
    $blk = $text.Substring($g, $ge - $g)
    $s = $blk.IndexOf('DEVICE_CATEGORY_SPEAKER')
    $se = $blk.IndexOf('</volume>', $s)
    $vol = $blk.Substring($s, $se - $s)
    $newVol = $vol
    $ms = [regex]::Matches($vol, '<point>(\d+),(-?\d+)</point>')
    foreach ($m in $ms) {
        $i = [int]$m.Groups[1].Value
        $v = [int]$m.Groups[2].Value
        $d = 0
        if ($i -lt 2) { $d = 0 }              # 0/1 为静音底，保持原厂
        elseif ($i -le 33) { $d = $liftMb }
        elseif ($i -lt 100) { $d = [int][Math]::Round($liftMb * (100 - $i) / 67.0) }
        $nv = $v + $d
        if ($d -gt 0 -and $nv -gt -1180) { $nv = -1180 }
        $newVol = $newVol.Replace($m.Value, "<point>$i,$nv</point>")
    }
    $newBlk = $blk.Substring(0, $s) + $newVol + $blk.Substring($se)
    return $text.Substring(0, $g) + $newBlk + $text.Substring($ge)
}

$stockSv = [IO.File]::ReadAllText("$ref\stream_volumes.stock.xml")
# stock 原样（补齐文件末尾换行与参考一致）
[IO.File]::WriteAllText("$outDir\stream_volumes-stock.xml", $stockSv, (New-Object System.Text.UTF8Encoding($false)))
[IO.File]::WriteAllText("$outDir\stream_volumes-low.xml", (Set-MusicSpeaker $stockSv 300), (New-Object System.Text.UTF8Encoding($false)))
$std = Set-MusicSpeaker $stockSv 600
[IO.File]::WriteAllText("$outDir\stream_volumes.xml", $std, (New-Object System.Text.UTF8Encoding($false)))

# 校验 +6 版与既有 lift06 一致
$a = (Get-FileHash "$outDir\stream_volumes.xml" -Algorithm MD5).Hash.ToLower()
$b = (Get-FileHash 'D:\APP\audio-lab\params\stream_volumes-lift06.xml' -Algorithm MD5).Hash.ToLower()
"lift06 regenerated md5=$a  existing=$b  same=$($a -eq $b)"
"low  md5=" + (Get-FileHash "$outDir\stream_volumes-low.xml" -Algorithm MD5).Hash.ToLower()
"stok md5=" + (Get-FileHash "$outDir\stream_volumes-stock.xml" -Algorithm MD5).Hash.ToLower()

# dax 种子 v8：v7 的 speaker_volume_high 换成原厂 stock 大音量档
$v7 = [IO.File]::ReadAllText('D:\APP\audio-lab\params\params-v7-gear-basic.xml')
$stk = [IO.File]::ReadAllText("$ref\dax-default.stock.xml")
$s1 = $v7.IndexOf('<tuning name="speaker_volume_high"'); $e1 = $v7.IndexOf('</tuning>', $s1)
$s2 = $stk.IndexOf('<tuning name="speaker_volume_high"'); $e2 = $stk.IndexOf('</tuning>', $s2)
$stockHigh = $stk.Substring($s2, $e2 - $s2)
$v8 = $v7.Substring(0, $s1) + $stockHigh + $v7.Substring($e1)
[IO.File]::WriteAllText('D:\APP\audio-lab\params\params-v8-protect.xml', $v8, (New-Object System.Text.UTF8Encoding($false)))
"v8 len=$($v8.Length)"
$hi = $v8.Substring($v8.IndexOf('<tuning name="speaker_volume_high"'))
$hi = $hi.Substring(0, $hi.IndexOf('</tuning>'))
"v8 high: stress=" + [regex]::Match($hi, '<regulator-stress-amount value="([^"]+)"').Groups[1].Value + "  reg=" + [regex]::Match($hi, '<regulator-enable value="([^"]+)"').Groups[1].Value + "  dist=" + [regex]::Match($hi, '<regulator-speaker-dist-enable value="([^"]+)"').Groups[1].Value
"v8 brackets: " + (($v8.ToCharArray() | Where-Object { $_ -eq '<' }).Count) + "/" + (($v8.ToCharArray() | Where-Object { $_ -eq '>' }).Count) + " tunings=" + ([regex]::Matches($v8, '<tuning ')).Count
"v8 md5=" + (Get-FileHash 'D:\APP\audio-lab\params\params-v8-protect.xml' -Algorithm MD5).Hash.ToLower()
