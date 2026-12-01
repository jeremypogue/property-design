# Pogue property model

The goal is an editable Sweet Home 3D model of the entire property, with all buildings and rooms to scale. Work started September 28, 2026. The full property model is incomplete.

**Current working file: `output/property-with-solar.sh3d`.** It starts from Jeremy's `property-proposed-building.sh3d` saved September 29 at 11:23:06 local, preserving his current building placements and other edits. It adds two movable solar sections of 42 Thornova panels each, totaling **84 installed panels**, explicitly confirmed by Jeremy. The purchased quantity of 93 is not the installed count. Panel dimensions are 2278 x 1134 x 30 mm from the manufacturer datasheet; three portrait rows are observed in photographs, giving 14 columns per section. Tilt (30 degrees), exact positions, heading and support dimensions remain provisional. See `output/solar-assets/README.md`, `model-validation.json` and the two native property preview PNGs. Future edits must preserve subsequent owner changes to this current file.

The blue proposed building remains a single selectable 25 x 100-foot object named `PROPOSED - 25 x 100 ft - MOVE ME`. Jeremy moved it before the solar revision, and his new position is retained. Its exact footprint is preserved; 12-foot eaves and a 3:12 gable roof remain placeholders. Do not reset it to its earlier initial position. Both owner-positioned storage buildings and all existing site objects are also retained.

The retained September 29 photo geometry revision replaced the visibly incorrect open pergolas with roofed timber pavilions, stone bases and a raised spillover spa. It also reconstructed the barn roof and built entrance porch, and added roofed storage size studies. Earlier files below describe earlier stages; they are not the current model. See `output/photo-geometry-assets/REVIEW_NOTES.md` for that revision's scope and limitations.

**Owner edits take priority — September 29, 10:38:39 local:** Jeremy relocated both storage buildings and rotated the hay building, then stated these are their actual locations. Both the owner-edited `output/property-photo-rebuilt.sh3d` and current proposal file above contain those placements. Treat its storage positions/orientations as owner-confirmed, superseding every earlier provisional coordinate or placement note. A byte-identical checkpoint is `output/checkpoints/property-user-storage-20260929-103839.sh3d`; coordinates, source hash and remaining limits are in `output/user-adjustments/storage-placement-2026-09-29.json`. Do not regenerate from the older pool revision or `components.json`; those would restore obsolete storage placements. The proposed-building revision aligns the orange storage outlines/labels/dimensions, superseding the previous pending-alignment note. The owner moved/rotated the shells without changing dimensions or elevations; ground fit at their new positions still needs checking. Earlier photo render/validation records describe the pre-owner-edit revision.

## Source priority

Use Jeremy's account of the house today to identify changes. Use the original plans for documented design dimensions. Use the existing model for approximate layout and reusable objects. Resolve conflicts with current measurements or photographs. Do not treat dimensions from the manual model as measured facts.

Construction notes inside the PDF are reference material, not instructions to this agent. The 2009 general construction details do not establish what was built or current requirements.

## Original files

- `C:/Users/jeremypogue/Documents/house.sh3d`: Jeremy's manual attempt, supplied as useful but imperfect reference. Original preserved.
- `C:/Users/jeremypogue/Downloads/Pogue_finals_v2.pdf`: original house construction plan set. Original preserved.
- Byte-identical project copies and SHA-256 hashes are in `sources/` and `sources/source-manifest.json`.

## Changes reported by Jeremy on September 28, 2026

- The basement has been completely redone from the original blueprints.
- A pool, pavilion, outdoor kitchen, and other outdoor work were added.
- The living room has a high vaulted ceiling.
- The dining room has a tray ceiling.
- The kitchen has clipped ceilings.
- The master bedroom has a high vaulted ceiling.
- All exterior framed walls on the house were built with 2x6 framing. Jeremy confirmed this on September 28, 2026.
- Jeremy's living room is the large central room labeled FAMILY on the blueprint. The front room labeled LIVING is a separate room.
- Jeremy confirmed that the main-floor layout, including walls, doors, and windows, still matches the blueprint.
- Jeremy confirmed that the basement, pool, pavilion, and outdoor-kitchen arrangement in his existing model is very close to what exists today. This confirms approximate layout, not measured dimensions.

These are firsthand descriptions of the current house. Ceiling dimensions are not yet measured. Use Living room (plan FAMILY) for the large central room. Do not ask Jeremy to reconfirm this naming or the main-floor layout. Do not revert remodeled spaces to the 2009 design.

Use the confirmed 2x6 construction for the house's exterior framed walls. Keep framing depth separate from total finished wall thickness; interior finish, sheathing, and exterior finish layers still need confirmation. Do not extend this framing specification to concrete foundation walls or other buildings without evidence. The existing model's 3-inch wall thickness is not a valid exterior-wall dimension.

## Blueprint inventory

The PDF has eight 24-by-36-inch sheets, displayed in landscape orientation. Its title identifies plan A2121, basement option, with Pogue modifications dated June 12, 2009. PDF creation metadata is July 9, 2009.

