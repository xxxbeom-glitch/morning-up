import json,subprocess,os,re,sys
os.environ['MSYS_NO_PATHCONV']='1'
subprocess.run(['python','dump.py','m3s'],capture_output=True)
A=json.load(open('m3s.json',encoding='utf8'))
q=[a['t'] for a in A if re.fullmatch(r'[\d\s\+\-×÷\(\)\.]+',a['t']) and any(o in a['t'] for o in '+-×÷')][0]
v=eval(q.replace('×','*').replace('÷','/')); s=str(int(v)) if float(v).is_integer() else str(v)
print(q,'=',s)
keys={a['t'][1:]:a for a in A if a['t'].startswith('@') and len(a['t'])==2}
keys['.']=[a for a in A if a['t']=='@소수점'][0]
for ch in s:
    k=keys[ch]; x=(k['x']+k['w']/2)*3; y=(k['y']+k['h']/2-52)*3+94
    subprocess.run(['adb','-s','192.168.35.211:37817','shell','input','tap',str(int(x)),str(int(y))])
