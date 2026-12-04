import sys
from PIL import Image, ImageDraw
# usage: cmp.py out.png figma.png phone.png [labelF] [labelP]   -- both scaled to width 360 (dp)
out, f, p = sys.argv[1:4]
A=Image.open(f).convert('RGB'); B=Image.open(p).convert('RGB')
A=A.resize((360,round(A.height*360/A.width))); B=B.resize((360,round(B.height*360/B.width)))
H=max(A.height,B.height)
C=Image.new('RGB',(750,H+24),'white'); C.paste(A,(0,24)); C.paste(B,(390,24))
d=ImageDraw.Draw(C)
for y in range(0,H,100): d.line([(362,24+y),(388,24+y)],fill=(200,0,0)); d.text((365,26+y),str(y),fill=(200,0,0))
d.text((4,6),'FIGMA '+(sys.argv[4] if len(sys.argv)>4 else ''),fill='black'); d.text((394,6),'PHONE '+(sys.argv[5] if len(sys.argv)>5 else ''),fill='black')
C.save(out)
