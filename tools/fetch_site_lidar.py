import sys
from pathlib import Path
root = Path(__file__).resolve().parents[1]
sys.path.insert(0,str(root / "tools/runtime/python_geo"))
import json
import datetime
import concurrent.futures
import numpy as np
import laspy
from laspy.copc import Bounds

out=root / "sources/elevation"
area=json.loads((out / "study-area.json").read_text())
b=area["bounds_ft"]
bounds=Bounds(np.array(b[:2]),np.array(b[2:]))
catalog=json.loads((out / "ky-site-catalog.json").read_text())
features=[f for f in catalog["features"] if f["collection"]=="laz-phase2"]

def fetch(feature):
    url=feature["assets"]["pointcloud"]["href"]
    path=out / ("site-"+feature["id"].replace(".copc","")+".laz")
    with laspy.CopcReader.open(url,http_num_threads=4) as reader:
        points=reader.query(bounds=bounds)
        if not len(points):return None
        header=reader.header.copy()
        header.vlrs=[v for v in header.vlrs if v.user_id!="copc"]
        header.evlrs=None
        data=laspy.LasData(header);data.points=points;data.write(path)
        gps=np.asarray(points.gps_time)
        dates=None
        if int(reader.header.global_encoding.gps_time_type)==1:
            epoch=datetime.datetime(1980,1,6,tzinfo=datetime.timezone.utc)
            dates=[(epoch+datetime.timedelta(seconds=float(t)+1e9-18)).isoformat() for t in [gps.min(),gps.max()]]
        classes,counts=np.unique(points.classification,return_counts=True)
        meta={"source_url":url,"saved_file":path.name,"point_count":len(points),"classification_counts":dict(zip(map(str,classes.tolist()),counts.tolist())),"source_header_creation_date":str(reader.header.creation_date),"catalog_datetime":feature["properties"].get("datetime"),"point_acquisition_utc_from_gps":dates,"gps_time_type":str(reader.header.global_encoding.gps_time_type),"crs_wkt":reader.header.parse_crs().to_wkt(),"elevation_range_ft":[float(np.min(points.z)),float(np.max(points.z))],"study_area_is_parcel":False}
        print(path.name,"points",len(points),"GPS acquisition",dates,flush=True)
        return meta

with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
    results=[r for r in pool.map(fetch,features) if r]
(out / "lidar-source-details.json").write_text(json.dumps(results,indent=2),encoding="utf-8")
print("TOTAL_SAVED_POINTS",sum(r["point_count"] for r in results),flush=True)
