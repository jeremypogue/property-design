"""Owner-facing source index and evidence notes for the barn model revision."""
from pathlib import Path
import json, html, os

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'output/construction-photo-review'
j=json.loads((OUT/'inventory.json').read_text())
items={r['review_id']:r for r in j['items'] if 'review_id' in r}
renders={327,328,332,334,337,339,342,344,345,356}
maps={322,323,324,325,326,343,355}
featured=[
 ('Frame and roof', [2,12,55,275], 'The construction photos show a raised center roof with lower side roofs. Photo 275 gives a clear later view of the roof and stable-end openings. The current model still uses the roof shape from building-v8; the photographed profile and gable openings need reconciliation.'),
 ('Entrance porch', [151,228,244,270,282], 'These trace the entrance from posts to timber gable framing and the later metal roof with side awnings. The porch is physically present. The earlier source porch component does not establish the dimensions or full configuration of this built porch, so it has not been inserted as an exact match.'),
 ('Lounge, tack area and kitchen', [101,139,216,217,219], 'Red walls, a mottled brown floor, a white vaulted ceiling with exposed timber accents, and light kitchen cabinets are visible. The revision changes representative wall and floor finishes. Ceiling geometry, detailed cabinetry and exact paint/coating specifications remain unresolved.'),
 ('Workshop', [132,210,212,222,223,224], 'Later photographs show a glossy blue and pale mottled floor, light horizontal metal wall panels, dark overhead surfaces and hexagonal lighting. The revision replaces the source slate floor with a representative blue finish and light wall colors. Exact marbling, lighting, equipment and later alterations are not yet recreated.'),
 ('Stalls and central aisle', [69,175,188,191,193,204,257], 'Natural wood lining, black grilles and timber stall fronts are visible. The revision changes the existing model grille/frame materials to black and adds representative wood lining to the existing stable wall faces. Current stall count, partitions, doors and aisle ceiling shape still need reconciliation with the source layout.'),
 ('Later site additions', [248,273,277,278,281,285,286], 'These include storage framing, two distinct solar-array views, the hay-storage area identified by Jeremy, and fencing. Photo 281 is the same May 7, 2026 barn/hay photo already supplied. Photographs establish visible features; the storage footprints and setback dimensions remain the previously labeled references.'),
 ('Boundary reference and older designs', [343,335,337,345], 'The archive also contains a marked property-line image, floor-plan diagrams and design renderings. The blue outline is useful as an owner-supplied planning reference, but its source, date and survey accuracy are unverified. Renderings do not establish what was built.'),
]
def esc(s):return html.escape(str(s),quote=True)
def rel(path):return Path(os.path.relpath(path,OUT)).as_posix()
def card(i):
 r=items[i];category='Design rendering' if i in renders else 'Map / aerial reference' if i in maps else 'Photo / screenshot'
 return f'<a class="photo" href="{esc(rel(r["path"]))}" target="_blank"><img loading="lazy" src="thumbnails/{i:03}.jpg" alt="{esc(Path(r["path"]).name)}"><b>{i:03} · {esc(Path(r["path"]).name)}</b><small>{esc(r["exif_datetime_original"] or "Capture date unavailable")} · {category}</small></a>'
