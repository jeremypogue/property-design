"""Prepare documented building footprints and aerial registration for the site model."""
import sys, json, math, zipfile, hashlib, shutil
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'tools/runtime/python_geo'))
import numpy as np
import rasterio
from PIL import Image
OUT=ROOT/'output/site-assets';OUT.mkdir(parents=True,exist_ok=True)
reg=json.loads((ROOT/'output/elevation/integration/terrain-registration.json').read_text())
R=np.array(reg['model_ft_to_east_south_matrix']);B=np.array(reg['translation_east_south_ft'])
def local(en):
    return ((np.asarray(en)+[4464416,3529932])*[1,-1]-B)@R.T*30.48
def world(xy):
    return (np.asarray(xy)/30.48@R+B)*[1,-1]-[4464416,3529932]
def frame(center,axis):
    x=np.asarray(axis)/np.linalg.norm(axis);y=np.array([x[1],-x[0]])
    origin=local(center);mx=(local(np.asarray(center)+x)-origin)/30.48
    return origin, math.atan2(mx[1],mx[0]),x,y
def rectangle(center,axis,width,depth):
    o,a,x,y=frame(center,axis)
    return local([np.asarray(center)+u*x+v*y for u,v in [(-width/2,-depth/2),(width/2,-depth/2),(width/2,depth/2),(-width/2,depth/2)]])
bcenter=[127,-82];baxis=[-70,-36]
scenter=[130,24];saxis=[19,-45]
bo,ba,bx,by=frame(bcenter,baxis);so,sa,sx,sy=frame(scenter,saxis)
# Source barn rectangle's four outer-wall center-line corners, preserved without resizing.
corners=np.array([[18195.37,10293.46],[20541.98,11011.44],[19986.26,12757.71],[17653.84,12043.78]])
bc=corners.mean(axis=0);source_angle=math.atan2(*(corners[1]-corners[0])[::-1])
delta=ba-source_angle
rot=np.array([[math.cos(delta),-math.sin(delta)],[math.sin(delta),math.cos(delta)]])
placed=(corners-bc)@rot.T+bo
source_dims=[float(np.linalg.norm(corners[1]-corners[0])/30.48),float(np.linalg.norm(corners[3]-corners[0])/30.48)]
full_shed=rectangle(scenter,saxis,48,32)
small=[(100,144),(102,160),(114,177),(132,179),(145,167),(151,143),(149,125),(140,116),(126,118),(111,126)]
large=[(-174,-282),(-165,-244),(-141,-202),(-114,-166),(-101,-157),(-84,-163),(-55,-185),(-8,-220),(14,-252),(22,-279),(18,-303),(4,-316),(-17,-315),(-67,-301),(-122,-292),(-160,-289)]
data={'status':'BUILDING_LAYOUT_WITH_SOURCE_DERIVED_DIMENSIONS_AND_APPROXIMATE_AERIAL_PLACEMENT',
 'registration':'Rigid source geometry placement; no resizing. Bing roof control points are manually identified, not surveyed.',
 'barn':{'source':'building-v8.sh3d; user selected this starting layout on 2026-09-28','center_EN_offset_ft':bcenter,'source_center_cm':bc.tolist(),'source_rotation_radians':source_angle,'rotation_delta_radians':delta,'target_center_cm':bo.tolist(),'source_wall_center_spans_ft':source_dims,'documented_nominal_ft':[80,60],'points_cm':placed.tolist(),'floor_NAVD88_ft':566.0,'floor_basis':'Provisional: 2019-2020 terrain and adjoining approach, not measured floor height.'},
 'shed':{'source':'Improvements_2010-2025 CSV: Feb 2018 20x32 shed, Feb 2024 two 14x30 lean-tos; aerial confirms total near 48x32','center_EN_offset_ft':scenter,'target_center_cm':so.tolist(),'angle_radians':sa,'points_cm':full_shed.tolist(),'floor_NAVD88_ft':564.6,'roof_ridge_NAVD88_ft':575.85,'original_eave_NAVD88_ft':574.0,'roof_basis':'2019-2020 LiDAR returns over original shed: eaves near 574, ridge near 575.85 ft. Lean-to height/profile remains provisional.'},
 'ground_fits':[{'name':'Barn supporting pad, provisional','points_cm':placed.tolist(),'floor_NAVD88_ft':566.0},{'name':'Shed supporting pad, provisional','points_cm':full_shed.tolist(),'floor_NAVD88_ft':564.6}],
 'ponds':[{'name':'Large pond - aerial shoreline','points_cm':local(large).tolist()},{'name':'New pond - aerial shoreline; depth/elevation pending','points_cm':local(small).tolist()}],
 'hay_and_bedding':{'direction':'Southeast of barn; next to each other','source':'Jeremy on 2026-09-28','confirmed':'Both roofed. Hay 25x50 feet. Bedding 30x40 feet.','drawing_treatment':'Dimensioned reference footprints. Centers, rotation and spacing are explicitly provisional layout positions, not observations. Roof/wall heights have not been invented.'},
 'storage_references':[{'name':'HAY - 25 x 50 ft - roofed / LOCATION CHECK','center_EN_offset_ft':[215,-175],'width_ft':50,'depth_ft':25,'points_cm':rectangle([215,-175],baxis,50,25).tolist()},
                       {'name':'BEDDING - 30 x 40 ft - roofed / LOCATION CHECK','center_EN_offset_ft':[267,-147],'width_ft':40,'depth_ft':30,'points_cm':rectangle([267,-147],baxis,40,30).tolist()}],
 'pending':'Verified property boundary; hay/bedding offset, orientation and roof heights; paddock/ring design requirements; post-2020 grading; measured building floor heights.'}
