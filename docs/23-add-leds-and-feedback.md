# 23. Add LEDs and driver feedback

This page adds an LED strip and controller rumble to a robot. Subsystems never touch the LEDs:
they hold a `FeedbackRequest` and switch it on or off, and one arbiter per output picks what the
drivers see. Library paths are relative to `starforge-lib/src/main/java/org/team11785/starforge/`.
The example code below was compiled against the library while this page was written.

## Hardware

| Hardware | Class | Connection | Status |
| --- | --- | --- | --- |
| WS2812-style strip (AddressableLED) | `feedback/led/io/LedIOAddressable.java` | Systemcore PWM; **one strip per Systemcore**, so daisy-chain and split with segments | Written; not run on hardware. Works in robot sim (sim GUI) *(inferred from WPILib docs)* |
| CTRE CANdle | `feedback/led/io/LedIOCandle.java`, `PhoenixCandleOutput.java`, `CandleConfig.java` | CAN, Phoenix 6 26.1.2 (CANdle is in Phoenix 6 since 2026: `com.ctre.phoenix6.hardware.CANdle`) | Written with on-device animations; translation unit-tested (`LedIOCandleTest`); not run on hardware |
| REV Blinkin | `feedback/led/io/LedIOBlinkin.java`, `BlinkinPattern.java`, `BlinkinPatternTable.java`, `SparkBlinkinSignal.java` | Systemcore PWM, one Blinkin per segment | Written; table from the REV Blinkin manual; tested with a fake signal (`LedIOBlinkinTest`); not run on hardware |
| Sim (in memory) | `feedback/led/LedIOSim.java` | none | Tested |
| None (replay, no lights) | `feedback/led/LedIONone.java` | none | Trivial |
| Xbox / PS controller rumble | `feedback/rumble/GenericHidRumbleOutput.java` | Driver Station | Written; logic tested with a fake output (`RumbleStatusTest`) |

## The priority idea

Many things want the LEDs at once: the intake has a piece, the drive is aligned, the battery is
low, an alert is up, endgame started. Instead of each one writing colors (and the last writer
winning by accident), each holds a **request** for a **state**. A state is a name, a priority and a
pattern (`feedback/led/LedState.java`). Each loop, for each segment, the arbiter picks the active
request with the highest priority; a tie goes to the one activated later
(`feedback/PriorityRequest.java:44`). With nothing active a segment shows the idle state.

```mermaid
flowchart LR
  subgraph Requests
    R1[Roller: PieceHeld 30]
    R2[Drive: Aligned 40]
    R3[Elevator: Height bar 5]
    R4[ErrorAlertStatus: Error 80]
    R5[DisabledStatus: Ready 15]
  end
  R1 --> A
  R2 --> A
  R3 --> A
  R4 --> A
  R5 --> A
  A[LedStatus.update<br/>highest active priority per segment] --> S1[Segment Left 0-39]
  A --> S2[Segment Top 40-79]
  A --> S3[Segment Right 80-119]
  S1 --> P[LedPixels int buffer<br/>pattern.render]
  S2 --> P
  S3 --> P
  P --> IO{{LedIO}}
  IO --> AL[LedIOAddressable]
  IO --> CA[LedIOCandle]
  IO --> BL[LedIOBlinkin]
  IO --> SIM[LedIOSim / None]
  A --> LOG[LEDs/segment/State, Priority, Pixels]
```

A request is level-triggered: call `setActive(condition)` every loop. `activateFor(seconds)` shows
a state for a fixed time (`feedback/FeedbackActivation.java`). The pick itself is
`RequestArbitration.pickActive` (`feedback/RequestArbitration.java:10`) called from
`SegmentRequests.pickAndRender` (`feedback/led/SegmentRequests.java:33`):

```java
PriorityRequest<LedState> winner = RequestArbitration.pickActive(requests, nowMicroseconds);
LedState chosen = winner == null ? idleState : winner.state();
```

### Built-in states

`DefaultLedStates` (`feedback/led/status/DefaultLedStates.java`) builds these; priorities are in
`feedback/led/LedPriority.java`. `RobotStatusLeds.install` (`feedback/led/status/RobotStatusLeds.java:14`)
wires the robot-wide ones to their sources.

