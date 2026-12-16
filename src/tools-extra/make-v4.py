# -*- coding: utf-8 -*-
# 生成 params-v4.xml：以 params-optimal.xml（用户实听好评基线）为底，
# 仅加强虚拟低频谐波合成（补贝斯，不走 EQ 硬拉路线），其余一字不动。
# 作用域严格限定 speaker_* 四个 tuning（headphone/unknown 不碰）。
import re
import sys

src, dst = sys.argv[1], sys.argv[2]
text = open(src, encoding='utf-8').read()

# 按 tuning 段切分（保留分隔符以便无损重组）
parts = re.split(r'(<tuning name="[^"]+"[^>]*>|</tuning>)', text)

HARM_OLD, HARM_NEW = '-320,64,80,96', '-320,88,104,120'
OVER_OLD, OVER_NEW = 'value="32"', 'value="44"'

cur = None
n_harm = n_over = 0
out = []
for p in parts:
    m = re.match(r'<tuning name="([^"]+)"', p)
    if m:
        cur = m.group(1)
    elif p == '</tuning>':
        cur = None
    if cur and cur.startswith('speaker_'):
        if 'virtual-bass-harmgains' in p and HARM_OLD in p:
            p = p.replace(HARM_OLD, HARM_NEW)
            n_harm += 1
        if 'virtual-bass-overall-gain' in p and OVER_OLD in p:
            p = p.replace(OVER_OLD, OVER_NEW)
            n_over += 1
    out.append(p)

assert n_harm == 4, f'harmgains 应替换 4 处，实际 {n_harm}'
assert n_over == 4, f'overall-gain 应替换 4 处，实际 {n_over}'
open(dst, 'w', encoding='utf-8', newline='').write(''.join(out))
print(f'OK: harmgains {n_harm} 处 -> {HARM_NEW}, overall-gain {n_over} 处 -> {OVER_NEW}')
print(f'-> {dst}')
