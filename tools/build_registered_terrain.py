"""Register public terrain to the existing model; retain provenance of local pad fitting."""
import sys
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'tools/runtime/python_geo'))
import json, zipfile, xml.etree.ElementTree as ET
import numpy as np
import rasterio
import shapely
from shapely.geometry import Polygon, LineString
from shapely.ops import unary_union
from PIL import Image
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt

SITE = '--site' in sys.argv
OUT = ROOT / ('output/site-assets' if SITE else 'output/elevation/integration')
OUT.mkdir(parents=True, exist_ok=True)
reg = json.loads((ROOT / 'tmp/inspection/registration.json').read_text())
R = np.array(reg['model_ft_to_east_south_matrix'])
B = np.array(reg['translation_east_south_ft'])
CM_FT = 120000 / 3937  # US survey foot to cm; rigid registration used international model feet.
MODEL_CM_FT = 30.48
ZERO_NAVD = 450.0
ORIGINAL_ZERO_NAVD = 557.0  # Provisional: main floor 566; driveway LiDAR ~565.7.
SHIFT = (ORIGINAL_ZERO_NAVD - ZERO_NAVD) * CM_FT

def to_model(e, n):
    return (np.stack([e, -n], axis=-1) - B) @ R.T * MODEL_CM_FT

def to_world(xy):
    es = np.asarray(xy) / MODEL_CM_FT @ R + B
    return es * [1, -1]

home = ET.fromstring(zipfile.ZipFile(ROOT / 'output/property-combined-working.sh3d').read('Home.xml'))
levels = {e.get('id'): e for e in home.findall('level')}
pads = []
for room in home.findall('room'):
    lev = levels[room.get('level')]
    if lev.get('name') not in ['basement', 'main floor', 'foundation']: continue
    xy = np.array([[float(p.get('x')), float(p.get('y'))] for p in room.findall('point')])
    poly = Polygon(xy).buffer(0)
    if poly.is_empty: continue
    # Pad just below existing floor; these local adjustments are not surveyed grading.
    target = ORIGINAL_ZERO_NAVD + float(lev.get('elevation')) / CM_FT - .18
    pads.append((poly, target, room.get('id')))
site = json.loads((ROOT / 'output/site-assets/site-layout.json').read_text()) if SITE else None
if site:
    for item in site['ground_fits']:
        pads.append((Polygon(item['points_cm']), item['floor_NAVD88_ft']-.18, item['name']))
pad_union = unary_union([p[0] for p in pads]).buffer(8)

with rasterio.open(ROOT / 'sources/elevation/site-terrain-2020-2ft.tif') as src:
    raw = src.read(1)
    ex = src.transform.c + (np.arange(src.width) + .5) * src.transform.a
    ny = src.transform.f + (np.arange(src.height) + .5) * src.transform.e
    bounds = src.bounds
    # 2 ft near all modeled buildings; 8 ft elsewhere. Nonuniform rectangular grid has no seams.
    ix = np.unique(np.r_[np.arange(0, len(ex), 4), np.where((ex > 4464140) & (ex < (4464700 if SITE else 4464540)))[0], len(ex)-1])
    iy = np.unique(np.r_[np.arange(0, len(ny), 4), np.where((ny > (3529620 if SITE else 3529730)) & (ny < (3530150 if SITE else 3530130)))[0], len(ny)-1])
    x, y = ex[ix], ny[iy]
    xx, yy = np.meshgrid(x, y)
    local = to_model(xx, yy)
    z = raw[np.ix_(iy, ix)].astype(float)
    original = z.copy()

# Fit only vertices near modeled surfaces. Preserve the broad public landform exactly.
flat = local.reshape(-1, 2)
bb=pad_union.buffer(6*MODEL_CM_FT).bounds
near = (flat[:,0] > bb[0]) & (flat[:,0] < bb[2]) & (flat[:,1] > bb[1]) & (flat[:,1] < bb[3]) if SITE else (flat[:,0] > -200) & (flat[:,0] < 4900) & (flat[:,1] > -200) & (flat[:,1] < 2650)
points = shapely.points(flat[near])
best = np.full(len(points), np.inf)
targets = np.zeros(len(points))
for poly, target, _ in sorted(pads, key=lambda p: -p[1]):
    # A one-foot support margin avoids 2-foot triangles crossing narrow walkways.
    dist = shapely.distance(points, poly.buffer(MODEL_CM_FT))
    choose = dist <= best
    best[choose] = dist[choose]
    targets[choose] = target
