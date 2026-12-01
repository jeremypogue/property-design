"""Build editable, photo-derived components; dimensions not measured are explicit."""
import json, math, random, zipfile
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'output/photo-geometry-assets'; OUT.mkdir(parents=True,exist_ok=True)
RNG=random.Random(20260929)
MATS={'wood':(.38,.29,.23),'wood_light':(.48,.38,.31),'dark':(.09,.095,.10),
      'stone':(.22,.235,.235),'cap':(.51,.49,.44),'spa':(.62,.58,.49),
      'coping':(.72,.68,.57),'metal':(.59,.62,.64),'siding':(.76,.77,.74),
      'water':(.035,.42,.58),'foam':(.51,.78,.80),'cushion':(.29,.31,.29)}
for i in range(8):
    t=(i-3.5)*.012
    MATS['shingle'+str(i)]=(.13+t,.155+t,.18+t)
    MATS['stone'+str(i)]=(.24+t,.255+t,.25+t)
    MATS['wood'+str(i)]=(.39+t,.30+t,.235+t)
meta=[]
def add(a,b):return tuple(x+y for x,y in zip(a,b))
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
def mul(a,s):return tuple(x*s for x in a)
def cross(a,b):return(a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0])
def unit(a):return mul(a,1/math.sqrt(sum(x*x for x in a)))

class Mesh:
    def __init__(self):self.v=[];self.f=[]
    def face(self,points,material):
        start=len(self.v);self.v.extend(points);self.f.append((material,list(range(start,start+len(points)))))
    def solid(self,quad,thick,mat):
        low=[(x,y,z-thick) for x,y,z in quad]
        self.face(quad,mat);self.face(low[::-1],mat)
        for i in range(len(quad)):
            j=(i+1)%len(quad);self.face([quad[i],low[i],low[j],quad[j]],mat)
    def box(self,x0,y0,z0,x1,y1,z1,mat):
        self.solid([(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)],z1-z0,mat)
    def beam(self,a,b,width,depth,mat='wood'):
        d=unit(sub(b,a));ref=(0,0,1) if abs(d[2])<.95 else (1,0,0)
        p=mul(unit(cross(d,ref)),width/2);q=mul(cross(d,unit(p)),depth/2)
        aa=[add(a,add(mul(p,s),mul(q,t))) for s,t in [(-1,-1),(1,-1),(1,1),(-1,1)]]
        bb=[add(b,add(mul(p,s),mul(q,t))) for s,t in [(-1,-1),(1,-1),(1,1),(-1,1)]]
        self.face(aa[::-1],mat);self.face(bb,mat)
        for i in range(4):j=(i+1)%4;self.face([aa[i],aa[j],bb[j],bb[i]],mat)
    def curve(self,a,control,b,width,depth,mat='wood',steps=12):
        pts=[]
        for i in range(steps+1):
            t=i/steps;pts.append(tuple((1-t)**2*a[k]+2*t*(1-t)*control[k]+t*t*b[k] for k in range(3)))
        for p,q in zip(pts,pts[1:]):self.beam(p,q,width,depth,mat)
    def transform(self,fn):self.v=[fn(*p) for p in self.v];return self
    def save(self,key,name,level,source,uncertainty):
        lo=[min(p[k] for p in self.v) for k in range(3)];hi=[max(p[k] for p in self.v) for k in range(3)]
        cx=(lo[0]+hi[0])/2;cy=(lo[1]+hi[1])/2
        obj=['mtllib model.mtl']+[f'v {x-cx:.5f} {z-lo[2]:.5f} {y-cy:.5f}' for x,y,z in self.v]
        last=None
        for mat,indices in self.f:
            if mat!=last:obj.append('usemtl '+mat);last=mat
            obj.append('f '+' '.join(str(i+1) for i in indices[::-1]))
        mats=[]
        for mat in sorted({f[0] for f in self.f}):
            c=MATS[mat];mats += ['newmtl '+mat,'Kd '+' '.join(map(str,c)),'Ka 0.15 0.15 0.15','Ks '+('0.55 0.55 0.55' if mat in ('water','foam','metal') else '0.03 0.03 0.03'),'Ns '+('70' if mat=='water' else '8')]
        with zipfile.ZipFile(OUT/(key+'.zip'),'w',zipfile.ZIP_DEFLATED) as z:
            # Sweet Home 3D's OBJ tokenizer requires a line terminator after
            # the last face; EOF by itself is treated as another face token.
            z.writestr('model.obj','\n'.join(obj)+'\n');z.writestr('model.mtl','\n'.join(mats)+'\n')
        meta.append(dict(key=key,name=name,level=level,x=cx,y=cy,elevation=lo[2],width=hi[0]-lo[0],depth=hi[1]-lo[1],height=hi[2]-lo[2],source=source,uncertainty=uncertainty,vertices=len(self.v),faces=len(self.f)))

