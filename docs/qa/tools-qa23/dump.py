# usage: python dump.py name  -> screencap + uiautomator dump, prints texts in figma coords (dp, y +52 base)
import subprocess,sys,re,json,os
S='192.168.35.211:37817'; D='4630946592180194435'
name=sys.argv[1]; out='D:/project/morning-up/docs/exports/qa23/app'; os.makedirs(out,exist_ok=True); os.makedirs('D:/project/morning-up/docs/qa/tools-qa23/work',exist_ok=True)
env=dict(os.environ,MSYS_NO_PATHCONV='1')
def a(*x,**k): return subprocess.run(['adb','-s',S,*x],capture_output=True,env=env,**k)
r=a('exec-out','screencap','-p','-d',D); open(f'{out}/{name}.png','wb').write(r.stdout)
if '-noui' in sys.argv: sys.exit()
a('shell','uiautomator','dump','/sdcard/u.xml'); x=a('exec-out','cat','/sdcard/u.xml').stdout.decode('utf8','ignore')
open(f'D:/project/morning-up/docs/qa/tools-qa23/work/{name}.xml','w',encoding='utf8').write(x)
res=[]
for m in re.finditer(r'<node [^>]*>',x):
    n=m.group(0); t=re.search(r' text="([^"]*)"',n).group(1); d=re.search(r'content-desc="([^"]*)"',n).group(1)
    b=list(map(int,re.findall(r'\d+',re.search(r'bounds="([^"]*)"',n).group(1))))
    if not (t or d): continue
    x0,y0,x1,y1=b; res.append({'t':t or ('@'+d),'x':round(x0/3),'y':round((y0-94)/3+52),'w':round((x1-x0)/3),'h':round((y1-y0)/3)})
json.dump(res,open(f'D:/project/morning-up/docs/qa/tools-qa23/work/{name}.json','w',encoding='utf8'),ensure_ascii=False)
for e in res: print(f"{e['t'][:30]}|{e['x']},{e['y']} {e['w']}x{e['h']}")
