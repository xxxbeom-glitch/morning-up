# 벨소리 파형 막대(41개)를 만들어요. 저장소 맨 위에서 실행: python tools/sound/ringtone_bars.py
# TSK-453(12-04)부터 newsounds 46곡(res/raw/ringtone_*.ogg)만 재요. 앱 값은 ringtone-bars-kotlin.txt를 RingtoneBars.kt에 붙여요.
# TSK-463(12-05) 계산 바꿈. 전에는 앞 10초를 41조각으로 나눠 조각 평균(RMS)을 모든 곡 같은 눈금에 맞췄어요(바닥 0.12).
# 그래서 소리가 고른 곡은 평평하게 보였어요. 지금은:
#  1) 곡 한 바퀴(30초 루프) 전체를 41조각으로 나눠요. 미리 듣기가 루프를 되풀이하고 파형 칠도 한 바퀴 기준이라서예요.
#  2) 조각마다 20ms 창 RMS의 가장 큰 값(순간 최댓값에 가까움)을 써요. 박자의 때림이 막대 높이에 드러나요.
#  3) 곡마다 따로 정규화: 곡 안 가장 큰 조각 = 1, 곡 안 하위 5% 조각 값을 바닥 쪽으로 펴요(STRETCH). 높낮이 차이가 보여요.
#  4) 전체 크기 차이는 조금만 남겨요: 가장 큰 막대 높이를 곡 음량(LUFS)에 따라 0.8~1.0으로.
#  5) 바닥 0.08(막대가 점처럼 보이지 않을 만큼).
import subprocess, json, glob, os, re, numpy as np, matplotlib
matplotlib.use("Agg"); import matplotlib.pyplot as plt
plt.rcParams["font.family"]="Malgun Gothic"
src="core/alarm/src/main/res/raw"
OUT="docs/exports/tsk-463"
N=41; SR=8000; WIN=int(SR*0.02)
FLOOR=0.08; STRETCH=0.75; TOP_MIN=0.8
os.makedirs(OUT,exist_ok=True)

def decode(f,seconds=None):
    cmd=["ffmpeg","-v","quiet","-i",f,"-ac","1","-ar",str(SR)]+(["-t",str(seconds)] if seconds else [])+["-f","s16le","-"]
    b=subprocess.run(cmd,capture_output=True).stdout
    return np.frombuffer(b,dtype=np.int16).astype(np.float32)/32768

def lufs_of(f):
    e=subprocess.run(["ffmpeg","-hide_banner","-nostats","-i",f,"-af","ebur128","-f","null","-"],capture_output=True,text=True,errors="ignore").stderr
    return float(re.findall(r"I:\s+(-?[\d.]+) LUFS",e)[-1])

def peaks(x):
    out=[]
    for s in np.array_split(x,N):
        n=len(s)//WIN
        w=s[:n*WIN].reshape(n,WIN) if n else s.reshape(1,-1)
        out.append(float(np.sqrt((w**2).mean(axis=1)).max()))
    return np.array(out)

def bars_of(p,lufs,lmin,lmax):
    n=p/max(p.max(),1e-9)
    lo=np.percentile(n,5)*STRETCH
    n=np.clip((n-lo)/max(1-lo,1e-9),0,1)
    top=TOP_MIN+(1-TOP_MIN)*((lufs-lmin)/max(lmax-lmin,1e-9))
    return [round(float(max(FLOOR,v*top)),2) for v in n]

files=sorted(glob.glob(src+"/ringtone_*.ogg"))
lufs={os.path.basename(f):lufs_of(f) for f in files}
lmin,lmax=min(lufs.values()),max(lufs.values())
out={}
for f in files:
    k=os.path.basename(f); name=os.path.splitext(k)[0]
    l=lufs[k]
    grade="calm" if l<=-15.5 else ("loud" if l>=-12.5 else "medium")
    out[name]=dict(lufs=l,grade=grade,bars=bars_of(peaks(decode(f)),l,lmin,lmax))
json.dump(out,open(OUT+"/ringtone-bars.json","w",encoding="utf-8",newline=chr(10)),ensure_ascii=False,indent=1)

NL=chr(10)
with open(OUT+"/ringtone-bars-kotlin.txt","w",encoding="utf-8",newline=NL) as fh:
    for k,v in sorted(out.items()):
        bars=", ".join(f"{b}f" for b in v["bars"])
        fh.write(f'        "{k.replace("ringtone_","")}" to floatArrayOf({bars}),'+NL)

# 전후 비교 그림: 잔잔, 강함, 전에 평평했던 laurel_1 등. 전 값은 memo-1204 json.
before=json.load(open("docs/exports/memo-1204/ringtone-bars-10s.json",encoding="utf-8"))
items=sorted(out.items(),key=lambda kv:kv[1]["lufs"])
pick=[items[0][0], "ringtone_laurel_1", "ringtone_bell_2", items[len(items)//2][0], items[-1][0]]
pick=list(dict.fromkeys(p for p in pick if p in out))
fig,ax=plt.subplots(len(pick),2,figsize=(9,len(pick)*0.9))
for row,k in zip(ax,pick):
    for a,(vals,title) in zip(row,[(before[k]["bars"],"전(앞 10초 평균, 전체 같은 눈금)"),(out[k]["bars"],"후(30초 순간 최댓값, 곡별 눈금)")]):
        a.bar(range(N),vals,color="#3f7ad6",width=0.55); a.set_ylim(0,1); a.set_xticks([]); a.set_yticks([])
        for s in a.spines.values(): s.set_visible(False)
        if row is ax[0]: a.set_title(title,fontsize=9)
    g=dict(calm="잔잔",medium="보통",loud="강함")[out[k]["grade"]]
    row[0].text(-2,0.5,f'{k.replace("ringtone_","")}\n{g} {out[k]["lufs"]}',ha="right",va="center",fontsize=8)
plt.tight_layout(); plt.savefig(OUT+"/ringtone-bars-before-after.png",dpi=110,bbox_inches="tight")

fig,ax=plt.subplots(len(items),1,figsize=(6,len(items)*0.42))
for a,(k,v) in zip(ax,items):
    a.bar(range(N),v["bars"],color={"calm":"#7fb0e8","medium":"#3f7ad6","loud":"#1d3f8a"}[v["grade"]],width=0.55); a.set_ylim(0,1); a.axis("off")
    a.text(-1,0.5,f'{k.replace("ringtone_","")}  {v["lufs"]}',ha="right",va="center",fontsize=8)
plt.suptitle("30초 한 바퀴, 41막대, 곡별 눈금(전체 크기 차이 0.8~1.0)",fontsize=9); plt.tight_layout()
plt.savefig(OUT+"/ringtone-bars-all.png",dpi=110,bbox_inches="tight")
print("picked",pick)