def stone_base(m,x,y,size,height):
    m.box(x-size/2,y-size/2,0,x+size/2,y+size/2,height,'stone')
    for z in range(0,int(height),9):
        for side in range(4):
            count=4;step=size/count
            for j in range(count):
                a=-size/2+j*step+.6;b=a+step-1.2;h=min(z+8,height)
                mat='stone'+str(RNG.randrange(8))
                if side==0:m.box(x+a,y-size/2-1,z,x+b,y-size/2+.8,h,mat)
                if side==1:m.box(x+a,y+size/2-.8,z,x+b,y+size/2+1,h,mat)
                if side==2:m.box(x-size/2-1,y+a,z,x-size/2+.8,y+b,h,mat)
                if side==3:m.box(x+size/2-.8,y+a,z,x+size/2+1,y+b,h,mat)
    m.box(x-size/2-2,y-size/2-2,height,x+size/2+2,y+size/2+2,height+4,'cap')

POOL='Finished pool photo 20260623_204242.jpg; placement from original house.sh3d'
PAPP='Photo-derived approximation: existing pavilion footprints anchor placement. Roof height/pitch, timber sections, post/base sizes and roof junctions have not been measured.'
# A connected three-gable roof. The upper envelope creates the two valleys.
centers=[709.5,1049.6,1505.9];edges=[(445,974),(825,1273),(1217,1795)];ridges=[334,334,334];eave=245
def roof_at(y):
    values=[]
    for i,(a,b) in enumerate(edges):
        if a-.001<=y<=b+.001:
            c=centers[i];z=eave+(ridges[i]-eave)*(y-a)/(c-a) if y<c else eave+(ridges[i]-eave)*(b-y)/(b-c)
            values.append((z,i))
    return max(values) if values else (0,-1)
breaks=sorted(set([v for ab in edges for v in ab]+centers))
for i in range(2):
    lo=max(edges[i][0],edges[i+1][0]);hi=min(edges[i][1],edges[i+1][1])
    # Adjacent falling/rising slopes cross in the overlap.
    for _ in range(50):
        y=(lo+hi)/2
        z0=eave+(ridges[i]-eave)*(edges[i][1]-y)/(edges[i][1]-centers[i])
        z1=eave+(ridges[i+1]-eave)*(y-edges[i+1][0])/(centers[i+1]-edges[i+1][0])
        if z0>z1:lo=y
        else:hi=y
    breaks.append((lo+hi)/2)
breaks=sorted(breaks)
placed_posts=set()
for section in range(3):
    roof=Mesh();timber=Mesh();bases=Mesh()
    for a,b in zip(breaks,breaks[1:]):
        if roof_at((a+b)/2)[1]!=section:continue
        za=roof_at(a)[0];zb=roof_at(b)[0]
        roof.solid([(3830,a,za),(4310,a,za),(4310,b,zb),(3830,b,zb)],6,'dark')
        # Geometry courses make the covering visibly shingled without an invented photo texture.
        rows=max(1,math.ceil((b-a)/13));dy=(b-a)/rows
        for row in range(rows):
            y0=a+row*dy;y1=a+(row+1)*dy;z0=roof_at(y0)[0]+.7;z1=roof_at(y1)[0]+.7
            for col in range(17):
                x0=3830+col*480/17;x1=3830+(col+1)*480/17-.5
                roof.solid([(x0,y0,z0),(x1,y0,z0),(x1,y1-.5,z1),(x0,y1-.5,z1)],.65,'shingle'+str(RNG.randrange(8)))
        timber.beam((3830,a,za-6),(3830,b,zb-6),10,16,'wood_light')
        timber.beam((4310,a,za-6),(4310,b,zb-6),10,16,'wood_light')
    # Post positions follow the usable bay boundaries; middle bay straddles the spa.
    spans=[(503,920),(920,1193),(1193,1745)]
    y0,y1=spans[section];center=centers[section]
    for x in (3874,4255):
        for y in (y0,y1):
            if (x,y) not in placed_posts:
                stone_base(bases,x,y,64,68)
                timber.box(x-8,y-8,70,x+8,y+8,240,'wood')
                placed_posts.add((x,y))
        timber.beam((x,y0-12,237),(x,y1+12,237),17,22,'wood_light')
        timber.beam((x,center,237),(x,center,326),13,15,'wood_light')
        for y in (y0,y1):
            timber.beam((x,y,238),(x,center,326),12,15,'wood_light')
            sign=1 if y<center else -1
            timber.curve((x,y,193),(x,y+sign*18,229),(x,y+sign*73,235),10,13,'wood_light')
        timber.box(x-10,center-10,233,x+10,center+10,248,'dark')
    for y in (y0,y1):timber.beam((3874,y,237),(4255,y,237),17,20,'wood')
    label=['Lounge','Spa','Kitchen'][section]
    roof.save(f'pavilion-{section}-roof',f'{label} pavilion - solid shingled roof','pool',POOL,PAPP)
    timber.save(f'pavilion-{section}-timber',f'{label} pavilion - posts, gable and curved braces','pool',POOL,PAPP)
    bases.save(f'pavilion-{section}-bases',f'{label} pavilion - stacked-stone post bases','pool',POOL,PAPP)