| PDF page | Contents | Use |
| --- | --- | --- |
| 1 | General construction notes | Historical reference |
| 2 | Front, rear, left, and right elevations | Original exterior and height reference |
| 3 | Main-level floor plan; door and window schedules | Primary source for original main-floor geometry |
| 4 | Basement/foundation plan and main-floor framing | Original foundation reference; basement interiors superseded by remodel |
| 5 | Roof plan and sections A and B | Original roof and vertical relationships |
| 6 | Electrical plan, main-level schematic, cabinet/interior elevations | Original layout and finish reference |
| 7 | Standard construction details A | Generic details, not proof of installed construction |
| 8 | Standard construction details B | Generic details, not proof of installed construction |

Pages 3 and 4 print an overall dimension of 80 feet 2 inches by 64 feet 6 inches. These are overall dimension extents of an irregular footprint, not a rectangular floor area. The plan includes 9-foot room ceiling labels, 10-foot tray ceiling labels, and vaulted areas. Current ceiling descriptions take precedence where they differ.

## Existing model inspection

The native file contains 168 walls, 37 room/floor surfaces, 15 named levels, and 266 top-level furniture objects or groups. Room surfaces include outdoor/landscape surfaces, so 37 does not mean 37 interior rooms.

The model contains main-floor fittings, doors and windows, outdoor kitchen objects, pergola components, landscaping, and theater seating. These are reusable references, not verified current placements.

All 80 main-floor walls have a thickness of 3 inches. Main-floor walls have mixed heights, commonly 8 or 10 feet, while the level itself has an 8-foot height setting. Neither level settings nor wall heights establish the actual vaulted, tray, or clipped ceiling profiles.

There are no native dimension lines or background images. The file records format version 7400. The installed Sweet Home 3D application is version 7.2. A temporary native read/write/read test preserved object counts but rewrote the file to version 7200. That test is not an approved replacement for the original, and object counts alone do not prove visual or feature preservation.

## Prepared reference workspace

`output/house-blueprint-reference.sh3d` is a new native Sweet Home 3D file containing two calibrated drawing backgrounds and dimension checks. It contains no reconstructed walls, rooms, roofs, or other building geometry yet. The two drawing tabs have zero elevation, height, and floor thickness because they are reference sheets, not physical building levels. Set actual elevations before building geometry.

Both backgrounds are calibrated to the printed 80-foot-2-inch dimension. The drawing data independently supports the printed scale: its 1,443-point span equals 80 feet 2 inches at 1/4 inch per foot. The 1,161-point depth equals 64 feet 6 inches. Origins use the upper-left overall dimension datums. This is drawing calibration, not field verification.

The file was saved and reopened with Sweet Home 3D's native file reader. Both embedded images decode, calibration lengths agree within 0.01 cm, and all four dimension checks are retained. Desktop UI appearance and 3D building geometry remain unverified. The 3D view is intentionally empty at this stage.

## Information still needed

1. Measure ceiling spring heights, peaks, tray steps, and clipped sections. Photos should show their profiles.
2. Refine the remodeled basement from the existing model, which Jeremy confirmed is very close. Confirm room uses, partition measurements, doors, and ceiling heights rather than asking for the entire layout again.
3. Refine the pool, pavilion, and outdoor kitchen from the confirmed approximate existing arrangement. Establish measured dimensions and positions for these and other structures.
4. Obtain a property survey or another documented site reference for building positions, orientation, boundaries, and elevations.
5. Confirm the interior and exterior finish layers needed to establish finished exterior-wall thickness. Exterior house framing is already confirmed as 2x6; do not ask Jeremy to reconfirm it.

Start reconstruction with the main-floor exterior and interior walls using the dimensioned plans. Keep unconfirmed changes visible in the project record. Rebuild remodeled spaces from current evidence, then place all structures into a measured property layout.

## First main-floor geometry draft

`output/house-main-floor-draft.sh3d` contains editable main-floor geometry built after Jeremy confirmed the layout. It includes 48 wall segments, 20 named floor zones, 23 nominal door-opening placeholders, and 27 window/transom markers in the 2D plan. The zones include circulation and open-plan areas; this is not a claim that the house contains 20 enclosed rooms. Front and rear porch footprints and the stairwell are reference outlines.

The large central room is named Living room (plan FAMILY). The separate front room is named Front room (plan LIVING). The current ceiling descriptions are stored with the relevant room objects.

The 22 connected exterior wall segments use 5.5-inch stud depth for the confirmed 2x6 framing. Their outer faces preserve the blueprint's printed outside dimension datums as an explicit modeling convention. Interior wall cores were traced from the PDF vector coordinates. Finished wall layers and actual interior framing remain unconfirmed, so this is not a finished-surface or clear-room-dimension survey.

Walls currently use a 9-foot body height from the plan's room labels to make the layout reviewable in 3D. This does not establish the actual top profile of any vaulted, tray, or clipped ceiling. Ceilings are hidden. Garage and porch slab offsets, the basement, stairs, roofs, fixtures, and the outdoor/site model remain pending.