weight = np.clip(1 - best / (5 * MODEL_CM_FT), 0, 1)
weight = weight * weight * (3 - 2 * weight)
zf = z.ravel()
zf[near] = zf[near] * (1-weight) + targets * weight
z = zf.reshape(z.shape)
adjusted = np.abs(z-original) > .01

with rasterio.open(ROOT / 'sources/elevation/site-aerial-2024-1ft.tif') as src:
    aerial = src.read().transpose(1,2,0)
    if SITE:
        from rasterio.warp import reproject, Resampling
        with rasterio.open(ROOT / 'sources/site-planning/bing-aerial-observed-3089.tif') as newer:
            warped=np.zeros((4,src.height,src.width),dtype=np.uint8)
            for band in range(4):
                reproject(rasterio.band(newer,band+1),warped[band],src_transform=newer.transform,src_crs=newer.crs,dst_transform=src.transform,dst_crs=src.crs,resampling=Resampling.bilinear)
            mask=warped[3]>240
            aerial[mask]=warped[:3].transpose(1,2,0)[mask]
Image.fromarray(aerial).save(OUT / 'aerial.jpg', quality=93)
Image.fromarray(aerial).resize((128,128)).save(OUT / 'terrain-icon.png')

vx, vz = local[...,0], local[...,1]
vy = (z-ZERO_NAVD) * CM_FT
lo = np.array([vx.min(), vy.min(), vz.min()])
hi = np.array([vx.max(), vy.max(), vz.max()])
with (OUT / 'terrain.obj').open('w', encoding='ascii') as f:
    f.write('# Centimetres. X/Y(plan) registered to original SH3D. OBJ Y is up.\n')
    f.write('# NAVD88 zero=450 ft. Local floor pads provisionally fitted to existing model.\n')
    f.write('mtllib terrain.mtl\no Pogue_registered_terrain\nusemtl aerial\ns 1\n')
    for a,b,c in zip(vx.flat,vy.flat,vz.flat): f.write(f'v {a:.4f} {b:.4f} {c:.4f}\n')
    for e,n in zip(xx.flat,yy.flat): f.write(f'vt {(e-bounds.left)/(bounds.right-bounds.left):.8f} {(n-bounds.bottom)/(bounds.top-bounds.bottom):.8f}\n')
    width=len(x)
    for row in range(len(y)-1):
        for col in range(width-1):
            a=row*width+col+1; b=a+width; c=a+1; d=b+1
            f.write(f'f {a}/{a} {b}/{b} {c}/{c}\nf {c}/{c} {b}/{b} {d}/{d}\n')
(OUT / 'terrain.mtl').write_text('newmtl aerial\nKa 0.4 0.4 0.4\nKd 1 1 1\nKs 0 0 0\nNs 1\nillum 1\nmap_Kd aerial.jpg\n')
with zipfile.ZipFile(OUT / 'terrain-model.zip', 'w', zipfile.ZIP_DEFLATED, compresslevel=6) as dst:
    for name in ['terrain.obj','terrain.mtl','aerial.jpg']: dst.write(OUT/name, name)

# Native contours follow the actual displayed mesh, including explicitly provisional local pads.
fig, ax = plt.subplots()
contours=[]
for interval, region in [(5,'site'),(2,'house')]:
    cs=ax.contour(x,y,z,levels=np.arange(np.ceil(z.min()/interval)*interval,z.max(),interval))
    for elevation, segments in zip(cs.levels, cs.allsegs):
        if region=='house' and elevation % 5 == 0: continue
        for seg in segments:
            if len(seg)<2: continue
            pts=to_model(seg[:,0],seg[:,1])
            line=LineString(pts)
            if region=='house': line=line.intersection(shapely.box(*(pad_union.buffer(900).bounds if SITE else (-1100,-1400,6400,3650))))
            line=line.difference(pad_union)
            pieces=list(line.geoms) if hasattr(line,'geoms') else [line]
            for piece in pieces:
                if piece.geom_type!='LineString' or piece.length<300: continue
                coords=np.asarray(piece.simplify(3).coords)
                contours.append({'height_cm':float((elevation-ZERO_NAVD)*CM_FT+5), 'NAVD88_ft':float(elevation),'region':region,'points':coords.tolist()})