# Raised spa: keep the existing outer footprint and 60.96 cm source wall height.
spa=Mesh();x0,x1,y0,y1=3865.9,4097.27,927.68,1171.52
spa.box(x1-30.48,y0,0,x1,y1,60.96,'spa')
for ya,yb in [(y0,y0+30.48),(y1-30.48,y1)]:spa.box(x0,ya,0,x1,yb,60.96,'spa')
# A central lowered spillway rather than a closed fourth wall.
for ya,yb in [(y0,1007),(1093,y1)]:spa.box(x0,ya,0,x0+30.48,yb,60.96,'spa')
spa.box(x0,1007,0,x0+30.48,1093,48.3,'spa')
for ya,yb in [(y0-3,y0+33.48),(y1-33.48,y1+3)]:spa.box(x0-3,ya,60.96,x1+3,yb,66,'coping')
spa.box(x1-33.48,y0,60.96,x1+3,y1,66,'coping')
for ya,yb in [(y0,1007),(1093,y1)]:spa.box(x0-3,ya,60.96,x0+33.48,yb,66,'coping')
spa.box(x0-7,1007,48.3,x0+34,1093,51,'dark')
spa.save('spa-surround','Raised spa - coping and central spillway','pool',POOL,'Outer footprint and wall height from original model; spillway width, cap and freeboard approximate.')
water=Mesh();water.box(3896.38,958.16,49.5,4066.79,1141.04,51,'water')
# Water sheet reaches the existing pool edge, visibly linking raised spa and pool.
water.solid([(3862.3,1008,1),(3867,1008,50.7),(3867,1092,50.7),(3862.3,1092,1)],.25,'foam')
water.save('spa-water','Spa - elevated water and spillover sheet','pool',POOL,'Water elevation derived from existing 60.96 cm surround; not a measured current level.')
coping=Mesh()
for ya,yb in [(584.8,610.8),(1673.8,1699.8)]:coping.box(3340,ya,0,3888.3,yb,3,'coping')
coping.box(3340,610.8,0,3366.08,1673.8,3,'coping')
for ya,yb in [(610.8,927.68),(1171.52,1673.8)]:coping.box(3862.32,ya,0,3888.3,yb,3,'coping')
coping.save('pool-coping','Pool - perimeter coping','pool',POOL,'Pool opening retained; coping width/thickness approximate from photo.')

# Detailed privacy fence, replacing the same three source wall lines.
for idx,(a,b) in enumerate([((3281.4077,475.56647),(4283.838,467.0279)),((4283.838,467.0279),(4285.0576,1775.6783)),((3291.167,1772.6525),(4285.0566,1773.8722))]):
    m=Mesh();length=math.dist(a,b);dx=(b[0]-a[0])/length;dy=(b[1]-a[1])/length
    n=math.ceil(length/13)
    for j in range(n):
        u0=j*length/n;u1=(j+1)*length/n-.7;top=179.5
        # Dog-eared boards in local coordinates.
        poly=[(u0,-1,0),(u1,-1,0),(u1,-1,top-3),(u1-3,-1,top),(u0+3,-1,top),(u0,-1,top-3)]
        mat='wood'+str(RNG.randrange(8));m.face(poly,mat);m.face([(u,1,z) for u,_,z in poly][::-1],mat)
        for k,p in enumerate(poly):q=poly[(k+1)%len(poly)];m.face([p,(p[0],1,p[2]),(q[0],1,q[2]),q],mat)
    for u in [i*length/math.ceil(length/220) for i in range(math.ceil(length/220)+1)]:m.box(u-5,-5,0,u+5,5,182.88,'wood')
    for z in (35,110,160):m.box(0,-4,z,length,4,z+7,'wood')
    m.transform(lambda u,v,z:(a[0]+u*dx-v*dy,a[1]+u*dy+v*dx,z))
    m.save('pool-fence-'+str(idx),'Pool privacy fence - boards and posts '+str(idx+1),'pool',POOL,'Original fence line and nominal height retained; board spacing and profiles approximate.')

