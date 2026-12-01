"""Verify the bounded solar addition against the owner's just-saved checkpoint."""
from pathlib import Path
import hashlib,json,math,zipfile,xml.etree.ElementTree as E

ROOT=Path(__file__).resolve().parents[1];OUT=ROOT/'output/solar-assets'
record=json.loads((OUT/'input-checkpoint.json').read_text());layout=json.loads((OUT/'arrays.json').read_text())
src=Path(record['checkpoint']);current=Path(record['input_file']);dst=ROOT/'output/property-with-solar.sh3d'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
assert sha(src)==record['input_sha256'];assert sha(current)==record['input_sha256'],'Owner file changed during addition; reconcile before delivery'
def props(e):return {p.get('name'):p.get('value') for p in e.findall('property')}
def assets(z):return {hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n not in ('Home','Home.xml','ContentDigests') and not n.endswith('/')}
with zipfile.ZipFile(src) as za,zipfile.ZipFile(dst) as zb:
    a=E.fromstring(za.read('Home.xml'));b=E.fromstring(zb.read('Home.xml'))
    old={e.get('id'):e for e in a.iter() if e.get('id')};new={e.get('id'):e for e in b.iter() if e.get('id')}
    for oid,e in old.items():
        assert oid in new,('Missing prior object',oid)
        f=new[oid]
        for k in ('x','y','xStart','yStart','xEnd','yEnd','elevation','angle','height','heightAtEnd','width','depth','thickness','pitch','roll','floorThickness'):
            u,v=e.get(k),f.get(k)
            assert u==v or (u is not None and v is not None and abs(float(u)-float(v))<.001),(oid,k,u,v)
        for k in ('name','visible','viewable','level','movable','floorVisible','ceilingVisible','color','texture','wallAtStart','wallAtEnd','modelCenteredAtOrigin'):
            if k=='modelCenteredAtOrigin' and props(e).get('propertyDesign.role')=='registered_terrain':assert f.get(k)=='false';continue
            assert e.get(k)==f.get(k),(oid,k,e.get(k),f.get(k))
        assert [p.attrib for p in e.findall('point')]==[p.attrib for p in f.findall('point')],oid
    groups=[e for e in b.findall('furnitureGroup') if props(e).get('propertyDesign.role')=='solar_array'];assert len(groups)==2
    modules=0
    for g in groups:
        idx=int(props(g)['propertyDesign.section'])-1;placement=layout['arrays'][idx]
        assert g.get('movable','true')=='true';assert props(g)['propertyDesign.confirmedPanelCount']=='42'
        angle=float(g.get('angle','0'));assert abs(math.remainder(angle-placement['angle'],2*math.pi))<.00001
        children=g.findall('pieceOfFurniture');assert len(children)==43
        panels=[f for f in children if props(f).get('propertyDesign.role')=='solar_module'];assert len(panels)==42
        for f,panel in zip(panels,layout['panels']):
            expected_x=placement['x']+math.cos(angle)*panel['x']-math.sin(angle)*panel['y']
            expected_y=placement['y']+math.sin(angle)*panel['x']+math.cos(angle)*panel['y']
            assert abs(float(f.get('x'))-expected_x)<.02 and abs(float(f.get('y'))-expected_y)<.02,('Module placement',f.get('name'))
            assert abs(float(f.get('elevation'))-placement['ground_elevation_cm']-panel['elevation'])<.01
            for key in ('width','depth','height'):assert abs(float(f.get(key))-layout['module_bounds'][key+'_cm'])<.001
            assert props(f)['propertyDesign.moduleDimensionsMm']=='2278 x 1134 x 30'
        modules+=len(panels)
    assert modules==84
    names=set(zb.namelist())
    for e in b.iter():
        for k in ('model','icon','planIcon','image'):
            ref=e.get(k)
            if ref and not ref.startswith(('jar:','file:','http:','https:')):assert ref in names,ref
    old_assets=assets(za);assert old_assets<=assets(zb),'Lost original embedded asset'
    assert zb.testzip() is None
result=dict(status='NATIVE_FILE_AND_SCOPE_CHECKS_PASSED',input_sha256=record['input_sha256'],output_sha256=sha(dst),source_file_unchanged=True,prior_objects_checked=len(old),prior_assets_retained=len(old_assets),owner_building_placements_preserved=True,solar_sections=2,modules_per_section=42,total_modules=modules,module_dimensions_mm=[2278,1134,30],native_load_save_reopen='Passed in AddSolarArrays',native_group_move_rotate='Passed on clones',visual_inspection='Pending combined-site inspection',provisional=['30-degree tilt','exact positions and compass heading','support member dimensions and clearances','current grade'],terrain_export_flag='Restored false for unchanged absolute-coordinate terrain OBJ')
(OUT/'model-validation.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