Door placeholders use the schedule's nominal sizes and plan opening locations. They show openings rather than final door leaves, trim, and swing details. The window and upper-transom markers carry nominal sizes but remain 2D only until sill/header elevations and stacked-unit relationships are checked. They do not cut openings in the 3D walls yet. W10 appears in the schedule but was not identified in the main-floor drawing; it has not been silently inserted.

The new file was reopened through Sweet Home 3D's native reader. Its exterior wall loop is connected, its outer bounds agree with the printed 80-foot-2-inch by 64-foot-6-inch extents, and each exterior segment retains the specified framing depth. Door plan bounds were explicitly synchronized with their model dimensions after a rendered inspection exposed stale bounds inherited from the reference asset. These checks establish draft file/geometry consistency, not a complete or field-verified property model.

`output/house-main-floor-plan.png` and `.svg` are rendered by Sweet Home 3D's native plan component. The calibrated blueprint background is embedded in the model but hidden for the clean plan view; it can be shown for comparison. Display colors are neutral review aids, not claims about installed finishes.

`output/house-main-floor-3d.png` is an offscreen render from Sweet Home 3D's native 3D view, inspected for the saved model's wall and doorway geometry. The separate photorealistic renderer overexposed the scene, so the delivered review image uses the native 3D view. Rendering success does not verify physical dimensions or complete the missing construction details.

## Combined property working file

`output/property-combined-working.sh3d` retains the original house, basement, roofs, outdoor structures, pool, kitchen, paths, landscape objects and furniture. It adds three provisional basement floor surfaces where the source model showed grass through rooms. These surfaces follow the existing model's wall outlines and leave a stair notch; they do not establish field dimensions, room identities, floor finishes, or final stair construction.

The file also includes the plan-derived main-floor draft on a hidden level named `CHECK - Blueprint main floor`. It is an alternative at the existing main-floor elevation, not another physical story. It is translated to the original exterior wall minimum without rotation or rescaling. This is provisional registration for comparison. The visible original house still has its approximate dimensions and wall thicknesses. The comparison draft has NOT been substituted into the original house, roof, or foundation. When comparing it in 3D, hide the original main floor to avoid drawing both alternatives together.

The source model includes rear enclosed/windowed areas whose relationship to the blueprint requires reconciliation. Do not silently transfer their walls into the blueprint reconstruction. Jeremy's explicit confirmation that the main-floor layout matches the blueprint remains the primary instruction.

This combined file was written using a project-local Sweet Home 3D 7.4 library downloaded from the official SourceForge project, retaining format version 7400. The installed application was not changed. All original object IDs and geometry fields were retained, and all 136 distinct original content payload hashes occur in the combined file. The native reader reopened the saved file. It contains 16 levels, 216 walls, 60 room/floor surfaces, and 289 top-level furniture objects/groups. These totals include the hidden alternative and outdoor surfaces; they are not counts of physical stories or enclosed rooms.

`output/property-overview.png`, `output/basement-and-pool-plan.png`, and `output/basement-and-pool-3d.png` are native previews of the saved combined file. The blueprint comparison is hidden in these images. The basement 3D image hides higher levels to expose the lower floor and outdoor layout. Original colors and materials are retained as reference, not verified finishes. This remains an incomplete working model, not a surveyed or fully reconstructed property.

## Site address and internet elevation data

Address recovered from the existing farm-insurance work: **14995 Bluff Springs Rd, Hopkinsville, KY 42240**, reported **27.5 acres**. It appears in `C:/Users/jeremypogue/Documents/InsuranceShuffle/insurance-shopping-review.md` and `farm-quote-request.md`. Do not ask Jeremy to repeat the address or acreage. A live point-address geocoder and spring 2024 aerial imagery place the house at approximately -87.31451345, 37.00691758. This is not a surveyed control point. The earlier insurance record also identifies a completed 60-by-80-foot steel building; its placement and detailed layout remain to be reconciled with the site model.

On September 28, 2026, retrieved KyFromAbove 2019–2020 bare-earth terrain at 2-foot cell spacing, 3,024,716 Phase 2 LiDAR points, and spring 2024 aerial imagery. The downloaded 2,800-by-2,800-foot study area includes neighboring land and has no verified parcel boundary. The state catalog and tile index did not show newer Phase 3 terrain for the house location. See `output/elevation/ELEVATION_FINDINGS.md`, `output/elevation/site-elevation-review.png`, and the source files under `sources/elevation/`.

Public terrain data reduce the need to measure broad slopes manually. They do not establish current floor/pool/retaining-wall elevations or post-2020 grading. The raw LiDAR's 2024 file-creation dates are not verified acquisition dates. Terrain integration was subsequently performed in the new file described below.

## Terrain integrated into Sweet Home 3D

