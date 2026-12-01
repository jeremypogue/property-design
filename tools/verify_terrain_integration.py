"""File/geometry/content checks. These are not a survey accuracy certification."""
from pathlib import Path
import hashlib, json, zipfile, xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parents[1]
sha=lambda x:hashlib.sha256(x).hexdigest()
reg=json.loads((ROOT/'output/elevation/integration/terrain-registration.json').read_text())
artifact=ROOT/'output/property-with-terrain.sh3d'
with zipfile.ZipFile(ROOT/'output/property-combined-working.sh3d') as old, zipfile.ZipFile(artifact) as new:
    assert new.testzip() is None
    a,b=[ET.fromstring(z.read('Home.xml')) for z in [old,new]]
    ai={x.get('id'):x for x in a.iter() if x.get('id')}
    bi={x.get('id'):x for x in b.iter() if x.get('id')}
    assert not set(ai)-set(bi),'Prior object lost'
    keys='x y z xStart yStart xEnd yEnd angle elevation width depth height thickness heightAtEnd arcExtent modelRotation modelMirrored widthInPlan depthInPlan heightInPlan level wallAtStart wallAtEnd'.split()
    for key,e in ai.items():
        n=bi[key]
        if e.tag in ['camera','observerCamera','compass']:continue
        if e.tag=='level':
            assert abs(float(n.get('elevation'))-float(e.get('elevation'))-reg['original_levels_shift_cm'])<.001
            assert all(e.get(k)==n.get(k) for k in keys if k!='elevation')
        else:assert all(e.get(k)==n.get(k) for k in keys),(key,'Dimension or placement changed')
        if e.tag=='room':assert [p.attrib for p in e.findall('point')]==[p.attrib for p in n.findall('point')]
    payload=lambda z:{sha(z.read(n)) for n in z.namelist() if not n.endswith('/') and n not in ['Home','Home.xml','ContentDigests']}
    assert not payload(old)-payload(new),'Earlier content missing'
    terrain=next(e for e in b.findall('pieceOfFurniture') if e.get('name','').startswith('Site terrain'))
    prefix=terrain.get('model').rsplit('/',1)[0]
    for name in ['terrain.obj','terrain.mtl','aerial.jpg']:
        assert new.read(prefix+'/'+name)==(ROOT/'output/elevation/integration'/name).read_bytes()
    assert int(terrain.get('modelFlags','0'))&1==0,'Terrain top faces must be visible'
    contours=[e for e in b.findall('polyline') if any(p.get('name')=='propertyDesign.role' and p.get('value')=='terrain_contour' for p in e.findall('property'))]
    assert len(contours)==reg['native_contours']
    for e in contours:
        props={p.get('name'):p.get('value') for p in e.findall('property')}
        actual=float(e.get('elevation'))
        expected=(float(props['propertyDesign.elevationNAVD88ft'])-450)*120000/3937+5
        assert abs(actual-expected)<.001
        assert e.get('elevation') is not None  # Native XML encodes 3D visibility by a non-null elevation.
    assert next(l for l in b.findall('level') if l.get('name','').startswith('CHECK -')).get('viewable')=='false'
    assert b.get('version')=='7400'
for name,original in [('house.sh3d',Path('C:/Users/jeremypogue/Documents/house.sh3d')),('Pogue_finals_v2.pdf',Path('C:/Users/jeremypogue/Downloads/Pogue_finals_v2.pdf'))]:
    assert sha(original.read_bytes())==sha((ROOT/'sources'/name).read_bytes())
result={'status':'TERRAIN_INTEGRATED_WITH_PROVISIONAL_SITE_REGISTRATION',
        'native_format':7400,'all_previous_object_ids_preserved':True,'prior_dimensions_and_relative_elevations_preserved':True,
        'uniform_vertical_datum_shift_cm':reg['original_levels_shift_cm'],'prior_embedded_content_preserved':True,
        'terrain_and_texture_embedded':True,'terrain_vertices':reg['vertices'],'terrain_triangles':reg['triangles'],
        'native_contours':len(contours),'contours_have_correct_model_elevations':True,
        'blueprint_comparison_remains_hidden':True,'original_user_files_unchanged':True,
        'field_floor_elevations_verified':False,'parcel_boundary_verified':False,'post_2020_grading_verified':False,
        'complete_property_reconstruction':False,'artifact_bytes':artifact.stat().st_size,'artifact_sha256':sha(artifact.read_bytes())}
(ROOT/'output/terrain-validation.json').write_text(json.dumps(result,indent=2))
print(json.dumps(result,indent=2))
