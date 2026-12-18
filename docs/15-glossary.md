# 15. Glossary

Words used in the code and in this Book, in alphabetical order.

| Term | Meaning |
| --- | --- |
| **AdvantageKit (AKit)** | A logging library by team 6328. Logs every input so a match can be replayed. Starforge builds against 26.0.2 |
| **AdvantageScope** | The app for viewing `.wpilog` files: graphs, 3D robot, mechanism component poses |
| **Align assist** | The driver translates while the robot aims itself (`AlignAssist`); optionally snapped to a lane (`LaneSnap`) |
| **Alliance flip** | Turning a blue-alliance pose into the red one through the field's symmetry (`FieldSymmetry`, `AllianceFlippedGoal`) |
| **Ambiguity** | For a single AprilTag, how likely the pose solver picked the wrong one of two possible poses (0 to 1). `VisionTrust` rejects > 0.3 |
| **AprilTag** | The square fiducial markers on the field that cameras use to find the robot's pose |
| **`@AutoLog`** | AdvantageKit annotation. It generates `<Name>AutoLogged`, which writes each field of an inputs class to the log |
| **`@AutoLogOutput`** | AdvantageKit annotation that logs a method's return value each loop. Only read in allowed packages: robots call `StarforgeAutoLogOutputs.allow()` for the library's |
| **Back-EMF** | The voltage a spinning motor makes, proportional to its speed. kV is mostly back-EMF |
| **Bumper side** | Which side of the robot an intake zone sits on (`IntakeZoneSpec.side`: front, back, left, right) |
| **CAN / CAN FD** | The wiring bus motor controllers and sensors talk on. CAN FD is the faster version a CANivore supports |
| **CANivore** | CTRE's USB-to-CAN FD adapter: a second, faster CAN bus with its own name (the `busName` in `CanMotorIds`) |
| **Cascade rigging** | Elevator rigging where all stages move together at fixed fractions (`CascadeStages`) |
| **Continuous rigging** | Elevator rigging where the carriage climbs first and picks up stages in turn (`ContinuousStages`) |
| **Drive to pose** | Driving the robot to a field pose under motion profiles (`DriveToPoseController`, [page 25](25-align-and-vision.md)) |
| **DriveInput** | What any controller gives the drive commands: forward, left and counter-clockwise in [-1, 1] (`input/DriveInput.java`) |
| **Deterministic replay** | Running robot code on a log and getting exactly the same outputs. Needs all decisions to use logged inputs only |
| **Expo (Motion Magic Expo)** | A Motion Magic profile shaped by the kV/kA model instead of fixed velocity and acceleration (`ProfileShape.EXPONENTIAL`) |
| **Feedforward** | Voltage computed from physics (kS, kG, kV, kA) before any error exists |
| **Feedback** | Voltage computed from the error between setpoint and measurement (kP, kD) |
| **FOC** | Field-oriented control: a Talon FX mode (Phoenix Pro license) that gives more torque. `PhoenixSettings.useFoc` |
| **FPGA time** | The roboRIO's microsecond clock. `FpgaClock` |
| **IO layer** | The interface between a subsystem and its hardware (`ElevatorIO`). Has Real, Sim and None implementations |
| **Held-piece sensor** | A simulated beam break or LaserCAN: says whether the sim holder has a piece (`HeldPieceSensor`) |
| **kA** | Volts per unit/s² of acceleration |
| **kD** | Volts per unit/s of velocity error |
| **kG** | Volts to hold the mechanism against gravity (at horizontal for an arm) |
| **kP** | Volts per unit of position error (or per unit/s of velocity error in velocity control) |
| **kS** | Volts to overcome static friction, applied in the direction of motion |
| **kV** | Volts per unit/s of velocity |
| **Latency compensation** | Moving a camera frame's timestamp back to when the image was taken (`LatencyCompensation`) |
| **maple-sim** | A community physics simulator for FRC: drivetrain, game pieces, intakes. Pinned to 0.4.0-beta ([page 12](12-decisions.md)) |
| **Mechanism rotation** | A Talon FX's position unit after `SensorToMechanismRatio`. One meter for Starforge elevators, one output turn for rotary mechanisms |
| **MegaTag2** | A Limelight pose solve that is given the robot's heading, so it measures only x and y (`PoseObservationType.MEGATAG_2`) |
| **Motion Magic** | The Talon FX's built-in motion profile for position moves |
| **Mount** | What a mechanism hangs from, for drawing poses (`MechanismMount`) |
| **Module (swerve)** | One wheel with its drive motor, steer motor and absolute encoder (`swerve/Module.java`) |
| **Multi-tag** | A pose solved from two or more tags at once; it has no single-tag ambiguity |
| **Odometry** | Tracking the robot's position from wheel encoders and the heading |
| **Overshoot** | How far a mechanism goes past its target |
| **Physics sub-tick** | One step of maple-sim inside a 20 ms robot loop (about 1 ms). The sim steer loop runs once per sub-tick |
| **Phoenix 6** | CTRE's library for Talon FX, CANcoder, Pigeon 2 and CANivore. Starforge builds against 26.1.2 |
| **Projectile** | A launched game piece maple-sim flies through the air (`GamePieceProjectile`, made by a `ProjectileFactory`) |
| **Pigeon 2** | CTRE's IMU (gyro). The planned primary heading source |
| **Plant** | The physics model being controlled (`SimPlant`) |
| **Profile** | The smooth path of setpoints a position move follows (trapezoid or Expo) |
| **Reach time** | Time until a step first comes within tolerance (Starforge step test) |
| **Reject reason** | Why a vision pose was dropped, logged per pose (`RejectReason`) |
| **Replay** | See deterministic replay |
| **Reflected inertia** | Inertia seen at the wheel: its own plus its share of the robot's mass at the tread, m/N · r² (`DriveMotorModel`) |
| **Rise time** | Time from 10% to 90% of a step (`starforge track`) |
| **roboRIO** | The NI robot controller used through 2026 |
| **Runge-Kutta** | A numerical way to step a differential equation. Starforge's flywheel and roller sims use it to avoid native code |
| **Slip current** | The drive stator current at which the wheels start to slip; Tuner X uses it as the drive current limit |
| **Setpoint** | Where the controller wants the mechanism to be right now. The goal is where it ends up |
| **Settle time** | Time after which the value stays within tolerance |
| **Soft limit** | A position the controller will not drive past (`SoftLimits`) |
| **Stator current** | Current through the motor windings; sets torque. Limited per motor (`CurrentLimits`) |
| **Supply current** | Current drawn from the battery |
| **SysId** | WPILib's system identification: run voltage ramps and steps, then fit kS, kV, kA (kG) |
| **Swerve drive** | A drivetrain whose wheels each steer, so the robot moves in any direction while turning (`swerve/Drive.java`, [page 21](21-add-a-swerve-drive.md)) |
| **Systemcore** | The new FRC robot controller planned to replace the roboRIO |
| **Tuner X / TunerConstants** | CTRE's tuning app and the swerve constants file it generates; `TunerSwerve` reads it |
| **T265** | An Intel RealSense tracking camera that reports its own pose. Orion's backup heading source (`T265Trust`) |
| **Talon FX** | CTRE's motor controller built into Kraken X60 and Falcon 500 motors |
| **Trapezoid profile** | Speed up at a fixed acceleration, cruise, slow down |
| **Twin check** | `starforge twin`: rolls a sim model forward from logged volts and finds where it misses the log |
| **Vendordep** | A JSON file in a robot's `vendordeps/` folder telling GradleRIO where to get a library |
| **`.wpilog`** | WPILib's binary log format. AdvantageKit writes it; the Starforge tools read it |
| **Vision standard deviation** | How far off a vision pose might be; bigger means the estimator trusts it less. Starforge uses `b · d² / n` ([page 25](25-align-and-vision.md)) |
