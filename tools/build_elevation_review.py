import sys
from pathlib import Path
root=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(root / "tools/runtime/python_geo"))
import json
import hashlib
import numpy as np
import rasterio
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.colors import LightSource
from pyproj import Transformer

source=root / "sources/elevation"
out=root / "output/elevation"
out.mkdir(parents=True,exist_ok=True)
area=json.loads((source / "study-area.json").read_text())
cx,cy=area["center_ft"]
with rasterio.open(source / "site-terrain-2020-2ft.tif") as src:
    z=src.read(1)
    assert np.all(np.isfinite(z)) and np.all(z!=src.nodata)
    t=src.transform
    x=t.c+(np.arange(src.width)+.5)*t.a
    y=t.f+(np.arange(src.height)+.5)*t.e
    bounds=src.bounds
    assert src.res==(2.,2.) and src.crs.to_epsg()==3089
with rasterio.open(source / "site-aerial-2024-1ft.tif") as src:
    aerial=src.read().transpose(1,2,0)
    assert src.bounds==bounds

extent=[bounds.left-cx,bounds.right-cx,bounds.bottom-cy,bounds.top-cy]
plt.rcParams.update({"font.family":"DejaVu Sans","font.size":11})
fig=plt.figure(figsize=(17,10),facecolor="#faf9f5")
gs=fig.add_gridspec(1,2,left=.065,right=.975,bottom=.15,top=.80,wspace=.13)
ax=fig.add_subplot(gs[0,0]);detail=fig.add_subplot(gs[0,1])
shade=LightSource(azdeg=315,altdeg=45).shade(z,cmap=plt.get_cmap("gist_earth"),vert_exag=1,dx=2,dy=2,blend_mode="soft")
ax.imshow(shade,extent=extent)
cs=ax.contour(x-cx,y-cy,z,levels=np.arange(np.floor(z.min()/5)*5,np.ceil(z.max()/5)*5+1,5),colors="#183b35",linewidths=.55,alpha=.85)
ax.clabel(cs,inline=True,fontsize=8,fmt="%d")
ax.set_title("Landform and 5-foot contours",loc="left",fontweight="bold",pad=14)
detail.imshow(aerial,extent=extent)
ds=detail.contour(x-cx,y-cy,z,levels=np.arange(np.floor(z.min()/2)*2,np.ceil(z.max()/2)*2+1,2),colors="#ffe1a8",linewidths=.75,alpha=.9)
detail.clabel(ds,inline=True,fontsize=8,fmt="%d")
detail.set_xlim(-420,340);detail.set_ylim(-480,280)
detail.set_title("House area: 2024 aerial + 2-foot contours",loc="left",fontweight="bold",pad=14)
for a in [ax,detail]:
    a.plot(0,0,marker="+",color="#e74646",markersize=13,markeredgewidth=2)
    a.set_aspect("equal");a.set_xlabel("Feet east/west of address point")
    a.set_ylabel("Feet north/south of address point")
    a.tick_params(labelsize=9)
    a.text(.03,.96,"GRID N ↑",transform=a.transAxes,ha="left",va="top",color="white",fontsize=10,bbox={"facecolor":"#172d31","alpha":.8,"edgecolor":"none","pad":5})
fig.text(.06,.94,"POGUE PROPERTY  /  ELEVATION REFERENCE",fontsize=24,fontweight="bold",color="#163c38")
fig.text(.06,.895,"14995 Bluff Springs Rd · Hopkinsville, Kentucky",fontsize=15,color="#334d48")
fig.text(.06,.855,"Terrain: 2019–2020 LiDAR, 2-foot grid  |  Aerial imagery: spring 2024  |  Elevations labeled in feet, NAVD88",fontsize=11,color="#334d48")
fig.text(.065,.083,"The left panel is a 2,800 × 2,800 ft study area and includes neighboring land. No surveyed parcel boundary is shown.",fontsize=11,color="#333e3b")
fig.text(.065,.051,"Bare-earth terrain excludes roof/floor heights. Later construction or grading may differ. Source: Kentucky Division of Geographic Information / KyFromAbove.",fontsize=10,color="#555e5b")
fig.savefig(out / "site-elevation-review.png",dpi=170)

