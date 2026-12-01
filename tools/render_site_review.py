"""North-up site review derived from the saved native file and georeferenced imagery."""
import sys,json,zipfile,xml.etree.ElementTree as E
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'tools/runtime/python_geo'))
import numpy as np,rasterio,matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import Polygon
from matplotlib.lines import Line2D
reg=json.loads((ROOT/'output/site-assets/terrain-registration.json').read_text());R=np.array(reg['model_ft_to_east_south_matrix']);B=np.array(reg['translation_east_south_ft'])
def world(xy):return (np.asarray(xy)/30.48@R+B)*[1,-1]-[4464416,3529932]
layout=json.loads((ROOT/'output/site-assets/site-layout.json').read_text())
h=E.fromstring(zipfile.ZipFile(ROOT/'output/property-site-planning.sh3d').read('Home.xml'))
levels={l.get('id'):l.get('name') for l in h.findall('level')}
fig=plt.figure(figsize=(13,12),facecolor='#F6F4EF');ax=fig.add_axes([.055,.14,.89,.76])
with rasterio.open(ROOT/'sources/site-planning/bing-aerial-observed-3089.tif') as r:
 im=r.read().transpose(1,2,0);b=r.bounds
 ax.imshow(im,extent=[b.left-4464416,b.right-4464416,b.bottom-3529932,b.top-3529932])
for line in (ROOT/'output/site-assets/contours.tsv').read_text().splitlines():
 vals=line.split('\t')
 if int(vals[1])%5:continue
 pts=world([[float(c) for c in p.split(',')] for p in vals[3].split(';')]);ax.plot(pts[:,0],pts[:,1],lw=.5,color='#f9e4ac',alpha=.65)
for w in h.findall('wall'):
 name=levels.get(w.get('level'),'')
 if name not in ['main floor','BARN - main floor'] and not name.startswith('SHED -'):continue
 p=world([[float(w.get('xStart')),float(w.get('yStart'))],[float(w.get('xEnd')),float(w.get('yEnd'))]])
 ax.plot(p[:,0],p[:,1],color='#F9DF76' if name.startswith('BARN') else '#B4F1F0' if name.startswith('SHED') else '#FFFFFF',lw=1.05)
for item in layout['ponds']:
 p=world(item['points_cm']);ax.add_patch(Polygon(p,fill=False,color='#8DE6F7',lw=1.6))
for item in layout['storage_references']:
 p=world(item['points_cm']);ax.add_patch(Polygon(p,facecolor='#FFAC43',edgecolor='#FFC677',alpha=.36,lw=2,linestyle='--'))
def note(text,anchor,target,color='#FFFFFF'):
 ax.annotate(text,xy=anchor,xytext=target,textcoords='data',fontsize=10,fontweight='bold',color=color,ha='center',va='center',bbox=dict(boxstyle='round,pad=.5',facecolor='#16303C',edgecolor='none',alpha=.94),arrowprops=dict(arrowstyle='-',color=color,lw=1.2),zorder=8)
note('HOUSE / POOL / PAVILION\nExisting model retained',(-28,-45),(-110,48))
note('SHED\n20 x 32 core + two 14 x 30 lean-tos',(128,25),(250,67),'#B4F1F0')
note('BARN\n60 x 80 nominal | building-v8 layout',(127,-82),(249,-19),'#F9DF76')
note('HAY 25 x 50\nRoofed | placement to confirm',(215,-175),(122,-245),'#FFC677')
note('BEDDING 30 x 40\nRoofed | placement to confirm',(267,-147),(317,-238),'#FFC677')
note('NEW POND\nShoreline traced; elevation pending',(124,148),(263,184),'#8DE6F7')
note('LARGE POND',(-92,-246),(-48,-323),'#8DE6F7')
ax.set_xlim(-225,385);ax.set_ylim(-362,249);ax.set_aspect('equal');ax.set_xticks([]);ax.set_yticks([])
ax.annotate('N',xy=(-192,225),xytext=(-192,182),ha='center',fontsize=16,color='white',fontweight='bold',arrowprops=dict(arrowstyle='-|>',color='white',lw=2))
ax.plot([-204,-104],[-345,-345],lw=4,color='white');ax.text(-154,-337,'100 ft',color='white',ha='center',fontsize=10)
fig.text(.055,.95,'THREE OAKS  /  SITE WORKING MODEL',fontsize=21,weight='bold',color='#173441')
fig.text(.055,.922,'Buildings, terrain and storage footprints  •  28 September 2026',fontsize=12,color='#55707A')
fig.text(.055,.10,'Solid building outlines: native geometry placed against the aerial.  Orange dashed: confirmed sizes, approximate positions.',fontsize=10,color='#173441')
fig.text(.055,.079,'Terrain: KyFromAbove 2019–2020, with provisional building pads.  Current pond excavation and later grading are unverified.',fontsize=10,color='#173441')
fig.text(.055,.058,'Imagery: Bing Maps / © Vexcel Imaging, acquisition date not shown.  Property boundary and paddock/ring layouts remain pending.',fontsize=10,color='#173441')
fig.savefig(ROOT/'output/property-site-plan.png',dpi=160,facecolor=fig.get_facecolor());plt.close(fig)
# Native barn-only geometric plan provides an inspection view of transformed walls/openings.
fig,ax=plt.subplots(figsize=(11,9));ax.set_facecolor('#F9F8F4')
for w in h.findall('wall'):
 if levels.get(w.get('level'))!='BARN - main floor':continue
 p=np.array([[float(w.get('xStart')),float(w.get('yStart'))],[float(w.get('xEnd')),float(w.get('yEnd'))]])
 center=np.array(layout['barn']['target_center_cm']);angle=layout['barn']['source_rotation_radians']+layout['barn']['rotation_delta_radians'];c,s=np.cos(angle),np.sin(angle)
 p=(p-center)@np.array([[c,-s],[s,c]])/30.48
 ax.plot(p[:,0],p[:,1],color='#263F4A',lw=3)
for f in h.findall('doorOrWindow'):
 if levels.get(f.get('level'))!='BARN - main floor':continue
 p=(np.array([float(f.get('x')),float(f.get('y'))])-center)@np.array([[c,-s],[s,c]])/30.48
 ax.plot(p[0],p[1],'o',color='#189CAA',ms=4)
ax.set_aspect('equal');ax.invert_yaxis();ax.grid(alpha=.2);ax.set_xlabel('Feet');ax.set_ylabel('Feet');ax.set_title('Barn main-floor walls and openings from building-v8\nRigid placement; source dimensions retained. Interior as-built details remain to verify.')
fig.tight_layout();fig.savefig(ROOT/'output/barn-layout-check.png',dpi=150);plt.close(fig)
print('SAVED property-site-plan.png and barn-layout-check.png')
