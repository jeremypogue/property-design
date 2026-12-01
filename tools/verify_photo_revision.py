"""Check the finish-only scope, split-wall continuity and self-contained SH3D assets."""
from pathlib import Path
import xml.etree.ElementTree as E
import zipfile,json,math,hashlib

ROOT=Path(__file__).resolve().parents[1]
def read(p):
 with zipfile.ZipFile(p) as z:return E.fromstring(z.read('Home.xml'))
def props(e):return {p.get('name'):p.get('value') for p in e.findall('property')}
old=read(ROOT/'output/property-site-planning.sh3d')
newpath=ROOT/'output/property-photo-refined.sh3d';new=read(newpath)
byid={e.get('id'):e for e in new.iter() if e.get('id')}
ids=[e.get('id') for e in new.iter() if e.get('id')]
assert len(ids)==len(set(ids))
keys=['x','y','xStart','yStart','xEnd','yEnd','angle','width','depth','height','heightAtEnd','thickness','elevation','level']
checked=0;split_checks=[]
for e in old:
 if e.tag not in ['wall','room','pieceOfFurniture','doorOrWindow','furnitureGroup','polyline','dimensionLine','level']:continue
 n=byid[e.get('id')]
 tails=[w for w in new.findall('wall') if props(w).get('propertyDesign.originalSegmentId')==e.get('id')]
 if tails:
  assert e.tag=='wall' and len(tails)==1
  tail=tails[0]
  for k in ['xStart','yStart']:assert e.get(k)==n.get(k)
  for k in ['xEnd','yEnd']:assert e.get(k)==tail.get(k)
  for k1,k2 in [('xEnd','xStart'),('yEnd','yStart')]:assert n.get(k1)==tail.get(k2)
  points=[[float(e.get(k)) for k in pair] for pair in [('xStart','yStart'),('xEnd','yEnd')]]
  middle=[float(n.get(k)) for k in ['xEnd','yEnd']]
  def distance(a,b):return math.hypot(a[0]-b[0],a[1]-b[1])
  original=distance(*points);total=distance(points[0],middle)+distance(middle,points[1])
  assert abs(original-total)<.001
  for k in ['height','heightAtEnd','thickness','level']:assert e.get(k)==n.get(k)==tail.get(k)
  assert n.get('wallAtEnd')==tail.get('id') and tail.get('wallAtStart')==n.get('id')
  split_checks.append({'original_wall':e.get('id'),'original_length_cm':original,'new_total_length_cm':total,'gap_cm':0})
 else:
  for key in keys:assert e.get(key)==n.get(key),(e.tag,e.get('id'),key)
  assert [p.attrib for p in e.findall('point')]==[p.attrib for p in n.findall('point')]
  checked+=1
assert len(split_checks)==2
assert len(new.findall('wall'))==len(old.findall('wall'))+2
assert len(new.findall('room'))==len(old.findall('room'))
old_levels={e.get('id'):e.get('name') for e in old.findall('level')}
nonbarn=0
for e in old:
 if e.tag not in ['wall','room','pieceOfFurniture','doorOrWindow','furnitureGroup']:continue
 if not old_levels.get(e.get('level'),'').startswith('BARN -'):
  n=byid[e.get('id')]
  diffs={k:(e.get(k),n.get(k)) for k in e.attrib if k not in ['model','icon','planIcon'] and e.get(k)!=n.get(k)}
  assert not diffs,(e.tag,e.get('id'),diffs)
  nonbarn+=1
source_records=json.loads((ROOT/'output/site-assets/original-files.json').read_text())
for r in source_records:assert hashlib.file_digest(Path(r['path']).open('rb'),'sha256').hexdigest()==r['sha256']
with zipfile.ZipFile(newpath) as z:
 assert z.testzip() is None
 names=set(z.namelist())
 for e in new.iter():
  for k in ['model','icon','planIcon','image']:
   ref=e.get(k)
   if ref and not ref.startswith(('http:', 'https:', 'jar:', 'file:')):assert ref in names,ref
 hashes={hashlib.sha256(z.read(n)).hexdigest() for n in names if n not in ['Home','Home.xml','ContentDigests'] and not n.endswith('/')}
with zipfile.ZipFile('C:/Users/jeremypogue/Documents/house.sh3d') as z:
 house_hashes={hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n not in ['Home','Home.xml','ContentDigests'] and not n.endswith('/')}
 assert house_hashes<=hashes
stalls=[e for e in new.findall('pieceOfFurniture') if e.get('name','').startswith('Horse stall - v8')]
assert len(stalls)==2
for s in stalls:
 mats={m.get('name'):m for m in s.findall('material')}
 assert mats['metal_stall_door_rod_front_'].get('color')=='FF222222'
result={'status':'FILE_SCOPE_CHECKS_PASSED_AS_BUILT_RECONCILIATION_INCOMPLETE','native_reopen':'Passed in RefineBarnFromPhotos',
 'retained_objects_and_levels_geometry_checked':checked,'wall_subdivisions':split_checks,'non_barn_physical_objects_preserved':nonbarn,
 'original_source_files_unchanged':True,'original_house_asset_payloads_preserved':len(house_hashes),'unique_ids':len(ids),
 'embedded_asset_references':'All resolve inside the saved model','crc':'Passed','existing_stall_objects_with_black_grille_finish':len(stalls),
 'counts':{tag:len(new.findall(tag)) for tag in ['level','wall','room','pieceOfFurniture','doorOrWindow','furnitureGroup','polyline']},
 'physical_accuracy':'Photograph-supported representative finishes; no claim of measured current geometry or exact colors.'}
(ROOT/'output/construction-photo-review/model-validation.json').write_text(json.dumps(result,indent=2))
print(json.dumps(result,indent=2))
