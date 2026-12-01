# Finished pool and pavilion reference

Jeremy supplied `20260623_204242.jpg` as the finished pool/pavilion area. The original is 4000×1848 pixels; EXIF records June 23, 2026, 20:42:42. A byte-for-byte copy and SHA-256 evidence record are preserved under `sources/site-planning`.

## What the photo establishes

- The timber pavilions have solid dark shingled roofs, exposed gable framing and curved timber braces. They are not open slatted pergolas.
- The visible posts have dark stacked-stone bases. The photo does not establish all hidden posts or the full roof junction geometry.
- The spa is raised beside the pool, with a spillway toward the pool. Its water level is above the main pool water.
- The surrounding deck and coping are light stone-like paving with multiple rectangular tile sizes. The exact product is not established from the photograph; the model's existing representative travertine texture is retained.
- Lounge seating is under the left covered area. The outdoor kitchen and bar seating are under the covered area toward the right.
- Wood privacy fencing, pool basketball equipment, a deck chair, water jets and lighting are visible. These observations do not establish a complete inventory or surveyed positions.

## Bounded model revision

`property-pool-photo-refined.sh3d` retains the preceding model's geometry and adds representative surface colors on eight existing objects: two water surfaces, three pavilion framing objects and three fence walls. Water changes from the source model's vivid violet to blue; the pavilion wood and privacy fence receive muted wood colors. Exact colors cannot be calibrated from this evening photograph. Existing paving and spa-wall textures are retained.

A stored camera named **Pool - finished photo comparison** opens a closer view. The spa surface is named **Spa - surface elevation unresolved** so its known unfinished state is visible in the object list.

The solid pavilion roofs, curved braces, stone column bases, spa spillway/water elevation, water jets and detailed current furniture have NOT been reconstructed by this finish revision. The visible open framing remains a mismatch with the finished photo. No positions or dimensions were inferred from the photo. The existing pool water rectangle is approximately 16.28×34.88 feet in the source model; this is a model measurement, not a verified physical measurement. The request for actual pool/spa dimensions is pending.

`model-changes.tsv` lists the eight touched objects. `model-validation.json` records native-file and preservation checks. Those checks establish the saved revision's scope, not a complete or measured as-built model. The preceding file and original `house.sh3d` are preserved.
