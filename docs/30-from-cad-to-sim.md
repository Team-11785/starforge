# 30. From CAD to sim

`starforge cad` reads the robot's Onshape assembly and writes two things:

- **Java constants.** One `<Name>CadConstants.java` per mechanism, holding the CAD's physical
  numbers: mass, center of mass, moment of inertia about the joint, travel limits, joint axis and
  gear ratio. Robot code reads them into its own config records.
- **An AdvantageScope robot.** A `Robot_<Name>/` folder with `config.json`, the robot base as
  `model.glb` and one `model_N.glb` per moving part, in the order `ComponentPoseLayout` needs.

It also writes a report of what it found, what is still TODO, and what looks wrong in the CAD.

> **Status:** tested only against recorded responses for a small synthetic robot
> ([page 29](29-test-record.md), [page 16](16-open-questions.md#cad-to-sim)). It has not yet read
> a real Onshape document.

```mermaid
flowchart LR
  Onshape["Onshape assembly"] -->|"signed REST (or --offline DIR)"| Fetch["CadFetcher: parts, mates, limits, masses, ratio_* variables"]
  Fetch --> Tree["JointTreeBuilder: rigid links + revolute / slider joints"]
  Tree --> Mech["MechanismExtractor: elevator / pivot / turret, mounts, inertia"]
  Mech --> Java["java/*CadConstants.java"]
  Mech --> Report["report.md + cad.json"]
  Tree --> Export["glTF export per part: start, poll, download"]
  Export --> Ascope["Robot_Name/: config.json, model.glb, model_N.glb"]
  Report -->|"starforge cad --diff OLD NEW"| Diff["what changed"]
```

## Onshape setup (once)

1. Sign in at [dev-portal.onshape.com](https://dev-portal.onshape.com), open **API keys**, and
   create a key with read access (`OAuth2Read` is enough).
2. Put the keys in environment variables in your shell profile or a local, git-ignored file:

   ```bash
   export ONSHAPE_ACCESS_KEY=...
   export ONSHAPE_SECRET_KEY=...
   ```

3. **Never** commit the keys, paste them into a chat, an issue or a log, or write them in a robot
   project. The tool reads them only from the environment, signs each request with them
   (HMAC-SHA256, `RequestSigner`) and never prints or saves them. If a key leaks, delete it in the
   developer portal and make a new one.

## Run it

```bash
cd tools
.venv/bin/starforge cad "https://cad.onshape.com/documents/DID/w/WID/e/EID" \
    --out ../cad-out --robot-name Orion --save-responses ../cad-responses
```

Copy the URL from the browser with the robot's **top-level assembly** tab open. The command:

1. reads the document name, checks that the element is an assembly, and reads the assembly
   definition (instances, occurrences with transforms, mates with their mate connectors), the mate
   features (for limits), the configuration variables, and the mass properties of every distinct
   part;
2. builds the joint tree and the mechanisms;
3. exports each distinct part as glTF (one translation per part: start, poll, download) and
   composes the GLB files;
4. writes `java/`, `Robot_<Name>/`, `report.md` and `cad.json` under `--out` (default `cad-out`).

`--save-responses DIR` keeps every Onshape response, so later runs (and anyone without keys) can
use `--offline DIR`. `--no-models` skips the glTF export, which is the slow part (one translation
per distinct part). All flags are in [appendix C](19-appendix-cli-flags.md#starforge-cad-url).

## CAD conventions that make it work

| Convention | Why |
| --- | --- |
| **Name each moving mate after its mechanism**: `Elevator`, `Wrist`, `Turret`, `Intake pivot` | The mate name becomes the mechanism name, the Java class (`WristCadConstants`) and the component label |
| **One mate per joint**: a revolute mate for a pivot or turret, a slider mate for each elevator stage | Only revolute and slider mates become joints; cylindrical, pin-slot, planar, ball and parallel mates are treated as rigid and listed as warnings |
| **Chain the elevator stages**: base → stage 1 → stage 2 → carriage, each a slider mate on the one below | Sliders that ride sliders become one elevator; the last stage is the carriage. The first slider's name names the elevator |
| **Fasten everything else** (or group it) | Fastened and group mates join parts into one rigid link. A part with no mate to the base is drawn with the base and warned about |
| **Fix the drivetrain** (right click → Fix) | The fixed part's link is the robot base |
| **Set mate limits** on every moving mate | They become `MINIMUM_*` / `MAXIMUM_*`. A joint without limits is warned about |
| **Gear ratios as configuration variables** named `ratio_<mechanism>`: `ratio_elevator`, `ratio_wrist`, `ratio_intake_pivot` | A number (motor turns per output turn) becomes `GEAR_REDUCTION`; without it you get `TODO_GEAR_REDUCTION = Double.NaN` |
| **Set a material (or a mass override) on every part** | Mass, center of mass and inertia come from Onshape's mass properties. A part with no mass counts as 0 kg and is warned about |
| **Sub-assemblies move as one** | A sub-assembly is one rigid body. Put the mates for moving parts in the top-level assembly |
| **Robot frame = assembly origin, +x forward, +z up** | Constants are in the assembly frame. Turrets are revolute mates whose axis is within about 25° of vertical |

## What it writes

### `java/<Name>CadConstants.java`

One class per mechanism, in `--java-package` (default `frc.robot.cad`). These are **constants,
not configs**: robot code keeps its wiring and its config records, and reads the physical numbers
from here. For the synthetic test robot's wrist (golden file
`tools/tests/golden/cad/WristCadConstants.java.golden`):

```java
/** Mass turning about the axis (everything past the joint), kg. */
public static final double MASS_KG = 1.5;

/** Distance from the axis to the center of mass, m. */
public static final double CENTER_OF_MASS_RADIUS_METERS = 0.2;

/** Moment of inertia about the joint axis (parallel-axis theorem), kg·m². */
public static final double MOMENT_OF_INERTIA_KG_METERS_SQUARED = 0.064;

/** Mate limit minimum, rad from the CAD pose. */
public static final double MINIMUM_RADIANS = -1.5708;

/** What it rides on (Starforge MountMotion). */
public static final String MOUNT = "CARRIAGE";

/** Motor rotations per output rotation, from ratio_wrist. */
public static final double GEAR_REDUCTION = 30.0;

/** Not in the CAD: the motor model, set in the robot's config. */
public static final String TODO_MOTOR = "TODO";
```

| Mechanism | Constants |
| --- | --- |
| Pivot, turret | `MASS_KG`, `CENTER_OF_MASS_{X,Y,Z}_METERS` (from the joint origin), `CENTER_OF_MASS_RADIUS_METERS`, `MOMENT_OF_INERTIA_KG_METERS_SQUARED`, `MINIMUM_RADIANS`, `MAXIMUM_RADIANS` |
| Elevator | `STAGE_COUNT`, `MAST_ANGLE_RADIANS`, `MOVING_MASS_KG` (all stages and their payload), `CARRIAGE_MOVING_MASS_KG`, `STAGE_n_MASS_KG`, `STAGE_n_MINIMUM_METERS` / `MAXIMUM_METERS`, `TRAVEL_METERS` |
| All | `MATE_NAME`, `SOURCE_URL`, `SOURCE_MICROVERSION`, `AXIS_ORIGIN_{X,Y,Z}_METERS`, `AXIS_{X,Y,Z}`, `MOUNT` (`FIXED`, `CARRIAGE`, `ARM`, `TURRET`), `MOUNT_PARENT`, `GEAR_REDUCTION` |
| TODO (not in CAD) | `TODO_MOTOR`, `TODO_LEADER_CAN_ID`, `TODO_FOLLOWER_CAN_ID`, `TODO_GEAR_REDUCTION` when there is no `ratio_*`, `TODO_DRUM_RADIUS_METERS` for an elevator |

How robot code uses them, for example in the pivot config of [page 3](03-add-a-mechanism.md):

```java
new PivotConfig(
    "Wrist",
    wristMotors,
    WristCadConstants.MOMENT_OF_INERTIA_KG_METERS_SQUARED,
    WristCadConstants.MASS_KG,
    WristCadConstants.CENTER_OF_MASS_RADIUS_METERS,
    new SoftLimits(WristCadConstants.MINIMUM_RADIANS, WristCadConstants.MAXIMUM_RADIANS),
    ...);
```

The CAD's limits are measured from the pose the CAD was saved in. Starforge pivots use 0 rad =
horizontal, so add the CAD pose's angle if the arm was not horizontal in the CAD. The wrist's
`MOUNT = "CARRIAGE"` means its sim plant should hang from the elevator's `CarriageMotion`
([appendix A](17-appendix-config-records.md)). Copy the generated files into the robot project
(for example `src/main/java/frc/robot/cad/`) and commit them; `starforge cad --diff` shows what
changed before you copy a new run over them.

### `Robot_<Name>/` for AdvantageScope

| File | What |
| --- | --- |
| `config.json` | `name`, `sourceUrl`, `rotations: []`, `position: [0, 0, 0]`, `cameras: []`, and one component per moving link with a zeroed pose |
| `model.glb` | The base: the fixed link and every part not joined to it by a moving mate |
| `model_N.glb` | Component N: the parts of the N-th joint's moving link, depth-first from the base |

Every model is in the robot frame at the CAD pose, so a zero pose leaves a part where the CAD put
it. The command prints the matching `ComponentPoseLayout`:

```java
new ComponentPoseLayout(
    new ElevatorStageComponent(elevatorPoses, 0),
    new MountComponent(elevator),
    new MountComponent(wrist),
    new MountComponent(turret))
```

Copy the folder into AdvantageScope's assets folder (**Help → Show Assets Folder**), restart
AdvantageScope, pick the robot on the 3D Field tab, and drag the component pose array onto it, as
in Manta's `ascope/README.md`. Check the orientation the first time: if the robot lies on its side,
add `rotations` in `config.json` (for example `{"axis": "x", "degrees": 90}`). Check the stage
index order of `ElevatorStageComponent` against the elevator's `StageKinematics`.

### `report.md` and `cad.json`

The report lists the mechanisms (kind, mount, mass, inertia or travel, limits, gear), the component
order, the TODO constants, and warnings: parts with no mass, joints with no limits, unsupported
mate types, parts not connected to the base, loops. `cad.json` is the same data for
`starforge cad --diff OLD NEW`, which prints every changed constant, for example
`Wrist.MASS_KG: 1.5 -> 1.8`.

## Limits

- **Onshape only.** SolidWorks, Fusion and Inventor robots need an export: import a STEP into
  Onshape and add the mates there, or extend `OnshapeApi`'s data classes with another reader.
- **CAD mass is not real mass.** Wires, bolts, belts, paint and default materials are missing or
  wrong. Use the CAD numbers to start the sim, then measure: `starforge twin` and SysId on the real
  robot ([page 4](04-tune-a-mechanism.md), [page 5](05-use-the-tools.md)) say how far off they are.
- **The CAD pose is the zero.** Limits and the center of mass are taken at the pose the assembly
  was saved in.
- **Flexible sub-assemblies, closed loops (four-bars) and linkages** are not modelled: one joint
  per mate, a tree from the base.
- **Not read from the CAD:** motors, CAN IDs, drum radius, gains, currents.
- **The glTF export** assumes Onshape writes each part in its Part Studio frame; this, the right
  `rotations`, and the translation body fields are unproven until a real run
  ([page 16](16-open-questions.md#cad-to-sim)).

## Where the code is

| Step | File |
| --- | --- |
| URL, signing, live / offline / recording API | `tools/starforge_tools/io/onshape/` (`request_signer.py`, `live_onshape_api.py`, `offline_onshape_api.py`) |
| Endpoints, parsing, fetching | `io/onshape/onshape_client.py`, `assembly_parser.py`, `cad_fetcher.py` |
| Translation polling, GLB composing | `io/onshape/translation_poller.py`, `part_model_exporter.py`, `io/gltf/glb_composer.py` |
| Joint tree, mechanisms, inertia | `analysis/cad/joint_tree_builder.py`, `mechanism_extractor.py`, `inertia_math.py` |
| Output | `cli/cad_command.py`, `cli/cad/cad_constants_java_renderer.py`, `cli/cad/cad_output_writer.py` |
| Tests | `tools/tests/test_cad_pipeline.py`, `test_onshape_io.py`, fixtures from `onshape_synthetic_robot.py` |

The design decision is D24 on [page 12](12-decisions.md).