(OUT/'site-layout.json').write_text(json.dumps(data,indent=2))
(OUT/'storage-footprints.tsv').write_text('\n'.join(item['name']+'\t'+';'.join(f'{p[0]:.3f},{p[1]:.3f}' for p in item['points_cm']) for item in data['storage_references']))
props={'barnSourceX':bc[0],'barnSourceY':bc[1],'barnX':bo[0],'barnY':bo[1],'barnRotation':delta,'barnElevation':(566-450)*120000/3937,'barnAngle':ba,
       'shedX':so[0],'shedY':so[1],'shedAngle':sa,'shedElevation':(564.6-450)*120000/3937,
       'hayDirectionX':local([215,-176])[0],'hayDirectionY':local([215,-176])[1]}
(OUT/'site.properties').write_text(''.join(f'{k}={v:.8f}\n' for k,v in props.items()))
with (OUT/'site-outlines.tsv').open('w') as f:
    for item in data['ponds']:
        f.write(item['name']+'\t267c9b\t'+';'.join(f'{p[0]:.3f},{p[1]:.3f}' for p in item['points_cm'])+'\n')
# Four-sided roof panels are closed shallow solids. Each remains separately editable in SH3D.
panels=[('original-left',-10,0,-16,16,9.4,11.25),('original-right',0,10,-16,16,11.25,9.4),
        ('lean-left',-24,-10,-15,15,7.067,9.4),('lean-right',10,24,-15,15,9.4,7.067)]
roofmeta=[]
for name,x0,x1,y0,y1,h0,h1 in panels:
    vertices=np.array([[x0,h0,y0],[x1,h1,y0],[x1,h1,y1],[x0,h0,y1],[x0,h0-.12,y0],[x1,h1-.12,y0],[x1,h1-.12,y1],[x0,h0-.12,y1]])*30.48
    lo=vertices.min(axis=0);hi=vertices.max(axis=0)
    obj=['mtllib roof.mtl','usemtl roof']+[f'v {x:.4f} {y:.4f} {z:.4f}' for x,y,z in vertices]
    obj+=['f 1 4 3 2','f 5 6 7 8','f 1 2 6 5','f 2 3 7 6','f 3 4 8 7','f 4 1 5 8']
    archive=OUT/(name+'.zip')
    with zipfile.ZipFile(archive,'w',zipfile.ZIP_DEFLATED) as z:
        z.writestr('roof.obj','\n'.join(obj)+'\n');z.writestr('roof.mtl','newmtl roof\nKd 0.27 0.29 0.30\nKa 0.2 0.2 0.2\nKs 0.05 0.05 0.05\nNs 10\n')
    roofmeta.append([name,(lo[0]+hi[0])/2,(lo[2]+hi[2])/2,lo[1],hi[0]-lo[0],hi[2]-lo[2],hi[1]-lo[1]])
(OUT/'shed-roofs.tsv').write_text('\n'.join('\t'.join(map(str,row)) for row in roofmeta))
Image.new('RGB',(64,64),(90,98,97)).save(OUT/'roof-icon.png')
# Source fingerprints establish which originals were used without changing them.
originals=[Path('C:/Users/jeremypogue/Documents/building-designs/building-v8.sh3d'),Path('C:/Users/jeremypogue/Documents/house.sh3d'),Path('C:/Users/jeremypogue/Documents/VA Appraisal Sept 2025/Improvements_2010-2025_14995_Bluff_Springs_Rd.csv')]
manifest=[]
for p in originals:
    manifest.append({'path':str(p),'bytes':p.stat().st_size,'sha256':hashlib.file_digest(p.open('rb'),'sha256').hexdigest()})
(OUT/'original-files.json').write_text(json.dumps(manifest,indent=2))
print(json.dumps({'barn_native_spans_ft':source_dims,'barn_center_cm':bo.tolist(),'shed_center_cm':so.tolist(),'source_files_recorded':len(manifest)},indent=2))
