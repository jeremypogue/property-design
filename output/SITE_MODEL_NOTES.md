# Property buildings and site planning

**Current planning model: `property-proposed-building.sh3d`.** Adds one movable blue 25 x 100-foot proposed building south of the barn, using the owner-edited storage placements. Its exact footprint is one selectable object; height and roof are provisional. The original storage outlines/labels/dimensions are now aligned to the moved storage buildings. See `proposed-building-assets/README.md`. This supersedes the current-file and pending outline-alignment references in the historical notes below.

**Owner placement update, September 29:** Jeremy saved the actual hay and bedding building locations in `property-photo-rebuilt.sh3d` at 10:38:39 local, moving both and rotating the hay building. Those positions/orientations are now owner-confirmed and supersede the provisional placements discussed below. Use this saved file as the next editing baseline. Checkpoint: `checkpoints/property-user-storage-20260929-103839.sh3d`; coordinate record: `user-adjustments/storage-placement-2026-09-29.json`. Roof/building details and elevations remain approximate. Orange plan outlines/labels/dimensions still show the old provisional locations and should be aligned in the next model revision.

Current model: **`property-photo-rebuilt.sh3d`**. This September 29 revision changes actual geometry: three roofed timber pavilions with curved braces and stone bases, raised spa water and spillway, detailed pool fence, continuous barn metal roofs and the built timber entrance porch/side awnings. Roofed hay and bedding size studies use the confirmed 25 x 50-foot and 30 x 40-foot footprints at the existing provisional locations. See `photo-geometry-assets/REVIEW_NOTES.md` and its native preview images. The full property remains incomplete, especially the house blueprint/ceiling reconciliation, barn stall/opening details, modern grading and exact storage placement. Previous files are preserved.

The remainder of this note describes the earlier `property-site-planning.sh3d` integration (Sweet Home 3D format 7.4); the current revision above supersedes its roof and storage-placeholder descriptions.

The model now combines the existing house, basement, pool and pavilion with the barn, detached shed, sloped terrain, aerial imagery and editable site references. This is an incomplete working model. The source files were not changed.

## Added in this version

- **Barn:** 38 walls, 8 room/floor surfaces and 99 furniture objects/groups from `Documents/building-designs/building-v8.sh3d`, which Jeremy selected as the starting interior layout. Includes stalls, wash bay, shop equipment, office/tack/kitchen areas, stairs, mezzanine components and roof sections. Unrelated buildings and conceptual exterior additions in that file were excluded. A separate provisional supporting floor fills gaps beneath the source room surfaces.
- **Detached shed:** the documented 20 × 32-foot original building and two 14 × 30-foot lean-tos. The combined envelope is 48 feet across and 32 feet deep; the lean-tos are one foot shorter at each end. Walls, floor areas, openings and four roof pieces are editable.
- **Hay storage:** an editable 25 × 50-foot reference footprint.
- **Bedding storage:** an editable 30 × 40-foot reference footprint.
- **Both ponds:** editable plan outlines traced from the newer aerial.
- **Terrain:** regenerated with 2-foot spacing around the expanded building area, provisional supporting pads under the barn and shed, and 224 contour polylines. The larger study area remains unchanged in scope.
- **Imagery:** the Bing/Vexcel aerial around the buildings, with the state spring 2024 aerial retained outside the available Bing coverage.

## What is established and what remains approximate

Jeremy confirmed that both storage buildings have roofs, lie southeast of the barn, and are next to each other. The orange reference footprints show their confirmed dimensions. Their centers, orientation, separation and distance from the barn are **layout placeholders**, not observed positions. They are 2D references on `LOCATION CHECK - hay and bedding (confirmed sizes)`. Their roof and wall heights have not been invented or modeled.

The barn is documented as nominally 60 × 80 feet. The selected source model's outer-wall center-line spans are approximately **80.51 × 60.11 feet**. Its geometry was rotated and translated without resizing. This preserves Jeremy's interior starting layout but does not reconcile that dimensional discrepancy. Placement follows the Bing roof footprint; the garage-door side faces the house parking area. Barn floor elevation is provisionally 566 feet NAVD88, based on the older terrain and adjoining approach.

The shed dimensions come from the dated improvement list, which records the original construction in February 2018 and lean-to additions in February 2024. That description agrees with the aerial footprint better than the appraisal's 35 × 32-foot detached-garage sketch. Original shed LiDAR roof returns lie near 574 feet at the eaves and 575.85 feet at the ridge. Floor elevation is provisionally 564.6 feet. Lean-to roof pitch, wall thickness, finishes and door sizes remain approximate; the doors face the house parking area. The lean-to pitch is currently 2:12 as a modeling assumption, not a measured specification.

The source terrain is KyFromAbove 2019–2020. Bing's inspected imagery shows the barn and newer pond but does not expose an acquisition date. The newer picture does **not** update the underlying terrain elevations. Supporting ground beneath the barn and shed is provisionally fitted; newer pond excavation, storage pads, driveway changes and other later grading remain unverified. Pond outlines are 2D references, not measured water levels or underwater terrain.

The study area is a 2,800 × 2,800-foot rectangle that includes neighboring land. It has no verified property boundary. The 2024 appraisal identifies parcel `187-00 00 023.00`, deed book/page `659/499`, and 27.59 acres, but provides no survey. Earlier owner records rounded acreage to 27.5.

## Continuing the layout

The `PLANNING - paddocks and riding ring` level is ready for proposed geometry. Paddock boundaries, fences, gates and a riding ring have not yet been drawn. Their layout needs the property boundary, areas/fences to retain, paddock count and intended animals, and riding-ring size/use.

The house is still the original approximate visible model. The separately hidden blueprint comparison remains available. Blueprint reconciliation, final wall assemblies and ceiling profiles remain unfinished.

## Review and checks

- `property-site-plan.png`: north-up aerial plan with dimensions and highlighted storage placement assumptions.
- `property-site-planning-3d.png`: native Sweet Home 3D overview.
- `barn-and-shed-3d.png`: native close view.
- `barn-interior-3d.png`: native cutaway inspection; upper levels are hidden for this image only.
- `barn-layout-check.png`: transformed main-floor wall/opening inspection.
- `site-model-validation.json`: source preservation, native IDs, geometry, asset and dimension checks.

The saved file was reopened through the native Sweet Home 3D reader. All 561 prior physical top-level objects checked retain their geometry, and all 136 distinct asset payloads from the original house file remain embedded. The 145 selected barn objects retain their dimensions; rigid placement error is below 0.002 cm. The storage reference dimensions agree with the user-provided sizes. Native overview, close and interior renders were inspected. These checks establish file integrity and placement consistency, not measured as-built accuracy or completion of the whole property.

Source details are retained in `site-assets/site-layout.json`, `site-assets/terrain-registration.json`, `site-assets/original-files.json` and `../sources/site-planning/bing-aerial-provenance.json`.
