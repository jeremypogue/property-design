# Solar additions - property model

Two movable sections of 42 Thornova TS-BG72(550) panels are prepared, totaling 84 installed panels as confirmed by Jeremy. The panel order quantity of 93 does not describe the installed count. Each physical module is 2278 x 1134 x 30 mm per the manufacturer datasheet.

Each section contains 42 editable native furniture panels and one representative timber/steel support mesh. Three portrait rows are visible in the supplied photos, so 14 columns are used per section. The 30-degree tilt, south-facing heading, 2-foot front clearance, 25-mm panel gaps, member sizes and initial location are provisional. No current grade or structural design is established.

The combined model is `../property-with-solar.sh3d`. Each section is named `SOLAR 1 - 42 panels - MOVE ME` or `SOLAR 2 - 42 panels - MOVE ME`. Select the group to move or rotate the entire section. Its individual panels remain editable inside the group. Moving across sloping ground requires adjusting elevation manually.

Jeremy saved `property-proposed-building.sh3d` on September 29, 2026 at 11:23:06 local. That exact file, including his moved proposed building, was preserved in `../checkpoints/property-before-solar-20260929-112306.sh3d` and used for this addition. Existing geometry and building placements are unchanged. The terrain's export flag was restored for its existing absolute-coordinate OBJ; terrain geometry and content are retained.

Native save/reopen, all panel/support mesh loads and group movement checks pass. The comparison checks preserve all 1,279 prior objects/levels and all 452 prior embedded asset payloads. See `model-validation.json` and `input-checkpoint.json`. The separate `two-sections-preview.sh3d` contains only the solar sections for asset verification; use the combined property file for planning.

The stored views `SITE - solar and buildings` and `SOLAR - two 42-panel sections` provide an overview and closer inspection. Neither the solar placement nor the broader property model is a completed field-verified as-built survey.