sections=''.join(f'<section><h2>{esc(name)}</h2><p>{esc(note)}</p><div class="grid">'+''.join(card(i) for i in ids)+'</div></section>' for name,ids,note in featured)
gallery=''.join(f'<div class="entry" data-category="{"render" if i in renders else "map" if i in maps else "photo"}" data-search="{esc(str(i)+" "+Path(r["path"]).name+" "+r["exif_datetime_original"])}">{card(i)}</div>' for i,r in items.items())
videos=json.loads((OUT/'video-samples.json').read_text())
vhtml=''.join(f'<article><h3>{esc(Path(v["path"]).name)}</h3><p>{v["duration_seconds"]:.1f} seconds; {len(v["sampled_frames"])} sampled frames inspected. Audio and every intervening frame were not reviewed.</p><a href="video-{n:02}.jpg" target="_blank"><img class="sheet" loading="lazy" src="video-{n:02}.jpg" alt="Sampled frames"></a><a href="{esc(rel(v["path"]))}">Open original video</a></article>' for n,v in enumerate(videos,1))
page='''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Three Oaks · Barn photo review</title>
<style>body{margin:0;background:#f2f0e9;color:#24342e;font:16px/1.55 system-ui,sans-serif}main{max-width:1200px;margin:auto;padding:36px 24px}h1{font-size:40px;margin-bottom:8px}h2{font-size:25px}p{max-width:940px}.lead{font-size:20px}a{color:#27654d}section{background:white;padding:24px;margin:24px 0;border-radius:12px}.grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(200px,1fr));gap:16px}.photo{display:flex;flex-direction:column;text-decoration:none;border:1px solid #ddd;padding:9px;border-radius:7px;background:#fafaf7;overflow-wrap:anywhere}.photo img{width:100%;height:170px;object-fit:contain;background:#e7e9eb}.photo b{font-size:13px;margin-top:8px}.photo small{font-size:12px;color:#596b62}.tag{display:inline-block;background:#fff0d9;border:1px solid #dab67a;border-radius:20px;padding:4px 12px;font-size:13px}.controls{display:flex;gap:12px;margin:18px 0}input,select{padding:10px;border:1px solid #bac8c0;border-radius:6px;font:inherit}input{flex:1}.sheet{width:100%;max-width:850px}article{border-top:1px solid #ddd;margin-top:30px;padding-top:10px}[hidden]{display:none!important}</style>
<main><span class="tag">Working model · geometry reconciliation remains incomplete</span><h1>Three Oaks barn photo review</h1><p class="lead">356 indexed images and 7 videos from your construction archive.</p><p>The original archive and model are preserved. All images received a contact-sheet review; selected photographs were inspected at larger size. Nine frames from each video were inspected. Some archive images are older drawings or rendered concepts.</p>
<p><a href="../property-photo-refined.sh3d">Open the revised Sweet Home 3D file</a> · <a href="../barn-photo-interior-3d.png">Interior preview</a> · <a href="model-changes.tsv">Changes and photo references</a></p>
<p>This revision applies visible finishes to the existing building-v8 layout. Representative colors and existing catalog wood textures are not exact material matches. Photos do not establish unmeasured dimensions.</p>'''+sections+'''<section><h2>Full image index</h2><div class="controls"><input id="search" placeholder="Search photo number, filename or date" aria-label="Search images"><select id="category" aria-label="Image type"><option value="">All image types</option><option value="photo">Photos / screenshots</option><option value="render">Design renderings</option><option value="map">Map / aerial references</option></select></div><p id="count"></p><div class="grid" id="gallery">'''+gallery+'''</div></section><section><h2>Video samples</h2>'''+vhtml+'''</section><p>Source: Three Oaks-1-001.zip. Review created September 28, 2026. File checks establish model integrity, not an as-built survey.</p></main><script>const entries=[...document.querySelectorAll('.entry')],query=document.querySelector('#search'),category=document.querySelector('#category');function filter(){let n=0;for(const el of entries){const show=el.dataset.search.toLowerCase().includes(query.value.toLowerCase())&&(!category.value||el.dataset.category===category.value);el.hidden=!show;if(show)n++}document.querySelector('#count').textContent=n+' images shown'}query.addEventListener('input',filter);category.addEventListener('change',filter);filter();</script></html>'''
(OUT/'index.html').write_text(page,encoding='utf-8')
notes=['# Barn construction-photo revision','',
 'Working model: `../property-photo-refined.sh3d`. This is a finish revision, not a completed as-built barn model.','',
 'Archive: 363 files, comprising 356 images and 7 videos. All image contact sheets were reviewed; selected originals were inspected at larger size. Nine frames from each video were sampled. Audio was not reviewed. The source archive and user models were not modified.','']
for name,ids,note in featured:
 notes.extend([f'## {name}',note,'','Evidence: '+', '.join(f'{i:03} — `{Path(items[i]["path"]).name}`' for i in ids), ''])
notes.extend(['## Native-model changes',
 '- Representative red lounge wall faces and brown floor; representative blue workshop floor and light workshop wall faces.',
 '- Representative wood on the existing stable perimeter and black grille/frame materials on the two existing stall objects.',
 '- Silver-gray appearance on the four existing roof components.',
 '- Two original barn wall center lines were subdivided at existing room boundaries to support different finishes; their overall extent, height and thickness remain unchanged.',
 '- Room labels identify retained v8 footprints. All furniture locations/dimensions and all original house/site geometry remain unchanged.',
 '- No new porch, ceiling, storage, fence or property-boundary geometry was inferred from the photographs.',
 '', 'Exact coating, texture, paint colors, completed stall count and altered interior partitions remain unverified. The source roof profile, porch, vaulted ceilings and openings still need dimensional reconciliation. The hay/bedding footprints retain their earlier provisional locations.',''])
(OUT/'REVIEW_NOTES.md').write_text('\n'.join(notes),encoding='utf-8')
print('Wrote searchable image index and evidence notes.')
