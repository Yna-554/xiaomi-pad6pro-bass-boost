# k 系列：合并 h 系列里被验证有效的旋钮（基线 g5-max）
#   h1 mbdrc off  → 鼓点增强中等
#   h2 reg off    → 中低音量有提升
#   h3 volmax 96  → 有一些提升
#   h5 bass-enhancer on → 鼓点提升不大但低频更好
# k1-mb-reg        : h1 + h2（开两个限幅器都关掉，不动 volmax/低音增强）
# k2-mb-reg-bass   : k1 + h5（再开低音增强）
# k3-full          : k2 + h3（再加上 volmax 96）
# k4-bassplus      : k3 + low3 的 bass-enhancer 三参加强（boost 192→256 / cutoff 200→160 / width 16→24）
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


def op_mbdrc_off(t):
    return edit_low3(t, lambda b: b.replace('<bass-mbdrc-enable value="true"/>', '<bass-mbdrc-enable value="false"/>'))


def op_reg_off(t):
    return edit_low3(t, lambda b: b.replace('<regulator-enable value="true"/>', '<regulator-enable value="false"/>'))


def op_bassenh_on(t):
    return forall_speaker_endpoints(t, lambda b: b.replace('<bass-enhancer-enable value="false"/>', '<bass-enhancer-enable value="true"/>'))


def op_volmax96(t):
    return forall_speaker_endpoints(t, lambda b: re.sub(r'<volmax-boost value="\d+"/>', '<volmax-boost value="96"/>', b))


def op_bassplus(t):
    def f(b):
        b = b.replace('<bass-enhancer-boost value="192"/>', '<bass-enhancer-boost value="256"/>')
        b = b.replace('<bass-enhancer-cutoff-frequency value="200"/>', '<bass-enhancer-cutoff-frequency value="160"/>')
        b = b.replace('<bass-enhancer-width value="16"/>', '<bass-enhancer-width value="24"/>')
        return b
    return edit_low3(t, f)


g = {}
t = op_mbdrc_off(base); g['k1-mb-reg'] = op_reg_off(t)
g['k2-mb-reg-bass'] = op_bassenh_on(g['k1-mb-reg'])
g['k3-full'] = op_volmax96(g['k2-mb-reg-bass'])
g['k4-bassplus'] = op_bassplus(g['k3-full'])

for name, txt in g.items():
    p = os.path.join(OUT, name + '.xml')
    open(p, 'w', encoding='utf-8', newline='\n').write(txt)
    vl_ = re.search(r'<tuning name="speaker_volume_low".*?</tuning>', txt, re.S).group(0)
    sp = re.search(r'<endpoint_type id="speaker">.*?</endpoint_type>', txt, re.S).group(0)
    print(f'{name:16s} {os.path.getsize(p):6d} B | low: mbdrc={re.search(r"bass-mbdrc-enable value=.(\w+)", vl_).group(1)} '
          f'reg={re.search(r"regulator-enable value=.(\w+)", vl_).group(1)} '
          f'beBoost={re.search(r"bass-enhancer-boost value=.(\d+)", vl_).group(1)} '
          f'beCut={re.search(r"bass-enhancer-cutoff-frequency value=.(\d+)", vl_).group(1)} '
          f'beW={re.search(r"bass-enhancer-width value=.(\d+)", vl_).group(1)} | '
          f'spk-be={re.search(r"bass-enhancer-enable value=.(\w+)", sp).group(1)} '
          f'volmax={sorted(set(re.findall(r"<volmax-boost value=.(\d+)", txt)))}')
# count checks
for name, txt in g.items():
    print(name, 'low3 mbdrc false:', txt.count('bass-mbdrc-enable value="false"'), 'reg false:', txt.count('regulator-enable value="false"'),
          'spk be true:', len(re.findall(r'<endpoint_type id="speaker">(?:(?!</endpoint_type>).)*?bass-enhancer-enable value="true"', txt, re.S)))