# Property model with terrain

Open `property-with-terrain.sh3d`. This is a new file; Jeremy's original `house.sh3d` and the earlier combined model are unchanged.

The file contains sloped 3D ground from Kentucky's 2019–2020 LiDAR, with spring 2024 aerial imagery on the surface. Five-foot contours cover the surrounding site; two-foot contours provide more detail near the house. The 215 contour lines are editable Sweet Home 3D objects, with elevation labels in the plan.

Saved views include the house and pool, the house front, a wider house area, and the full terrain study area. The two `SITE` levels control the terrain and contours separately. Hiding the contours leaves the sloped ground and imagery visible.

The house was aligned to four roof corners visible in the aerial, without resizing the existing model. Those control points disagree by roughly 1.5–2.6 feet, reflecting manual image identification and the approximate original model. The pool's resulting position was also checked against the aerial.

The main-floor elevation is provisionally about 566 feet NAVD88, based on nearby driveway terrain. It is not a surveyed floor elevation. All earlier levels received the same vertical shift, preserving their relative heights. The new model's elevation zero represents 450 feet NAVD88, so that lower portions of the surrounding terrain remain above Sweet Home 3D's default ground plane.

Ground immediately beneath existing floor and deck outlines was fitted below those surfaces, with a one-foot support margin and a five-foot transition. These local adjustments are modeling assumptions, not measurements of current grading. Six old flat landscape surfaces were hidden; their outlines remain in the file. The original public elevation files remain unchanged under `sources/elevation`.

The terrain covers a 2,800-by-2,800-foot rectangle, including neighboring land. Its edge is not a property boundary. The aerial also shows buildings that have not yet been reconstructed as 3D objects. This update does not complete the remaining building interiors, ceiling profiles, blueprint reconciliation, or current site survey.

The saved file was reopened with Sweet Home 3D 7.4 and rendered with its native 3D view. Checks confirmed the embedded terrain and imagery, contour elevations, original object dimensions and relative heights, and retention of the earlier embedded assets. See `terrain-validation.json` for the file checks and `elevation/integration/terrain-registration.json` for the alignment and elevation assumptions.

Source: [KyFromAbove](https://kyfromabove.ky.gov/), Kentucky Division of Geographic Information. Terrain acquisition: 2019–2020; aerial: spring 2024. Later construction or grading may differ.
