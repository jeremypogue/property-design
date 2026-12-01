"""Check artifact scope and actual geometry additions, not physical survey accuracy."""
from pathlib import Path
import csv, hashlib, json, math, xml.etree.ElementTree as E, zipfile
ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'output/photo-geometry-assets'
oldpath=ROOT/'output/property-pool-photo-refined.sh3d';newpath=ROOT/'output/property-photo-rebuilt.sh3d'
with zipfile.ZipFile(oldpath) as za,zipfile.ZipFile(newpath) as zb:
    old=E.fromstring(za.read('Home.xml'));new=E.fromstring(zb.read('Home.xml'))
    oldids={e.get('id'):e for e in old.iter() if e.get('id')};newids={e.get('id'):e for e in new.iter() if e.get('id')}
    assert len(newids)==len([e for e in new.iter() if e.get('id')])
    changes=list(csv.DictReader((OUT/'model-changes.tsv').open(),delimiter='\t'))
    changed={e['object_id']:e['action'] for e in changes}
    geo=['x','y','xStart','yStart','xEnd','yEnd','angle','pitch','roll','width','depth','height','heightAtEnd','thickness','elevation','modelRotation','modelMirrored','modelCenteredAtOrigin','floorThickness']
    checked=0;unchanged=0
    for oid,e in oldids.items():
        if e.tag not in ('wall','room','pieceOfFurniture','doorOrWindow','furnitureGroup','light','polyline','dimensionLine','level'):continue
        n=newids[oid]
        for k in geo:
            if changed.get(oid)=='roof-clearance-height' and k in ('height','heightAtEnd'):
                assert float(n.get(k,n.get('height')) or 0)<=float(e.get(k,e.get('height')) or 0)+.001
            else:assert e.get(k)==n.get(k),(oid,k)
        assert [p.attrib for p in e.findall('point')]==[p.attrib for p in n.findall('point')]
        if oid not in changed:
            for k in set(e.attrib)|set(n.attrib):
                if k not in ('model','icon','planIcon'):assert e.get(k)==n.get(k),(oid,k)
            unchanged+=1
        checked+=1
    archived=[e for e in new.findall('level') if e.get('name','').startswith('ARCHIVE - replaced pool')]
    assert len(archived)==1 and archived[0].get('viewable')=='false'
    hidden=[x for x in changes if x['action']=='hidden-original'];assert len(hidden)==9
    for x in hidden:assert newids[x['object_id']].get('visible')=='false'
    archivedwalls=[x for x in changes if x['action']=='archived-original'];assert len(archivedwalls)==7
    for x in archivedwalls:
        before=oldids[x['object_id']];after=newids[x['object_id']]
        assert after.get('level')==archived[0].get('id')
        assert oldids[before.get('level')].get('elevation')==archived[0].get('elevation')
    components=json.loads((OUT/'components.json').read_text())
    bykey={next(p.get('value') for p in e.findall('property') if p.get('name')=='propertyDesign.componentKey'):e for e in new.findall('pieceOfFurniture') if any(p.get('name')=='propertyDesign.componentKey' for p in e.findall('property'))}
    assert len(bykey)==len(components)==26
    for c in components:
        n=bykey[c['key']]
        for k in ('x','y','elevation','width','depth','height'):
            assert math.isfinite(c[k]) and abs(float(n.get(k,'0'))-c[k])<.01,(c['key'],k)
        assert all(c[k]>0 for k in ('width','depth','height'))
        assert n.get('visible','true')=='true'
    assert bykey['spa-water'].get('elevation') is not None
    assert float(bykey['spa-water'].get('height'))>49
    assert all(k in bykey for k in ['pavilion-0-roof','pavilion-1-roof','pavilion-2-roof','barn-porch-roofs','barn-porch-timber','storage-0','storage-1'])
    # Confirm the retained outlines still encode the user's stated sizes.
    for i,line in enumerate((ROOT/'output/site-assets/storage-footprints.tsv').read_text().splitlines()):
        pts=[tuple(map(float,p.split(','))) for p in line.split('\t')[1].split(';')]
        dims=sorted([math.dist(pts[0],pts[1])/30.48,math.dist(pts[1],pts[2])/30.48])
        expected=[[25,50],[30,40]][i]
        assert all(abs(a-b)<.001 for a,b in zip(dims,expected))
    assert zb.testzip() is None
    names=set(zb.namelist())
    for e in new.iter():
        for k in ('model','icon','planIcon','image'):
            ref=e.get(k)
            if ref and not ref.startswith(('http:','https:','jar:','file:')):assert ref in names,ref
    def assets(z):return {hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n not in ('Home','Home.xml','ContentDigests') and not n.endswith('/')}
    originalassets=assets(za);assert originalassets<=assets(zb)
for rec in json.loads((ROOT/'output/site-assets/original-files.json').read_text()):
    assert hashlib.sha256(Path(rec['path']).read_bytes()).hexdigest()==rec['sha256']
result=dict(status='GEOMETRY_REVISION_FILE_CHECKS_PASSED_NOT_SURVEYED',native_reopen='Passed by IntegratePhotoGeometry',new_geometry_components=26,original_geometry_objects_checked=checked,untouched_objects_checked=unchanged,superseded_furniture_hidden=9,original_walls_archived=7,original_assets_preserved=len(originalassets),source_files_unchanged=True,storage_footprints_ft=[[25,50],[30,40]],embedded_references='All resolve',zip_crc='Passed',visual_inspection='Pending native previews',accuracy='Photograph-derived shapes, existing layout anchors and documented barn roof dimensions. Pavilion/porch details and storage position/height remain approximate; house ceilings and several other as-built details remain incomplete.')
result['upper_barn_walls_clipped_to_roof']=sum(x['action']=='roof-clearance-height' for x in changes)
result['model_sha256']=hashlib.sha256(newpath.read_bytes()).hexdigest()
(OUT/'model-validation.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