# Lounge furniture is sized to the retained bay, not claimed as a catalog match.
sofa=Mesh()
for xa,xb,ya,yb in [(4010,4238,520,599),(4159,4238,599,853)]:
    sofa.box(xa,ya,10,xb,yb,37,'dark');sofa.box(xa+3,ya+3,37,xb-3,yb-3,54,'cushion')
sofa.box(4220,520,37,4238,853,94,'cushion');sofa.box(4010,520,37,4238,540,94,'cushion')
sofa.save('pool-lounge-seating','Pavilion lounge - approximate L-shaped seating','pool',POOL,'Representative furniture arrangement and dimensions estimated to fit source pavilion footprint.')

# Barn roof uses documented section dimensions, retaining the native registered envelope.
props=dict(line.split('=',1) for line in (ROOT/'output/site-assets/site.properties').read_text().splitlines())
rot=float(props['barnRotation']);ca=math.cos(rot);sa=math.sin(rot)
def barn(u,v,z):
    a=.2969200415;x=18195.371+30.48*(math.cos(a)*u-math.sin(a)*v)-float(props['barnSourceX']);y=10293.459+30.48*(math.sin(a)*u+math.cos(a)*v)-float(props['barnSourceY'])
    return(float(props['barnX'])+ca*x-sa*y,float(props['barnY'])+sa*x+ca*y,z*30.48)
BSOURCE='Barn construction contract: 30x80x14 center, two 15x80x10 sides; 3:12 center, 2:12 side roofs. Photos 191, 228-244, 282; building-v8 registration.'
def barnpanel(key,name,u0,u1,v0,v1,h0,h1,uncertainty):
    m=Mesh()
    # One continuous folded surface. Superimposed thin ribs cause depth-buffer
    # interference in the large terrain scene, even when separated physically.
    n=math.ceil(u1-u0);step=(u1-u0)/n
    for i in range(n):
        a=u0+i*step
        profile=[(a,0),(a+step*.86,0),(a+step*.93,.08),(a+step,.0)]
        for (ua,za),(ub,zb) in zip(profile,profile[1:]):
            m.face([(ua,v0,h0+za),(ub,v0,h0+zb),(ub,v1,h1+zb),(ua,v1,h1+za)],'metal')
    m.transform(barn).save(key,name,'barn',BSOURCE,uncertainty)
for i,(v0,v1,h0,h1) in enumerate([(-.5,15.05,9.917,12.508),(15.05,30.055,14,17.751),(30.055,45.06,17.751,14),(45.06,60.61,12.508,9.917)]):
    barnpanel('barn-roof-'+str(i),'Barn roof - continuous metal panel '+str(i+1),-.5,81.01,v0,v1,h0,h1,'Documented pitches/heights applied to native 80.51x60.11-ft center-line envelope; overhangs approximate.')
# Vertical strips close the elevation step between central and side roofs.
clerestory=Mesh()
for v in (15.05,45.06):clerestory.box(0,v-.06,12.50,80.51,v+.06,14,'siding')
clerestory.transform(barn).save('barn-roof-step','Barn - wall strips between high and low roof','barn',BSOURCE,'Roof-height step derived from documented pitches and eave heights; wall skin thickness representative.')

# Built entrance porch replaces its former absence. Shape from photos, dimensions provisional.
porch=Mesh();trim=Mesh();center=39.67;left=center-7;right=center+7
for a,b,za,zb in [(left,center,8.5,13.2),(center,right,13.2,8.5)]:
    porch.solid([(a,-12,za),(b,-12,zb),(b,.6,zb),(a,.6,za)],.12,'metal')
for a,b in [(10,left),(right,69)]:
    porch.solid([(a,-8.8,8.4),(b,-8.8,8.4),(b,0,9.9),(a,0,9.9)],.1,'metal')
