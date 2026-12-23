# 16. Open questions

What is not known, not measured or not decided yet. Each entry says what is known, what is
missing, and what would answer it. When one is answered, move the answer to the right page (and to
[page 12](12-decisions.md) if it is a decision) and delete it here.

## Gains and hardware

- **No Starforge gain has run on an Orion robot.** Known: the test configs in
  `starforge-lib/src/test/java/org/team11785/starforge/mechanism/MantaLikeConfigs.java` copy 6328's
  2025 robot Manta, and the sim tests pass with them. Missing: any run on real hardware. Would
  answer it: step tests and a SysId run on the first Orion mechanism, then `starforge fit` and
  `track` ([page 4](04-tune-a-mechanism.md)).
- **How close the sim is to a real mechanism.** Known: the sim runs the Talon's control math
  ([page 11](11-phoenix-and-sim-internals.md)). Missing: a side-by-side of a sim step and a robot step
  with the same gains. Would answer it: run `MechanismStepTest` in both and compare with
  `starforge track`.
- **CANcoder on hardware.** `PivotEncoder.fusedCANcoder` / `remoteCANcoder` configure the
  CANcoder and the Talon's remote feedback (`PivotCANcoderFeedback`). Only the sim is tested
  (`PivotEncoderSimTest`); the Phoenix setup has not run on a robot.
- **Torque-current FOC on hardware.** `ControlOutput.TORQUE_CURRENT_FOC` is tested in sim only
  (`TorqueCurrentControlTest`). Needs Phoenix Pro; the amps gains for a real mechanism are untuned.
- **LaserCAN.** There is a `PieceSensorIO` interface but no LaserCAN class, because the
  GrappleHook vendordep is not a Starforge dependency. Would answer it: decide whether to add it as
  `compileOnly` like Phoenix.
- **Other motor controllers.** Talon FX and REV Spark IOs exist ([page 27](27-use-rev-motors.md));
  anything else follows [page 6](06-add-an-io-implementation.md). Whether Orion will use REV motors
  is open.
- **Orion's drive kV units.** Known: the library sets the drive `SensorToMechanismRatio` to the
  drive ratio, so drive Slot0 is per wheel rotation, and the startup check prints an expected kV of
  0.879 V/(rot/s) for Orion's Kraken X60 at 7.36:1 while `TunerConstants` has 0.124 (a per-rotor
  figure). Missing: which one the real Talons need. Would answer it: drive SysId on the robot, then
  `starforge fit`.
