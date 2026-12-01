"""Prepare two owner-confirmed 42-module sections with explicit placement assumptions."""
from pathlib import Path
import json, math, zipfile
from build_solar_module import module, W, L, T, OUT

ROOT=Path(__file__).resolve().parents[1]
tilt=30.0; angle=math.radians(tilt); gap=2.5
columns,rows=14,3
width=columns*W+(columns-1)*gap
slope_length=rows*L+(rows-1)*gap
depth=slope_length*math.cos(angle)
clearance=60.96
module_bounds=module().save(OUT/'thornova-ts-bg72-tilted.zip',tilt)
reg=json.loads((ROOT/'output/site-assets/terrain-registration.json').read_text())
R=reg['model_ft_to_east_south_matrix'];B=reg['translation_east_south_ft']
def local(e,n):
    u=e+4464416-B[0];v=-(n+3529932)-B[1]
    return [30.48*(u*R[0][0]+v*R[0][1]),30.48*(u*R[1][0]+v*R[1][1])]
native_angle=math.atan2(R[1][0],R[0][0])
centers=[local(210,-30),local(210,8)]

# Timber posts and steel support rails are representative photo geometry,
# not measured member sizes or a structural design.
verts=[];faces=[]
def face(points,mat):
    ids=list(range(len(verts),len(verts)+len(points)));verts.extend(points);faces.append((mat,ids))
def beam(a,b,size,mat):
    d=[b[i]-a[i] for i in range(3)];length=math.sqrt(sum(x*x for x in d));d=[x/length for x in d]
    ref=[0,0,1] if abs(d[2])<.9 else [1,0,0]
    u=[d[1]*ref[2]-d[2]*ref[1],d[2]*ref[0]-d[0]*ref[2],d[0]*ref[1]-d[1]*ref[0]]
    length=math.sqrt(sum(x*x for x in u));u=[x/length*size/2 for x in u]
    v=[d[1]*u[2]-d[2]*u[1],d[2]*u[0]-d[0]*u[2],d[0]*u[1]-d[1]*u[0]]
    p=[[q[i]+su*u[i]+sv*v[i] for i in range(3)] for q in (a,b) for su,sv in [(-1,-1),(1,-1),(1,1),(-1,1)]]
    for ids in [(0,3,2,1),(4,5,6,7),(0,1,5,4),(1,2,6,5),(2,3,7,6),(3,0,4,7)]:face([p[i] for i in ids],mat)
def top(y):return clearance+(depth/2-y)*math.tan(angle)
for i in range(8):
    x=-width/2+12+(width-24)*i/7
    for y in [-depth/2+35,depth/2-35]:beam((x,y,-30),(x,y,top(y)-8),14,'timber')
    beam((x,-depth/2,top(-depth/2)-7),(x,depth/2,top(depth/2)-7),5,'steel')
    beam((x,-depth/2+25,top(-depth/2+25)-35),(x,depth/2-25,top(depth/2-25)-35),4,'steel')
    for j in range(6):
        y0=-depth/2+25+(depth-50)*j/6;y1=-depth/2+25+(depth-50)*(j+1)/6
        beam((x,y0,top(y0)-(8 if j%2 else 35)),(x,y1,top(y1)-(35 if j%2 else 8)),3,'steel')
for j in range(rows):
    for along in [.23,.77]:
        s=-slope_length/2+j*(L+gap)+L*along;y=s*math.cos(angle)
        beam((-width/2,y,top(y)-3.5),(width/2,y,top(y)-3.5),3.5,'steel')
lo=[min(v[k] for v in verts) for k in range(3)];hi=[max(v[k] for v in verts) for k in range(3)]
cx,cy=(lo[0]+hi[0])/2,(lo[1]+hi[1])/2
obj=['mtllib supports.mtl']+[f'v {x-cx:.6f} {z-lo[2]:.6f} {y-cy:.6f}' for x,y,z in verts]
for mat,ids in faces:obj+=['usemtl '+mat,'f '+' '.join(str(i+1) for i in ids[::-1])]
with zipfile.ZipFile(OUT/'array-supports.zip','w',zipfile.ZIP_DEFLATED) as z:
    z.writestr('supports.obj','\n'.join(obj)+'\n')
    z.writestr('supports.mtl','newmtl timber\nKd 0.43 0.32 0.20\nKa 0.15 0.15 0.15\nnewmtl steel\nKd 0.08 0.085 0.09\nKa 0.10 0.10 0.10\n')

