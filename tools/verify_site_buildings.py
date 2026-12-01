"""Verify saved native geometry, sources, embedded assets and storage reference dimensions."""
import sys,json,zipfile,xml.etree.ElementTree as E,hashlib,math
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'tools/runtime/python_geo'))
import numpy as np
oldpath=ROOT/'output/property-with-terrain.sh3d';newpath=ROOT/'output/property-site-planning.sh3d'
def xml(path):return E.fromstring(zipfile.ZipFile(path).read('Home.xml'))
old=xml(oldpath);new=xml(newpath);source=xml(Path('C:/Users/jeremypogue/Documents/building-designs/building-v8.sh3d'))
def props(e):return {p.get('name'):p.get('value') for p in e.findall('property')}
newby={e.get('id'):e for e in new.iter() if e.get('id')};ids=[e.get('id') for e in new.iter() if e.get('id')]
assert len(ids)==len(set(ids)), 'Duplicate native IDs'
checked=0
for tag in ['wall','room','pieceOfFurniture','doorOrWindow','furnitureGroup']:
 for e in old.findall(tag):
  if e.get('name','').startswith('Site terrain'):continue
  n=newby[e.get('id')]
  for key in ['x','y','xStart','yStart','xEnd','yEnd','angle','width','depth','height','heightAtEnd','thickness','elevation','level']:
   assert e.get(key)==n.get(key),(tag,e.get('id'),key)
  assert [p.attrib for p in e.findall('point')]==[p.attrib for p in n.findall('point')]
  checked+=1
for e in old.findall('level'):
 assert newby[e.get('id')].get('elevation')==e.get('elevation')
by_source={e.get('id'):e for e in source.iter() if e.get('id')}
layout=json.loads((ROOT/'output/site-assets/site-layout.json').read_text());b=layout['barn'];a=b['rotation_delta_radians'];rot=np.array([[math.cos(a),-math.sin(a)],[math.sin(a),math.cos(a)]])
def transform(p):return (np.array(p)-b['source_center_cm'])@rot.T+b['target_center_cm']
max_error=0;barn_count=0
for e in new:
 sid=props(e).get('propertyDesign.sourceObjectId')
 if not sid:continue
 s=by_source[sid];barn_count+=1
 for key in ['width','depth','height','heightAtEnd','thickness','elevation']:
  assert e.get(key)==s.get(key),(sid,key)
 if e.tag=='wall':
  pairs=[(['xStart','yStart']),(['xEnd','yEnd'])]
 elif e.tag=='room':
  sp=[[float(p.get('x')),float(p.get('y'))] for p in s.findall('point')];ep=[[float(p.get('x')),float(p.get('y'))] for p in e.findall('point')]
  max_error=max(max_error,float(np.abs(transform(sp)-ep).max()));continue
 else:pairs=[['x','y']]
 for keys in pairs:
  expected=transform([float(s.get(k)) for k in keys]);actual=np.array([float(e.get(k)) for k in keys]);max_error=max(max_error,float(abs(expected-actual).max()))
assert max_error<.02, max_error
originals=json.loads((ROOT/'output/site-assets/original-files.json').read_text())
for item in originals:
 assert hashlib.file_digest(Path(item['path']).open('rb'),'sha256').hexdigest()==item['sha256'],item['path']
# Every asset from the original manual house remains embedded despite the terrain update.
with zipfile.ZipFile('C:/Users/jeremypogue/Documents/house.sh3d') as a,zipfile.ZipFile(newpath) as z:
 original_assets={hashlib.sha256(a.read(n)).hexdigest() for n in a.namelist() if n not in ['Home','Home.xml','ContentDigests'] and not n.endswith('/')}
 output_assets={hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n not in ['Home','Home.xml','ContentDigests'] and not n.endswith('/')}
 assert original_assets<=output_assets,'An original house asset is missing'
 assert z.testzip() is None,'ZIP CRC failure'
 for e in new.iter():
  for key in ['model','icon','planIcon','image']:
   name=e.get(key)
   if name and not name.startswith(('http:', 'https:', 'jar:', 'file:')):assert name in z.namelist(),('missing embedded content',name)
storage=[]
for item in layout['storage_references']:
 p=np.array(item['points_cm']);width=np.linalg.norm(p[1]-p[0])/30.48;depth=np.linalg.norm(p[2]-p[1])/30.48
 assert abs(width-item['width_ft'])<.001 and abs(depth-item['depth_ft'])<.001
 storage.append({'name':item['name'],'width_ft':round(width,3),'depth_ft':round(depth,3),'position_status':'Provisional layout location'})
result={'native_format':new.get('version'),'native_reopen':'Passed in IntegrateSiteBuildings', 'original_objects_geometry_checked':checked,'original_house_asset_payloads_preserved':len(original_assets),'all_original_source_files_unchanged':True,'unique_native_ids':len(ids),'barn_source_objects_preserved':barn_count,'maximum_barn_rigid_transform_error_cm':max_error,'storage_references':storage,'model_counts':{tag:len(new.findall(tag)) for tag in ['level','wall','room','pieceOfFurniture','doorOrWindow','furnitureGroup','polyline','dimensionLine']},'status':'FILE_AND_GEOMETRY_CHECKS_PASSED; PHYSICAL_AS_BUILT_VERIFICATION_INCOMPLETE','pending':layout['pending']}
(ROOT/'output/site-model-validation.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