- **Drive wheel inertia.** The robot passes 0.025 kg·m² (the AdvantageKit template's figure) to
  `DriveMotorModel`; nobody has measured it. The robot mass dominates the expected kA anyway.

- **LEDs and rumble have not run on hardware.** Known: the arbiter, patterns, Blinkin table and
  CANdle translation are unit tested with fakes (`feedback` tests); `LedIOAddressable`,
  `PhoenixCandleOutput`, `SparkBlinkinSignal` and `GenericHidRumbleOutput` are thin and untested.
  Missing: a strip, a CANdle and a Blinkin on a robot. Would answer it: run
  [page 23](23-add-leds-and-feedback.md)'s example on each and compare with `LEDs/<segment>/Pixels`.
- **CANdle on Phoenix 6.** Known: Phoenix 6 26.1.2 has `CANdle` with `SolidColor`, strobe, fade,
  Larson and other animations in 8 slots, so no Phoenix 5 vendordep is needed. Missing: whether
  one-shot (0 Hz) animation requests survive a CANdle reboot, whether the fade frame rate gives the
  breathe period Starforge asks for (200 frames per period is *(inferred)* from "1 % per frame"),
  and how many CAN frames per loop a rendered pattern can send before it hurts the bus.
- **Blinkin values.** The PWM table is copied from the REV Blinkin manual and not checked on a
  Blinkin.

## WPILib 2027 and Systemcore

- **Nothing has run on a Systemcore.** Known: the library compiles and its unit tests pass against the
  beta on a laptop. Missing: loop time, CAN load and memory on the real controller. Would answer it:
  a robot day with a Systemcore.
- **Brownout voltage.** The sim stops at the 6.75 V that WPILib's Systemcore sim uses. What a real Systemcore does
  at which voltage is not known. Would answer it: lower a bench supply slowly.
- **Input pull-ups.** The limit switch wiring assumes an open input reads high, as on the roboRIO
  *(inferred)*. Would answer it: read an unconnected input on a Systemcore.
- **I2C behavior.** Whether an I2C device that stops answering can stall the loop is not known.
- **Pigeon 3 and the Limelight driver on hardware.** The Pigeon 3 IO copies the Pigeon 2's signals, and
  the Limelight frames are tested through WPILib's decoder with a hand-made frame, not a recorded one.
- **Late vendors.** REV, PathPlanner, PhotonVision and navX code is not compiled against the beta
  ([page 31](31-wpilib-2027.md#vendors)).

## REV hardware

Everything in `hardware.rev` and `swerve.io.rev` is untested on a real Spark
([page 27](27-use-rev-motors.md), D22). The mapping is unit tested (`SparkConfigFactoryTest`,
`SparkUnitsTest`, `SparkSwerveConfigFactoryTest`); a scratch robot with an elevator, wrist, roller,
flywheel and MAXSwerve drive on Sparks compiled and started in desktop sim with REVLib's sim backend
without an exception (the retry alerts were not inspected). That shows the REVLib calls are
accepted, not that they behave.

- **kP and kD units on hardware.** Known: REV's units table gives kP in duty cycle per unit and kD in
  duty cycle × ms per unit, so Starforge divides by the nominal voltage and multiplies kD by 1000.
  Missing: a step test confirming a Spark with the converted gains matches the sim with the volt
  gains. Would answer it: one elevator or pivot step test on a Spark next to the sim.
- **kCos on the motor encoder.** The Spark applies kCos to the feedback position times the ratio.
  Missing: whether it uses the motor encoder's seeded angle the same way as the absolute encoder's.
- **Soft-limit bypass for homing.** `SparkSoftLimitToggle` sends a config with only the two enable
  flags, asynchronously. Missing: how long the Spark takes to apply it (the first homing loop may
  still be limited) and whether the persisted limits come back after a brownout.
- **Data-port limit switches with set-position.** `kStopMovingMotorAndSetPosition` is new in REVLib
  2026; it has not closed on a robot.
- **CAN load.** The frame counts on [page 27](27-use-rev-motors.md#can-load) are worked out from the
  periods, not measured. Would answer it: the roboRIO's CAN utilization with four MAXSwerve modules.
- **Spark odometry timing.** Samples are stamped with roboRIO time at read; the true age (frame
  period plus CAN latency) is not measured, and the pose may lag a Talon robot's.
- **Supply current estimate.** `supplyCurrentAmps` on a Spark is motor current × duty cycle; not
  checked against a PDH channel.
- **MAXSwerve steering without a profile.** The sim steers with the Expo profile, the Spark with PID
  only. Missing: whether real steering needs lower gains or a profile to match the sim.
- **Optional vendordep list.** The task asked for REVLib in the vendordep's "optional" list, but
  `Starforge.json` has no such list (maple-sim and PathPlanner are not listed anywhere either). An
  extra key was not added because no one checked that GradleRIO and the VS Code vendordep manager
  ignore unknown keys.

## Simulation

- **Rolling drag.** The sim takes 0.1 of the speed per second (`MapleDrivetrainFactory`); maple-sim's own 1.4
  held a 4.69 m/s robot to 3.9 m/s. Would answer it: drive at top speed, set the drive to coast, and log
  how fast the speed falls.
- **How much grip to use.** `SHARE_OF_GRIP` 0.8 is a guess. Would answer it: full-stick reversals on carpet
  at 0.7, 0.8 and 0.9; compare wheel speed with the camera's and keep the highest without slip.
- **The batteries.** `SimBattery`'s volts and ohms are typical values, and the drive's 40 A supply limit was
  chosen with them. Would answer it: log voltage and total current in a match, or use a battery tester;
  resistance is the voltage drop divided by the current.
- **What else draws current.** The simulated battery feeds the drive, the steering and the mechanisms, not the
  controller, radio, cameras and lights. Would answer it: total current of an enabled robot standing still.
- **Jerk and the Expo cruise cap are not simulated** (`MotionConstraints.java:9`,
  `ExponentialSetpoints.java:10`).
- **Pose allocation while moving.** The sim profiles no longer allocate. `ElevatorPoses` and
  `PivotPoses` build new `Pose3d`s only on a loop where the mechanism moved (`Pose3d` is
  immutable). Not measured whether that matters on the roboRIO.
- **Friction and mismatch values.** `SimPlantOptions` can add friction and a model mismatch, but
  nobody has measured Orion's real friction yet. Defaults stay ideal.
- **maple-sim pin.** Robots stay on 0.4.0-beta because the newer published URL points at a missing
  jar ([page 12](12-decisions.md), D7). Would answer it: check each new maple-sim release.

- **Mechanism sim volts are the last sub-step.** The swerve sim now logs loop-average volts
  (`LoopVoltageAverage`), but the mechanism sims still log the last 1 ms sub-step's volts
  (`SimMotorDriver.appliedVolts`, [appendix B](18-appendix-logged-keys.md)). The twin check on an
  elevator or pivot sim may see the same steer-like misfit.
- **Drive twin misses by about 13 rad/s.** With the steer volts fixed the steer twin fits
  (R² 0.94-0.996), but `starforge twin --swerve` still misses the drive by ~13 rad/s rms with a
  +30% speed bias, with either the old params or the `DriveMotorModel` gains. Known: a
  single-wheel model ignores maple-sim's chassis dynamics, wheel slip and wall contacts. Missing: a
  drive twin model that shares one body between the four wheels.
- **Game-piece bridge untried on a robot.** `simulation.gamepiece` is unit-tested but no robot uses
  it yet; Manta still has its own `CoralSimulation`. Season scoring targets go in a custom
  `ProjectileFactory` *(inferred: not tried with `ReefscapeCoralOnFly`)*.
- **`PhoenixRetry` alerts stay up.** An alert raised at boot stays set for the whole run even if a
  later retry succeeds. Probably right for setup calls; not decided.

## Vision and align

- **How fast real odometry drifts.** `WheelDrift.TYPICAL` (13 cm after 10 m) and `HeadingDrift.GYRO` (0.5°
  after a minute) are estimates. Would answer it: drive a 10 m loop back to a taped mark ten times with the
  cameras off, and leave the robot still for five minutes; compare the pose error with
  `Odometry/StdDevs`.
- **Nothing here has run on hardware.** The Limelight and PhotonVision IOs, the rejection rules,
  the std-dev model and `DriveToPose` are tested in JUnit (`RejectionRulesTest`,
  `DistanceSquaredStdDevModelTest`, `CameraProcessorTest`, `DriveToPoseControllerTest`) and the
  IOs are copied from Orion and Manta, whose vision ran in sim only. Would answer it: a practice
  field session with one camera ([page 25](25-align-and-vision.md#tuning-trust)).
- **The std-dev baselines and limits are the AdvantageKit template's**, not measured on our
  cameras: 0.02 m and 0.06 rad at 1 m, ambiguity 0.3, 6 m distance, 2π rad/s yaw rate, 0.5 s age.
  Would answer it: parked logs at 1, 2 and 4 m.
- **Camera extra latency is unmeasured** (`CameraConfig.extraLatencySeconds` defaults to 0).
  Would answer it: the slow-spin test on page 25.
- **Drive-to-pose gains on a real drive.** kP 3 / 4 and the 2 cm / 10 cm feedforward fade are
  Manta's sim values; the closed-loop test plant has a 50 ms lag and 8 m/s² cap *(inferred from
  sim, not measured)*. Wheel slip, module flip time and carpet are not modeled.
- **Perpendicular speed at hand-off.** `DriveToPose` picks up the driver's speed toward the goal;
  the sideways part is dropped at once *(inferred: fine at driver speeds)*.

## Operator input

- **The app has not run on the Autel pad.** It builds (debug APK) and its NT4 client and
  repository ran against the template sim through the relay (`RobotSimInteropTest`), but nothing
  ran on the Autel Smart Controller V3 itself: its Android version and whether it allows developer
  mode, USB debugging and sideloading, whether `adb reverse` works over its USB-C port while it is
  in controller mode, and whether its screen is readable from the operator's position are all
  unchecked *(inferred: it is an Android 11 device sold for third-party apps)*. Would answer it: one
  hour with the pad, a laptop and the template sim, following the app's README.
- **Is the pad allowed at events?** It contains Wi-Fi, Bluetooth and Autel's SkyLink drone radio.
  The season's operator-console and wireless rules and the Q&A were not checked for 2026 or 2027.
  Would answer it: the game manual plus a Q&A question naming the device, before the first event;
  the button box is the fallback.
- **Field network latency of the relay.** Forwarding adds one TCP hop on the laptop; not measured.
  Would answer it: a practice-field log of `/Operator/App/Heartbeat` arrival times.
- **Filled targets are bookkeeping, not sensing.** `FilledTargets` marks a node after
  `AlignAndScoreSelected` finishes its action, whether the piece stayed or not.
- **2023 scoring offsets.** The 13.8 in tag-to-grid-edge distance and the 0.45 m half robot length in
  `ChargedUpGrid` are from drawings and a made-up robot, not measured *(inferred)*.

## Design

- **Kotlin trial.** Not decided whether to try Kotlin for the library. Would answer it: measure
  startup time and loop time of a Kotlin build on a roboRIO.
- **Superstructure on a robot.** Decided (D18), tested in plain Java (`MantaLikeSuperstructureTest`,
  `CrossMemberSuperstructureTest`) and run by Manta in robot sim, where its L4 auto passes and the
  AdvantageKit replay matches with no differing values
  ([page 24](24-add-a-superstructure.md#how-manta-uses-it)). It has not run on a real robot. Would
  answer it: a match log from a robot, checked with `starforge graph` and `starforge replay-check`.
- **Superstructure rules are checked once per command.** A `SafetyConstraint` is checked before a
  joint is commanded, not again while it moves; two joints in one parallel step rely on each
  other's last goal. Not known: whether a continuous check (hold a joint mid-move) is needed on
  real hardware with slower or lagging mechanisms.
- **Per-edge timeouts and settle times.** `TransitionTiming` is one setting for every edge. A slow
  climb edge may want its own timeout; not decided.
- **Commands v3 API.** The move plan on [page 24](24-add-a-superstructure.md) assumes v3 keeps
  mechanisms, command bodies and triggers *(inferred)*; check when WPILib publishes it.
- **SysId helper.** Starforge has no SysId command; robots write their own
  ([page 4](04-tune-a-mechanism.md)).
- **Remove `SteerStepResult`.** It is now a deprecated adapter over `StepResponse`; the library's
  `SteerStep` uses `response()`. It stays only for robot code that still calls
  `StepResponseTracker.result()`. Delete both once no robot does.
- **Two feedforward fits.** `tuning/FeedforwardFit` (kS, kV per rad/s, on the robot) and
  `starforge fit` (kS, kV, kA, kG, in the log's units) overlap. When to use which is written down
  on [page 5](05-use-the-tools.md); merging them is still open.
- **Sensor stubs need vendordeps.** `DistanceSensorIOLaserCan` (GrappleLib),
  `DistanceSensorIOPlayingWithFusionTof` (PlayingWithFusion) and `DistanceSensorIORev2m` (REV 2m
  distance sensor) only report disconnected. The robot-side classes in their Javadoc are written
  from the vendors' documented APIs *(inferred, not compiled)*. Would answer it: compile them in a
  robot project with the vendordep.
- **New sensor IOs are untested on hardware.** Every Real sensor IO on [page 22](22-add-a-sensor.md)
  (duty-cycle, analog, potentiometer, quadrature, ping and analog ultrasonic, CANrange distance,
  roboRIO CANcoder, DIO switches) is tested only through its conversion and health logic. Open: the
  real frequency a disconnected Through Bore reports, whether `isConnected()` drops at once, and the
  ultrasonic `staleLoops` that suits two sensors pinging in turn.
- **Talon hard-limit state.** Starforge logs `<Name>/ForwardLimit`/`ReverseLimit` from the Talon's
  `Fault_ForwardHardLimit`/`Fault_ReverseHardLimit` signals, assuming they mean "asserted, after the
  NO/NC type, for any source" and that they read true only while the limit is enabled *(inferred)*.
  The sim auto-sets once each time a switch closes; whether the Talon re-applies auto-set every
  cycle while held is not checked. Would answer it: a bench test with a switch on the pin and a CANdi.
- **Seed-and-check thresholds.** `ExternalPositionSeedSettings` values for a real wrist (still speed,
  reseed and skip thresholds) are not measured. The skip threshold must stay above top speed × one
  loop of sensor latency.
- **roboRIO-side control for elevators.** `ElevatorIORioControl` exists but has no test of its own
  (the pivot variant has `RioControlTest`).
- **Subsystem behaviour is not unit tested.** Hold-on-enable, the NaN goal after
  `Flywheel.runVoltage`, homing and live tuning are tested through their logic classes and the IO
  sims, but `Elevator`, `PivotArm`, `Roller`, `Flywheel` and the commands need HAL and the command
  library, which the test classpath does not have. Would answer it: a robot-sim test harness.

## Aim and shoot

- **Nothing in aiming has run on a shooter.** Known: the turret, map, shoot-on-the-move and gate
  pass in JUnit with made-up numbers (`HubShooter`, `TurretTestConfigs`), and every in-range sim
  shot hits ([page 28](28-aim-and-shoot.md#sim-results)). Missing: a real exit-speed factor, drag
  and time of flight. Would answer it: log shots and run `starforge shotmap`.
- **Turret tracking on a Talon FX.** `TurretIOTalonFX.trackAngle` uses PositionVoltage with its
  Velocity field so the Talon adds kV·velocity; whether that is enough while the robot spins hard,
  and the right tracking window, is untested *(inferred from the Phoenix 6 docs)*.
- **Absolute turret position over more than a turn.** One absolute encoder cannot tell the turns of
  a ±270° wrap apart. Options: boot in a known pose, a limit switch at center, or two encoders with
  different ratios (Chinese remainder). No class for the two-encoder way yet.
- **Hood angle vs launch angle.** The library assumes the hood pivot's angle is the launch angle.
  A hood whose exit angle is a linkage function of the motor angle needs a mapping strategy.
- **How much of the robot's push the air takes.** `DragDrift` needs the share lost per second; `DragDrift.from`
  guesses it from the ball's drag. Would answer it: shots at a steady sideways 2 m/s; raise it while they land
  against the drive direction.
- **The delay from contact to the exit sensor.** `ShotRecorder` looks back that long for the flywheel speed
  before the dip. Would answer it: plot flywheel speed against the exit sensor for one shot.

## CAD to sim

- **`starforge cad` has never read a real Onshape document.** Known: it passes on recorded
  responses for a synthetic robot written from the documented schemas (`test_cad_pipeline.py`), and
  the HMAC signature matches an independent `openssl` HMAC. Unproven until API keys exist: the
  signature against the live server, the mate limit parameter ids (`limitsEnabled`,
  `limitAxialZMin/Max`, `limitZMin/Max`) and their expressions, whether `matedCS` is in the
  occurrence's frame, whether part inertia is about the center of mass, the configuration response
  shape, and the translation body (`formatName: GLTF`, `partIds`, `configuration`). Would answer
  it: one run on the robot's document with `--save-responses`, then turn those responses into a
  regression fixture.
- **glTF frame and orientation.** The GLB composer assumes each part export is in its Part Studio
  frame, z up. If Onshape exports glTF y-up, every part sits wrong; `rotations` in `config.json`
  cannot fix a per-part error. Would answer it: open the first real `Robot_<Name>/` in AdvantageScope.
- **Export time.** One translation per distinct part; a 300-part robot may take minutes. An
  assembly-level export split by occurrence would be faster *(not tried)*.
- **Elevator stage order.** `ElevatorStageComponent(poses, k)` uses the stage index from the base;
  Manta's layout numbers stages in pickup order. Check against the robot's `StageKinematics`.

## Tools

- **The scripted Driver Station skips the real protocol.** `starforge ds` sets the sim's Driver
  Station state over the HAL WebSocket. The 2027 `halsim_ds_socket` extension hands packets to a
  closed library, so nothing here tests what the real Driver Station sends. Would answer it: drive a sim
  from the 2027 Driver Station app once.
- **Manta still has its own sim scripts.** Orion and the template use the library CLI; Manta was
  being edited elsewhere and keeps the old 20 ms copies until it is switched.
- **NIS** is a planned tool ([page 12](12-decisions.md), D6) with no design yet. Shot maps are
  done (`starforge shotmap`, D23).
