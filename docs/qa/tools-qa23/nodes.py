import re,sys
x=open(sys.argv[1]+'.xml',encoding='utf8').read()
for m in re.finditer(r'<node [^>]*>',x):
  n=m.group(0)
  if 'clickable="true"' not in n and 'scrollable="true"' not in n and '-a' not in sys.argv: continue
  b=list(map(int,re.findall(r'\d+',re.search(r'bounds="([^"]*)"',n).group(1))))
  t=re.search(r' text="([^"]*)"',n).group(1) or re.search(r'content-desc="([^"]*)"',n).group(1)
  print(t[:20],round(b[0]/3,1),round((b[1]-94)/3+52,1),round((b[2]-b[0])/3,1),round((b[3]-b[1])/3,1))
