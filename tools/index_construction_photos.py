"""Safely unpack the supplied construction evidence and create visual inspection sheets."""
from pathlib import Path
import zipfile,json,hashlib,re,math,argparse
from PIL import Image,ImageOps,ImageDraw,ImageFont
ROOT=Path(__file__).resolve().parents[1]
parser=argparse.ArgumentParser()
parser.add_argument('--archive',default='C:/Users/jeremypogue/Downloads/Three Oaks-1-001.zip')
parser.add_argument('--dest',default=str(ROOT/'sources/construction-photos'))
parser.add_argument('--out',default=str(ROOT/'output/construction-photo-review'))
parser.add_argument('--title',default='Three Oaks construction evidence')
args=parser.parse_args()
ARCHIVE=Path(args.archive)
DEST=Path(args.dest);DEST.mkdir(parents=True,exist_ok=True)
OUT=Path(args.out);OUT.mkdir(parents=True,exist_ok=True)
VIDEO_EXTENSIONS={'.mp4','.mov','.avi','.3gp','.m4v','.mpg','.mpeg','.wmv'}
THUMBS=OUT/'thumbnails';THUMBS.mkdir(exist_ok=True)
try:font=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',17);small=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',13)
except OSError:font=small=ImageFont.load_default()
items=[]
with zipfile.ZipFile(ARCHIVE) as z:
 for info in z.infolist():
  if info.is_dir():continue
  relative=Path(info.filename.replace('\\','/'))
  if relative.is_absolute() or '..' in relative.parts or ':' in str(relative):raise ValueError('Unsafe archive name')
  path=(DEST/relative).resolve()
  if not path.is_relative_to(DEST.resolve()):raise ValueError('Archive path escaped destination')
  path.parent.mkdir(parents=True,exist_ok=True)
  if not path.exists():
   with z.open(info) as inp,path.open('wb') as target:
    while chunk:=inp.read(1024*1024):target.write(chunk)
  if path.stat().st_size!=info.file_size:raise ValueError('Size mismatch')
  rec={'archive_path':info.filename,'path':str(path),'bytes':info.file_size,'extension':path.suffix.lower(),'sha256':hashlib.file_digest(path.open('rb'),'sha256').hexdigest()}
  if rec['extension'] in ['.jpg','.jpeg','.png']:
   with Image.open(path) as im:
    ex=im.getexif();detail=ex.get_ifd(34665) if 34665 in ex else {}
    rec['exif_datetime_original']=str(detail.get(36867,ex.get(306,'')))
    rec['image_size']=list(im.size)
    if 34853 in ex:
     g=ex.get_ifd(34853)
     if 2 in g and 4 in g:
      def deg(x):return float(x[0])+float(x[1])/60+float(x[2])/3600
      rec['camera_gps']={'latitude':deg(g[2])*(-1 if g.get(1)=='S' else 1),'longitude':deg(g[4])*(-1 if g.get(3)=='W' else 1)}
    m=re.search(r'(20\d{6})[_-]?(\d{6})',path.name)
    rec['sort_date']=rec['exif_datetime_original'].replace(':','').replace(' ','') or (''.join(m.groups()) if m else '9999'+path.name)
  items.append(rec)
images=sorted([r for r in items if r['extension'] in ['.jpg','.jpeg','.png']],key=lambda r:(r['sort_date'],r['archive_path']))
for i,r in enumerate(images,1):
 r['review_id']=i
 with Image.open(r['path']) as im:
  im=ImageOps.exif_transpose(im).convert('RGB');im.thumbnail((320,205))
  thumb=THUMBS/f'{i:03}.jpg';im.save(thumb,quality=85);r['thumbnail']=str(thumb)
for offset in range(0,len(images),30):
 group=images[offset:offset+30];sheet=Image.new('RGB',(1600,6*250+65),'#e7e9eb');draw=ImageDraw.Draw(sheet)
 draw.text((20,16),f'{args.title} | {offset+1:03}–{offset+len(group):03} | capture dates where available',font=font,fill='#17313d')
 for j,r in enumerate(group):
  x=(j%5)*320;y=(j//5)*250+60
  with Image.open(r['thumbnail']) as im:sheet.paste(im,(x+(320-im.width)//2,y))
  draw.text((x+8,y+207),f"{r['review_id']:03}  {Path(r['path']).name[:37]}",font=small,fill='black')
  draw.text((x+8,y+225),r['exif_datetime_original'] or 'No EXIF capture date',font=small,fill='#40505a')
 sheet.save(OUT/f'contact-{offset//30+1:02}.jpg',quality=91)
videos=[r for r in items if r['extension'] in VIDEO_EXTENSIONS]
other=[r for r in items if r['extension'] not in VIDEO_EXTENSIONS|{'.jpg','.jpeg','.png'}]
manifest={'archive':str(ARCHIVE),'archive_bytes':ARCHIVE.stat().st_size,'files':len(items),'images':len(images),'videos':len(videos),'other_files':len(other),'items':images+videos+other}
(OUT/'inventory.json').write_text(json.dumps(manifest,indent=2))
print(json.dumps({'files':len(items),'images':len(images),'videos':len(videos),'other_files':len(other),'contact_sheets':math.ceil(len(images)/30),'image_dates':[images[0]['sort_date'],images[-1]['sort_date']] if images else []},indent=2))
