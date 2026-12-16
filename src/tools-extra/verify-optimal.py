import re
t = open(r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\params-optimal.xml', encoding='utf-8').read()
i = t.index('<tuning name="speaker_volume_low"'); e = t.index('</tuning>', i); b = t[i:e]
for pat in ['band_optimizer frequency="47"[^/]*', 'virtual-bass-harmgains[^/]*', 'virtual-bass-mix-freqs[^/]*', 'volume-modeler-calibration[^/]*', 'regulator-stress-amount[^/]*', 'regulator-speaker-dist-enable[^/]*']:
    m = re.search(pat, b); print(m.group(0) if m else 'MISSING: ' + pat)
j = t.index('<profile id="0"'); k = t.index('</profile>', j); p = t[j:k]
for pat in ['volume-leveler-enable[^/]*', 'virtual-bass-process-enable[^/]*', 'bass-enhancer-enable[^/]*']:
    m = re.search(pat, p); print(m.group(0) if m else 'MISSING: ' + pat)
print('total bytes:', len(t.encode('utf-8')))
