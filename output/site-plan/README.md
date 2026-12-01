# Whole property 2D

Installed Sweet Home 3D command: **Tools > Whole property 2D**.

Save your open work and restart Sweet Home 3D once to load the new command. Open the current property file, then choose the command. It opens a separate live overhead window connected to that exact open document, including unsaved edits. No flattened levels, duplicate buildings, or second model are created.

## Using the view

- Drag a supported building or solar section to move its actual model objects. The Move dropdown selects the same groups.
- Barn and shed moves include their walls, floors, roofs and furniture. Hay/bedding moves also carry their existing reference outlines, labels and dimensions. The proposed building, training ring and both solar groups move independently.
- The house/pool complex is shown as a reference; edit its walls and rooms using the regular plan tabs.
- Rotate buttons turn the selected group by five degrees. Undo/Redo share the main document's history. Escape cancels an unfinished drag.
- **Save model** or Ctrl+S uses Sweet Home 3D's normal save action on the current document. Ctrl+Z and Ctrl+Y use its normal undo and redo.
- Mouse wheel zooms. Drag empty space to pan. Fit buildings returns to the building area. The grid is 50 feet; movement snaps to one foot when enabled.
- Contours and interior details can be toggled. The overhead view projects different floors together; it is a site-planning view rather than a replacement for individual room plans.

Moving or rotating does not change elevations, level assignments, dimensions, or terrain. Adjust elevation separately when moving over slopes. No automatic grading or ground following is performed.

The view reads native wall/room outlines and projections of the embedded building meshes. While a mesh is loading, its bounding outline is shown. A failed mesh outline is explicitly reported in the status line; the model itself is unchanged. Original model dimensional uncertainties, provisional solar tilt/location, and historical terrain limitations still apply.

## Files and validation

- `WholeProperty2D-1.0.0.sh3p`: reusable plugin package, also installed in the user's Sweet Home 3D plugins folder.
- `whole-property-2d-preview.png`: native Swing rendering of the combined view.
- `live-drag-before-3d.png` / `live-drag-after-3d.png`: native 3D views from the same in-memory Home before and after an actual mouse-event drag in the new view.
- `verification-moved-copy.sh3d`: disposable test copy with the proposed building deliberately displaced. **Do not use this as your working property model.**
- `verification-log.txt` and `validation.json`: bounded test evidence.

Tests cover all eight movable entities, rigid move/rotation, height preservation, undo/redo, an actual canvas mouse-event drag, drag cancellation, native save/reopen, and plugin discovery through Sweet Home 3D 7.2's native PluginManager. The source property file was not edited by the tests. Jeremy confirmed saving and restarting Sweet Home 3D after installation. The desktop-control runtime could not initialize, so use of the menu command in that running instance has not been directly observed.