for u,v in [(left,-11.5),(right,-11.5),(10.5,-8.3),(left-1,-8.3),(right+1,-8.3),(68.5,-8.3)]:
    trim.box(u-.25,v-.25,0,u+.25,v+.25,8.4,'wood')
    trim.beam((u,v,6.9),(u+1.2 if u<center else u-1.2,v,8.25),.22,.25,'wood_light')
trim.beam((left,-11.5,8.3),(center,-11.5,13),(right-left)*.018,.4,'wood_light')
trim.beam((center,-11.5,13),(right,-11.5,8.3),.25,.4,'wood_light')
trim.beam((left,-11.5,8.3),(right,-11.5,8.3),.4,.55,'wood_light')
for a,b in [(10,32.67),(46.67,69)]:trim.beam((a,-8.3,8.3),(b,-8.3,8.3),.35,.55,'wood_light')
porch.transform(barn).save('barn-porch-roofs','Barn - built gable entrance and side awnings','barn',BSOURCE,'Photo-derived approximate porch: 14-ft center gable, 12-ft projection; side awnings 8.8-ft projection. Exact dimensions unmeasured.')
trim.transform(barn).save('barn-porch-timber','Barn entrance - timber posts and gable framing','barn',BSOURCE,'Posts and braces approximate from photos; anchored to existing entrance position.')
wainscot=Mesh()
for ua,ub in [(0,35.8),(43.6,80.51)]:
    wainscot.box(ua,-.4,0,ub,-.3,2.66,'dark')
wainscot.transform(barn).save('barn-wainscot','Barn lounge exterior - dark lower siding','barn',BSOURCE,'Lower siding band observed in photo 282; approximate height and doorway clearance.')

# Roofed storage structures use the already recorded, explicitly provisional placements.
terrain=[]
with (ROOT/'output/site-assets/terrain.obj').open() as f:
    for line in f:
        if line.startswith('v '):
            _,x,z,y=line.split();x=float(x);y=float(y)
            if -7000<x<-1500 and -6500<y<-3500:terrain.append((x,y,float(z)))
def terrain_height(x,y):return min(terrain,key=lambda p:(p[0]-x)**2+(p[1]-y)**2)[2]
for idx,line in enumerate((ROOT/'output/site-assets/storage-footprints.tsv').read_text().splitlines()):
    label,txt=line.split('\t');pts=[tuple(map(float,p.split(','))) for p in txt.split(';')]
    p0,p1,p2,p3=pts;L=math.dist(p0,p1);W=math.dist(p1,p2);dx=(p1[0]-p0[0])/L;dy=(p1[1]-p0[1])/L
    ex=(p3[0]-p0[0])/W;ey=(p3[1]-p0[1])/W
    ground=[terrain_height(*p) for p in pts];floor=max(ground)+3
    m=Mesh();eh=365.76 if idx==0 else 304.8;rh=eh+W/2*(3/12)
    m.box(0,0,min(ground)-floor-5,L,W,0,'cap')
    for ya,yb,za,zb in [(0,W/2,eh,rh),(W/2,W,rh,eh)]:m.solid([(-20,ya,za),(L+20,ya,za),(L+20,yb,zb),(-20,yb,zb)],5,'metal')
    for u in [i*L/5 for i in range(6)]:
        for v in (0,W):m.box(u-5,v-5,0,u+5,v+5,eh,'dark')
    # Side and rear skins; the first short end remains open as in the hay photograph.
    for v in (0,W):m.box(0,v-2,0,L,v+2,eh,'siding')
    m.box(L-2,0,0,L+2,W,eh,'siding')
    m.transform(lambda u,v,z:(p0[0]+u*dx+v*ex,p0[1]+u*dy+v*ey,z+floor))
    m.save('storage-'+str(idx),('Hay 25x50 ft' if idx==0 else 'Bedding 30x40 ft')+' - roofed placement study','storage',"Jeremy confirmed roofed 25x50-ft hay and 30x40-ft bedding, southeast of barn; 20260507_060628.jpg",'Footprint dimensions confirmed. Placement/orientation retained from marked provisional outlines. Roof height, pitch, openings and shell arrangement approximate; hay side-wing interpretation unresolved.')

(OUT/'components.json').write_text(json.dumps(meta,indent=2))
fields=['key','name','level','x','y','elevation','width','depth','height','source','uncertainty']
(OUT/'components.tsv').write_text('\n'.join('\t'.join(str(m[k]) for k in fields) for m in meta))
print(json.dumps({'components':len(meta),'faces':sum(m['faces'] for m in meta),'bounds_manifest':str(OUT/'components.json')}))
