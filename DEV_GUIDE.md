# Poppy Play Time mod – developer guide (Forge 1.20.1, mod id `poppyplaytime`)

One entity class (`PoppyMob`) serves every creature; a creature is a `CreatureDef` (stats + part tree + attack list). Models are trees of spheres, spline tubes, surface patches, emblems and boxes; the client bakes them into shaded, furry meshes at startup (see "Rendering and motion").

## Add a creature
1. In your batch file `creature/BatchX.java` (`static List<CreatureDef> all()`), build defs with `CreatureDef.of(id, "English name", "日本語名")`. See `HuggyWuggy.java` for the reference pattern.
2. `Creatures.java` already lists every Batch class – do NOT edit shared files (Creatures, Atk, Anim, Pose, PoppyMob, ...). Put helpers inside your own files. If you truly need an engine change, describe it in your final report instead.
3. Run `./gradlew --no-daemon -q compileJava`, then `./gradlew --no-daemon -q runData` (writes `src/generated/resources`, commit it), then `./gradlew --no-daemon -q runGameTestServer` (smoke test: every creature forces each of its attacks; must end `All 1 required tests passed`).

## Model DSL (pixels, 16px = 1 block, entity origin = feet centre, +y up, front = -z, +x = entity's right)
`.part(name, parentName|null, pivotX,pivotY,pivotZ, w,h,d, cubeCentreX,cubeCentreY,cubeCentreZ, 0xRRGGBB)` – pivot is relative to the parent pivot; the box is centred at pivot+offset. Modifiers apply to the LAST part: `.glow()` (fullbright), `.walk(amp, phase)` (walk-cycle swing about x), `.sway(amp, speed, phase, axis)` (idle). Use many small boxes for detail (eyes, teeth, stitches, buttons, fur tufts, horns…) – detail and silhouette matter. Size: `.size(w,h)` = hitbox in blocks (match the model height/16).
Animator names (standard rig): `head, body, armL, armR, legL, legR, jaw, tail`; extra limbs must start with `arm`+`L`/`R` (e.g. `armL2`, `armR_upper`) or `leg`+`L`/`R` to be driven by built-in attack poses; any other node (tentacles, ears, antennae…) can move via `.sway`/`.walk` or your own AnimHook. Rotation: positive rotX swings a hanging limb forward/raises it; body rotX negative = lean forward; rotZ on armR positive = outward; ry positive turns toward -x (entity's left).

## Attacks
Built-in `Atk` kinds (`.atk(kind, dmg, reach, minRange, cooldownTicks[, n, s])`): SWIPE (arc), GRAB (n=hold ticks; lifts + squeezes + throws), POUNCE (leap), SLAM (overhead smash, radius=reach), STOMP, BITE (pull-in), SPIN (n/a), SCREAM (cone debuff), GAS (red cloud; n>0 adds poison), WHIP (long line hit that hooks target; arm stretches), SHOOT (projectile; n=0xRRGGBB colour, s=style ""|slow|poison|blind|fire), CHARGE (dash), CLAP (stun), SUMMON (n=count, s=creature id).
Each built-in has a hand-made windup→strike→recover choreography (`client/Anim.java`). **Do not rely on defaults for signature attacks**: override with `.anim((p,e,w,s,r,age)->{ ... })` right after `.atk(...)`, or create a fully custom attack with `.custom(dmg,reach,minRange,cd, wind,strike,rec, (mob,spec,t)->{server effect}, animHook)`. In hooks use `p.rot(name, A..., B..., w,s,r)` (A = windup pose, B = strike pose; blends back in recovery), `p.pos`, `p.scl`, or edit `p.g(name)` arrays directly ([0..2] rot, [3..5] offset px, [6..8] scale). Server helpers: `entity.Fx` (foes, arc, line, hit), `PoppyBolt`, `AreaEffectCloud`, particles via `ServerLevel.sendParticles`.
Every creature must have ≥1 close-range attack (reach ≤ ~4) and a distinct, recognisable attack set taken from canon (games, wiki, trailers) plus fan/original ideas (e.g. Haggy Waggy's arm sweep). Attack animations must be choreographed to the character (anticipation, follow-through, body weight shift), not just a generic swing.

## Hostility (already automatic)
All `PoppyMob`s attack players and every non-Poppy living mob; every vanilla/modded mob attacks or flees from Poppy mobs. Poppy mobs never fight each other.

## Balance guide
Small toy: hp 20-40 dmg 3-5; mid: hp 60-120 dmg 6-9; boss: hp 300-1000 dmg 10-16 `.boss()`. `.spawn(weight)` for natural overworld spawn (1-3 rare; 0 = eggs/summon only).

## Canon pipeline (models)
- `creature/Batch*.java` + `HuggyWuggy.java` hold names, stats and attacks. `Creatures.add` runs `Canon.apply(def)`: canon height (`SIZE`) and stats (`balance`), the model from `Sculpt.MAP`, idle sway (`alive`), attack hooks retargeted to the new limbs (`retarget`), final attack sets (`Canon3`, `Canon7`), then `check` (duplicate or undefined parts throw). **Every creature needs a sculpt.**
- Sculpts: `Sculpt` (Huggy family), `SculptCritters` (Smiling/Nightmare Critters), `SculptStars` (long legs, CatNap, Boxy, Bunzo, PJ, Poppy, Prototype, Delight, Doey, Yarnaby), `SculptToys` (Piano, Lily, Harley, Candy, CatBee, Bron, Boogie, Glowby, Outimals). Matched against the official wiki render where one exists (`HANDOFF.md` lists the ones without).
- `S` is the sculpting kit: `new S(def, total)` = model units for the full height, then `.m(material)`, `.ball`, `.tube` (rows x,y,z,radius), `.skin` (thin patch that follows the parent's surface: mouths, bellies, spots), `.on` (place a part on the parent's surface: eyes), `.prism` (emblem from an x,y outline), `.teeth`, `.cord`, `.lathe` (skirts, hats); `#` in a name builds an L/R pair. Shapes live in `Shapes`.
- Part fields: `mat` (0 plain, 1 fur, 2 felt, 3 plastic, 4 metal, 5 shaggy fur, 6 yarn → tiles of `textures/entity/skin_atlas.png`), `fur` (strand length), `when` (1 = calm only, 2 = attacking only: open mouths), `detail` (skipped far away), `rx/ry/rz`, `scl`, `glow`. `def.coats` = fur colours picked per individual (Minis Huggies).
- Eyes named `eye*/iris/pupil/glint` + `L|R` close when blinking or hurt.

## Rendering and motion (client)
- `Rig` – baked once per creature on a background thread: meshes (`Mesh.ball/tube/patch/prism/roundBox`), contact shadows, joint overlap, and which parts are legs/arms/trailing parts. **Part names decide behaviour** (`leg#`, `shin#`, `foot#`, `arm#`, `fore#`, `head`, `body`, `seg0..`, `ear/hair/tail/wing...`), so use the standard names.
- `Mesh.emit` – the hot loop: back faces rejected before transforming, highlights/rim light, fur shells. Detail level comes from distance / size; `PoppyRenderer.BUDGET` (vertices per frame) lowers it further in crowds. `Rig.CAP` bounds one creature's close-up vertices: busier models are baked again with coarser small parts (never the eyes).
- `Motion` – per-creature state, one step per tick. Stride phase follows the distance really covered; cadence comes from leg length, so feet do not slide. Tune a character with `gaitSpeed` (cadence) and `gaitAmp` (arm/body swing), plus `waddle`, `spread`, `sweep`, `carry`, `crouch`, `hunch` (see `CreatureDef`) in `Canon.balance`. Springs drive hanging parts; footfalls trigger sound, dust and `ClientFx` camera shake (scaled by the vanilla Distortion Effects slider).
- `Anim.compute` – locomotion → attack choreography → springs → `Rig.ground` (keeps the supporting foot on the floor for any pose). `Pose` keys: windup eases in early and creeps, strike overshoots and settles.
- `Mist` / `MistParticle` – soft smoke for gas attacks (colour + size); use it instead of vanilla dust.
- `tools/gen_materials.py` regenerates `skin_atlas.png` (256 px tiles), `halo.png` and `particle/mist_*.png` (numpy + Pillow).

## Dev tools
- `tools/shot.sh out.png "id,id;id,id" [yaw] [gap] [dist]` launches the client under Xvfb once and saves a contact sheet, one cell per `;` group (needs `run/world`: run `runGameTestServer` once). Extra JVM flags via `JAVA_TOOL_OPTIONS`: `-Dpoppy.film=COUNT:STEP` (motion sequence), `-Dpoppy.gait=BLOCKS_PER_SECOND` (walk on the spot; negative = chasing), `-Dpoppy.kill=OFFSET`, `-Dpoppy.time=18000` (night), `-Dpoppy.still=1`, `-Dpoppy.atk=INDEX:OFFSET` (freeze mid-attack), `-Dpoppy.blink=1`, `-Dpoppy.hurt=1`, `-Dpoppy.pitch`.
- `tools/preview.sh OUTDIR [size] [yaw] ids...|all` draws creatures offline in seconds (`id+` = attacking) and prints parts, vertices and height. Use it while sculpting; it reports load errors.
- Built jar: `./gradlew build` → `build/libs/`; a copy is kept in `dist/`.
