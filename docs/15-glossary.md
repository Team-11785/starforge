# 15. Glossary

Words used in the code and in this Book, in alphabetical order.

| Term | Meaning |
| --- | --- |
| **`.wpilog`** | WPILib's binary log format. AdvantageKit writes it; the Starforge tools read it |
| **`@AutoLog`** | AdvantageKit annotation. It generates `<Name>AutoLogged`, which writes each field of an inputs class to the log |
| **`@AutoLogOutput`** | AdvantageKit annotation that logs a method's return value each loop. Only read in allowed packages: robots call `StarforgeAutoLogOutputs.allow()` for the library's |
| **`adb reverse`** | An Android debug bridge command that makes a port on the phone or pad reach a port on the computer over the USB cable. The operator app's route to the robot ([page 26](26-operator-input-and-apps.md)) |
| **Absolute encoder** | An encoder that knows its angle at power-on (duty-cycle, analog, CANcoder). `AbsoluteEncoderIO` |
| **AdvantageKit (AKit)** | A logging library by team 6328. Logs every input so a match can be replayed. Starforge builds against 26.0.2 |
| **AdvantageScope** | The app for viewing `.wpilog` files: graphs, 3D robot, mechanism component poses |
| **Align assist** | The driver translates while the robot aims itself (`AlignAssist`); optionally snapped to a lane (`LaneSnap`) |
| **Alliance flip** | Turning a blue-alliance pose into the red one through the field's symmetry (`FieldSymmetry`, `AllianceFlippedGoal`) |
| **Ambiguity** | For a single AprilTag, how likely the pose solver picked the wrong one of two possible poses (0 to 1). `VisionTrust` rejects > 0.3 |
| **AprilTag** | The square fiducial markers on the field that cameras use to find the robot's pose |
| **Arbiter** | The one object that decides what an output shows, from many requests by priority (`LedStatus`, `RumbleStatus`) |
| **Arbitrary feedforward** | Volts a Spark (or Talon) adds after its PID, sent with each request. `RioProfiledSparkPositionControl` sends the model feedforward this way |
| **Auto-set position** | A Talon FX hardware-limit feature: the Talon sets its position to a configured value each time the switch closes (`LimitSwitchSource.withAutoset`) |
| **Back-EMF** | The voltage a spinning motor makes, proportional to its speed. kV is mostly back-EMF |
| **Belt skip** | A belt or chain jumping teeth: the motor turns but the mechanism does not follow, so the rotor encoder drifts. `ExternalPositionSeed` raises an alert |
| **Blinkin** | REV's LED driver that takes a PWM value and runs a built-in pattern (`BlinkinPattern`) |
| **Bumper side** | Which side of the robot an intake zone sits on (`IntakeZoneSpec.side`: front, back, left, right) |
| **Button box** | A board of buttons (Arduino or Pico as a USB HID joystick) on the Driver Station; `OperatorSelectionIOButtonBox` maps its buttons to targets |
| **CAD constants** | The `<Name>CadConstants.java` files `starforge cad` writes: mass, center of mass, inertia, limits and gear ratio from the CAD, plus `TODO_` constants for what the CAD cannot know |
| **Cable wrap** | The range a turret may turn before its cables bind, often more than a full circle; its `SoftLimits` (`TurretConfig.cableWrap`) |
| **CAN / CAN FD** | The wiring bus motor controllers and sensors talk on. CAN FD is the faster version a CANivore supports |
| **CANdle** | CTRE's CAN LED controller with 8 onboard LEDs and on-device animations; in Phoenix 6 since 2026 |
| **CANivore** | CTRE's USB-to-CAN FD adapter: a second, faster CAN bus with its own name (the `busName` in `CanMotorIds`) |
| **Cascade rigging** | Elevator rigging where all stages move together at fixed fractions (`CascadeStages`) |
| **Continuous rigging** | Elevator rigging where the carriage climbs first and picks up stages in turn (`ContinuousStages`) |
| **Conversion factor** | A Spark encoder setting that scales motor rotations (position) and RPM (velocity) into user units. Starforge sets it so the Spark counts meters or radians (`SparkUnits`) |
| **Debounce** | Ignoring a change until it has held for some loops (`LoopDebouncer`, `DistancePieceSettings.debounceLoops`) |
| **Deterministic replay** | Running robot code on a log and getting exactly the same outputs. Needs all decisions to use logged inputs only |
| **Drive to pose** | Driving the robot to a field pose under motion profiles (`DriveToPoseController`, [page 25](25-align-and-vision.md)) |
| **DriveInput** | What any controller gives the drive commands: forward, left and counter-clockwise in [-1, 1] (`input/DriveInput.java`) |
| **Duty-cycle encoder** | An absolute encoder that reports its angle as a PWM pulse width on one DIO (REV Through Bore, MA3, CTRE Mag) |
| **Edge (superstructure)** | A transition the superstructure may make between two states, with the order joints move in (`EdgePlan`) |
| **Expo (Motion Magic Expo)** | A Motion Magic profile shaped by the kV/kA model instead of fixed velocity and acceleration (`ProfileShape.EXPONENTIAL`) |
| **Feedback request** | What a subsystem holds to ask for an LED or rumble state: `setActive`, `activateFor`, `clear` (`FeedbackRequest`) |
| **Feedback** | Voltage computed from the error between setpoint and measurement (kP, kD) |
| **Feedforward** | Voltage computed from physics (kS, kG, kV, kA) before any error exists |
| **Field-relative aim** | Pointing a turret at a field direction: subtract the robot heading and feed the robot's spin forward (`Turret.aimFieldRelative`, [page 28](28-aim-and-shoot.md)) |
| **FOC** | Field-oriented control: a Talon FX mode (Phoenix Pro license) that gives more torque. `PhoenixSettings.useFoc` |
| **FPGA time** | The Systemcore's microsecond clock, read live by `FpgaClock`; for measurements only, since replay does not reproduce it |
| **Hardware limit** | A limit switch read by the Talon FX itself; it cuts output toward the switch in the Talon's own loop (`HardwareLimits`) |
| **Held-piece sensor** | A simulated beam break or LaserCAN: says whether the sim holder has a piece (`HeldPieceSensor`) |
| **Homing** | Driving a mechanism slowly into its hard stop and zeroing the encoder there (`HardStopHoming`). The superstructure homes on the first enable |
| **Hood** | The adjustable plate or pivot that sets a shooter's launch angle; Starforge drives it as a pivot whose angle is the launch angle |
| **Hysteresis** | A gap between the on and off thresholds so a reading near one does not flicker |
| **IO layer** | The interface between a subsystem and its hardware (`ElevatorIO`). Has Real, Sim and None implementations |
| **Joint (superstructure)** | One mechanism as the superstructure drives it: a goal, at-goal, position, hold (`SuperstructureJoint`) |
| **kA** | Volts per unit/s² of acceleration |
| **kD** | Volts per unit/s of velocity error |
| **kG** | Volts to hold the mechanism against gravity (at horizontal for an arm) |
| **kP** | Volts per unit of position error (or per unit/s of velocity error in velocity control) |
| **kS** | Volts to overcome static friction, applied in the direction of motion |
| **kV** | Volts per unit/s of velocity |
| **Latency compensation** | Moving a camera frame's timestamp back to when the image was taken (`LatencyCompensation`) |
| **LED segment** | A named index range of the one LED strip; each shows its own winning state (`LedSegment`) |
| **LED state** | A name, priority and pattern the drivers can see (`LedState`) |
| **maple-sim** | A community physics simulator for FRC: drivetrain, game pieces, intakes. Pinned to 0.4.0-beta ([page 12](12-decisions.md)) |
| **MAXMotion** | REV's on-Spark motion profile: a trapezoid generated and followed in the Spark's 1 kHz loop. No exponential or S-curve form in REVLib 2026 |
| **MAXSwerve** | REV's swerve module: NEO or Vortex drive, NEO 550 steer, a through-bore on the steer Spark's data port (`SteerEncoderType.SPARK_DATA_PORT`) |
| **Mechanism rotation** | A Talon FX's position unit after `SensorToMechanismRatio`. One meter for Starforge elevators, one output turn for rotary mechanisms |
| **MegaTag2** | A Limelight pose solve that is given the robot's heading, so it measures only x and y (`PoseObservationType.MEGATAG_2`) |
| **Module (swerve)** | One wheel with its drive motor, steer motor and absolute encoder (`swerve/Module.java`) |
| **Motion Magic** | The Talon FX's built-in motion profile for position moves |
| **Mate (Onshape)** | A joint between two parts in an Onshape assembly: fastened, revolute, slider, ... `starforge cad` turns revolute and slider mates into mechanisms ([page 30](30-from-cad-to-sim.md)) |
| **Mount** | What a mechanism hangs from, for drawing poses (`MechanismMount`) |
| **Multi-tag** | A pose solved from two or more tags at once; it has no single-tag ambiguity |
| **NEO / NEO Vortex / NEO 550** | REV's brushless motors (`SparkMotorType`). NEO and NEO 550 report speed from hall sensors, the Vortex from an encoder |
| **Normally closed (NC)** | A switch whose contact is closed until pressed; a cut wire reads pressed, so it fails safe |
| **Onshape API keys** | An access and secret key from Onshape's developer portal, read from `ONSHAPE_ACCESS_KEY` / `ONSHAPE_SECRET_KEY`; never committed |
| **Odometry** | Tracking the robot's position from wheel encoders and the heading |
| **Operator relay** | `starforge operator-relay`: forwards the operator app's connection from the Driver Station laptop to the robot's NT4 server, bytes unchanged |
| **Operator selection** | The target and piece the operator chose, logged as inputs so replay sees it (`OperatorSelection`, decision D21) |
| **Overshoot** | How far a mechanism goes past its target |
| **Phoenix 6** | CTRE's library for Talon FX, CANcoder, Pigeon 2 and CANivore. Starforge builds against 26.1.2 |
| **Physics sub-tick** | One step of maple-sim inside a 20 ms robot loop (about 1 ms). The sim steer loop runs once per sub-tick |
| **Pigeon 2** | CTRE's IMU (gyro). The planned primary heading source |
| **Plant** | The physics model being controlled (`SimPlant`) |
| **Profile** | The smooth path of setpoints a position move follows (trapezoid or Expo) |
| **Projectile** | A launched game piece maple-sim flies through the air (`GamePieceProjectile`, made by a `ProjectileFactory`) |
| **Quadrature encoder** | A relative encoder with two phase-shifted signals (A, B) on two DIOs. `RelativeEncoderIOQuadrature` |
| **Re-plan** | What the superstructure does when the goal changes mid-edge: finish the edge, or go back along it if that is closer; never jump |
| **Reach time** | Time until a step first comes within tolerance (Starforge step test) |
| **Ready gate** | The checks that must all pass, debounced, before the robot feeds a shot; logs `Aiming/Ready` and `Aiming/BlockedBy` (`ReadyToShootGate`) |
| **Reflected inertia** | Inertia seen at the wheel: its own plus its share of the robot's mass at the tread, m/N · r² (`DriveMotorModel`) |
| **Reject reason** | Why a vision pose was dropped, logged per pose (`RejectReason`) |
| **Replay** | See deterministic replay |
| **Replayed time** | AdvantageKit's loop timestamp (`Logger.getTimestamp()`, `ReplayedClock`): the FPGA time at the start of the loop on the robot, the logged time in replay. Control logic reads it (D20) |
| **Rise time** | Time from 10% to 90% of a step (`starforge track`) |
| **Systemcore** | The NI robot controller used through 2026 |
| **Systemcore-side control** | A position loop computed on the Systemcore at 50 Hz that drives the Talon in voltage mode (`PivotIORioControl`) |
| **Runge-Kutta** | A numerical way to step a differential equation. Starforge's flywheel and roller sims use it to avoid native code |
| **Safety constraint** | A rule checked before a superstructure joint moves, such as "the pivot is stowed below 0.4 m" (`SafetyConstraint`) |
| **Seed and check** | The Talon runs on its rotor sensor; an external sensor sets (seeds) its position at boot and when still, and checks it while moving (`ExternalPositionSeed`) |
| **Sensor refresh group** | The list of Systemcore sensors read once per loop at the top of `robotPeriodic` (`SensorRefreshGroup`) |
| **Setpoint** | Where the controller wants the mechanism to be right now. The goal is where it ends up |
| **Settle time** | Time after which the value stays within tolerance |
| **Shoot on the move** | Scoring while driving by aiming at a virtual target (`ShootOnTheMove`, [page 28](28-aim-and-shoot.md)) |
| **Shot map** | A table from distance to flywheel speed, hood angle and time of flight (`ShotMap`, `InterpolatedShotMap`); fitted by `starforge shotmap` |
| **Slip current** | The drive stator current at which the wheels start to slip; Tuner X uses it as the drive current limit |
| **Smart current limit** | A Spark's motor-current limit in amps. Starforge sets it from `CurrentLimits.statorAmpsPerMotor`; Sparks have no supply limit |
| **Soft limit** | A position the controller will not drive past (`SoftLimits`) |
| **SPARK MAX / SPARK Flex** | REV's CAN motor controllers (`SparkControllerType`); the Flex docks onto a Vortex. Page 27 |
| **State graph** | The superstructure's states (nodes) and allowed transitions (edges); requests follow its shortest path (`StateGraph`) |
| **Stator current** | Current through the motor windings; sets torque. Limited per motor (`CurrentLimits`) |
| **Status frame** | A periodic CAN message a Spark sends (status 0 to 9), each with a period in ms (`SparkSignalPeriods`). Spark frames carry no timestamp |
| **Superstructure state** | A named pose with one goal per joint, such as Stow or L4 (`SuperstructureState`) |
| **Superstructure** | The mechanisms above the drivetrain moved together as one (`superstructure/Superstructure.java`, [page 24](24-add-a-superstructure.md)) |
| **Supply current** | Current drawn from the battery |
| **Swerve drive** | A drivetrain whose wheels each steer, so the robot moves in any direction while turning (`swerve/Drive.java`, [page 21](21-add-a-swerve-drive.md)) |
| **SysId** | WPILib's system identification: run voltage ramps and steps, then fit kS, kV, kA (kG) |
| **Systemcore** | The new FRC robot controller planned to replace the Systemcore |
| **T265** | An Intel RealSense tracking camera that reports its own pose. Orion's backup heading source (`T265Trust`) |
| **Talon FX** | CTRE's motor controller built into Kraken X60 and Falcon 500 motors |
| **Target grid** | A season's scoring targets as data: id, cell, pieces, blue scoring pose and superstructure state (`TargetGrid`); sent to the app as JSON |
| **Time of flight** | How long a launched piece takes to reach the target; shoot-on-the-move multiplies the robot's velocity by it |
| **Trapezoid profile** | Speed up at a fixed acceleration, cruise, slow down |
| **Tuner X / TunerConstants** | CTRE's tuning app and the swerve constants file it generates; `TunerSwerve` reads it |
| **Turret** | A shooter base that turns on the robot so the shot can be aimed without turning the drive (`mechanism/turret/Turret.java`) |
| **Twin check** | `starforge twin`: rolls a sim model forward from logged volts and finds where it misses the log |
| **Unwind** | A turret turning the long way round because the short way would cross its cable-wrap limit (`TurretGoalSelector`) |
| **Vendordep** | A JSON file in a robot's `vendordeps/` folder telling GradleRIO where to get a library |
| **Virtual target** | The point a moving robot aims at: the real target minus the robot's velocity times the time of flight, iterated until it stops moving |
| **Vision standard deviation** | How far off a vision pose might be; bigger means the estimator trusts it less. Starforge uses `b · d² / n` ([page 25](25-align-and-vision.md)) |
| **Voltage compensation** | A Spark setting that scales duty cycle to a fixed nominal voltage, so a duty cycle of 1 means 12 V at any battery voltage |