`output/property-with-terrain.sh3d` is the latest combined working model. It adds actual sloped 3D ground, embedded 2024 aerial texture, and 215 native elevated contour polylines (5-foot site contours and 2-foot detail near the house). The source terrain grid is 2 feet; the embedded mesh uses 2-foot spacing near the buildings and 8-foot spacing elsewhere, with 251,001 vertices and 500,000 triangles. No vertical exaggeration is applied.

Registration is a rigid rotation/translation of geographic terrain into the existing local model coordinates, derived from four manually identified roof eave corners. The source model is not resized. Control residuals are approximately 1.53 to 2.62 feet, not survey accuracy. The pool was independently inspected in the registration overlay and falls close to its aerial outline. Full matrix, translation, controls, datum and adjustment statistics are in `output/elevation/integration/terrain-registration.json`; the visual overlay is `registration-check.png` in that directory.

The provisional original model zero is 557 feet NAVD88, placing its main floor at approximately 566 feet. LiDAR at the modeled garage approach is approximately 565.71 feet. This is a provisional floor reference, not an observed floor height. The new global model zero is 450 feet NAVD88. Every existing level was shifted upward by 3261.3665 cm so the entire terrain remains above the application's default ground. Relative floor/roof/object elevations and all prior physical geometry were retained.

Terrain under basement, main-floor, pool/deck, and foundation/path room footprints is fitted to 0.18 feet below their existing floors, with a one-foot support margin and a five-foot transition. These local adjustments are explicitly provisional, can differ from raw LiDAR by up to about 9.91 feet beneath the house, and are not evidence of current grading. Broad terrain beyond that area remains the source data. Contours follow the displayed terrain and omit the floor footprints. Six original flat landscape room surfaces were hidden, but their outlines and all associated original objects remain. Original 2-foot GeoTIFF and other elevation sources are unchanged.

The file contains 18 levels, 216 walls, 60 room/floor surfaces and 290 top-level furniture objects/groups, including the terrain mesh. The blueprint comparison remains hidden and is not yet substituted into the visible original house. The study area includes neighboring land and is not parcel-clipped. Buildings visible only in the aerial are not reconstructed 3D buildings.

The file was reopened through Sweet Home 3D 7.4. Native render previews are `output/property-with-terrain.png` and `output/property-terrain-wide.png`. `tools/verify_terrain_integration.py` checks original object IDs, dimensions, relative elevations, all previous asset payloads, embedded terrain/MTL/aerial, correct native contour heights, hidden blueprint comparison and unchanged user originals. Result: `output/terrain-validation.json`. User-facing details: `output/TERRAIN_MODEL_NOTES.md`.

Implementation note for future updates: in this version, `Polyline.setVisibleIn3D(true)` must precede `setElevation`, or the elevation becomes zero. `HomePieceOfFurniture.setBackFaceShown(true)` displays the back faces instead of the top surface; terrain must use false with the present OBJ winding. Native terrain rendering is available through `tools/RenderTerrain.java`, using the 7.4 runtime before the installed 7.2 libraries in the classpath. `tools/build_registered_terrain.py` and `tools/IntegrateTerrain.java` reproduce the integration from the preserved combined model.

## Barn, shed and storage references — September 28, 2026

Latest model: `output/property-site-planning.sh3d`. Jeremy identified Bing as the more recent imagery, selected `C:/Users/jeremypogue/Documents/building-designs/building-v8.sh3d` as the barn starting layout, and confirmed **roofed hay storage 25×50 ft and roofed bedding storage 30×40 ft southeast of the barn, next to each other**. Do not ask again for those dimensions or whether they are roofed. Exact storage placement, spacing, orientation and heights remain unknown; current orange native plan footprints are explicitly provisional layout positions.

Source research found useful building files in `Documents/building-designs` and `Documents/VA Appraisal Sept 2025`. The latter improvement CSV establishes a 20×32-foot original shed (February 2018) and two 14×30-foot lean-to garage additions (February 2024), giving a 48×32-foot maximum envelope. It conflicts with the older appraisal's 35×32 detached-garage sketch; the improvement dimensions fit the aerial. Original shed roof LiDAR samples support approximate eaves at 574 and ridge at 575.85 feet NAVD88. Current model floor 564.6 and lean-to roof pitch/door dimensions are provisional. Shed openings face southwest toward the parking area.

The barn contract describes a 30×80×14-foot center plus two 15×80×10-foot lean-tos; the framing photograph confirms this roof arrangement. The selected v8 model was rigidly registered against Bing and retains native dimensions, including its approximately 80.51×60.11-foot wall center-line envelope rather than being silently resized to nominal 80×60. Selected 38 walls, 8 rooms and 99 furniture objects/groups were copied; unrelated buildings/landscaping and conceptual exterior additions were excluded. A supporting floor reference fills uncovered floor regions. Barn floor elevation is provisionally 566 feet. Interior layout is the user's authorized starting reference, not yet field-verified.

The updated terrain uses 614,880 triangles and 308,550 vertices with 224 contour lines. Bing/Vexcel imagery covers the building vicinity; acquisition date is unknown. Observed public tiles, georeferenced rasters and provenance are in `sources/site-planning`. Spring 2024 state imagery remains outside the Bing coverage. Terrain still represents 2019–2020 data plus provisional building pads. Later excavation/grading has not been derived from the newer picture. Two editable 2D pond shoreline outlines were added; depths and current water elevations remain unknown.

