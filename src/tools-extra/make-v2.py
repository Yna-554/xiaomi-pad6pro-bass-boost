# v2 调音：不再狂拉 EQ（会被 regulator/全局音效拉回且发糊），
# 改为「谐波合成低音」路线：小扬声器出不了真实 47Hz，靠 virtual-bass 谐波制造低频听感
# 对 4 个 speaker tuning 统一生效，避免横竖屏/音量档切换时丢失
import re, sys

SRC = r"C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\params-current.xml"
DST = r"C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\params-v2.xml"

TUNINGS = ["speaker_volume_low", "speaker_volume_high", "speaker_landscape", "speaker_portrait"]

# EQ：只留低频小幅台阶，其余归零（撤销拉满）
BANDS = {}
for f in [47, 141, 234, 328, 469, 656, 844, 1031, 1313, 1688, 2250, 3000,
          3750, 4688, 5813, 7125, 9000, 11250, 13875, 19688]:
    BANDS[f] = 0
BANDS[47] = 50    # +5.0 dB
BANDS[141] = 30   # +3.0 dB
BANDS[234] = 10   # +1.0 dB

EDITS = {
    "virtual-bass-harmgains": '-320,64,80,96',   # 谐波 2/3/4 抬高，基波混入适度
    "virtual-bass-subgains": 'harmonic_2="-24" harmonic_3="-96" harmonic_4="-120"',
    "virtual-bass-overall-gain": '32',
    "virtual-bass-blend-linear-gain": '-8',
    "volume-modeler-calibration": '160',          # 小音量响度补偿
}

text = open(SRC, encoding="utf-8").read()

for t in TUNINGS:
    s = text.index('<tuning name="%s"' % t)
    e = text.index("</tuning>", s)
    block = text[s:e]

    # EQ 全量重写
    def band_sub(m):
        f = int(m.group(1))
        g = BANDS.get(f, 0)
        return '<band_optimizer frequency="%d" gain_left="%d" gain_right="%d"/>' % (f, g, g)
    block = re.sub(r'<band_optimizer frequency="(\d+)" gain_left="-?\d+" gain_right="-?\d+"/>', band_sub, block)

    # 有则改、无则报（不盲目插标签）
    for tag, val in EDITS.items():
        if tag == "virtual-bass-subgains":
            pat = r'<virtual-bass-subgains [^/]*/>'
        elif "," in val or val.lstrip("-").isdigit():
            pat = r'<%s value="-?[\d,]+"/>' % tag
        else:
            pat = r'<%s [^/]*/>' % tag
        if re.search(pat, block):
            if tag == "virtual-bass-subgains":
                block = re.sub(pat, '<virtual-bass-subgains %s/>' % val, block)
            else:
                block = re.sub(pat, '<%s value="%s"/>' % (tag, val), block)
            print("[%s] %s -> %s" % (t, tag, val))
        else:
            print("[%s] %s 不存在，跳过" % (t, tag))

    # bass-enhancer 若存在则打开
    if re.search(r'<bass-enhancer-enable value="(?:true|false)"/>', block):
        block = re.sub(r'<bass-enhancer-enable value="(?:true|false)"/>',
                       '<bass-enhancer-enable value="true"/>', block)
        print("[%s] bass-enhancer-enable -> true" % t)

    text = text[:s] + block + text[e:]

open(DST, "w", encoding="utf-8", newline="\n").write(text)
print("written:", DST, len(text), "bytes")
