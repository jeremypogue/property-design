"""Prepare one movable 25-by-100-foot massing object from the owner-edited site."""
from pathlib import Path
import json, math, zipfile, hashlib
from PIL import Image, ImageDraw

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'output/proposed-building-assets';OUT.mkdir(exist_ok=True)
source=ROOT/'output/property-photo-rebuilt.sh3d'
reg=json.loads((ROOT/'output/site-assets/terrain-registration.json').read_text())
props=dict(l.split('=',1) for l in (ROOT/'output/site-assets/site.properties').read_text().splitlines())
R=reg['model_ft_to_east_south_matrix']
bx,by=float(props['barnX']),float(props['barnY'])
x=bx+125*30.48*R[0][1];y=by+125*30.48*R[1][1]
angle=float(props['barnAngle']);length,width=3048.0,762.0
eave=365.76;ridge=eave+width/2*.25
points=[(x,y)]+[(x+math.cos(angle)*u-math.sin(angle)*v,y+math.sin(angle)*u+math.cos(angle)*v) for u,v in [(-length/2,-width/2),(length/2,-width/2),(length/2,width/2),(-length/2,width/2)]]
samples=[(float('inf'),0) for _ in points]
with (ROOT/'output/site-assets/terrain.obj').open() as f:
    for line in f:
        if not line.startswith('v '):continue
        _,xx,zz,yy=line.split();xx,zz,yy=map(float,(xx,zz,yy))
        if abs(xx-x)>2400 or abs(yy-y)>2400:continue
        for i,(u,v) in enumerate(points):
            d=(xx-u)**2+(yy-v)**2
            if d<samples[i][0]:samples[i]=(d,zz)
assert all(math.isfinite(s[0]) for s in samples)
# A closed simple gabled volume. No overhang changes the confirmed footprint.
L,W=length/2,width/2
vertices=[(-L,0,-W),(L,0,-W),(L,0,W),(-L,0,W),(-L,eave,-W),(L,eave,-W),(L,eave,W),(-L,eave,W),(-L,ridge,0),(L,ridge,0)]
faces=[('floor',[0,1,2,3]),('wall',[0,4,5,1]),('wall',[3,2,6,7]),('wall',[0,3,7,8,4]),('wall',[1,5,9,6,2]),('roof',[4,8,9,5]),('roof',[8,7,6,9])]
obj=['mtllib building.mtl']+[f'v {a:.5f} {b:.5f} {c:.5f}' for a,b,c in vertices]
for mat,ids in faces:obj+=['usemtl '+mat,'f '+' '.join(str(i+1) for i in ids)]
mtl=[]
for name,color in [('wall',(.39,.69,.76)),('roof',(.18,.37,.45)),('floor',(.42,.45,.45))]:mtl+=['newmtl '+name,'Kd '+' '.join(map(str,color)),'Ka 0.15 0.15 0.15','Ks 0.03 0.03 0.03','Ns 8']
with zipfile.ZipFile(OUT/'proposed-25x100.zip','w',zipfile.ZIP_DEFLATED) as z:
    z.writestr('building.obj','\n'.join(obj)+'\n');z.writestr('building.mtl','\n'.join(mtl)+'\n')
im=Image.new('RGB',(256,128),'white');d=ImageDraw.Draw(im)
d.rectangle((15,22,240,78),fill=(55,115,135),outline=(20,60,70),width=3)
d.line((15,50,240,50),fill=(160,210,220),width=2)
d.text((18,92),'PROPOSED 25 x 100 ft',fill=(20,60,70));im.save(OUT/'icon.png')
data=dict(input_file=str(source),input_sha256=hashlib.sha256(source.read_bytes()).hexdigest(),x=x,y=y,angle=angle,length_cm=length,width_cm=width,eave_height_cm=eave,ridge_height_cm=ridge,level_elevation_cm=samples[0][1],footprint_points_cm=points[1:],terrain_sample_heights_cm=[s[1] for s in samples],initial_position='Center 125 feet geographically south of existing barn center; long side parallel to barn. Starting placement only.',accuracy='25 x 100-foot footprint confirmed by user. 12-foot eaves and 3:12 gable roof are visual placeholders. Elevation initially matches existing modeled terrain at the center; no grading or foundation design. Moving across sloping terrain may require adjusting elevation.',movable=True)
(OUT/'proposal.json').write_text(json.dumps(data,indent=2))
(OUT/'proposal.properties').write_text('\n'.join(f'{k}={data[k]}' for k in ['x','y','angle','length_cm','width_cm','eave_height_cm','ridge_height_cm','level_elevation_cm'])+'\n')
print(json.dumps(data,indent=2))
