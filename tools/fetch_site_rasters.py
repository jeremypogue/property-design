import sys
from pathlib import Path
root = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(root / "tools/runtime/python_geo"))
import json
import concurrent.futures
import numpy as np
import rasterio
from rasterio.merge import merge
from rasterio.windows import from_bounds
from rasterio.enums import Resampling
from pyproj import Transformer

out = root / "sources/elevation"
catalog = json.loads((out / "ky-site-catalog.json").read_text())
geo = json.loads((out / "geocoded-address.json").read_text())["candidates"][0]["location"]
cx, cy = Transformer.from_crs(4326, 3089, always_xy=True).transform(geo["x"], geo["y"])
cx, cy = round(cx / 2) * 2, round(cy / 2) * 2
bounds = (cx - 1400, cy - 1400, cx + 1400, cy + 1400)
print("AOI center state-plane feet", cx, cy, "bounds", bounds, flush=True)
(out / "study-area.json").write_text(json.dumps({"address": "14995 Bluff Springs Rd, Hopkinsville, KY 42240", "address_point": geo, "crs": "EPSG:3089", "center_ft": [cx,cy], "bounds_ft": bounds, "boundary_status": "Rectangular study area, NOT a verified parcel boundary"}, indent=2))

def fetch(feature):
    collection = feature["collection"]
    resolution = 2 if collection == "dem-phase2" else 1
    asset = next(x for x in feature["assets"].values() if "data" in x.get("roles", []))
    path = out / ("crop-" + feature["id"])
    if path.exists():
        return collection, str(path)
    with rasterio.Env(GDAL_DISABLE_READDIR_ON_OPEN="EMPTY_DIR", CPL_VSIL_CURL_ALLOWED_EXTENSIONS=".tif", GDAL_HTTP_TIMEOUT="45", GDAL_HTTP_MAX_RETRY="2"):
        with rasterio.open(asset["href"]) as src:
            bb = (max(bounds[0], src.bounds.left), max(bounds[1],src.bounds.bottom),min(bounds[2],src.bounds.right),min(bounds[3],src.bounds.top))
            if bb[0]>=bb[2] or bb[1]>=bb[3]: return None
            w, h = round((bb[2]-bb[0])/resolution), round((bb[3]-bb[1])/resolution)
            window = from_bounds(*bb, src.transform)
            indexes = [1] if collection=="dem-phase2" else [1,2,3]
            data = src.read(indexes, window=window, out_shape=(len(indexes),h,w), resampling=Resampling.nearest if collection=="dem-phase2" else Resampling.average)
            transform = rasterio.transform.from_bounds(*bb,w,h)
            profile = src.profile.copy()
            profile.update(driver="GTiff",count=len(indexes),width=w,height=h,transform=transform,compress="deflate",tiled=True)
            with rasterio.open(path,"w",**profile) as dst:
                dst.write(data)
                dst.update_tags(source_url=asset["href"],source_collection=collection,acquisition_start=feature["properties"].get("start_datetime",feature["properties"].get("datetime","")),acquisition_end=feature["properties"].get("end_datetime",""),boundary_status="Study area; parcel boundary unverified")
    print("SAVED",path.name,w,h,flush=True)
    return collection,str(path)

selected = [f for f in catalog["features"] if f["collection"] in ["dem-phase2","orthos-phase3"]]
with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
    results = [r for r in pool.map(fetch,selected) if r]
for collection, name, resolution in [("dem-phase2","site-terrain-2020-2ft.tif",2),("orthos-phase3","site-aerial-2024-1ft.tif",1)]:
    sources = [rasterio.open(p) for c,p in results if c==collection]
    try:
        data, transform = merge(sources,bounds=bounds,res=resolution)
        profile = sources[0].profile.copy()
        profile.update(height=data.shape[1],width=data.shape[2],transform=transform)
        with rasterio.open(out / name,"w",**profile) as dst:
            dst.write(data)
            dst.update_tags(source="KyFromAbove",collection=collection,vertical_units="US survey feet; NAVD88 (DEM only)",study_area="Rectangular vicinity; not a parcel boundary")
        print("MOSAIC",name,data.shape,"nodata",profile.get("nodata"),flush=True)
        if collection=="dem-phase2":
            valid=data[0][data[0]!=profile.get("nodata")]
            print("STUDY_AREA_ONLY_RANGE_FT",float(valid.min()),float(valid.max()),flush=True)
    finally:
        for src in sources: src.close()
