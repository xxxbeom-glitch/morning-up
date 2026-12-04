import sys, os
from PIL import Image, ImageDraw, ImageFilter
CUR = sys.argv[1]=='cursor'
OUT = 'frames_c' if CUR else 'frames_n'
os.makedirs(OUT, exist_ok=True)
W,H=560,368; S=2; CW,CH=W*S,H*S
k=W/1080; CROPH=round(H/k)  # 710
FPS=60
def ease(t): return 4*t*t*t if t<.5 else 1-pow(-2*t+2,3)/2
def eout(t): return 1-(1-t)**3
def lerp(a,b,t): return a+(b-a)*t
A=Image.open('raw/A.png').convert('RGB')
t1=[Image.open(f'raw/t1_{i:03d}.png').convert('RGB') for i in range(5,96)]
t2=[Image.open(f'raw/t2_{i:03d}.png').convert('RGB') for i in range(4,40)]
Y0,YS=120,1550
start=(380,300); tap1=(200*k,(2004-YS)*k); tap2=(936*k,(504-Y0)*k)
# cursor sprite (lucide mouse-pointer-2), 4 canvas px per unit
U=16
pts=[(4.25,4.25),(20.69,10.54),(20.85,11.0),(20.63,11.48),(14.5,13.06),(13.06,14.5),(11.48,20.63),(11.0,20.85),(10.54,20.69)]
spr=Image.new('RGBA',(30*U,30*U),(0,0,0,0)); off=3
P=[((x+off)*U,(y+off)*U) for x,y in pts]
sh=Image.new('RGBA',spr.size,(0,0,0,0)); d=ImageDraw.Draw(sh)
d.polygon([(x,y+1*U) for x,y in P],fill=(0,0,0,46)); d.line([(x,y+1*U) for x,y in P]+[(P[0][0],P[0][1]+U)],fill=(0,0,0,46),width=int(1.5*U),joint='curve')
sh=sh.filter(ImageFilter.GaussianBlur(1.5*U))
d=ImageDraw.Draw(spr); d.polygon(P,fill=(0,0,0,255)); d.line(P+[P[0]],fill=(255,255,255,255),width=int(1.5*U),joint='curve')
for x,y in P: r=0.75*U; d.ellipse([x-r,y-r,x+r,y+r],fill=(255,255,255,255))
d.polygon([((x+off)*U,(y+off)*U) for x,y in pts],fill=(0,0,0,255))
spr=Image.alpha_composite(sh,spr).resize((30*4,30*4),Image.LANCZOS)
TIP=(off+4.0)*4  # canvas px from sprite origin to tip
BLUE=(11,108,240)
def frame(img,cy):
    return img.crop((0,int(cy),1080,int(cy)+CROPH)).resize((CW,CH),Image.LANCZOS)
def circle(cv,c,dia,op):
    if op<=0: return
    ov=Image.new('RGBA',cv.size,(0,0,0,0)); d=ImageDraw.Draw(ov)
    x,y=c[0]*S,c[1]*S; r=dia*S/2
    d.ellipse([x-r,y-r,x+r,y+r],fill=BLUE+(int(255*.18*op),),outline=BLUE+(int(255*op),),width=int(2.5*2*S))
    cv.alpha_composite(ov)
def state(t):
    # returns base image, cropY, cursor tip, circle(center,dia,op)
    circ=None
    if t<0.6: return A,Y0,start,None
    if t<1.4: u=ease((t-.6)/.8); return A,lerp(Y0,YS,u),(lerp(start[0],tap1[0],u),lerp(start[1],tap1[1],u)),None
    if t<1.55: return A,YS,tap1,None
    if t<1.7: u=eout((t-1.55)/.15); return A,YS,tap1,(tap1,lerp(40,72,u),u)
    if t<1.85: return A,YS,tap1,(tap1,72,1)
    if t<2.25:
        u=(t-1.85)/.4; i=min(int(u*84),83); e=ease(u)
        return t1[i],lerp(YS,Y0,e),tap1,(tap1,lerp(72,88,eout(u)),1-eout(u))
    if t<2.5: return t1[-1],Y0,tap1,None
    if t<3.1: u=ease((t-2.5)/.6); return t1[-1],Y0,(lerp(tap1[0],tap2[0],u),lerp(tap1[1],tap2[1],u)),None
    if t<3.25: return t1[-1],Y0,tap2,None
    if t<3.4: u=eout((t-3.25)/.15); return t1[-1],Y0,tap2,(tap2,lerp(40,72,u),u)
    if t<3.55: return t1[-1],Y0,tap2,(tap2,72,1)
    if t<3.8:
        u=(t-3.55)/.25; i=min(int(u*30),29)
        return t2[i],Y0,tap2,(tap2,lerp(72,88,eout(u)),1-eout(u))
    return t2[-1],Y0,tap2,None
def render(t):
    img,cy,tip,c=state(t)
    cv=frame(img,cy).convert('RGBA')
    if CUR:
        if c: circle(cv,*c)
        cv.alpha_composite(spr,(int(round(tip[0]*S-TIP)),int(round(tip[1]*S-TIP))))
    return cv.convert('RGB').resize((W,H),Image.LANCZOS)
first=render(0)
N=int(6.1*FPS)
for n in range(N):
    t=n/FPS
    im=render(min(t,5.8))
    if t>5.8: im=Image.blend(im,first,ease((t-5.8)/.3))
    im.save(f'{OUT}/{n:04d}.png')
print(N)