# Sample the existing rendered terrain, leaving it entirely unchanged.
sample_points=[]
for center in centers:
    for xx,yy in [(0,0),(-width/2,-depth/2),(-width/2,depth/2),(width/2,-depth/2),(width/2,depth/2)]:
        sample_points.append([center[0]+math.cos(native_angle)*xx-math.sin(native_angle)*yy,center[1]+math.sin(native_angle)*xx+math.cos(native_angle)*yy])
samples=[[float('inf'),None] for p in sample_points]
with (ROOT/'output/site-assets/terrain.obj').open() as f:
    for line in f:
        if not line.startswith('v '):continue
        _,xx,zz,yy=line.split();xx,yy,zz=float(xx),float(yy),float(zz)
        if not (-8000<xx<-2000 and -4500<yy<1000):continue
        for i,(x,y) in enumerate(sample_points):
            distance=(xx-x)**2+(yy-y)**2
            if distance<samples[i][0]:samples[i]=[distance,zz]
assert all(s[1] is not None for s in samples)
panels=[]
for row in range(rows):
    for col in range(columns):
        s=-slope_length/2+L/2+row*(L+gap)
        panels.append(dict(row=row+1,column=col+1,x=-width/2+W/2+col*(W+gap),y=s*math.cos(angle),elevation=clearance+(slope_length/2-(s+L/2))*math.sin(angle)))
arrays=[]
for i,center in enumerate(centers):
    heights=[s[1] for s in samples[i*5:(i+1)*5]]
    arrays.append(dict(name=f'SOLAR {i+1} - 42 panels - position approximate',x=center[0],y=center[1],angle=native_angle,ground_elevation_cm=heights[0],terrain_samples_cm=heights))
record=dict(installed_count=84,sections=2,panels_per_section=42,owner_count_confirmed=True,columns=columns,rows=rows,arrangement_basis='Three portrait rows observed in supplied construction photos; 14 columns follows owner-confirmed 42 per section.',tilt_degrees=tilt,tilt_status='PROVISIONAL - not measured or owner confirmed',heading_status='PROVISIONAL - south facing for starting placement',location_status='APPROXIMATE - near gap east of barn and north of owner-positioned storage; not surveyed',support_status='Representative timber posts and steel rails/trusses; member sizes and spacing unmeasured',module_dimensions_mm=[2278,1134,30],module_bounds=module_bounds,width_cm=width,slope_length_cm=slope_length,projected_depth_cm=depth,clearance_cm=clearance,gap_cm=gap,arrays=arrays,panels=panels,supports=dict(x=cx,y=cy,elevation=lo[2],width=hi[0]-lo[0],depth=hi[1]-lo[1],height=hi[2]-lo[2]),ground_status='Existing historic LiDAR terrain at center; posts and current grade need field alignment. No pad changes.')
(OUT/'arrays.json').write_text(json.dumps(record,indent=2))
props={'module.width':module_bounds['width_cm'],'module.depth':module_bounds['depth_cm'],'module.height':module_bounds['height_cm']}
for i,a in enumerate(arrays):
    for k in ['x','y','angle','ground_elevation_cm']:props[f'array.{i}.{k}']=a[k]
for i,p in enumerate(panels):
    for k,v in p.items():props[f'panel.{i}.{k}']=v
for k,v in record['supports'].items():props['support.'+k]=v
(OUT/'arrays.properties').write_text('\n'.join(f'{k}={v}' for k,v in props.items())+'\n')
print(json.dumps({k:v for k,v in record.items() if k!='panels'},indent=2))
