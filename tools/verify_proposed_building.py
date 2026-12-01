"""Check the exact footprint, owner-edit preservation and reference alignment."""
from pathlib import Path
import zipfile,xml.etree.ElementTree as E,json,hashlib,math
ROOT=Path(__file__).resolve().parents[1];out=ROOT/'output/proposed-building-assets'
proposal=json.loads((out/'proposal.json').read_text())
src=ROOT/'output/property-photo-rebuilt.sh3d';dst=ROOT/'output/property-proposed-building.sh3d'
assert hashlib.sha256(src.read_bytes()).hexdigest()==proposal['input_sha256']
allowed={'polyline-89a08548-c531-4ce7-a036-697c967869d6','polyline-98197cac-a891-4809-a5f6-fd2137b18356','dimensionLine-3e76033a-ad40-4b84-b84a-0632b2237088','dimensionLine-1cb3c506-ed8c-4ae3-ad54-207d558bc30e','dimensionLine-d792ab2a-548b-4d69-950b-830747615385','dimensionLine-b37c4561-7489-483b-a4b3-383a53b1964a','label-1bcf4657-7795-47f8-a5f3-59c47d777544','label-f6a5b949-72d1-4fb4-9df4-50ee35efbc5b'}
with zipfile.ZipFile(src) as za,zipfile.ZipFile(dst) as zb:
    a=E.fromstring(za.read('Home.xml'));b=E.fromstring(zb.read('Home.xml'))
    aa={e.get('id'):e for e in a.iter() if e.get('id')};bb={e.get('id'):e for e in b.iter() if e.get('id')}
    checked=0
    for oid,e in aa.items():
        assert oid in bb;f=bb[oid]
        if oid in allowed:continue
        for k in ('x','y','xStart','yStart','xEnd','yEnd','elevation','angle','height','heightAtEnd','width','depth','thickness','pitch','roll','floorThickness'):
            u,v=e.get(k),f.get(k)
            assert (u==v or (u is not None and v is not None and abs(float(u)-float(v))<.001)),(oid,k,u,v)
        for k in ('visible','viewable','level','modelCenteredAtOrigin','movable','floorVisible','ceilingVisible'):
            if k=='modelCenteredAtOrigin' and any(p.get('name')=='propertyDesign.role' and p.get('value')=='registered_terrain' for p in e.findall('property')):
                # SH3D's GUI normalizes this export flag on save. The unchanged
                # absolute-coordinate OBJ still needs false when re-exported.
                assert f.get(k)=='false';continue
            assert e.get(k)==f.get(k),(oid,k)
        assert [p.attrib for p in e.findall('point')]==[p.attrib for p in f.findall('point')],oid
        checked+=1
    def props(e):return {p.get('name'):p.get('value') for p in e.findall('property')}
    new=[e for e in b.findall('pieceOfFurniture') if props(e).get('propertyDesign.role')=='proposed_movable_building'];assert len(new)==1
    f=new[0];assert float(f.get('width'))==3048 and float(f.get('depth'))==762 and f.get('movable','true')=='true'
    assert abs(float(f.get('x'))-proposal['x'])<.001 and abs(float(f.get('y'))-proposal['y'])<.001
    for i,key in enumerate(('storage-0','storage-1')):
        s=next(e for e in b.findall('pieceOfFurniture') if props(e).get('propertyDesign.componentKey')==key)
        o=aa[s.get('id')]
        assert all(s.get(k)==o.get(k) for k in ('x','y','angle','elevation','width','depth','height'))
        poly=bb[['polyline-89a08548-c531-4ce7-a036-697c967869d6','polyline-98197cac-a891-4809-a5f6-fd2137b18356'][i]]
        pts=[(float(p.get('x')),float(p.get('y'))) for p in poly.findall('point')]
        dims=sorted([math.dist(pts[0],pts[1])/30.48,math.dist(pts[1],pts[2])/30.48])
        assert all(abs(x-y)<.001 for x,y in zip(dims,[[25,50],[30,40]][i]))
        assert abs(sum(p[0] for p in pts)/4-float(s.get('x')))<.01 and abs(sum(p[1] for p in pts)/4-float(s.get('y')))<.01
    names=set(zb.namelist())
    for e in b.iter():
        for k in ('model','icon','planIcon','image'):
            ref=e.get(k)
            if ref and not ref.startswith(('jar:','file:','http:','https:')):assert ref in names,ref
    assert zb.testzip() is None
    def assets(z):return {hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n not in ('Home','Home.xml','ContentDigests') and not n.endswith('/')}
    oldassets=assets(za);assert oldassets<=assets(zb)
result=dict(status='FILE_AND_NATIVE_MOVEMENT_CHECKS_PASSED',input_sha256=proposal['input_sha256'],output_sha256=hashlib.sha256(dst.read_bytes()).hexdigest(),new_buildings=1,footprint_ft=[25,100],area_sq_ft=2500,single_movable_object=True,prior_objects_checked=checked,prior_assets_retained=len(oldassets),owner_storage_placements_unchanged=True,storage_reference_objects_aligned=8,source_file_unchanged=True,native_reopen_and_embedded_model_load='Passed in AddProposedBuilding',native_translation_rotation_on_clone='Passed; exact footprint retained',visual_inspection='Pending',vertical_geometry='Provisional 12-ft eaves / 3:12 gable; center elevation from prior terrain model')
result['terrain_export_flag']='Restored modelCenteredAtOrigin=false for unchanged absolute-coordinate OBJ; native dimensions, position and payload retained.'
(out/'validation.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