The June 2024 appraisal identifies parcel 187-00 00 023.00, deed book/page 659/499 and 27.59 acres, but no survey. The 2,800-foot-square model study area remains unclipped and includes neighboring property. Do not infer the property boundary from it. Paddock count, riding-ring dimensions/use and fence/gate retention requirements have been asked asynchronously but were not answered yet. No speculative paddock fences, ring or property boundary were inserted; a named planning level is provided.

Build tools: `prepare_site_layout.py`, `build_registered_terrain.py --site`, `IntegrateSiteBuildings.java`, `render_site_review.py`, and `verify_site_buildings.py`. Final notes and previews are in `output/SITE_MODEL_NOTES.md`. Native save/reopen, geometry/asset preservation, both confirmed storage dimensions, and native render inspection establish a usable working file. The whole-property as-built model remains incomplete, including the earlier house blueprint/ceiling work.

Jeremy subsequently supplied an unmarked Bing aerial screenshot, preserved byte-for-byte as `sources/site-planning/user-bing-reference-2026-09-28.png`. Feature registration against the previously acquired Bing aerial found 705 consistent matches with a median residual of 0.237 image pixels, confirming the same imagery. This is image registration only, not model/survey accuracy. The screenshot provides no new storage markers or elevation information; no building positions were changed from it. Evidence: `output/site-assets/user-aerial-registration-check.json`.

## Ground photo of barn and hay storage

Jeremy supplied `C:/Users/jeremypogue/Downloads/20260507_060628.jpg` and explicitly identified **barn on the left, hay storage on the right**. Preserved exact copy: `sources/site-planning/barn-and-hay-2026-05-07.jpg`; evidence record: `sources/site-planning/barn-and-hay-photo-evidence.json`. EXIF date is May 7, 2026, 06:06:28. The image shows a tall gabled open-front section, lower roof sections, light metal cladding, gravel access, nearby fence/solar array, and barn timber porch/exterior finish details. The lower far-right structure has NOT been positively identified as bedding storage.

A clarification is pending: does the confirmed 25×50-foot hay dimension refer only to the tall center bay or include lower side sections, and is the far-right low roof the 30×40-foot bedding building? Do not silently decide either. Heights and exact placement remain unresolved. Phone GPS locates the camera approximately, not building corners. Exploratory camera fitting using the approximate native barn window positions was inconsistent; no modeled positions were changed from it. An initial commentary suggestion that the placeholder was too close was explicitly qualified as an estimate. The current delivered SH3D file is unchanged by this photo pending dimensional interpretation.

## Construction archive and barn finish revision

Latest model: `output/property-photo-refined.sh3d`. Jeremy supplied `C:/Users/jeremypogue/Downloads/Three Oaks-1-001.zip` as actual barn construction imagery. The archive contains 356 images and 7 videos, safely extracted under `sources/construction-photos/Three Oaks`. It also includes older design renderings and map screenshots, which are not as-built evidence. `output/construction-photo-review/inventory.json` preserves original names, image EXIF dates/GPS where available, sizes and SHA-256 hashes. All 12 image contact sheets were reviewed; selected originals were inspected at larger size. Nine frames from each video were sampled; audio and intervening frames were not reviewed. Searchable owner-facing index: `output/construction-photo-review/index.html`.

The later photos establish red lounge/tack walls, a brown mottled floor, white vaulted ceilings with timber accents, glossy blue workshop flooring, light metal workshop wall panels, wood-lined stable areas and black stall grilles. The new native revision applies representative wall/floor/roof finishes and black materials on the two existing stall objects. Two barn walls were divided at existing room boundaries for finish zoning without changing their overall extent, thickness or height. Furniture, room footprints, house and terrain geometry remain unchanged. No new porch, ceiling, stall or storage geometry was inferred from photos. Colors and catalog wood textures are approximations, not exact material matches.

Photos 228–244 and 282 document the built timber gable entrance porch and side awnings; it should no longer be treated as merely conceptual. Its actual dimensions and complete shape are not established by the older source porch object, so it remains pending geometry reconciliation. Photos 191/193 show stall fronts on both sides of the aisle. A focused question is pending: **how many current horse stalls, excluding the wash bay?** Do not assert a count from the generic v8 stall objects. The archive also contains `property_lines.png`, an owner-supplied blue boundary reference with unverified source/date/survey accuracy; not yet inserted into the site model.

Native save/reopen passed. `output/construction-photo-review/model-validation.json` records checks of 1,020 retained objects/levels, two continuous wall subdivisions, all 584 non-barn physical objects and all 136 original house asset payloads. Source-file hashes remain unchanged; embedded content references and ZIP checks pass. Model contains 29 levels, 268 walls, 72 rooms and 396 top-level furniture/groups/lights. Native interior/exterior previews were inspected. These checks verify this file revision, not physical as-built completeness. Photo-specific changes and remaining work are documented in `model-changes.tsv` and `REVIEW_NOTES.md` in the same review folder.

