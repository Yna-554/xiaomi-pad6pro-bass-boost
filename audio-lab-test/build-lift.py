# 生成小音量电平补偿版 stream_volumes（audio_policy_engine_stream_volumes.xml）
# 只改 music 组 DEVICE_CATEGORY_SPEAKER 曲线：在 index 2..99（约滑块 1%~66%）加 boost，
# index>=100（约 67% 滑块以上）保持原厂，保证大音量输出不变（保护扬声器）。
# boost 在 index<=33 取满值 B，33..99 线性降到 0；并钳制不响过 100 索引、保持随索引单调。
import re, os

BASE = r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat'
SRC  = rf'{BASE}\pad-audio-config\stream_volumes.stock.xml'
OUT  = rf'{BASE}\audio-lab-test\gears'

txt = open(SRC, encoding='utf-8', newline='').read()
m = re.search(r'<volumeGroup>\s*<name>music</name>.*?</volumeGroup>', txt, re.S)
gs, ge = m.start(), m.end()
grp = txt[gs:ge]
vm = re.search(r'(<volume deviceCategory="DEVICE_CATEGORY_SPEAKER">)(.*?)(</volume>)', grp, re.S)
body_abs_s, body_abs_e = gs + vm.start(2), gs + vm.end(2)
body = vm.group(2)
orig_pts = [(int(a), int(b)) for a, b in re.findall(r'<point>(\d+),(-?\d+)</point>', body)]
assert len(orig_pts) >= 20 and orig_pts[-1][0] == 150, orig_pts[-3:]
print('orig music-speaker points:', len(orig_pts))


def boost_for(i, B):
    if i <= 1 or i >= 100:
        return 0
    if i <= 33:
        return B * 100
    return int(round(B * 100 * (100 - i) / (100 - 33)))


floor = dict(orig_pts)[100]  # -1180

for B in (6, 12, 18):
    new_pts, prev = [], None
    for i, v in orig_pts:
        nv = v + boost_for(i, B)
        if 2 <= i < 100:
            nv = min(nv, floor)
            if prev is not None:
                nv = max(nv, prev)
            prev = nv
        new_pts.append((i, nv))
    nb = body
    for (i, v), (j, nv) in zip(orig_pts, new_pts):
        old = f'<point>{i},{v}</point>'
        assert old in nb, old
        nb = nb.replace(old, f'<point>{i},{nv}</point>', 1)
    out = txt[:body_abs_s] + nb + txt[body_abs_e:]
    assert out != txt
    p = os.path.join(OUT, f'stream-vol-{B:02d}.xml')
    open(p, 'w', encoding='utf-8', newline='').write(out)
    # verify by re-parsing the written file
    chk = open(p, encoding='utf-8').read()
    mg = re.search(r'<volumeGroup>\s*<name>music</name>.*?</volumeGroup>', chk, re.S).group(0)
    pts = re.findall(r'<point>(\d+),(-?\d+)</point>', re.search(r'DEVICE_CATEGORY_SPEAKER.*?</volume>', mg, re.S).group(0))
    vals = [int(v) for _, v in pts]
    mono = all(vals[k] >= vals[k - 1] for k in range(1, len(vals)))
    print(f'stream-vol-{B:02d}.xml {os.path.getsize(p)} B mono={mono} last={pts[-1]} mid={pts[8:12]}')