| State | Priority | Pattern | Switched by |
| --- | --- | --- | --- |
| Brownout | 90 | red blink, 0.15 s | `BatteryStatus`: the logged `RobotStatus/Battery/BrownedOut`, held 2 s |
| Error | 80 | red breathe, 1 s | `ErrorAlertStatus`: any active WPILib `Alert` of type error |
| LowBattery | 70 | orange blink, 1 s | `BatteryStatus`: disabled and below 12.3 V for 10 loops in a row (`LOW_CONFIRM_LOOPS`), so the sim's 12.0 V on the first loop does not flash it |
| Endgame | 60 | yellow bar draining to 0 at the buzzer | `EndgameStatus`: enabled teleop, match time in (0, 20] s |
| Aligned | 40 | white blink, 0.2 s | your code |
| PieceHeld | 30 | solid green | your code |
| Intaking | 20 | orange chase | your code |
| ReadyRed / ReadyBlue / ReadyNoAlliance | 15 | green chase over the alliance color | `DisabledStatus`: disabled, no error or warning alerts |
| DisabledRed / DisabledBlue / DisabledNoAlliance | 10 | alliance color breathe, 3 s | `DisabledStatus`: disabled with alerts |
| Idle | 0 | dim white | nothing else active |

Error and brownout beat mechanism states on purpose: they mean "stop and look". If you want match
feedback to win during a match, build your own `LedState`s with other priorities; `LedPriority`
leaves gaps for that.

**Replay.** Every source reads logged inputs only, so an AdvantageKit replay shows the same LEDs
(decision D20 on [page 12](12-decisions.md)). The battery is read through `BatteryIO` and logged
under `RobotStatus/Battery` (`AdvantageKitStatusInputs.battery()`); alert counts are logged under
`RobotStatus/Alerts` (`AdvantageKitStatusInputs.alerts(source)`), because NetworkTables is not
replayed; the Driver Station (enabled, alliance, match time) is replayed by AdvantageKit itself.
`RobotStatusLeds.install` adds the battery and the alert counts as the first sources, so they are
read before any status (`RobotStatusLeds.java:18`). Give `LedStatus`, `RumbleStatus` and
`NetworkTablesAlertCounts` a `ReplayedClock`, never `FpgaClock`. `RobotStatusReplayTest` records a
match, replays it on a host whose battery reads 12.0 V and checks every frame matches.

