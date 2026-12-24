# 29. Test record: what ran on which robot

This page states where every part of Starforge has actually been run. "Tested" here means one of
the levels below, never more than it says. Update this page whenever something runs at a new level.

## Test levels

| Level | Meaning |
| --- | --- |
| **Unit** | Plain JUnit or pytest, no robot code running, no native libraries ([page 7](07-write-a-test.md)) |
| **Sim** | A real robot project running headless in WPILib simulation against Starforge's physics and maple-sim, driven by a scripted Driver Station (`starforge sim-check`, [page 5](05-use-the-tools.md)) |
| **Replay** | The sim's log replayed through the same code with AdvantageKit, and every output compared (`starforge replay-check`) |
| **Hardware** | Real motor controllers and sensors on a bench or a robot |

## The robots

| Robot | What it is | Repo |
| --- | --- | --- |
| **Manta** | FRC 6328 Mechanical Advantage's 2025 robot (Reefscape), rebuilt in sim from 6328's public code and CAD as Starforge's proof robot. Swerve, staged elevator, dispenser pivot, slam intake, tunnel and climber | `starforge-manta` |
| **Orion swerve** | Team 11785's swerve robot code (Pigeon 2, T265, Limelight) | `orion-swerve-akit` (Team-11785/swerve-robot) |
| **Template** | The new-robot template: swerve plus an example elevator, pivot and roller | `starforge-template` |
| **2023 interop robot** | A scratch copy of the template with the 2023 Charged Up grid and a two-joint arm, used once to test the operator app | not kept |
| **REV scratch robot** | A scratch robot with SPARK Flex elevator, SPARK MAX wrist and MAXSwerve, used once to prove the REV classes compile and start | not kept |

## What ran where

| Part | Unit | Sim | Replay | Hardware |
| --- | --- | --- | --- | --- |
| Swerve drive (TalonFX, Tuner X adapter) | yes | Manta, Orion, template | Manta, Orion, template | **no** (the pre-library swerve code drove on the Orion robot) |
| Heading chain: Pigeon 2, T265, encoders | yes | Orion | Orion | T265 only (on the roboRIO); Pigeon not yet on the robot |
| Drive feedforward check (motor-rotation units) | yes | Orion, Manta, template | yes | no |
| Elevator, pivot, roller, flywheel (TalonFX) | yes | Manta (7 step tests with friction and plant mismatch), template | Manta, template | **no** |
| Staged elevator, homing, live tuning, coupled mounts | yes | Manta | Manta | no |
| Sensors, limit switches, seed and check | yes | Manta (piece sensors only) | Manta | no |
| LEDs and rumble | yes | Manta (6328's 42-LED strip, sim IO) | Manta | no |
| Superstructure, boot homing, `KeepOutWhileMoving` | yes (all 81 Manta state pairs) | Manta (Stow, L4, Intake) | Manta | no |
| Vision pipeline (Limelight, PhotonVision) | yes | Manta, Orion (PhotonVision sim) | Manta, Orion | no |
| Drive-to-pose, align assist | yes (closed-loop plant test) | Manta (auto and driver align), template | Manta, template | no |
| Game-piece sim, day-1 arena | yes | Manta (coral), template (day-1 field) | yes | n/a |
| Operator package and Android app | yes | 2023 interop robot, through `operator-relay` | 2023 interop robot | **no** (not run on the Autel pad) |
| REV Sparks, MAXSwerve | yes (mapping and units) | REV scratch robot started only | no | no |
| Turret, shot maps, shoot-on-the-move | yes (projectile sim) | no robot project | no | no |
| Tools: `fit`, `track`, `twin`, `graph`, `shotmap` | yes | on Manta and Orion sim logs | n/a | no real robot logs yet |
| Sim tooling: `ds`, `sim-check`, `replay-check` | yes | Manta, Orion, template | yes | n/a |
| CAD to sim: `starforge cad` (Onshape) | yes (recorded responses of a synthetic robot; signing checked against `openssl`) | no | n/a | **no** (no Onshape API keys yet; no real document read) |

**The Sim and Replay columns were earned on WPILib 2026 (v0.9).** On the WPILib 2027 beta, on 2026-12-23,
632 unit tests and the template's full sim check, replay check and health check pass. On 2026-12-24 Manta's
full sim check (7 step tests, L4 auto, floor intake, replay) and health check pass too, with Limelights and a
CANrange in place of PhotonVision and the LaserCAN. Orion is not ported yet, and the REV, PathPlanner, PhotonVision and navX code is not compiled ([page 31](31-wpilib-2027.md)).

## What the sim cannot prove

Sim proves logic, sequencing, units inside the code and replay. It cannot prove wiring, CAN IDs,
CAN load, motor direction, real friction, sensor behavior or vendor firmware. One example: the
drive kV written in motor-rotation units was right in sim and about 7x too weak on the real
Orion config; only the model check caught it. Every hardware unknown is listed on
[page 16](16-open-questions.md).

## Version

The current state is **v0.9: complete in sim**. **v1.0** needs one robot day on Orion: drive on
the library swerve, steer and drive SysId with `starforge fit` and `saveback`, `starforge twin`
within about 10 %, T1/T3/T4 passing, no loop overruns in the health check, and the Pigeon,
Limelight and T265 checked.
