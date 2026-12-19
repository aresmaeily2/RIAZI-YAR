import json,subprocess,sys
from PIL import Image
lid=sys.argv[1]; d=f'out/{lid}'
sb=json.load(open(f'{d}/storyboard.json'))
ts=[]
for sc in sb: ts+= [ (sc['start']+sc['end'])/2, sc['end']+0.3 ]
ims=[]
for t in ts:
    subprocess.run(['ffmpeg','-v','error','-y','-ss',str(t),'-i',f'{d}/lesson.mp4','-frames:v','1','-vf','scale=480:270','/tmp/s.jpg'])
    ims.append(Image.open('/tmp/s.jpg').copy())
s=Image.new('RGB',(480*4,270*3))
for i,im in enumerate(ims): s.paste(im,((i%4)*480,(i//4)*270))
s.save(f'/tmp/sheet_{lid}.jpg',quality=85)
