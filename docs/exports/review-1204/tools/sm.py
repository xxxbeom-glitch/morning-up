import sys
from PIL import Image
im=Image.open(sys.argv[1]); w=int(sys.argv[3]) if len(sys.argv)>3 else 360
im.resize((w,int(im.height*w/im.width))).save(sys.argv[2])
