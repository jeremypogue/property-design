"""Validate preservation and new review geometry; this does not validate field measurements."""
import hashlib
import json
import zipfile
import xml.etree.ElementTree as ET
from pathlib import Path
from shapely.geometry import Polygon

root = Path(__file__).resolve().parents[1]
source = root / "sources/house.sh3d"
output = root / "output/property-combined-working.sh3d"
sha = lambda data: hashlib.sha256(data).hexdigest()
with zipfile.ZipFile(source) as old, zipfile.ZipFile(output) as new:
    assert new.testzip() is None
    a, b = ET.fromstring(old.read("Home.xml")), ET.fromstring(new.read("Home.xml"))
    ai = {x.get("id"): x for x in a.iter() if x.get("id")}
    bi = {x.get("id"): x for x in b.iter() if x.get("id")}
    assert not (set(ai) - set(bi)), "Original object missing"
    keys = "x y z xStart yStart xEnd yEnd angle elevation width depth height thickness heightAtEnd arcExtent modelRotation modelMirrored widthInPlan depthInPlan heightInPlan level wallAtStart wallAtEnd".split()
    for oid, obj in ai.items():
        if obj.tag in {"camera", "observerCamera"}:
            continue
        assert all(obj.get(k) == bi[oid].get(k) for k in keys), (oid, "Original geometry changed")
        if obj.tag == "room":
            assert [p.attrib for p in obj.findall("point")] == [p.attrib for p in bi[oid].findall("point")]
    def payloads(z):
        return {sha(z.read(n)) for n in z.namelist() if not n.endswith("/") and n not in {"Home", "Home.xml", "ContentDigests"}}
    old_assets = payloads(old)
    assert not (old_assets - payloads(new)), "Original content asset missing"
    check = next(x for x in b.findall("level") if x.get("name", "").startswith("CHECK -"))
    assert check.get("viewable") == "false", "Comparison must not overlay the original"
    new_floors = [x for x in b.findall("room") if x.get("id") not in ai and x.get("level") != check.get("id")]
    assert len(new_floors) == 3
    for obj in new_floors:
        shape = Polygon([(float(p.get("x")), float(p.get("y"))) for p in obj.findall("point")])
        assert shape.is_valid and shape.area > 0, "Invalid added floor polygon"
    check_walls = [x for x in b.findall("wall") if x.get("level") == check.get("id")]
    assert len(check_walls) == 48
    assert b.get("version") == "7400"
    report = {
        "status": "INCOMPLETE_WORKING_MODEL",
        "native_reader_reopen": "passed separately in BuildPropertyWorkspace",
        "native_plan_and_3d_render": "passed; delivered images visually inspected",
        "version": b.get("version"),
        "original_object_ids_preserved": True,
        "original_geometry_preserved": True,
        "original_content_payloads_preserved": len(old_assets),
        "valid_new_provisional_basement_floors": len(new_floors),
        "blueprint_comparison_hidden": True,
        "blueprint_comparison_wall_segments": len(check_walls),
        "artifact_sha256": sha(output.read_bytes()),
        "field_dimensions_verified": False,
        "complete_property_reconstruction": False,
    }
original_paths = [Path("C:/Users/jeremypogue/Documents/house.sh3d"), Path("C:/Users/jeremypogue/Downloads/Pogue_finals_v2.pdf")]
for path in original_paths:
    assert sha(path.read_bytes()) == sha((root / "sources" / path.name).read_bytes()), "Original source changed"
report["original_source_files_unchanged"] = True
(root / "output/property-validation.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
print(json.dumps(report, indent=2))
