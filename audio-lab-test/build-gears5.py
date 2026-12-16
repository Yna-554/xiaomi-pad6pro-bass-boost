# n 系列：只在「低频段相对增强」下功夫（不发糊、不靠整体电平）
#   lift 实验证明：抬电平 → 低频跟着上来但只是整体变响；
#   要局部加低频就得动低音量分支（low3）的 audio-optimizer-bands（0.1 dB 单位）
# n1-eqplus      : g5-max + 低音段 EQ 再抬一档（47:100→150, 141:100→150, 234:90→130, 328:80→110, 469:40→60, 656:30→45）
# n2-eqplus-mb-reg: n1 + 关 MBDrc + 关 regulator（k1 底子）
# n3-eqplus-m1   : n2 + volume-modeler-calibration 240→512（h6）
# n4-eqplus-xtreme: n3 + 更激进的 EQ（47:180,141:180,234:160,328:140,469:80,656:60）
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
        nb = fn(t[s:e])
        assert nb != t[s:e], f'{n}: 无变化'
        t = t[:s] + nb + t[e:]
    return t


def op_mb_reg(t):
    t = edit_low3(t, lambda b: b.replace('<bass-mbdrc-enable value="true"/>', '<bass-mbdrc-enable value="false"/>'))
    return edit_low3(t, lambda b: b.replace('<regulator-enable value="true"/>', '<regulator-enable value="false"/>'))


def op_cal(t, v):
    return edit_low3(t, lambda b: re.sub(r'<volume-modeler-calibration value="\d+"/>', f'<volume-modeler-calibration value="{v}"/>', b))


def op_eq(t, table):
    # table: {freq: new_gain}
    def f(b):
        for fr, new in table.items():
            m = re.search(r'<band_optimizer frequency="%d" gain_left="(-?\d+)" gain_right="(-?\d+)"/>' % fr, b)
            assert m, fr
            old = f'<band_optimizer frequency="{fr}" gain_left="{m.group(1)}" gain_right="{m.group(2)}"/>'
            b = b.replace(old, f'<band_optimizer frequency="{fr}" gain_left="{new}" gain_right="{new}"/>')
        return b
    return edit_low3(t, f)


EQ1 = {47: 150, 141: 150, 234: 130, 328: 110, 469: 60, 656: 45}
EQ2 = {47: 180, 141: 180, 234: 160, 328: 140, 469: 80, 656: 60}

g = {}
n1 = op_eq(base, EQ1)
g['n1-eqplus'] = n1
n2 = op_eq(op_mb_reg(base), EQ1)
g['n2-eqplus-mb-reg'] = n2
n3 = op_eq(op_cal(op_mb_reg(base), 512), EQ1)
g['n3-eqplus-m1'] = n3
n4 = op_eq(op_cal(op_mb_reg(base), 512), EQ2)
g['n4-eqplus-xtreme'] = n4

for name, txt in g.items():
    p = os.path.join(OUT, name + '.xml')
    open(p, 'w', encoding='utf-8', newline='\n').write(txt)
    vl_ = re.search(r'<tuning name="speaker_volume_low".*?</tuning>', txt, re.S).group(0)
    eq = re.findall(r'<band_optimizer frequency="(\d+)" gain_left="(-?\d+)"', vl_)[:6]
    print(f'{name:20s} {os.path.getsize(p):6d} B | mbdrc={re.search(r"bass-mbdrc-enable value=.(\w+)", vl_).group(1)} '
          f'reg={re.search(r"regulator-enable value=.(\w+)", vl_).group(1)} '
          f'cal={re.search(r"volume-modeler-calibration value=.(\d+)", vl_).group(1)} eq={eq}')