transformer=Transformer.from_crs(3089,4326,always_xy=True)
features=[]
for lev,segments in zip(cs.levels,cs.allsegs):
    for seg in segments:
        if len(seg)<2:continue
        lon,lat=transformer.transform(seg[:,0]+cx,seg[:,1]+cy)
        features.append({"type":"Feature","properties":{"elevation_ft_NAVD88":float(lev),"source":"KyFromAbove Phase2 DEM 2019–2020","status":"Derived contour; not survey boundary"},"geometry":{"type":"LineString","coordinates":np.column_stack([lon,lat]).tolist()}})
(out / "site-contours-5ft.geojson").write_text(json.dumps({"type":"FeatureCollection","features":features},separators=(",",":")),encoding="utf-8")
plt.close(fig)

# A light preview mesh in metres; original 2-foot GeoTIFF remains the data source.
# Coordinate axes: X=east, Y=up, Z=south; 500 ft NAVD88 is the stated vertical datum offset.
step=4
zz=z[::step,::step]
xx=x[::step];yy=y[::step]
ft_to_m=1200/3937
with (out / "site-terrain-preview.obj").open("w",encoding="ascii") as f:
    f.write("# KyFromAbove Phase2 2019-2020 terrain preview. Metres. Not parcel-clipped.\n")
    f.write(f"# EPSG3089 origin {cx} {cy} ftUS. Local Y=0 is 500 ft NAVD88. Mesh grid 8 ft.\n")
    f.write("o site_terrain_reference\n")
    for row,north in enumerate(yy):
        for col,east in enumerate(xx):f.write(f"v {(east-cx)*ft_to_m:.5f} {(zz[row,col]-500)*ft_to_m:.5f} {(cy-north)*ft_to_m:.5f}\n")
    width=len(xx)
    for row in range(len(yy)-1):
        for col in range(width-1):
            p=row*width+col+1
            f.write(f"f {p} {p+width} {p+1}\nf {p+1} {p+width} {p+width+1}\n")
manifest={"status":"TERRAIN_DATA_RETRIEVED_MODEL_REGISTRATION_PENDING","address":area["address"],"source_program":"KyFromAbove","source_catalog":"https://spved5ihrl.execute-api.us-west-2.amazonaws.com/","crs":"EPSG:3089","vertical_datum":"NAVD88 / GEOID12B, US survey feet","terrain_grid_ft":2,"terrain_collection":"2019–2020; state tile names 2020","aerial_collection":"2024-02-01 to 2024-04-01 catalog interval","aerial_native_pixel_ft":.25,"aerial_saved_pixel_ft":1,"study_area_bounds_ft":list(bounds),"study_area_is_parcel_boundary":False,"terrain_study_area_min_ft":float(z.min()),"terrain_study_area_max_ft":float(z.max()),"mesh_grid_ft":8,"mesh_units":"metres","mesh_origin_xy_epsg3089_ft":[cx,cy],"mesh_zero_height_NAVD88_ft":500,"exact_floor_and_pool_levels_verified":False,"files":{}}
for path in [source / "site-terrain-2020-2ft.tif",source / "site-aerial-2024-1ft.tif",out / "site-elevation-review.png",out / "site-contours-5ft.geojson",out / "site-terrain-preview.obj"]:
    manifest["files"][path.relative_to(root).as_posix()]={"bytes":path.stat().st_size,"sha256":hashlib.sha256(path.read_bytes()).hexdigest()}
(out / "elevation-manifest.json").write_text(json.dumps(manifest,indent=2),encoding="utf-8")
print("REVIEW_SAVED",len(features),"contour lines;",zz.size,"mesh vertices; range applies to study area, not parcel")