plt.close(fig)
with (OUT / 'contours.tsv').open('w') as f:
    for c in contours:
        f.write(f"{c['height_cm']:.4f}\t{c['NAVD88_ft']:.0f}\t{c['region']}\t"+';'.join(f'{p[0]:.3f},{p[1]:.3f}' for p in c['points'])+'\n')

manifest={**reg,'status':'TERRAIN_REGISTERED_WITH_PROVISIONAL_LOCAL_PAD_FITTING','geographic_crs':'EPSG:3089',
    'vertical_datum':'NAVD88 / GEOID12B, US survey feet','source_terrain':'KyFromAbove 2019-2020',
    'source_aerial':'Bing / Vexcel around buildings (date unexposed); KyFromAbove spring 2024 elsewhere' if SITE else 'KyFromAbove spring 2024','terrain_zero_NAVD88_ft':ZERO_NAVD,
    'original_model_zero_NAVD88_ft_provisional':ORIGINAL_ZERO_NAVD,'original_levels_shift_cm':SHIFT,
    'main_floor_NAVD88_ft_provisional':ORIGINAL_ZERO_NAVD+274.32/CM_FT,
    'datum_basis':'Provisional main floor 566 ft; LiDAR at garage approach is approximately 565.71 ft. Not a surveyed floor elevation.',
    'registration_basis':'Four manually identified roof eave corners on 2024 aerial. Rigid rotation/translation; no model rescaling. Residual includes approximate original roof.',
    'terrain_bounds_model_cm':{'min':lo.tolist(),'max':hi.tolist()},'vertices':int(z.size),'triangles':int(2*(len(x)-1)*(len(y)-1)),
    'source_grid_ft':2,'mesh_grid_ft':'2 near buildings; 8 elsewhere', 'vertical_exaggeration':1,
    'local_pad_fit':'Existing floor footprints plus a one-foot support margin lowered to 0.18 ft below their modeled floors, blended over 5 ft; provisional, not an observation of current grading.',
    'adjusted_vertices':int(adjusted.sum()),'max_local_pad_adjustment_ft':float(np.abs(z-original).max()),
    'native_contours':len(contours),'contour_intervals_ft':[5,2], 'study_area_is_parcel_boundary':False}
(OUT / 'terrain-registration.json').write_text(json.dumps(manifest,indent=2))
with (OUT / 'terrain.properties').open('w') as f:
    for key,value in {'x':(lo[0]+hi[0])/2,'y':(lo[2]+hi[2])/2,'elevation':lo[1], 'width':hi[0]-lo[0],'depth':hi[2]-lo[2],'height':hi[1]-lo[1],'shift':SHIFT,'rotation':np.arctan2(R[0,1],R[0,0])}.items(): f.write(f'{key}={value:.6f}\n')

# Independent registration inspection: exact source walls and pool plotted over the aerial.
fig,ax=plt.subplots(figsize=(12,9))
ax.imshow(aerial,extent=[bounds.left,bounds.right,bounds.bottom,bounds.top])
for wall in home.findall('wall'):
    if levels[wall.get('level')].get('name')!='main floor':continue
    pts=to_world([[float(wall.get('xStart')),float(wall.get('yStart'))],[float(wall.get('xEnd')),float(wall.get('yEnd'))]])
    ax.plot(pts[:,0],pts[:,1],color='#ffef75',lw=.7)
pool=home.findall('room')[0]
pts=to_world([[float(p.get('x')),float(p.get('y'))] for p in pool.findall('point')]);pts=np.vstack([pts,pts[0]])
ax.plot(pts[:,0],pts[:,1],color='#ff5338',lw=2)
ax.set_xlim(4464270,4464495);ax.set_ylim(3529810,3529995);ax.set_aspect('equal');ax.ticklabel_format(useOffset=False,style='plain')
ax.set_title('Aerial registration: existing house walls (yellow), pool (red)\nRigid placement; original model dimensions retained')
fig.tight_layout();fig.savefig(OUT/'registration-check.png',dpi=150);plt.close(fig)
print(json.dumps({k:manifest[k] for k in ['vertices','triangles','native_contours','adjusted_vertices','max_local_pad_adjustment_ft','original_levels_shift_cm']},indent=2))
