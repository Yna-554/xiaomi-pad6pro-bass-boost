# m 系列：把被听测验证过的「鼓点/中低」项合并（基线 g5-max，不含会发糊的 bass-enhancer）
#   h1 mbdrc off  → 鼓点中等增强
#   h2 reg off    → 中低音量有提升
#   h6 modeler-cal 240→512 → 中低频提升（当前挂在设备上的就是它）
# m1-cal512-mb-reg     : h1 + h2 + h6
# m2-cal1024-mb-reg    : m1 + calibration 再推到 1024（试探量程上限）
# m3-cal512-mb-reg-volmax : m1 + volmax 96（h3 的小幅提升项）
# m4-cal512-mb-reg-eqpunch: m1 + 低音段 EQ 再抬（141:100→130, 234:90→120, 328:80→100）
import re, os

BASE = r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat'
G5   = rf'{BASE}\audio-lab-test\gears\g5-max.xml'
OUT  = rf'{BASE}\audio-lab-test\gears'
LOW3 = ['speaker_volume_low', 'speaker_portrait', 'speaker_landscape']

base = open(G5, encoding='utf-8').read()


def edit_low3(t, fn):
    for n in LOW3:
        m = re.search(r'<tuning name="%s".*?</tuning>' % n, t, re.S)
        s, e = m.start(), m.end()
        blk = t[s:e]
        nb = fn(blk)
        assert nb != blk, f'{n}: 无变化'
        t = t[:s] + nb + t[e:]
    return t


def forall_speaker_endpoints(t, fn):
    out, last = [], 0
    for m in re.finditer(r'<endpoint_type id="speaker">.*?</endpoint_type>', t, re.S):
        out.append(t[last:m.start()])
        blk = m.group(0)
        nb = fn(blk)
        assert nb != blk, 'speaker endpoint 无变化'
        out.append(nb)
        last = m.end()
    out.append(t[last:])
    return ''.join(out)


def op_mb_reg(t):
    t = edit_low3(t, lambda b: b.replace('<bass-mbdrc-enable value="true"/>', '<bass-mbdrc-enable value="false"/>'))
    return edit_low3(t, lambda b: b.replace('<regulator-enable value="true"/>', '<regulator-enable value="false"/>'))


def op_cal(t, v):
    def f(b):
        nb = re.sub(r'<volume-modeler-calibration value="\d+"/>', f'<volume-modeler-calibration value="{v}"/>', b)
        return nb
    return edit_low3(t, f)


def op_volmax96(t):
    return forall_speaker_endpoints(t, lambda b: re.sub(r'<volmax-boost value="\d+"/>', '<volmax-boost value="96"/>', b))


def op_eqpunch(t):
    def f(b):
        for fr, old, new in [(141, 100, 130), (234, 90, 120), (328, 80, 100)]:
            o = f'<band_optimizer frequency="{fr}" gain_left="{old}" gain_right="{old}"/>'
            n = f'<band_optimizer frequency="{fr}" gain_left="{new}" gain_right="{new}"/>'
            assert o in b, f'band {fr} 原值不对'
            b = b.replace(o, n)
        return b
    return edit_low3(t, f)


g = {}
m1 = op_cal(op_mb_reg(base), 512)
g['m1-cal512-mb-reg'] = m1
g['m2-cal1024-mb-reg'] = op_cal(op_mb_reg(base), 1024)
g['m3-cal512-mb-reg-volmax'] = op_volmax96(m1)
g['m4-cal512-mb-reg-eqpunch'] = op_eqpunch(op_cal(op_mb_reg(base), 512))

for name, txt in g.items():
    p = os.path.join(OUT, name + '.xml')
    open(p, 'w', encoding='utf-8', newline='\n').write(txt)
    vl_ = re.search(r'<tuning name="speaker_volume_low".*?</tuning>', txt, re.S).group(0)
    print(f'{name:26s} {os.path.getsize(p):6d} B | mbdrc={re.search(r"bass-mbdrc-enable value=.(\w+)", vl_).group(1)} '
          f'reg={re.search(r"regulator-enable value=.(\w+)", vl_).group(1)} '
          f'cal={re.search(r"volume-modeler-calibration value=.(\d+)", vl_).group(1)} '
          f'volmax96={txt.count("volmax-boost value=\"96\"")} '
          f'eq={re.findall(r"frequency=.141. gain_left=.(\d+)", vl_)}/{re.findall(r"frequency=.234. gain_left=.(\d+)", vl_)}/{re.findall(r"frequency=.328. gain_left=.(\d+)", vl_)}')