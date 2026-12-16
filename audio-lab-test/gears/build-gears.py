# 挡位生成：v5 成功后的梯度试验挡位（g0 原厂对照 / g1 原厂+响度补偿 / g2 轻 / g3 现役中 / g4 强 / g5 极限）
# 基础文件：g0 = 原厂 stock；g1 = stock + volume-modeler 全开；g2~g5 = v5 基线上只改低音量三分支的
#           鼓点段 EQ 与 regulator-stress（依次递增），大音量分支（speaker_volume_high）全程不动。
import re, os

BASE = r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat'
STOCK = rf'{BASE}\pad-audio-config\dax-default.stock.xml'
V5    = rf'{BASE}\audio-lab-test\params-v5-lowvol.xml'
OUT   = rf'{BASE}\audio-lab-test\gears'
os.makedirs(OUT, exist_ok=True)

LOW3 = ['speaker_volume_low', 'speaker_portrait', 'speaker_landscape']
# 六个鼓点相关频点（0.1dB 单位）
FREQS = ['47', '141', '234', '328', '469', '656']

def tuning_block(t, name):
    return re.search(r'(<tuning name="%s".*?</tuning>)' % name, t, re.S).group(1)

def set_low(t, bands, stress, dist='false'):
    """bands: dict freq->gain(str)，对 LOW3 三个分支生效"""
    for name in LOW3:
        blk = tuning_block(t, name)
        nb = blk
        def rep(m):
            f = m.group(1)
            if f in bands:
                return (f'<band_optimizer frequency="{f}" gain_left="{bands[f]}" '
                        f'gain_right="{bands[f]}"')
            return m.group(0)
        nb = re.sub(r'<band_optimizer frequency="(\d+)" gain_left="-?\d+" gain_right="-?\d+"', rep, nb)
        nb = re.sub(r'<regulator-stress-amount value="[^"]*"/>',
                    f'<regulator-stress-amount value="{stress}"/>', nb)
        nb = re.sub(r'<regulator-speaker-dist-enable value="[^"]*"/>',
                    f'<regulator-speaker-dist-enable value="{dist}"/>', nb)
        assert nb != blk, f'{name} 未变化'
        t = t.replace(blk, nb)
    return t

def bands_str(vals):
    return dict(zip(FREQS, [str(v) for v in vals]))

g0 = open(STOCK, encoding='utf-8').read()
# g1: 原厂 + 只开响度补偿
g1 = g0.replace('<volume-modeler-enable value="false"/>', '<volume-modeler-enable value="true"/>')
assert g1 != g0
v5 = open(V5, encoding='utf-8').read()

gears = [
    ('g0-stock',    '原厂对照（不做任何修改）', g0),
    ('g1-modeler',  '原厂 + 仅开杜比响度补偿 volume-modeler', g1),
    ('g2-light',    'v5 轻档：EQ 4.0/4.0/3.0/2.0/1.0/0 dB · stress 288', set_low(v5, bands_str([40,40,30,20,10,0]),   '288,288,112,112')),
    ('g3-mid',      'v5 现役（中档）：EQ 6.0/6.0/5.0/4.0/2.0/1.0 dB · stress 336', v5),
    ('g4-strong',   'v5 强档：EQ 8.0/8.0/7.0/6.0/3.0/2.0 dB · stress 384', set_low(v5, bands_str([80,80,70,60,30,20]),  '384,384,192,192')),
    ('g5-max',      'v5 极限档：EQ 10.0/10.0/9.0/8.0/4.0/3.0 dB · stress 432', set_low(v5, bands_str([100,100,90,80,40,30]), '432,432,224,224')),
]

for name, desc, txt in gears:
    p = os.path.join(OUT, name + '.xml')
    open(p, 'w', encoding='utf-8', newline='\n').write(txt)
    sz = os.path.getsize(p)
    vl = re.search(r'<tuning name="speaker_volume_low"(.*?)</tuning>', txt, re.S).group(1)
    bs = dict(re.findall(r'<band_optimizer frequency="(\d+)" gain_left="(-?\d+)"', vl))
    sel = '/'.join(bs[k] for k in FREQS)
    st = re.search(r'regulator-stress-amount value="([^"]*)"', vl).group(1)
    de = re.search(r'regulator-speaker-dist-enable value="([^"]*)"', vl).group(1)
    vm = 'on' if '<volume-modeler-enable value="true"/>' in txt and txt.count('<volume-modeler-enable value="true"/>') >= 9 else 'off'
    print(f'{name:12s} {sz:6d} B  modeler={vm:3s} lowEQ={sel:24s} stress={st:15s} dist={de}  | {desc}')