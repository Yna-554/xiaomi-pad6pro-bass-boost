# v5 重做 —— 小音量低频解锁（三处改动，基于设备现役 v4 参数）
# 背景实测：speaker_volume_low 与 speaker_volume_high 逐字节相同（原厂即如此），
#           所以"照搬高音量调音"是空操作；真实差距是响度感知 + 调音未做音量补偿。
# 改动1：所有 profile 启用 volume-modeler（杜比官方响度补偿，音量越低低频补得越多）
# 改动2：speaker_volume_low / portrait / landscape 三个低音量/未知分支做"鼓点解锁"：
#        鼓身/敲击段(141-328Hz)加重、放宽扬声器保护（低音量下安全）
# 改动3：speaker_volume_high 保持 v4 现状（大音量好听且保护不动，符合"大音量考虑寿命"）
import re

BASE = r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat'
src = rf'{BASE}\audio-lab-test\db-live\params-device-now.xml'
dst = rf'{BASE}\audio-lab-test\params-v5-lowvol.xml'
t = open(src, encoding='utf-8').read()

# ---- 改动1：全局启用 volume-modeler ------
n1 = t.count('<volume-modeler-enable value="false"/>')
t = t.replace('<volume-modeler-enable value="false"/>', '<volume-modeler-enable value="true"/>')

# ---- 改动2：低音量分支鼓点解锁 ------
# band 值单位 0.1dB：60/60/50/40/20/10 -> +6/+6/+5/+4/+2/+1dB，鼓身(141/234/328) > 闷响(47)
NEW_BANDS = {'47': '60', '141': '60', '234': '50', '328': '40', '469': '20', '656': '10'}

def unlock(block):
    def rep(m):
        f, attrs = m.group(1), m.group(2)
        if f in NEW_BANDS:
            attrs = re.sub(r'gain_left="(-?\d+)"', f'gain_left="{NEW_BANDS[f]}"', attrs)
            attrs = re.sub(r'gain_right="(-?\d+)"', f'gain_right="{NEW_BANDS[f]}"', attrs)
        return f'<band_optimizer frequency="{f}"{attrs}/>'
    block = re.sub(r'<band_optimizer frequency="(\d+)"([^/]*?)/>', rep, block)
    block = re.sub(r'<regulator-stress-amount value="[^"]*"/>',
                   '<regulator-stress-amount value="336,336,160,160"/>', block)   # 放宽限幅(仅低音量段)
    block = re.sub(r'<regulator-speaker-dist-enable value="[^"]*"/>',
                   '<regulator-speaker-dist-enable value="false"/>', block)        # 关失真限制(仅低音量段)
    return block

changed = []
for name in ['speaker_volume_low', 'speaker_portrait', 'speaker_landscape']:
    m = re.search(r'(<tuning name="%s".*?</tuning>)' % name, t, re.S)
    blk, nb = m.group(1), unlock(m.group(1))
    assert nb != blk, f'{name} 未变化'
    t = t.replace(blk, nb)
    changed.append(name)

open(dst, 'w', encoding='utf-8', newline='\n').write(t)

# ---- 自检 ----
chk = open(dst, encoding='utf-8').read()
print(f'volume-modeler 启用: {n1} 处 false -> true')
print('改动段:', changed)
for name in ['speaker_volume_low', 'speaker_portrait', 'speaker_landscape', 'speaker_volume_high']:
    b = re.search(r'<tuning name="%s"(.*?)</tuning>' % name, chk, re.S).group(1)
    bands = dict(re.findall(r'<band_optimizer frequency="(\d+)" gain_left="(-?\d+)"', b))
    sel = {k: bands[k] for k in ('47','141','234','328','469','656') if k in bands}
    st = re.search(r'regulator-stress-amount value="([^"]*)"', b).group(1)
    de = re.search(r'regulator-speaker-dist-enable value="([^"]*)"', b).group(1)
    hg = re.search(r'virtual-bass-harmgains value="([^"]*)"', b).group(1)
    print(f'  {name:22s} bands={sel} stress={st} dist={de} vb={hg}')
print('输出:', dst, len(chk.encode('utf-8')), '字节')
