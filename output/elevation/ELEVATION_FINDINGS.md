# Property elevation data retrieved

Property: 14995 Bluff Springs Rd, Hopkinsville, KY 42240. The address and reported 27.5-acre size were recovered from the existing farm-insurance project and checked against a current address geocoder. The geocoded point matches the house area in the 2024 aerial imagery. It is not a surveyed control point.

## What is available

- **Bare-earth elevation grid:** KyFromAbove Phase 2, state tiles labeled 2020, with 2-foot horizontal cell spacing. Four source tiles cover the downloaded vicinity: N166E137, N166E138, N167E137 and N167E138.
- **Raw LiDAR:** 3,024,716 points clipped from the same four Phase 2 tile areas. Ground and non-ground returns are retained. Buildings and vegetation are not separately classified in these files, so roof interpretation requires spatial inspection rather than simply selecting a building class.
- **Aerial imagery:** spring 2024 Phase 3 imagery. The native product has 3-inch pixels; the saved study-area mosaic is reduced to 1-foot pixels for reference use. Source URLs are retained for full-resolution retrieval.
- **Derived review outputs:** a terrain/aerial review image, 5-foot contour lines in GeoJSON, and a terrain OBJ preview with an 8-foot mesh spacing. The native 2-foot terrain grid remains available separately.

The state tile index has no Phase 3 DEM entry for the house tile. A spatial search of the state catalog returned Phase 1 and Phase 2 elevation and Phase 3 imagery, but no Phase 3 elevation in the searched vicinity. A USGS spatial search also found the KY_FluorsparDistrict_2019 project and an older NRCS dataset, rather than a newer local acquisition. This describes the sources checked, not a guarantee that no other survey exists.

## Dates, units and accuracy

The state DEM catalog gives a 2019–2020 acquisition interval. USGS project metadata for the covering Fluorspar project records December 5, 2019 through February 8, 2020. Treat this as a 2019–2020 terrain snapshot. The 2024 dates on the state COPC files are file creation/catalog dates and have not been established as flight dates.

The USGS project's stated vertical accuracy class is **10 cm RMSEz**, roughly 4 inches. That is a project accuracy specification, not a guaranteed maximum error at every point on this property. A property-specific independent survey check has not been performed. The two-foot grid spacing is horizontal resolution and must not be confused with vertical accuracy.

The downloaded state rasters use Kentucky Single Zone coordinates, EPSG:3089, in US survey feet. The state LiDAR's embedded vertical reference is NAVD88 with GEOID12B, also in US survey feet. The USGS delivery metadata uses meters; those units must not be silently assigned to the state files.

State COPC headers mark GPS times as week time even though the stored values exceed a week. The raw values were retained in the clipped LAZ files; an exact flight date was not inferred from that inconsistent flag. Source DEM and project metadata supply the collection interval instead. The statewide generic LAS metadata also describes a different 2019 effort, so it was not used to assign local survey accuracy or collection dates.

## Extent and limitations

The downloaded area is **2,800 × 2,800 feet around the address point**, including neighboring land. It is not clipped to a verified parcel boundary. Its terrain spans approximately 460–585 feet NAVD88; these are **study-area values, not claimed property minimum and maximum elevations**. Property-wide statistics await an authoritative parcel polygon or survey.

The bare-earth raster removes roofs and vegetation and interpolates ground beneath buildings. It does not provide finished-floor elevations, basement ceilings, individual stair rises, pool depth/coping, exact retaining-wall tops, or changes made after acquisition. The 2024 photo and 2020 terrain are different dates; new structures and grading must be reconciled before they are used together as current conditions.

The terrain has now been registered and integrated into `../property-with-terrain.sh3d`, a new copy of the combined model. That file contains an embedded aerial-textured terrain mesh and native contour lines. Its registration, provisional floor datum and local pad adjustments are documented in `../TERRAIN_MODEL_NOTES.md` and `integration/terrain-registration.json`.

The earlier standalone OBJ preview below remains a geographic reference: it uses meters, X east, Y up, Z south, with horizontal origin at state-plane (4464416, 3529932) feet and Y=0 at 500 feet NAVD88. It is different from the registered mesh embedded in the new Sweet Home 3D file. Do not import the standalone preview using centimeters or assume its origin is the current house-model origin.

## Files

- `site-elevation-review.png`: terrain and aerial review.
- `site-contours-5ft.geojson`: derived 5-foot contour lines in longitude/latitude, with elevations in feet NAVD88.
- `site-terrain-preview.obj`: terrain surface preview; 8-foot sampling for manageable size.
- `elevation-manifest.json`: coordinate reference, extent, dates, file sizes and checksums.
- `../../sources/elevation/site-terrain-2020-2ft.tif`: full-resolution clipped bare-earth terrain.
- `../../sources/elevation/site-aerial-2024-1ft.tif`: georeferenced aerial reference.
- `../../sources/elevation/site-*_LAS_Phase2.laz`: four LiDAR subsets.
- Catalog responses, source metadata, and the ground-point consistency check are saved alongside the source files.

## Checks performed

The terrain contains no missing or nonfinite cells within the study rectangle. Terrain and aerial mosaic bounds match exactly. The four LiDAR subsets contain the reported 3,024,716 points. A systematic sample of 8,691 ground-class returns differs from the corresponding DEM cells by a median absolute 0.027 feet and a 95th-percentile absolute 0.147 feet. This is an internal consistency check between related data products, not independent evidence of survey accuracy. The review image was rendered and visually inspected.

## Sources

- [Kentucky's official imagery and elevation program](https://kyfromabove.ky.gov/)
- [KyFromAbove public data catalog and product descriptions](https://registry.opendata.aws/kyfromabove/)
- [State DEM tile index](https://services3.arcgis.com/ghsX9CKghMvyYjBU/arcgis/rest/services/Ky_DEM_Tile_Index_WM_gdb/FeatureServer/0)
- [State spatial data catalog](https://spved5ihrl.execute-api.us-west-2.amazonaws.com/)
- [USGS local LiDAR inventory record](https://www.sciencebase.gov/catalog/item/615becd4d34e7b019241b920)
- [USGS project DEM metadata, including acquisition dates and accuracy class](https://prd-tnm.s3.amazonaws.com/StagedProducts/Elevation/metadata/KY_FluorsparDistrict_2019_D19/KY_FluorsparDistrict_2019/reports/vendor_provided_xml/KY_Fluorspar_35832_Block1_DEM.xml)

KyFromAbove on AWS was accessed on September 28, 2026. Data attribution: Kentucky Division of Geographic Information / KyFromAbove program partners; USGS for the corroborating project records.
