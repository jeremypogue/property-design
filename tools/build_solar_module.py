"""Build the documented Thornova TS-BG72 module without assuming array layout."""
from pathlib import Path
import json,zipfile,hashlib,math
from PIL import Image,ImageDraw

ROOT=Path(__file__).resolve().parents[1];OUT=ROOT/'output/solar-assets';OUT.mkdir(exist_ok=True)
W,L,T=113.4,227.8,3.0
class Mesh:
    def __init__(self):self.vertices=[];self.faces=[]
    def face(self,pts,material):
        i=len(self.vertices);self.vertices.extend(pts);self.faces.append((material,list(range(i,i+len(pts)))))
    def box(self,x0,y0,z0,x1,y1,z1,mat):
        pts=[(x0,y0,z0),(x1,y0,z0),(x1,y1,z0),(x0,y1,z0),(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)]
        for ids in [(0,3,2,1),(4,5,6,7),(0,1,5,4),(1,2,6,5),(2,3,7,6),(3,0,4,7)]:self.face([pts[i] for i in ids],mat)
    def save(self,path,tilt_degrees=0):
        a=math.radians(tilt_degrees)
        # Positive tilt raises the local north edge (negative plan Y).
        vv=[(x-W/2, -(y-L/2)*math.sin(a)+z*math.cos(a), (y-L/2)*math.cos(a)+z*math.sin(a)) for x,y,z in self.vertices]
        lo=[min(v[k] for v in vv) for k in range(3)];hi=[max(v[k] for v in vv) for k in range(3)]
        cy=(lo[2]+hi[2])/2
        obj=['mtllib module.mtl']+[f'v {x:.6f} {z-lo[1]:.6f} {y-cy:.6f}' for x,z,y in vv]
        for mat,ids in self.faces:obj+=['usemtl '+mat,'f '+' '.join(str(i+1) for i in ids[::-1])]
        mats=[]
        colors={'frame':(.65,.67,.68),'grid':(.30,.34,.36),'cell0':(.035,.070,.115),'cell1':(.044,.079,.125),'back':(.11,.13,.15)}
        for name,c in colors.items():mats+=['newmtl '+name,'Kd '+' '.join(map(str,c)),'Ka 0.15 0.15 0.15','Ks 0.12 0.12 0.12','Ns 18']
        with zipfile.ZipFile(path,'w',zipfile.ZIP_DEFLATED) as z:z.writestr('module.obj','\n'.join(obj)+'\n');z.writestr('module.mtl','\n'.join(mats)+'\n')
        return dict(width_cm=hi[0]-lo[0],depth_cm=hi[2]-lo[2],height_cm=hi[1]-lo[1],tilt_degrees=tilt_degrees)

def module():
    m=Mesh();rim=1.4
    for b in [(0,0,0,rim,L,T),(W-rim,0,0,W,L,T),(rim,0,0,W-rim,rim,T),(rim,L-rim,0,W-rim,L,T)]:m.box(*b,'frame')
    # Glass is divided into disjoint cell and grid surfaces to avoid depth
    # interference from overlapping coplanar polygons in a large site scene.
    gap=.22;x0=2.0;y0=2.0;cw=(W-4)/6;ch=(L-4)/24
    for row in range(24):
        for col in range(6):
            a=x0+col*cw;b=a+cw;c=y0+row*ch;d=c+ch
            for z,reverse in [(2.55,False),(.45,True)]:
                pts=[(a+gap,c+gap,z),(b-gap,c+gap,z),(b-gap,d-gap,z),(a+gap,d-gap,z)]
                m.face(pts[::-1] if reverse else pts,'cell'+str((row+col)%2))
    # Grid strips stay in the spaces between cells.
    for z,reverse in [(2.55,False),(.45,True)]:
        rects=[(rim,rim,W-rim,y0+gap),(rim,L-y0-gap,W-rim,L-rim),(rim,y0+gap,x0+gap,L-y0-gap),(W-x0-gap,y0+gap,W-rim,L-y0-gap)]
        for col in range(1,6):a=x0+col*cw;rects.append((a-gap,y0+gap,a+gap,L-y0-gap))
        for row in range(1,24):
            c=y0+row*ch
            for col in range(6):a=x0+col*cw;rects.append((a+gap,c-gap,a+cw-gap,c+gap))
        for a,c,b,d in rects:
            pts=[(a,c,z),(b,c,z),(b,d,z),(a,d,z)];m.face(pts[::-1] if reverse else pts,'grid')
    return m

if __name__=='__main__':
    m=module();bounds=m.save(OUT/'thornova-ts-bg72-flat.zip')
    assert all(abs(bounds[k]-v)<1e-6 for k,v in [('width_cm',W),('depth_cm',L),('height_cm',T)])
    source=Path(r'C:\Users\jeremypogue\Documents\Solar 2\contracts\Zosma M Pro TS-BG72(545-565).pdf')
    record=dict(model='Thornova TS-BG72(550)',module_dimensions_mm=[2278,1134,30],source=str(source),source_sha256=hashlib.sha256(source.read_bytes()).hexdigest(),datasheet_version='20250619',dimensions_verified_on_rendered_page=2,layout_status='Awaiting installed rack counts and tilt; purchased quantity 93 is not an installed-layout count.',bounds=bounds,faces=len(m.faces),cell_grid='Representative 6 x 24 half-cell grid; 144 cells per manufacturer. Frame detail and finish approximate.')
    (OUT/'module-evidence.json').write_text(json.dumps(record,indent=2))
    im=Image.new('RGB',(128,256),(160,166,170));d=ImageDraw.Draw(im)
    for row in range(24):
        for col in range(6):d.rectangle((4+col*20,4+row*10,22+col*20,12+row*10),fill=(12,24,38))
    im.save(OUT/'module-icon.png');print(json.dumps(record,indent=2))