Alert counts come from `NetworkTablesAlertCounts`, which reads the arrays WPILib publishes under
`/SmartDashboard/Alerts/errors` and `warnings` (WPILib's `Alert` has no public count). Reading an NT
string array allocates, so it re-reads at most every 0.5 s. `RegisteredAlertCounts` counts a list of
`Alert` objects you pass in, with no allocation.

### Patterns

All in `feedback/led/pattern/`. Colors are packed `0xRRGGBB` ints (`RgbColor`); time is seconds
since the request started, so a blink always starts "on" and tests are deterministic.

| Pattern | What it does | Cost per loop |
| --- | --- | --- |
| `SolidPattern(color)` | fill | one loop over the segment |
| `BlinkPattern(on, off, period)` | on for the first half of each period | same |
| `BreathePattern(color, period)` | off → full → off; 64 brightness steps precomputed (`BreathePattern.java:13`) | table lookup + fill |
| `ChasePattern(color, background, lit, spacing, ledsPerSecond)` | groups of lit LEDs moving along | one `floorMod` per LED |
| `ProgressBarPattern(fill, empty, ProgressSource)` | first `fraction` of the segment filled: elevator height, flywheel spin-up | two fills |
| `WpilibLedPattern(LEDPattern)` | any WPILib 2027 `LEDPattern` (rainbow, gradient, scroll) | WPILib's; may allocate, reads `RobotController` time |

WPILib 2027 has the `LEDPattern` API (`edu.wpi.first.wpilibj.LEDPattern`, checked in
`wpilibj-java-2026.2.1`). Starforge's own patterns do not use it because its factories call
`HAL.report` (no plain JUnit) and its time comes from `RobotController`. The adapter lets you use
WPILib's catalog when you want it.

## Wire it into a robot

The example has three 40-LED segments on one 120-LED strip: the elevator shows its height on the
top segment while it moves, the intake's piece sensor lights the sides, and drive alignment
blinks everything. Piece acquired and aligned also rumble the driver's controller.

The mechanism side only knows `FeedbackRequest`s. This is the robot's "subsystem requests a state"
code:

```java
import org.team11785.starforge.feedback.FeedbackSource;
import org.team11785.starforge.mechanism.elevator.Elevator;
import org.team11785.starforge.mechanism.roller.Roller;

/** Turns mechanism state into feedback requests. Knows nothing about LEDs or rumble. */
public class MechanismFeedback implements FeedbackSource {
  private final Roller intake;
  private final Elevator elevator;
  private final HeadingAlignment alignment;
  private final MechanismRequests requests;

  public MechanismFeedback(
      Roller intake, Elevator elevator, HeadingAlignment alignment, MechanismRequests requests) {
    this.intake = intake;
    this.elevator = elevator;
    this.alignment = alignment;
    this.requests = requests;
  }

  @Override
  public void update() {
    boolean hasPiece = intake.hasPiece();
    requests.pieceHeld().setActive(hasPiece);
    requests.intaking().setActive(intake.isRunning() && !hasPiece);
    requests.elevatorMoving().setActive(!elevator.atGoal());
    requests.aligned().setActive(hasPiece && alignment.isAligned());
  }
}
```

```java
import org.team11785.starforge.feedback.FeedbackRequest;

/** The requests the mechanisms drive. */
public record MechanismRequests(
    FeedbackRequest pieceHeld,
    FeedbackRequest intaking,
    FeedbackRequest elevatorMoving,
    FeedbackRequest aligned) {}
```

The progress bar and alignment check are small robot classes (no lambdas):

```java
import org.team11785.starforge.feedback.led.pattern.ProgressSource;
import org.team11785.starforge.mechanism.elevator.Elevator;

/** The elevator's height as a fraction of its travel, for a progress bar. */
public class ElevatorHeightProgress implements ProgressSource {
  private final Elevator elevator;
  private final double maxHeightMeters;

  public ElevatorHeightProgress(Elevator elevator, double maxHeightMeters) {
    this.elevator = elevator;
    this.maxHeightMeters = maxHeightMeters;
  }

  @Override
  public double fraction() {
    return elevator.heightMeters() / maxHeightMeters;
  }
}

import org.wpilib.math.util.MathUtil;
import org.team11785.starforge.swerve.Drive;

/** Whether the drive faces a target heading within a tolerance. */
public class HeadingAlignment {
  private final Drive drive;
  private final double toleranceRadians;
  private double targetRadians;

  public HeadingAlignment(Drive drive, double toleranceRadians) {
    this.drive = drive;
    this.toleranceRadians = toleranceRadians;
  }

  public void setTargetRadians(double radians) {
    targetRadians = radians;
  }

  public boolean isAligned() {
    double error = MathUtil.angleModulus(drive.getRotation().getRadians() - targetRadians);
    return Math.abs(error) < toleranceRadians;
  }
}
```

One robot class builds the arbiters and hands out the requests:

```java
import edu.wpi.first.wpilibj.XboxController;
import java.util.List;
import org.team11785.starforge.diagnostics.MicrosecondClock;
import org.team11785.starforge.diagnostics.ReplayedClock;
import org.team11785.starforge.feedback.CombinedFeedbackRequest;
import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.led.AdvantageKitLedRecorder;
import org.team11785.starforge.feedback.led.LedIO;
import org.team11785.starforge.feedback.led.LedPriority;
import org.team11785.starforge.feedback.led.LedSegment;
import org.team11785.starforge.feedback.led.LedState;
import org.team11785.starforge.feedback.led.LedStatus;
import org.team11785.starforge.feedback.led.io.LedIOAddressable;
import org.team11785.starforge.feedback.led.pattern.ProgressBarPattern;
import org.team11785.starforge.feedback.led.pattern.RgbColor;
import org.team11785.starforge.feedback.led.status.AdvantageKitStatusInputs;
import org.team11785.starforge.feedback.led.status.BatteryStatus;
import org.team11785.starforge.feedback.led.status.DefaultLedStates;
import org.team11785.starforge.feedback.led.status.DriverStationMatchState;
import org.team11785.starforge.feedback.led.status.EndgameCountdown;
import org.team11785.starforge.feedback.led.status.MatchState;
import org.team11785.starforge.feedback.led.status.NetworkTablesAlertCounts;
import org.team11785.starforge.feedback.led.status.RobotStatusInputs;
import org.team11785.starforge.feedback.led.status.RobotStatusLeds;
import org.team11785.starforge.feedback.rumble.AdvantageKitRumbleRecorder;
import org.team11785.starforge.feedback.rumble.DefaultRumbleStates;
import org.team11785.starforge.feedback.rumble.GenericHidRumbleOutput;
import org.team11785.starforge.feedback.rumble.RumbleStatus;
import org.team11785.starforge.mechanism.elevator.Elevator;
import org.team11785.starforge.mechanism.roller.Roller;

/** LEDs and driver rumble for the whole robot. Call {@link #update()} after the scheduler. */
public class RobotFeedback {
  private static final int LED_PWM_PORT = 9;
  private static final int STRIP_LENGTH = 120;
  private static final int ELEVATOR_PRIORITY = LedPriority.IDLE + 5;
  private static final double ELEVATOR_MAX_METERS = 1.83;

  private static final LedSegment LEFT = new LedSegment("Left", 0, 40);
  private static final LedSegment TOP = new LedSegment("Top", 40, 40);
  private static final LedSegment RIGHT = new LedSegment("Right", 80, 40);
  private static final List<LedSegment> SEGMENTS = List.of(LEFT, TOP, RIGHT);

  private final LedStatus leds;
  private final RumbleStatus rumble;

  public RobotFeedback(
      Elevator elevator, Roller intake, HeadingAlignment alignment, XboxController driver) {
    MicrosecondClock clock = new ReplayedClock();
    MatchState match = new DriverStationMatchState();
    EndgameCountdown endgame =
        new EndgameCountdown(match, EndgameCountdown.DEFAULT_ENDGAME_SECONDS);
    DefaultLedStates states = new DefaultLedStates(endgame);
    LedIO io = new LedIOAddressable(LED_PWM_PORT, STRIP_LENGTH);
    leds =
        new LedStatus(
            STRIP_LENGTH,
            SEGMENTS,
            states.idle(),
            io,
            new AdvantageKitLedRecorder(SEGMENTS),
            clock);
    rumble =
        new RumbleStatus(
            new GenericHidRumbleOutput(driver),
            new AdvantageKitRumbleRecorder("Rumble/Driver"),
            clock);

    RobotStatusLeds.install(
        leds,
        states,
        new RobotStatusInputs(
            AdvantageKitStatusInputs.alerts(
                new NetworkTablesAlertCounts(NetworkTablesAlertCounts.DEFAULT_GROUP, clock)),
            AdvantageKitStatusInputs.battery(),
            match,
            endgame,
            BatteryStatus.DEFAULT_LOW_RESTING_VOLTS));

    DefaultRumbleStates rumbles = new DefaultRumbleStates();
    LedState elevatorHeight =
        new LedState(
            "ElevatorHeight",
            ELEVATOR_PRIORITY,
            new ProgressBarPattern(
                RgbColor.PURPLE,
                RgbColor.OFF,
                new ElevatorHeightProgress(elevator, ELEVATOR_MAX_METERS)));
    FeedbackRequest pieceHeld =
        new CombinedFeedbackRequest(
            leds.request(states.pieceHeld(), LEFT, RIGHT), rumble.request(rumbles.pieceAcquired()));
    FeedbackRequest aligned =
        new CombinedFeedbackRequest(
            leds.request(states.aligned()), rumble.request(rumbles.aligned()));
    MechanismRequests requests =
        new MechanismRequests(
            pieceHeld,
            leds.request(states.intaking(), LEFT, RIGHT),
            leds.request(elevatorHeight, TOP),
            aligned);
    leds.addSource(new MechanismFeedback(intake, elevator, alignment, requests));
  }

  public void update() {
    leds.update();
    rumble.update();
  }
}
```

Call `robotFeedback.update()` in `robotPeriodic` **after** `CommandScheduler.getInstance().run()`,
so the requests reflect this loop's mechanism state. `LedStatus.update()`
(`feedback/led/LedStatus.java:62`) first updates every added source, then picks, renders, records
and calls the IO.

### Choosing the IO

Pick the IO by mode the same way as mechanism IOs:

| Mode | Strip on PWM | CANdle | Blinkin |
| --- | --- | --- | --- |
| Real | `LedIOAddressable(port, length)` | `LedIOCandle(new PhoenixCandleOutput(config), segments, config.firstStripLed())` | `LedIOBlinkin(DefaultBlinkinPatterns.tableFor(states), new SparkBlinkinSignal(port), ...)` |
| Sim | `LedIOAddressable` again: the sim GUI draws it | `LedIOSim(length)` | `LedIOSim(length)` |
| Replay | `LedIONone` | `LedIONone` | `LedIONone` |

**CANdle details.** Each segment uses its own animation slot (at most 8 segments,
`LedIOCandle.ANIMATION_SLOTS`). Blink, breathe and chase run on the CANdle as `StrobeAnimation`,
`SingleFadeAnimation` and `LarsonAnimation`, sent once when the state changes
(`feedback/led/io/CandleSegmentWriter.java:73`). Solid and progress bar are `SolidColor` runs, sent
when they change; a progress bar is resent only when its filled LED count changes
(`CandleSegmentWriter.java:110`). Other patterns go as runs of equal rendered pixels, which can be
many CAN frames for a rainbow. All requests are one-shot (0 Hz). Indices 0-7 are the CANdle's
onboard LEDs, so a strip hanging off it starts at `firstStripLed = 8`. The strobe's off color is
always black, and the Larson "chase" bounces one pocket instead of repeating groups: the CANdle
shows an approximation of the logged pixels.

**Blinkin details.** A Blinkin runs its own patterns, so it shows the table's pattern for the
segment's state, not pixels. The PWM value is written every loop.

## Rumble

`RumbleStatus` (`feedback/rumble/RumbleStatus.java:36`) is the same design for one controller:
requests for `RumbleState`s (name, priority, `RumblePattern`), the highest active one wins, the
output is written only when the strength changes. A timed pattern (`PulseRumble`) that has played
out stops competing even while its request is still set (`RumbleStatus.java:61`), so
`setActive(hasPiece)` rumbles once when the piece arrives, not for as long as it is held.

| Default | Priority | Pattern |
| --- | --- | --- |
| PieceAcquired | 20 | two 0.12 s pulses at full strength, 0.08 s apart |
| Aligned | 10 | steady 0.4 while requested |

`CombinedFeedbackRequest` drives an LED request and a rumble request from one call, as in the
example. Tests: `RumbleStatusTest`.

## See it in sim and in AdvantageScope

- **Sim GUI.** With `LedIOAddressable` in sim, WPILib's simulation GUI shows the strip under
  *Hardware → Addressable LEDs* *(inferred from WPILib docs; not opened while writing this page)*.
- **AdvantageScope.** AdvantageScope 2026 has no LED tab (its tab list: Line Graph, 2D Field, 3D
  Field, Table, Console, Statistics, Video, Joysticks, Swerve, Mechanism, Points, Metadata). Drag
  `LEDs/<segment>/State` onto a Line Graph's discrete fields to see which state the drivers saw
  when; drag `LEDs/<segment>/Pixels` (int array of `0xRRGGBB`) into a Table to read exact colors.
  `Rumble/Driver/State` and `Strength` work the same way. Every key is listed in
  [Appendix B](18-appendix-logged-keys.md#leds-and-rumble).

## Performance

`LedStatusAllocationTest.tenThousandLoopsAllocateNothing` runs a 120-LED strip with 3 segments for
10,000 loops with chase, blink, breathe and a moving progress bar all active and requests switching
every 37 loops, through `LedIOSim`. It reads the thread's allocated bytes with HotSpot's
`com.sun.management.ThreadMXBean` and asserts at most 1 KiB over the 10,000 loops. Measured while
writing this page (WPILib 2027 JDK, desktop):

| Measure | Result |
| --- | --- |
| Allocated over 10,000 loops | 72 bytes total (the measurement itself; 0 per loop) |
| Time per loop | about 1.7 µs on a desktop |

On a Systemcore expect roughly 10 to 20 times slower *(inferred)*, still well under 0.1 ms. Not
measured here: AdvantageKit's own cost of recording three `int[40]` outputs per loop, and
`AddressableLED.setData`. How it stays allocation-free:

- one `LedPixels` `int[]` for the strip, one logged `int[]` per segment, one `LedFrame`, all built in
  the constructor;
- requests are created at startup; arbitration loops lists by index (no iterators);
- breathe colors are a 64-entry table built in the constructor; colors are `int`s, not `Color`s;
- the CANdle IO reuses one Phoenix request object per control type and caches `RGBWColor`s
  (`CandleColorCache`), because `RGBWColor` is immutable.
