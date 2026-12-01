"""Create traceable sampled-frame sheets; this is not a full video review."""
from pathlib import Path
import json, cv2
from PIL import Image, ImageDraw, ImageFont

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'output/construction-photo-review'
inventory=json.loads((OUT/'inventory.json').read_text())
font=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',15)
records=[]
for idx,item in enumerate([x for x in inventory['items'] if x['extension']=='.mp4'],1):
    cap=cv2.VideoCapture(item['path'])
    fps=cap.get(cv2.CAP_PROP_FPS); count=int(cap.get(cv2.CAP_PROP_FRAME_COUNT))
    duration=count/fps if fps>0 else None
    rec={'path':item['path'],'fps':fps,'frames':count,'duration_seconds':duration,'sampled_frames':[]}
    sheet=Image.new('RGB',(1500,960),'#e7e9eb'); draw=ImageDraw.Draw(sheet)
    draw.text((15,12),f"Video {idx}: {Path(item['path']).name} | selected frames only",font=font,fill='black')
    for i,fraction in enumerate([.02,.14,.26,.38,.50,.62,.74,.86,.98]):
        frame_no=min(count-1,int(count*fraction));cap.set(cv2.CAP_PROP_POS_FRAMES,frame_no)
        ok,bgr=cap.read()
        if not ok:continue
        im=Image.fromarray(cv2.cvtColor(bgr,cv2.COLOR_BGR2RGB));im.thumbnail((490,275))
        x=(i%3)*500;y=(i//3)*305+45;sheet.paste(im,(x+(500-im.width)//2,y))
        timestamp=frame_no/fps
        draw.text((x+10,y+279),f'{timestamp:.2f}s | frame {frame_no}',font=font,fill='black')
        rec['sampled_frames'].append({'frame':frame_no,'seconds':timestamp})
    cap.release(); target=OUT/f'video-{idx:02}.jpg';sheet.save(target,quality=90)
    rec['contact_sheet']=str(target);records.append(rec)
(OUT/'video-samples.json').write_text(json.dumps(records,indent=2))
print(json.dumps([{'file':Path(r['path']).name,'seconds':r['duration_seconds'],'samples':len(r['sampled_frames'])} for r in records],indent=2))
