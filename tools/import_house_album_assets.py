"""Preserve browser-exported album previews; never treats them as originals."""
import argparse, hashlib, html, json, shutil
from pathlib import Path
from PIL import Image, ImageDraw, ImageOps

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'output/house-construction-review'
DEST = ROOT / 'sources/house-construction-photos'
ALBUM = 'https://photos.app.goo.gl/eC6Qt98dL7xqvNmcA'

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('manifests', nargs='+')
    args = parser.parse_args()
    DEST.mkdir(parents=True, exist_ok=True)
    OUT.mkdir(parents=True, exist_ok=True)
    record = DEST / 'inventory.json'
    items = json.loads(record.read_text())['images'] if record.exists() else []
    by_hash = {x['sha256']: x for x in items}
    for manifest in args.manifests:
        data = json.loads(Path(manifest).read_text())
        for asset in data['assets']:
            if not asset['url'].startswith('https://lh3.googleusercontent.com/'):
                continue
            p = Path(asset['path'])
            try:
                with Image.open(p) as image:
                    width, height = image.size
                    if min(width, height) < 150:
                        continue
                    fmt = image.format
            except (OSError, ValueError):
                continue
            digest = hashlib.sha256(p.read_bytes()).hexdigest()
            if digest in by_hash:
                continue
            n = len(items) + 1
            name = f'house-{n:03d}.' + {'JPEG':'jpg','PNG':'png','WEBP':'webp'}.get(fmt, 'img')
            shutil.copyfile(p, DEST / name)
            item = dict(number=n, file=name, width=width, height=height,
                        sha256=digest, source_asset_url=asset['url'],
                        source_album=ALBUM, status='Browser preview; original file not acquired')
            items.append(item)
            by_hash[digest] = item
    record.write_text(json.dumps(dict(album=ALBUM,complete_album=False,images=items),indent=2),encoding='utf-8')
    for start in range(0,len(items),24):
        sheet = Image.new('RGB',(1600,1170),'#eeeeee')
        draw = ImageDraw.Draw(sheet)
        draw.text((15,10),f'House construction — browser previews {start+1}–{min(start+24,len(items))}',fill='black')
        for j,item in enumerate(items[start:start+24]):
            x=(j%4)*400;y=40+(j//4)*185
            with Image.open(DEST/item['file']) as image:
                image=ImageOps.exif_transpose(image).convert('RGB')
                image.thumbnail((390,158))
                sheet.paste(image,(x+(400-image.width)//2,y))
            draw.text((x+8,y+162),f"{item['number']:03d}  {item['width']}×{item['height']}",fill='black')
        sheet.save(OUT/f'contact-{start//24+1:02d}.jpg',quality=90)
    cards=[]
    for item in items:
        path='../../sources/house-construction-photos/'+item['file']
        cards.append(f'<figure><a href="{path}"><img loading="lazy" src="{path}"></a><figcaption>{item["number"]:03d} · {item["width"]} × {item["height"]} · browser preview</figcaption></figure>')
    (OUT/'index.html').write_text('''<!doctype html><html lang="en"><meta charset="utf-8"><title>House construction reference</title>
<style>body{font:16px system-ui;margin:32px;background:#f5f3ef;color:#282622}h1{margin-bottom:8px}main{display:grid;grid-template-columns:repeat(auto-fit,minmax(280px,1fr));gap:16px}figure{margin:0;background:white;padding:10px}img{width:100%;height:230px;object-fit:contain}figcaption{padding:8px;font-size:14px}p{max-width:900px;line-height:1.5}</style>
<h1>House construction reference</h1><p>Selected browser-loaded previews from Jeremy's <a href="'''+ALBUM+'''">House Pictures album</a>, saved September 28, 2026. This is a partial reference collection, not a complete album download or original-resolution archive. Some images represent the same photograph at different preview sizes. Historical basement finishes do not establish today's remodeled layout. No physical measurements are inferred from preview pixel sizes.</p><p><a href="REVIEW_NOTES.md">Review findings and remaining work</a></p><main>'''+''.join(cards)+'</main></html>',encoding='utf-8')
    print(json.dumps(dict(images=len(items),inventory=str(record),index=str(OUT/'index.html'))))

if __name__ == '__main__':
    main()
