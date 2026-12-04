# 벨소리 앞 10초 진짜 크기 막대(41개)와 평균 음량을 만들어요. 저장소 맨 위에서 실행: python tools/sound/ringtone_bars.py
# TSK-453(12-04)부터 newsounds 46곡(res/raw/ringtone_*.ogg)만 재요. 앱 값은 ringtone-bars-kotlin.txt를 RingtoneBars.kt에 붙여요.
import subprocess, json, glob, os, numpy as np, matplotlib
matplotlib.use("Agg"); import matplotlib.pyplot as plt
plt.rcParams["font.family"]="Malgun Gothic"
src="core/alarm/src/main/res/raw"
lv={}
files=sorted(glob.glob(src+"/ringtone_*.ogg"))
raw={}
for f in files:
    b=subprocess.run(["ffmpeg","-v","quiet","-i",f,"-ac","1","-ar","8000","-t","10","-f","s16le","-"],capture_output=True).stdout
    x=np.frombuffer(b,dtype=np.int16).astype(np.float32)/32768
    raw[os.path.basename(f)]=np.array([np.sqrt(np.mean(s**2)) for s in np.array_split(x,41)])
g=max(v.max() for v in raw.values())
out={}
for k,v in raw.items():
    name=os.path.splitext(k)[0]
    lufs=lv.get(k,{}).get("lufs")
    if lufs is None:
        e=subprocess.run(["ffmpeg","-hide_banner","-nostats","-i",src+"/"+k,"-af","ebur128","-f","null","-"],capture_output=True,text=True,errors="ignore").stderr
        import re; lufs=float(re.findall(r"I:\s+(-?[\d.]+) LUFS",e)[-1])
    grade="calm" if lufs<=-15.5 else ("loud" if lufs>=-12.5 else "medium")
    out[name]=dict(lufs=lufs,grade=grade,bars=[round(float(max(0.12,min(1,b/g))),2) for b in v])
json.dump(out,open("docs/exports/memo-1204/ringtone-bars-10s.json","w",encoding="utf-8",newline=chr(10)),ensure_ascii=False,indent=1)
items=sorted(out.items(),key=lambda kv:kv[1]["lufs"])
fig,ax=plt.subplots(len(items),1,figsize=(6,len(items)*0.42))
for a,(k,v) in zip(ax,items):
    a.bar(range(41),v["bars"],color={"calm":"#7fb0e8","medium":"#3f7ad6","loud":"#1d3f8a"}[v["grade"]],width=0.55); a.set_ylim(0,1); a.axis("off")
    a.text(-1,0.5,f'{k.replace("ringtone_","")}  {v["lufs"]}  {dict(calm="잔잔",medium="보통",loud="강함")[v["grade"]]}',ha="right",va="center",fontsize=8)
plt.suptitle("앞 10초, 41막대, 모든 곡 같은 눈금(높을수록 큼)",fontsize=9); plt.tight_layout()
plt.savefig("docs/exports/memo-1204/ringtone-bars-10s.png",dpi=110,bbox_inches="tight")
for k,v in items: print(k,v["lufs"],v["grade"])
NL = chr(10)
with open("docs/exports/memo-1204/ringtone-bars-kotlin.txt", "w", encoding="utf-8", newline=NL) as f:
    for k, v in sorted(out.items()):
        bars = ", ".join(f"{b}f" for b in v["bars"])
        f.write(f'        "{k.replace("ringtone_", "")}" to floatArrayOf({bars}),' + NL)
