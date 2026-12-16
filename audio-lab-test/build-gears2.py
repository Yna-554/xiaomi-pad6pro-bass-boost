# h 系列：在 g5-max（用户当前最满意：低音够、缺鼓点）基础上，逐个测试「音量/动态限制」相关旋钮
#   h1-mbdrc-off : 关低音量分支的 bass-mbdrc（低音多带动态压缩器，嫌疑：压掉鼓点瞬态）
#   h2-reg-off   : 关低音量分支的 regulator（多带限幅保护）
#   h3-volmax    : 全部 profile 的扬声器端点 volmax-boost 32→96（+2dB→+6dB，Dolby 的输出音量提升旋钮）
#   h4-vl-on     : volume-leveler 打开 amount=7（原厂默认开、v4 被我们关掉了；Dolby Volume 电平器）
#   h5-bassenh   : 打开低音量分支 bass-enhancer（Dolby 低音增强器，原厂已配好 boost=192/cutoff=200/width=16）
#   h6-modelercal: volume-modeler-calibration 240→512（响度补偿强度，未知量程，谨慎试）
import re, os

BASE = r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat'
G5   = rf'{BASE}\audio-lab-test\gears\g5-max.xml'
OUT  = rf'{BASE}\audio-lab-test\gears'
LOW3 = ['speaker_volume_low', 'speaker_portrait', 'speaker_landscape']

base = open(G5, encoding='utf-8').read()


def tuning_span(t, name):
    m = re.search(r'<tuning name="%s".*?</tuning>' % name, t, re.S)
    return m.start(), m.end()


def edit_tuning(t, name, fn):
    s, e = tuning_span(t, name)
    blk = t[s:e]
    nb = fn(blk)
    assert nb != blk, f'{name}: 无变化'
    return t[:s] + nb + t[e:]


def edit_low3(t, fn):
    for n in LOW3:
        t = edit_tuning(t, n, fn)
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


gears = {}

# h1: bass-mbdrc off (low3)
gears['h1-mbdrc-off'] = edit_low3(base, lambda b: b.replace('<bass-mbdrc-enable value="true"/>', '<bass-mbdrc-enable value="false"/>'))
assert gears['h1-mbdrc-off'].count('<bass-mbdrc-enable value="false"/>') >= 3

# h2: regulator off (low3)
gears['h2-reg-off'] = edit_low3(base, lambda b: b.replace('<regulator-enable value="true"/>', '<regulator-enable value="false"/>'))
assert gears['h2-reg-off'].count('<regulator-enable value="false"/>') >= 3

# h3: volmax-boost -> 96 on all speaker endpoints
gears['h3-volmax'] = forall_speaker_endpoints(base, lambda b: re.sub(r'<volmax-boost value="\d+"/>', '<volmax-boost value="96"/>', b))

# h4: volume-leveler on amount=7 on all speaker endpoints
def vl(b):
    b = b.replace('<volume-leveler-enable value="false"/>', '<volume-leveler-enable value="true"/>')
    b = re.sub(r'<volume-leveler-amount value="\d+"/>', '<volume-leveler-amount value="7"/>', b)
    return b
gears['h4-vl-on'] = forall_speaker_endpoints(base, vl)

# h5: bass-enhancer enable on all speaker endpoints
gears['h5-bassenh'] = forall_speaker_endpoints(base, lambda b: b.replace('<bass-enhancer-enable value="false"/>', '<bass-enhancer-enable value="true"/>'))

# h6: volume-modeler-calibration 240 -> 512 in low3 tunings
gears['h6-modeler-cal'] = edit_low3(base, lambda b: b.replace('<volume-modeler-calibration value="240"/>', '<volume-modeler-calibration value="512"/>'))

for name, txt in gears.items():
    p = os.path.join(OUT, name + '.xml')
    open(p, 'w', encoding='utf-8', newline='\n').write(txt)
    # quick verify
    vl_ = re.search(r'<tuning name="speaker_volume_low".*?</tuning>', txt, re.S).group(0)
    print(f'{name:18s} {os.path.getsize(p):6d} B | low: mbdrc={re.search(r"bass-mbdrc-enable value=.(\w+)", vl_).group(1)} '
          f'reg={re.search(r"regulator-enable value=.(\w+)", vl_).group(1)} '
          f'bassEnh={sorted(set(re.findall(r"bass-enhancer-enable value=.(\w+)", txt)))} '
          f'cal={re.search(r"volume-modeler-calibration value=.(\d+)", vl_).group(1)} | '
          f'volmax set={sorted(set(re.findall(r"<volmax-boost value=.(\d+)", txt)))} '
          f'vl-en={sorted(set(re.findall(r"volume-leveler-enable value=.(\w+)", txt)))}')