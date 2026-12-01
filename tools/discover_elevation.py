import concurrent.futures
import json
from pathlib import Path
import requests

root = Path(__file__).resolve().parents[1]
out = root / "sources/elevation"
out.mkdir(parents=True, exist_ok=True)
api = "https://spved5ihrl.execute-api.us-west-2.amazonaws.com"
queries = {
    "ky-collections": (api + "/collections", {}),
    "ky-site-catalog": (api + "/search", {"bbox": "-87.320,37.002,-87.309,37.012", "limit": 100}),
    "ky-map-config": ("https://www.arcgis.com/sharing/rest/content/items/785e6040154e4050bda80049fc12d4a6/data", {"f": "json"}),
    "geocoded-address": ("https://geocode.arcgis.com/arcgis/rest/services/World/GeocodeServer/findAddressCandidates", {"SingleLine": "14995 Bluff Springs Rd, Hopkinsville, KY 42240", "outFields": "Match_addr,Addr_type", "f": "json"}),
}

def fetch(item):
    name, (url, params) = item
    r = requests.get(url, params=params, timeout=45)
    r.raise_for_status()
    j = r.json()
    (out / (name + ".json")).write_text(json.dumps(j, indent=2), encoding="utf-8")
    if "collections" in j:
        result = [(x["id"], x.get("title")) for x in j["collections"]]
    elif "features" in j:
        result = [{"id": x["id"], "collection": x.get("collection"), "datetime": x.get("properties", {}).get("datetime")} for x in j["features"]]
    elif "operationalLayers" in j:
        result = [{k: x.get(k) for k in ["title", "url", "itemId"]} for x in j["operationalLayers"]]
    else:
        result = j
    return name, result

with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
    for name, result in pool.map(fetch, queries.items()):
        print(name, json.dumps(result, indent=2))