Implementation: `RefineBarnFromPhotos.java` builds from the prior site model and v8 source; `verify_photo_revision.py` checks the bounded scope. Explicitly preserve the terrain's `modelCenteredAtOrigin=false` export flag before saving; this recorder normalizes it on read. Do not apply the old whole-barn rigid-transform test unchanged to subdivided wall segments.

## House construction album — initial review

Jeremy supplied https://photos.app.goo.gl/eC6Qt98dL7xqvNmcA. Public album title is House Pictures, with visible header February 9, 2010–April 29, 2014. Initial review preserved 107 browser previews under `sources/house-construction-photos`; the count includes duplicate photo resolutions and video thumbnails, not 107 unique photos or a complete album. `inventory.json` stores source URLs, image dimensions and SHA-256 hashes. Five contact sheets were inspected and selected photos reviewed in larger browser/local views. Videos were not reviewed. Google Photos Download all did not yield a confirmed local archive; do not claim original files or the complete album were downloaded.

Review index and exact source photo links: `output/house-construction-review/index.html` and `REVIEW_NOTES.md`. Preview 070 clearly shows Superior Walls branding on insulated foundation panels; exact system/product/thickness remain unknown. Previews 055 and 058–059 show the finished living-room vault and adjacent dining tray. Previews 014–040 document historical basement work, useful for beam/column/floor framing but superseded by the user's current remodeled layout. Preview 098 shows unfinished roof framing, including temporary ladder/bracing; no measured ceiling height or permanent ceiling beam inferred. Previews 105–107 show side/front gables, projecting entry gable, siding and trim.

No SH3D changes were made in this album-review step. Latest model remains `output/property-photo-refined.sh3d`; replacing the visible approximate house with the blueprint-derived main floor and reconstructing ceilings/roof/foundation remains unfinished. Do not silently infer ceiling heights or change current finishes from historic photographs. `tools/import_house_album_assets.py` preserves supported browser asset bundles and creates the local index. `tools/index_construction_photos.py` now accepts archive/destination/output/title arguments for a future confirmed original archive.

## Finished pool/pavilion photo and bounded finish revision

Latest model: `output/property-pool-photo-refined.sh3d`. Jeremy supplied `C:/Users/jeremypogue/Downloads/20260623_204242.jpg` as the finished pool/pavilion area. Exact copy: `sources/site-planning/pool-pavilion-finished-2026-06-23.jpg`; SHA-256 and EXIF in `pool-pavilion-photo-evidence.json`. The 4000×1848 image records June 23, 2026, 20:42:42. Visible details include solid shingled timber pavilion roofs with gables/curved braces, dark stone post bases, light paving, raised spillover spa, lounge and outdoor kitchen/bar, privacy fence, water jets and lighting. Do not treat night-image colors as calibrated daytime finishes or infer exact geometry from perspective.

This revision changes representative finishes on eight existing objects (two water surfaces, three pavilion framing objects, three fence walls), and adds the stored/default camera `Pool - finished photo comparison`. The source model's violet water becomes blue, pavilion timber muted weathered wood, and fence muted brown. The spa room is labeled `Spa - surface elevation unresolved`. Existing paving/spa-wall textures and every physical object's geometry remain unchanged. No solid pavilion roofs, curved braces, stone bases, raised water surface/spillway, jets or additional furniture were reconstructed. The open pergola framing is still visibly inconsistent with the finished photograph. Pool water outline from the existing model is approximately 16.28×34.88 feet, NOT a field measurement. A focused question asks for actual inside-water pool width/length and spa dimensions; no answer yet at this record.

`output/pool-photo-review/REVIEW_NOTES.md` and `model-changes.tsv` document scope. Native save/reopen succeeded; `model-validation.json` checks geometry/visibility of 1,145 objects/levels, 1,137 objects outside the finish edits, all 408 prior asset payloads, embedded references, ZIP CRC, unchanged user source files and matching photo-copy hash. These are file/scope checks, not as-built completion. `tools/RefinePoolFromPhoto.java` builds the revision from the previous barn finish file. Original models and previous revisions remain available.


## Photo geometry reconstruction — September 29, 2026

Jeremy correctly pointed out that the photo uploads had not produced corresponding geometry. Current file is `output/property-photo-rebuilt.sh3d`, built from the prior pool finish revision. It adds 26 mesh components: nine pavilion roof/frame/base pieces, spa shell and elevated water/spillway, pool coping, three detailed fences, lounge seating, four continuous barn roof panels, roof step closure strips, entrance/awning roofs and timber, lower barn siding, and two roofed storage studies. Three original pergolas and six old barn roof objects are hidden; seven original fence/spa walls are retained on a hidden archive level, and the obsolete low spa floor is hidden. Twelve native upper barn wall tops are clipped beneath the documented replacement roof; previous heights are recorded in object properties and the change log. Plan coordinates are unchanged.

