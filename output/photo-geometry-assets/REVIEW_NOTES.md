# Photo geometry revision — September 29, 2026

**Subsequent owner edit:** Jeremy moved both storage buildings and rotated hay storage to their actual locations, saved in `../property-photo-rebuilt.sh3d` at 10:38:39 local. The saved positions/orientations are owner-confirmed and supersede the provisional locations described in this original review. Dimensions and model elevations are unchanged; ground fit at the new locations still needs checking. The old orange placement outlines/labels/dimensions were not moved with the shells and need alignment. The original previews and validation below describe the earlier generated version, not the later owner-edited file. A byte-identical owner-edit checkpoint and coordinate record are in `../checkpoints/property-user-storage-20260929-103839.sh3d` and `../user-adjustments/storage-placement-2026-09-29.json`. Future edits must start from the owner-edited model.

Open **`../property-photo-rebuilt.sh3d`** in Sweet Home 3D. The default camera faces the rebuilt pool area. Under **3D view > Go to point of view**, the three views beginning **PHOTO UPDATE** show the pool, barn entrance and wider barn/storage area.

The earlier photo revisions mostly changed finishes. This file adds 26 separate 3D components. They can be selected, moved, resized or hidden in Sweet Home 3D; timber, roof and base pieces are separate components. Their individual mesh faces are not native editable walls. Existing native house/barn walls, rooms, furnishings and site references remain available.

## What changed

- **Pool:** three connected solid shingled gable roofs replace the open pergolas. Added timber gables, posts, curved braces, stacked-stone post bases, raised spa water, coping and a spillway facing the pool. Rebuilt privacy fencing along the source fence lines and added representative lounge seating. Existing outdoor kitchen and paving remain.
- **Barn:** continuous ribbed metal roofs follow the documented center/side section arrangement and pitches. Added the built timber entrance gable, side awnings, posts/braces and dark lower front siding seen in the construction archive. Twelve upper walls were lowered only where they projected through the replacement roof; their plan positions remain. Their previous endpoint heights are recorded on the objects and in the change log. Interior arrangements remain the selected building-v8 starting layout.
- **Storage:** roofed, open-end size studies replace outline-only presentation. Hay footprint is 25 x 50 feet; bedding is 30 x 40 feet. The original dimensioned outlines remain. The mesh bounding-box dimensions include roof overhangs and the site's rotation, so do not read those bounds as building footprint dimensions.

## Accuracy limits

Pool and pavilion positions use Jeremy's existing model, which he described as close. The photograph establishes appearance and arrangement, not exact measurements. Pavilion heights/pitches, timber sections, post/base dimensions, coping and furniture are approximate. The spa shell retains the source footprint and approximately two-foot wall height; actual water and spillway levels remain unmeasured. The existing pool water outline is about 16.28 x 34.88 feet and has not been confirmed by measurement.

Barn roof pitches and nominal section heights come from the construction contract. The registered v8 footprint remains approximately 80.51 x 60.11 feet at wall center lines. Porch projections and framing sizes are estimates from photos; openings, stall count, roof vents, ceiling details and other inherited objects still need reconciliation.

Storage position, spacing, orientation, elevation, roof height/pitch and openings remain provisional. The hay photograph's lower wings and the identity of the far-right structure are unresolved. These two shells are size studies, not a claim that their complete shapes match the photo. Their supporting bases use the older terrain surface, not a survey of the new pads.

The house itself still uses the original approximate visible model. The hidden blueprint comparison has not yet replaced it; house roofs, vaulted/tray/clipped ceilings and foundation work are incomplete. Terrain remains derived from 2019–2020 data with provisional building supports. Modern grading and the surveyed property boundary remain unresolved. Paddocks and riding ring have not been laid out.

## Preservation and checks

Original house, barn and plan files are unchanged. Superseded pavilion/roof objects are hidden, and seven old pool fence/spa walls remain on a hidden archive level. The prior working file is preserved.

The native file was saved and reopened. Sweet Home 3D's model loader successfully loaded all 26 embedded replacement components; this was checked separately from ZIP/reference validation after correcting an OBJ line-termination issue. The file contains 33 levels, 268 walls, 72 room/floor surfaces and 422 top-level furniture objects/groups. Scope checks compare 1,145 prior objects/levels, verify 1,116 untouched objects, preserve all 408 prior asset payloads, and verify source hashes and the two user-confirmed storage footprints. Native previews are checked for visible geometry and placement; this does not establish field accuracy.

Files: `pool-rebuilt.png`, `barn-rebuilt.png`, `storage-rebuilt.png`, `components.json`, `model-changes.tsv`, `model-validation.json` and `native-mesh-validation.txt`.