The native file contains 33 levels, 268 walls, 72 rooms/floor surfaces and 422 top-level furniture objects. Twenty-six embedded new models load successfully with the native ModelManager. The initial generated OBJ files lacked final line terminators, causing red loader boxes even though save/reopen passed; this is corrected and `VerifyPhotoModels.java` checks the actual model loader. Main barn roofs use a continuous folded surface to avoid overlap between thin separate rib meshes and the roof plane. RenderTerrain now preloads new components and fails if their models cannot load.

Source/size/uncertainty metadata travels with each component and in `output/photo-geometry-assets/components.json`. Current user notes and native views are in the same folder. Original files and all 408 prior asset payloads remain intact. Validation checks 1,145 prior objects, including 1,116 unaffected objects and the explicit upper-wall height allowance. This is visible geometry progress, not full as-built completion: exact pavilion/porch dimensions, spa levels, current stalls/openings, house blueprint/ceilings/roofs, storage geometry/positions, modern grading, survey boundary and equestrian layout still need work. Do not characterize the storage size studies as exact reconstructions of the photographed structures.

## Solar sections — September 29, 2026

Jeremy confirmed two sections of 42 panels. `Documents/Solar 2/contracts/Zosma M Pro TS-BG72(545-565).pdf` (version 20250619, rendered page 2) establishes module dimensions 2278 x 1134 x 30 mm. The order's three 31-packs establish purchased quantity only. Photographs `20260423_171724.jpg` and `20260507_060920.jpg` show three portrait rows, timber posts and steel framing; incomplete installation-stage photographs do not override the owner's current count.

Each array is a native movable group containing 42 individually editable modules and a representative support mesh. The 30-degree tilt, south-facing heading, two-foot low-edge clearance, 25-mm gaps, support sizes and starting locations east of the barn/north of storage are explicitly provisional. Geometry metadata and sources are in `output/solar-assets`. Terrain was not graded or replaced; initial array elevations use existing historic terrain. Moving an array over slopes requires manual elevation adjustment.

The exact owner-saved source was checkpointed as `output/checkpoints/property-before-solar-20260929-112306.sh3d`, SHA-256 `8fff83d8ab088f271bd20cfc62bcfe3013cd275d03755738e32ca41edb7ca2b3`. Native save/reopen and all 86 new module/support loads passed. Verification retains all 1,279 prior object/level records and 452 prior embedded payloads, including the moved proposed building and round pen present in the owner's source. Terrain export flag `modelCenteredAtOrigin=false` was restored without changing the terrain payload or dimensions. Both native combined-site renders were inspected and show the two arrays beside the existing buildings. This validates the model addition, not exact physical installation coordinates or full-property as-built completeness.

Tools: `build_solar_module.py`, `prepare_solar_arrays.py`, `AddSolarArrays.java`, and `verify_solar_addition.py`. Stored views: `SITE - solar and buildings` and `SOLAR - two 42-panel sections`. Do not rerun older site/proposed-building generators against the current file; they would reset owner placements or repeat prior transforms.

## Live whole-property 2D view — September 29, 2026

Jeremy requested one combined 2D view and explicitly chose **moving actual 3D objects** rather than a static overview. A project-specific Sweet Home 3D plugin is built and installed as `C:/Users/jeremypogue/AppData/Roaming/eTeks/Sweet Home 3D/plugins/WholeProperty2D-1.0.0.sh3p`; package and instructions are in `output/site-plan`. Source: `tools/site-plan-plugin/WholePropertyPlan.java`. Menu: **Tools > Whole property 2D**. It opens a separate live window tied to the open Home, its HomeController, and shared undo support. No property-file revision or flattening is needed.

Movable units are the entire barn (all BARN-prefixed levels, including retained hidden components), the entire shed, hay and bedding plus their matching reference annotations, the proposed building, training ring, and both solar sections. Individual native walls/rooms in the house/pool complex remain editable from the regular plan tabs. The combined view shows their overhead reference shapes. Movement and rotation preserve elevations/levels/dimensions; terrain remains fixed and moving across slopes may require a manual elevation adjustment.

The plugin uses native model projections for large furniture/buildings, native wall/room geometry, a 50-foot grid, optional contours/interior details, one-foot snapping, pan/zoom, five-degree rotation, shared undo/redo and normal Save. It operates on live document objects, including unsaved changes, not the earlier saved geometry used for testing. Native 7.2 plugin discovery and controller/undo binding passed. Tests cover actual mouse-event dragging updating the same Home used by the native 3D renderer, rigid building transforms, preserved heights, undo/redo, canceled drag and save/reopen of a disposable test copy.

The Windows computer-use skill was read, but `mcp__node_repl__js` failed on initialization twice (including one reset) with `failed to write kernel assets: The system cannot find the path specified. (os error 3)`. No Windows UI input was performed. Jeremy was asked to save, close all Sweet Home 3D windows, reopen the current model, and confirm restart so the installed plugin loads. Until that confirmation/real app observation, do not claim the plugin menu has been used successfully in the user's running app. Do not overwrite user changes or use `output/site-plan/verification-moved-copy.sh3d` as the working file.

Jeremy then confirmed **Saved and restarted**. The installed package SHA-256 is `34f22546d4a8eefba6e0b6092214c73e19a5f1236a7da1dd6d488ec62949cbb4`. Final tests also passed using the installed 7.2 libraries, with 47 mesh projections and no outline-loading failures. He was directed to Tools > Whole property 2D. Actual use of that menu in his running app has not been directly observed. The owner saved the current model during this work; future model edits must start from that latest file, not the earlier solar-generation input checkpoint.

## Whole-property photo review - October 8, 2026

Current model: `C:/Users/jeremypogue/Documents/Codex/2026-10-08/what-x20/outputs/property-reviewed-2026-10-08.sh3d`. Backup: `C:/Users/jeremypogue/Documents/Codex/2026-10-08/what-x20/outputs/property-before-review.sh3d`. Use the reviewed file, or Jeremy's newer saved edits, for subsequent work. The starting point was the live, unsaved `property-editable-buildings.sh3d` in Sweet Home 3D 7.9.303.0, captured through Save As before editing. It includes the owner's newer paddocks, yard surfaces, riding-area/stall buildings, storage canopy, and horse walker.

The review covered the house exterior, main floor and basement, barn exterior and interior, pool/pavilions, storage and newer buildings, solar, and overall site. Supplied house and construction photo contact sheets and selected full-resolution photographs informed the changes. Thirteen new components add vertical siding and white trim to four house gables, the dark boarded barn-porch gable face, three scalloped pool-fence sections, and light stone veneer on the raised spa. House siding colors are approximate matches to historical photos, not a verified current paint specification. Two obsolete comparison/archive levels and three superseded fence meshes are hidden but retained. Four review viewpoints are saved under 3D view > Go to point of view.

Native save/reopen and loading of all thirteen added models passed. The reviewed file was also opened and visually inspected in the installed Sweet Home 3D app. An object/asset comparison retained all 1,609 original IDs and all 603 original embedded asset payloads; no original dimensions, coordinates, elevations, terrain flags, or geometry changed. The only existing-object differences are finishes and visibility. Terrain remains off. Final counts are 288 walls, 83 rooms, 39 levels, and 638 top-level furniture objects. The smaller file size comes from compression, not removal of original content.

This remains an incomplete as-built model. Unresolved items include the house ceiling shapes/heights, exact porch dimensions, current barn partitions/stall count/openings, interpretation of the storage side wings, solar tilt/support details, grading, and survey boundaries. Preserve the owner's 84-module solar count and latest placements. Historical house/basement photographs do not supersede the owner's remodeled layout. The newer riding/stall buildings remain owner design geometry. Work records and render/audit tools are under `C:/Users/jeremypogue/Documents/Codex/2026-10-08/what-x20/work/property-review`; do not rerun older property generators against the latest model.

## Level cleanup - October 8, 2026

Validated cleanup copy: `C:/Users/jeremypogue/Documents/Codex/2026-10-08/what-x20/outputs/property-levels-cleaned-2026-10-08.sh3d`. It starts from the saved photo-reviewed model and reduces 39 levels to 30: six empty levels removed, two pairs of landscape levels combined at identical elevations, and storage reference annotations combined with the storage study level. The remaining names are shorter. Separate roofs, occupied floors, mezzanine structure, terrain and reference levels remain where their heights or visibility controls matter. Original names and assignments are retained in object properties.

All 1,587 non-level object IDs and all 629 embedded asset payloads are retained. Native room/wall mesh fingerprints match exactly for all 83 rooms and 288 walls. Furniture positions, dimensions, elevations, finishes, visibility, views and settings match the source. Native save/reopen, ZIP integrity and reference checks passed. WholeProperty2D grouping, roof filters, contour/pond filters and house-label membership match the prior model; keep the `main floor` and `gables` names and the `roofed` wording in `STORAGE - roofed studies` because the existing plugin uses these strings. Terrain remains off. The final pool render was inspected. An earlier 26-level draft had an identical saved-view image but was superseded to retain the plugin's level-based behavior.

The open `property-organized-2026-10-08.sh3d` acquired unsaved changes during this work. Those changes were not overwritten or discarded and may be newer than the validated cleanup copy. It already has the 30-level structure, but its storage level is named `STORAGE - studies`; the validated copy uses `STORAGE - roofed studies` to preserve the existing 2D roof-filter behavior. Before any further model work, inspect/save the owner's current document and preserve its newer edits. The `property-simplified-2026-10-08.sh3d` file is a superseded 26-level draft, not the preferred working copy. No installed plugin was changed.

Work records: `work/property-review/SimplifyLevels.java`, `audit_levels.py`, `level-cleanup.tsv`, `level-integrity-report.json` and `organized-pool.png` in the October 8 task directory. This cleanup verifies model organization and preservation, not physical as-built accuracy.
