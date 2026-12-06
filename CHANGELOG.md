# Changelog

What changed in each version. Newest first. How to update: [Keep it up to date](docs/02-keep-up-to-date.md).

## Unreleased

### Fixed

- Flywheel Tuner: a speed reading one step out of the ready band no longer counts as "said at speed, then lost it
  right away". A real hub's reading can jump between two steps, so on a real robot every test could fail on this alone.
- Group Shot Tuner: a camera gap of up to 0.5 s (the launcher's own limit) no longer voids a group. The balls fly
  through the camera's view, so every group was thrown out.

### Added

- Group Shot Tuner: when the check shots at a spot miss, change the speed there with the D-pad (it suggests 1% for
  each short or long ball) and shoot 4 again. The other spots keep their shots and groups. The end shows the new
  shot table to copy.
- Flywheel Tuner: when today's `kI` is 0, it also tries the best `kP` with `kI` 0.02, 0.05 and 0.15, and tests the
  best one with `kI` on the LOW battery too. Each test also saves `holdVolts`, the battery while it held the speed.

## v0.48.0 - 2026-11-23

### Added

- INIT menu number and angle lines: `InitMenu.number(...)`, `InitMenu.angle(...)`, `getNumber(...)`, and
  in autos `Steps.menuNumber(...)`, `Steps.menuAngle(...)`, `Steps.number(...)`, `EasyAuto.number(...)`. Tap the D-pad for one
  step, hold it to step fast. For fine choices, such as a distance in 1 in steps. Right and left together do nothing. The smallest step is 0.001. Old menu lines do not change.
- The shot table can guess speeds a little past your tested rows, when you turn it on. `Tunables.Launcher`
  `extendTableEnds` (false) continues each end's line up to `extendMaxRpm` (0.8 x the motor's top speed). The screen
  says "estimated", and "estimated, speed limited" past the limit. The aim locks on an estimate that is not limited,
  and not, closer than the first row, under half of the first row's speed.
  `ShotTable.extendEnds`, `isEstimated`, `reaches`, `isSpeedLimited`; `covers` still means tested.
- A flywheel can try full power to win back its speed after a shot (bang-bang, not proven on a real robot yet).
  `speedControl = "BANG_BANG"` (default "PID"), with `bangKs`, `bangKv`, `bangFullBelowRpm`, `bangCoastAboveRpm`,
  `bangHysteresisRpm`, `bangMaxPower`. It coasts above the speed and never reverses, always writes 0 on stop, skips
  full power after a late loop, and latches a fault for a bad speed reading until switched off and on. A stop or a
  pause lets the wheel coast (FLOAT, never brake). An eject waits up to 10 s for the coast. New classes `control.FlywheelBangBang` and `safety.EncoderGuard`.
  With no `bangKv` written, it starts from the team's written `kF` (`kF` x counts per turn / 60 / 32767 x
  `nominalVolts`), else from the catalog. INIT says which, and that it is not tuned.
- Holding fire can feed an aimed group without stopping (not proven on a real robot yet). `continuousOnHold` (false),
  `continuousMaxSec` (3), `continuousFeedPower`, `continuousBoostRpm` (0). A tap still fires one and tap-then-hold
  still sprays. It starts only when the camera itself sees the goal (the odometry backup does not count), with a
  strict aim and READY; it keeps its speed, stops the feed at once on release or a safety end (the camera not seeing
  the goal for 0.5 s is one), and never restarts by itself. A press let go just after `holdSec`, before the group
  started, is a tap. New `launcher.ContinuousFire`, `launcher.ShotSight`,
  `Aim.shotSight()`, a continuous feed in `Feeder`, and `EasyTeleOp.screensShown`.
- The Flywheel Tuner (experimental, in Tune and check for a robot with a launcher): it tests PID and bang-bang
  settings on the launcher's own flywheel and gives the best of each, with all six bang-bang numbers and `kP`, `kI`,
  `kD`, `kF`. It never feeds: a pretend shot turns the power off until the wheel lost one ball's speed: the new
  `Tunables.Launcher.ballDropRpm` (only the tuners read it), else `shotDropRpm`. When that drop is too small to time
  (less than `readyBandRpm` + 2 speed-reading steps), it does not rank by the time back at speed, and says so. A 3 s
  countdown after A; any button, help or STOP stops it at once; A goes on from the test it was on. A FULL battery
  run, a LOW battery run and a driving check (the sticks at half power; with no drive it is skipped). Safety: over
  9 A for 1 s in any powered test, or 2 readings in a row under 10 V, stops the run (the finished tests are kept);
  a PID step down that would brake hard fails before it is sent; full power and the steady powers reach every
  motor of a two-motor flywheel. Each test is saved in `flywheel-tuner.txt` and read
  back after a power cycle. New `finders.FlywheelTunerOpMode`, `FlywheelSetting`, `FlywheelTuneResults` (the Group
  Shot Tuner reads its winners), and `Flywheel.getCountsPerRev`, `getSettleTime`. The Flywheel Finder points to it.
- The Group Shot Tuner (experimental, in Tune and check for a robot with a launcher and a camera with `goal(...)`):
  it shoots real balls in groups of 4 fed with no break (Continuous fire), with the Flywheel Tuner's best PID and
  best bang-bang settings (and today's when they differ), and finds the one that scores every ball. It uses the
  match's camera, lighting test and alliance, the code's shot table (no trim) and the code's `cameraOffset`; a saved
  offset that differs stops every shot from counting, and the screen says how to fix it. At each spot (the table's
  first row, halfway, its last row): 4 check shots with today's settings (3 must score), then 3 counted groups per
  setting. A group that was not aimed at the start, lost the aim or the goal, saw a setting change or stopped early
  does not count and runs again. The person enters scored / short / long / left / right; the advice judges whole
  groups (short while the wheel lost speed: a boost of 50, then 100 RPM; a slower feed of 90%, then 80%, last). The
  result is DONE with the exact lines (`speedControl`, the control's numbers, `continuousOnHold`,
  `continuousBoostRpm`, `continuousFeedPower`), or NOT DONE with the best score. Each shot and group is saved in
  `group-shot-tuner.txt` and read back after a power cycle; a change of the table (speeds or hood angles), aim
  offset, feed or alliance starts a new session. Flywheel Tuner results made with other settings are not used (the
  screen says to run it again). The slower feed is tried for every setting it tests. A bad speed reading stops it
  with the fix on the screen. New `finders.GroupShotTunerOpMode`; the robot `Launcher`'s `nonstopFeedPower()` and
  `usesDistance()` are public.
- The tuners that shoot (the Group Shot Tuner after A, the Shot Tuner at LB) start a feed stop and an always-on feed
  wheel themselves: they set the robot up without starting it, so before this the stop never opened. New
  `Launcher.startFeedForTuner()`, `Launcher.ballDropRpm()`, `Flywheel.getMotors()`.
- The simulator can copy a real robot's jumpy, late speed reading: the scenario lines `set sensor` and `set loop`.
  `set tunable` can set a word too. New checks: `expect motor NAME lowest` (the lowest power since INIT) and
  `expect servo NAME power` (a continuous servo).
- For tools of your own: `FinderResults.setTunable` (now also for a word: `"\"PID\""` gives a `String` line), `done` and `notDone`; `FinderOpMode.waitForRelease`
  and `stoppedWords`; `RobotTelemetry.discard`; `AimController.getOffset`, `Turret.getCameraOffset`, and
  `AimTunerOpMode.robot()` and `startOffsetDeg()`; `FlywheelFinderOpMode.bangBangMotors()`.

### Changed

- A stop reaches the other devices when one fails: both servos of a two-servo feeder, every part behind a feed stop,
  and the flywheel when setting its brake fails in a pause.

Nothing old in TeleOp or autonomous changes unless you turn one of the new settings on. The tuners and checks below
changed for everyone.

- Every tuner and check has new words for a first-season student. Before ▶ each says what moves and how to stop it.
  Each screen shows the one thing to do now; the rest is on help (GUIDE, or hold START 1 s). Numbers have units,
  directions are words, and PID and BANG_BANG are "Hub control (PID)" and "On/off control (BANG_BANG)".
- Results start with DONE or NOT DONE, then "Open Tunables.java, find class X." and the exact Java lines to change,
  one version only. A standalone Servo, Motor or Flywheel Finder gives helper code; Tune and check gives Tunables
  lines. Lines that are not ready yet come under "When it says DONE".
- After STOP, each tool shows a STOPPED screen with its status, its lines and where it saved them.
- The Motor Direction Check shows the whole `.reversed(...)` line. The Encoder Check gives a next step for each fault.
- The Characterizer, the Camera Fix Check and the Speed Test say "Advanced: you can skip this".
- The Aim Tuner starts from the camera offset in your code (not 0) and says so. B also stops the launcher.
- The Shot Tuner says how many rows in your code its new rows replace. It never mixes old rows in.
- The tuning menu: Y asks first, and a second Y erases. A copy page shows the exact lines.
- The flywheel's untuned bang-bang note: "Not tuned yet: it may NOT hold the exact speed."
- The Flywheel Finder says "This tool tunes PID only." to a robot with `speedControl = "BANG_BANG"`.

### Fixed

- A held stick or button no longer moves a part when a tool starts, when you pick another device, or when help
  closes (Hardware Check, Odometry Tuner, and every finder).
- Hood Finder: a motor hood takes its zero when you press A on the stop, not at setup.
- Move Tuner: it no longer says OK when it could not fix the lag, and a move that did not finish no longer passes.
  `MoveMath.suggestMoveTurn` has a 5-argument form for that.
- Odometry Tuner: a failed loop check removes the earlier `checked = true` line.
- Feed Time Finder: no copy line before 5 shots.
- Piece Tuner: a failed remeasure removes the old line, and help no longer closes the sensors.
- Tuning menu: "copy, then Y" no longer goes back to old numbers that were not installed.
- Shot Tuner: no "-0", and with a following turret it says "point it yourself" (it does not turn the turret).
- Flywheel Finder help no longer talks about a feeder. Its starting numbers are NOT DONE until the speed holds.
- Tune and check lists the Hood Finder for a launcher's hood, and the Piece Tuner for sensors in Pieces.
- Drive Tuner: a rerun or a new wheel size clears the old calibrated and strafe results.
- Simulator tests: a folder of scenario files run together (`./gradlew :sim:scenario -Pfile=<folder>`) failed a
  different 1 to 3 files each time, though each passed alone. A `set pose` (or `set piece`, `push`) right after
  `init` could run before the physics had put the robot on its INIT spot, and the physics then put it there
  anyway: the robot stood on the start spot, not where the test put it. Now each hand move puts the robot on its
  INIT spot first. An `init` right after another OpMode's INIT also waits for the new OpMode's own first screen,
  not the old one's last. The same on the page (a drag right after INIT, the auto builder's Run).

## v0.47.0 - 2026-11-21

### Changed

- The Shot Tuner aims and sees like a match. With your robot in five files and a camera with `goal(...)`, it uses
  the robot's own camera and aim: the camera's lighting test runs in INIT (hold Y 0.5 s to run it again; a short Y
  press still changes what the D-pad changes), you choose the alliance in INIT (X blue, B red) and only that
  alliance's goal counts, and RB turns the whole robot to the goal with TeleOp's aim (`toleranceDeg`, the saved
  `cameraOffset`, the angle aim) and shoots once aimed and Ready. Not aimed for 2 s, or no goal in view: no shot.
  Why: a table made from shots that were not aimed, or with another camera setting, does not fit the match. A
  robot whose turret follows the goal: unchanged. Page: docs/tuning/13-shot-tuner.md.
- The Flywheel Finder (from Tune and check) holds the wheel with the gains in `Tunables.java` when the launcher has
  kP, kI and kF there (and their battery compensation): step 1 is not needed, RB / LB fine-tune the kF the robot
  uses, and the Tunables line keeps your kP, kI and kD. Y switches to the finder's own gains (after step 1). Its
  motor list starts on the flywheel, not the first name (often a drive wheel). Why: kF fits only the kP and kI it
  was tuned with. Page: docs/tuning/06-flywheel-finder.md.

- TeleOp warns at the top of the Driver Hub when the camera's lighting test saw no tag (`Webcam 1 lighting: NO TAGS
  SEEN: aim at a tag and run the lighting test again`), until the camera sees a tag. Before, it showed only in INIT,
  and the driver found out when the aim did nothing.

### Added

- `Chooser.select(name)`, `robot.launcher.writtenGains(tunables)`, `robot.aim().turnFor(turn)`, `robot.aim().camera()`,
  `robot.aim().turretAims()`, and a camera's `checkInInit(t)`, `started()` and `knowsGoal()` (for OpModes that
  drive and read the camera themselves, like the Shot Tuner). `FlywheelFinderOpMode.robotGains()`.

## v0.46.0 - 2026-11-20

### Added

- Aim into the opening: `Tunables.Aim.angleAim` (on at ▶) and `goalFrontIn` (inches), and
  `robot.aim().angleAimMode()` for a button. The aim points `goalFrontIn` in front of the goal's tags, the way
  they face, not at the tags. Why: BIOBUZZ's CELL opening is about 3 in in front of the tags under it. Straight
  on that changes nothing, but from an angle the opening is off to one side, and shots aimed at the tags went
  toward its back edge (up close, at 45 degrees, they just went in; at 60 degrees they missed). With
  `goalFrontIn = 3`: about 4 degrees at 32 in and 45 degrees, toward the front. The distance for the speed stays
  the tags'. The correction is the middle of the last 5 pictures (a tag's facing is noisy), and TeleOp shows it
  (`Angle aim: +3.9 deg toward the opening`, or why it does nothing). Webcam only (and the simulator's). Page:
  docs/reference/parts/aim.md#aim-into-the-opening.
- `Tunables.Launcher.distanceSmoothSec` (seconds, 0 = off, the default): with the speed from the camera's distance
  (`speedFromDistance`), the speed eases into each new camera distance. Why: the camera's distance wobbles a little
  from picture to picture. On a steep part of a shot table (70 RPM an inch on one robot), each wobble changed the
  speed by more than half the ready band, so "ready" started again and firing waited. The odometry's distance is
  used at once. With no goal in view the last speed is held, and a new sighting after 0.5 s comes in at once.
  `launcher.distanceIn()` (and the screen's `Shot distance`) is the distance the speed uses. The cost: on the move,
  the speed lags a little. Page: docs/reference/parts/launcher.md.
- `Tunables.Launcher.lockSpeedWhileFiring` (false by default): with the speed from the distance, a shot that waits
  for "ready" (a tap: CAREFUL) keeps its speed, and `distanceIn()` shows the distance it uses. A held stream
  (QUICK) and SPRAY keep following the distance, and so does a shot whose robot moved more than 4 in (its old speed
  would miss). Why: the camera's distance kept moving the speed of a shot that
  was waiting for it.
  Page: docs/reference/parts/launcher.md.
- `Tunables.Launcher.ejectFeedSec` (0 = `feedSec`, as before): an eject with a spinning feeder (CR servo or motor)
  runs the feeder only this long, counted from when it really starts feeding. Why: a feed time long enough for a far piece also pushed the next piece out.
- `TargetObservation.facingDeg` (which way the target's face points along the floor, in the camera's frame like the bearing) and
  `withBearing(deg)`; `WebcamTags.facingDeg(...)` works it out from the SDK's raw pose.

## v0.45.0 - 2026-11-20

### Added

- `Camera.webcam(...).upsideDown()` (Robot.java) and `WebcamTags.upsideDown(on)`: a webcam mounted upside down.
  Why: its picture is upside down, so left and right swap (whole-robot aim turns the wrong way) and every tag
  reads upside down (BIOBUZZ: the down CELL looks like the up CELL, so it aims at the wrong one). With it, each
  reading is turned back. The live view stays upside down. Webcam only: INIT stops on a Limelight (it has its own
  setting) or a HuskyLens. Page: docs/reference/parts/camera.md#a-webcam-upside-down.
- The simulator robot file: `roll` on a camera line (degrees around the lens, 180 = upside down).
  `:sim:fromRobot` writes `roll=180` for an upside-down webcam.
- `Launcher.isReversed()`, and `FlywheelFinderOpMode.motorDirections()`: the direction Robot.java gives each
  flywheel motor.
- The Flywheel Finder warns `Still speeding up at 5 s` when the speed still rose at the end of step 1 (full
  power stops after 5 s). Why: a heavy wheel takes longer to reach its top speed, so the top speed shown is
  too low and F a little too high. Fine-tune F in step 2. Page: docs/tuning/06-flywheel-finder.md.

### Changed

- Whole-robot aim (`robot.aimMode()`) drives slower while it is on: forward and strafe at
  `Tunables.Aim.aimDriveSpeed` (0.5 by default; 1 = full speed, as before). The aim's turn keeps its full
  power. Why: at full speed the robot moved faster than the aim could turn, so the goal drifted off and the
  robot only turned back to it when it stopped. `DriverControls.moveScale(...)` is the general block: it scales
  forward and strafe, not the turn. Page: docs/reference/parts/aim.md#whole-robot-aim.

### Fixed

- The Flywheel Finder in Tune and check starts a launcher's motor in the direction Robot.java gives it. Before,
  it always started forward, so a launcher with `.reversed()` spun backward in the finder (unless you pressed
  X). Why it matters: a wheel spinning backward pushes the piece back, jams on it and stops. The screen says
  `Direction : reversed, as in Robot.java`. When X makes it differ, the results say to add or remove
  `.reversed()` in Robot.java. Page: docs/tuning/06-flywheel-finder.md.

## v0.44.0 - 2026-11-19

### Added

- The Feed Time Finder (Tune and check): for a launcher whose feeder is a CR servo or a motor, with no feed
  stop. LB spins the wheel up, RB fires a test shot, and it times each piece from the start of the feed to the
  shot. Fire 5 or more, from every place a piece can sit: it shows the shortest, average and longest time, and
  the line to copy, `Tunables.Feeder: feedSec = ...` (the longest + 0.1 s). Without `stopOnShot`, it warns when
  the times differ a lot. Why: `feedSec` must be long enough for the piece that starts farthest back, and one
  shot does not show that. Page: docs/tuning/07-feed-time-finder.md.
- `Launcher.hasTimedFeeder()` and `Launcher.feedTimeTest(limitSec)` (with `FeedTimeTest`), the finder's test shot.

### Fixed

- The Feed Stop Finder: a test shot stopped part way (wheel off, help, STOP) no longer shows a "No shot seen"
  note.

## v0.43.0 - 2026-11-18

### Added

- `stopOnShot` (Tunables, a CR servo or motor feeder): true = each feed stops as soon as the flywheel sees the
  shot (its speed drops), and `feedSec` becomes only the time limit. Why: a piece does not always start in the
  same place, and a fixed `feedSec` long enough for the farthest one can push the next piece in behind a near
  one. In SPRAY the wheels do not stop on a shot: they keep turning from one piece to the next. Default false:
  nothing changes until you turn it on. On a push servo or a feed wheel, INIT stops. Cookbook: the
  `Tunables.FeederLeft` block for two feed wheels.
- `shotDropRpm` (Tunables, the launcher): a drop of more than this many RPM after "at speed" counts as a shot.
  Default 150, the same as before. The Shot Tuner's shot count, `stopOnShot`, the feed stop and the Feed Stop
  Finder's test shot all use it. Make it less when the robot misses shots, and more when it counts shots with
  no piece. 0 or less stops INIT. INIT shows a note when it is not more than `readyBandRpm`.
- The Flywheel Finder shows "Shot drop": every drop out of "Ready" (also the ones under 150), with the last
  drop, the smallest drop and how many.

## v0.42.0 - 2026-11-15

### Added

- A feeder can now have two CR servo wheels, one on each side of the piece. Write
  `Indexer.crServo("feeder_left").alsoServoReversed("feeder_right")`. Both servos get the same power, and the
  second spins the other way (with `alsoServo`, the same way). It works for a launcher's feeder and its feed
  wheel. `alsoTrim` stays for push servos only. Cookbook: "How do I feed with two wheels, one on each side?".

### Changed

- A feeder that spins can now turn backward with the intake, with no separate feed wheel. Write
  `.feedWheelOutWith(intake)` on a launcher whose feeder is a CR servo or a motor. The feeder runs backward
  while the intake pushes out, and a shot always wins. Before, `feedWheelOutWith` needed a `feedWheel(...)`. A
  push servo feeder still needs one; its INIT message now says so.

### Fixed

- Simulator: a feeder that runs backward (negative power) no longer fires pieces. Only forward power feeds.

## v0.41.1 - 2026-11-14

### Changed

- Docs: a style pass on every page (shorter sentences, active voice, words explained on first use, no
  question labels), checked so that no code, heading, link or number changed and each sentence keeps its
  meaning.

### Fixed

- Docs: How the simulator works no longer lists the ranking points as not modeled (the Match panel shows
  them), and links the robot file's piece lines. Starter bots: the goBILDA start spot (y -62.95, 7.6 in
  from the wall) and the AndyMark catapult motor's part number.

## v0.41.0 - 2026-11-14

### Added

- Docs: three diagrams on the Move Tuner page: the five tests seen from above, how `slowDownIn` changes a
  move's slow-down, and the four turn shapes with the number the tuner changes for each.
- Docs: the Move Tuner's tape check now says how to measure, and what to do when the move ends wrong.
- Docs: the Move Tuner page has "On a game field": the clear floor each test needs, and where the tests fit
  on the BIOBUZZ field beside the HIVE.
- **Simulator: keys for the stick clicks.** On the keyboard, X is the left stick click and V the right one
  (robots often use them for reverse drive, auto-aim or field-centric).

- **Two lights in sync: `Lights.alsoLight(...)`.** One Lights part drives more lights of the same kind
  (goBILDA lights or Blinkins): the same color, blinking and flashes, with the rules written once.
  `lights = add(Lights.gobilda("light").alsoLight("light_right"));`. Two lights that show different
  things still use two `add(...)` lines. Docs: docs/add-to-robot/08-lights.md "Two lights".
- **Move Tuner** (in Tune and check, after the Odometry Tuner): it measures how exactly autonomous moves
  stop and turns end, and suggests the numbers. Five tests: Creep (`moveMinPower`), Stops (`slowDownIn`:
  it tries 0 to 12 until moves slide 0.5 in or less), Turns (`turnMinPower`, `turnKp`, `turnKd` or
  `turnToleranceDeg`, one per round), Drift (how much the heading changes on long moves; report only) and
  Move and turn (`moveTurnScale`, `moveMaxTurnPower`). Each new number is used at once. It measures with
  the odometry when the robot has it. Docs: docs/tuning/10-move-tuner.md. Test: DRV-05.
- **`Tunables.Drive`: `turnMinPower`, `turnToleranceDeg`, `moveTurnScale`, `moveMaxTurnPower`.** They were
  in `AutoDriveConfig` only. The defaults are the same, so nothing changes until you write them.
- **`AutoDriveConfig.driveToNearIn`, `driveToKp`, `driveToMinPower`, `driveToMinTurn`**: the numbers for
  the last inches of `driveTo` and routes. They were fixed in the code. The defaults are the same.
  `AutoDrive.displacementIn(...)` is now public.
- **Feed Stop Finder: the firing times.** With both positions saved, it also finds `feedStopMoveSec` and
  `feedStopOpenSec`, and shows a second line to copy. The open time comes from the servo's catalog speed
  when Robot.java names the part: `.feedStop("feed_stop", "gobilda-2000-speed")` (new). For the backup
  time, LB spins the wheel up and RB fires a test shot through the launcher's own feed: it times the piece
  until the wheel sees the shot (the longest of the test shots + 0.2 s), warns when no shot came, and
  warns when 2 pieces went through one opening. New: `Launcher.feedTest(...)` and `FeedTest` (for the
  finder), `Parts.ServoPart.moveSec(from, to, fullRange)`. Test: SHOT-12.

- **Ask an AI agent about the library.** The ftc-helper skill (`skills/ftc-helper/SKILL.md`) lets a team's
  coding agent (Claude Code, Codex, Copilot, Cursor) answer "how do I" questions from the docs of the
  team's own library version, and change TeamCode the library's way. One line in the project's `AGENTS.md`
  turns it on, and it updates with the library. For AI chats, crossbotics.com has the docs as text files
  (`llms.txt`, `llms-small.txt`, `llms-full.txt`). Guide: docs/guides/ask-an-ai-agent.md.
  `tools/check_docs.py` checks that the skills name only paths that exist, and that the ftc-helper skill
  lists every docs folder.
- **Docs: Controls** (`docs/controls/`), after the five files: how buttons work (one gamepad first,
  gamepad 2 optional; PlayStation names and a gamepad picture; modes), every press type with one line of
  code, what the drivers see and feel (buzzes, lights, `show`), and moving the library's buttons. They
  replace guides/buttons.md, which now points to the new pages.
- **Docs: Tuning** (`docs/tuning/`): the tuning order with one line on why each tool comes there, one page
  per finder (when, steps, the numbers to copy, done when), the tuning menu, and "Fix it by what you see"
  (the symptom table, moved from the Tunables reference). They replace guides/finders.md and
  guides/tuning.md, which now point to the new pages. Each finder page shows the Driver Hub: how to get to
  the tool, and a picture under each main step with the button to press and the screen lines that matter
  (made by `tools/hub_screens.py` from `tools/hub_steps/*.json`). The Servo Finder page also has
  "Put an arm back on". Every finder page has "Fix a mistake" (the undo buttons, and how to start over).
  The Aim Tuner page explains the offset with top-view pictures (a camera left, right, or on the
  launcher's line) and how to see the camera's live picture. The Shot Tuner page explains how to tune from
  any spot on the field with odometry, with a field map of the spots to test.

- **Odometry measured from the robot's edges.** `.robotSizeMm(length, width)` with
  `.podsFromEdgesMm(forwardPodFromLeft, sidewaysPodFromFront)` (Pinpoint) or
  `.mountFromEdgesMm(fromFront, fromLeft, heading)` (OTOS): a tape from the frame's edges, and the library
  works out the center numbers (`offsetsMm`, `mountIn`). The center is hard to find on a real robot. The
  Odometry Tuner then says to write its exact `.offsetsMm(...)` in place of `.podsFromEdgesMm(...)`. The
  cookbook's Pinpoint and OTOS recipes use the edges now.

- **Simulator: the 4-piece foul (BIOBUZZ G407).** A robot that holds 6 or more pieces at once, or 5 for more
  than 3 s twice, gets a MAJOR FOUL once per match (20 points to the other alliance), as the manual's
  STRATEGIC examples say. 5 for a moment is no foul. The rules file has a new `control` section.

- **Docs: Pick your start** (`docs/pick-your-start/`), between Set up and the five files. One page to pick
  how you start (a starter bot, a common setup, or a blank slate), one short page for each, and one page
  for copying example files into TeamCode. Quick start, Pick your template and the starter bots guide now
  link to it.
- **Examples: every common setup has all five files.** `odometrybot` gets an empty `Actions.java`, and
  `pedrobot` gets an empty `Actions.java` and a `Controls.java` ("Pedro Bot TeleOp": the intake's buttons and
  the "Where" line). Its autonomous now picks that TeleOp after it ends.
- **Docs: Building autos** (`docs/building-autos/`), after the five files: what an auto can do (every step, in
  groups, with a field-numbers picture), put steps together, having multiple autos, the auto builder (steps; odometry
  and Pedro), advanced autos (what the builder cannot write: menus, `Routes.java`, `alliance().pick`, `waitUntil`, your
  own step), and match day. They
  replace lesson 6, guides/autonomous-builder.md and guides/autos.md, which now point to the new pages.

### Changed

- **Docs: a Simulator section** (`docs/simulator/`), after Building autos: start it and drive, your robot
  file, make it match your robot (with worked examples for the common setups), and watch an autonomous. The
  big simulator guide (`docs/guides/simulator.md`) is gone: every robot file line is in
  [The robot file](docs/reference/robot-file.md), the test language in
  [Scenario files](docs/reference/scenario-files.md), the inside in
  [How the simulator works](docs/guides/how-the-simulator-works.md), and the maintainer notes in
  [Contributing](docs/contributing.md#the-simulator-notes-for-maintainers). The simulator's messages and
  page links point to the new pages.
- **Docs: one road.** Each walkthrough page's **Next** link leads through every section in order, from Set
  up to Tests. The old Quick start (`docs/quick-start.md`), a second road that disagreed with the sections,
  is gone: Pick your start has its parts. Outside reviews (Codex and Fable) also fixed: measuring the aim
  offsets from the robot's edges, buttons a part only gets from `Controls.java`, the robot file example,
  Where lines on commands, and a crash in `tools/check_docs.py` when a recipe differs.
- **Docs: the cookbook is one page per topic** (`docs/cookbook/`: the basics, driving, buttons, mechanisms,
  game pieces, aiming and shooting, turrets, actions, autonomous, several autos, odometry, Pedro, telemetry,
  lights, tuning, simulator). Its README keeps the list of every question. `tools/check_docs.py` checks
  every page's recipes against `examples/.../cookbook/` as before.
- **Docs: Go deeper.** The tutorials are now "Build it by hand": each one starts with what the five files
  do for you (with a link) and why to build it by hand, repeats of the walkthrough pages became one-line
  links, and each ends with Next and Look it up. The old "moved" pages (`01-add-to-project.md`,
  `guides/buttons.md`, `guides/tuning.md`, `guides/finders.md`, `guides/autonomous-builder.md`,
  `guides/tunables.md`, `guides/autos.md`) are gone; links and code messages point to their new homes.
  `modules/robot.md` is the robot package's class index again.
- **The robot-file skill works from photos** (`skills/robot-file/photos.md`): which photos to take and how to
  give them to the agent, reading places from the robot's edges (never its middle), which numbers still need
  a tape measure, the Robot.java line for each kind of part, and a check of the 3D robot against the photos.
  The interview asks for measurements from the edges too. [Make it match your robot](docs/simulator/03-make-it-match-your-robot.md)
  offers the skill.

- **The Camera Fix Check is not in Tune and check now.** The camera fix is alpha, untested, and cannot work in
  BIOBUZZ (its tags move with the HIVEs). The check and `cameraFix(camera)` stay in the code: run the check
  from a file of your own ([Camera fix](docs/modules/odometry.md#camera-fix-alpha)). We look again each season.

- **Flywheel starting gains:** tutorial 17, the module page and the Shot and Aim tuner examples use
  `.maxRpm(6000).startingGains()` (REV's formula, right for any motor) in place of the hand-picked
  `.pidf(10, 3, 0, 12)`.

- **The turret's "follow the goal" button is the operator's right stick click** (it was BACK), with 2 buzzes
  for on and 1 for off. The right stick X already turns the turret by hand, and robot 1 uses the same click
  for its auto-aim. With one driver, BACK was also the library's pause. Teams that copied
  `g2.back.toggle(robot.turret.followMode())` can keep it with two drivers. See
  [Turret: buttons to add](docs/reference/parts/turret.md#buttons-to-add).
- **Example autos write route numbers in the steps** (`.forward("Leave", 20, 0.5)`), not in `Tunables.Auto`: each
  autonomous keeps its own numbers, and the auto builder reads and changes them. The example robots' `Tunables.java`
  files have no `Auto` section any more (the cookbook's `tunables-auto` recipe is gone), and `:sim:newRobot` writes
  none: its `autos/LeaveStart.java` has the numbers in the step. Your own sections still work as before.
- **`practiceMaxPower` now defaults to `maxPower`:** the PRACTICE profile drives at match speed unless you write
  your own number, so drivers practice with the real robot's speed (it was 0.6). The example robots' `Tunables.java`
  files and `:sim:newRobot` no longer lower it; the docs use a low `maxPower` for first runs instead. A team that
  wrote its own `practiceMaxPower` keeps it.
- Docs and javadoc: in DECODE (2025-26), each alliance's drivers stood at their own wall, like BIOBUZZ. So
  `alliancesOnOneWall()` (default false) is not needed for DECODE; the docs no longer say it is.

### Fixed

- Flywheel Finder help: it said "Feed a piece by hand". It now says to feed it with the feeder or a stick,
  never fingers, the same as the docs.

- Auto builder, "Best match": it now counts every device in the robot file (odometry, IMU, cameras, sensors),
  not only motors and servos. Before, with several Robot classes, it could pick one that needs a device the
  robot file lacks (the V2 bot's `pinpoint` on the starter robot file), and **Run** stopped at INIT.

## v0.40.0 - 2026-11-10

### Changed (read this before you update)

- **Every angle in an autonomous now counts counterclockwise: 90 = LEFT.** A move's direction in `move(...)` and
  `moveWithTurn(...)` used to count clockwise (90 = right), the other way from turns and headings. Now one rule
  covers all of them: 0 forward, 90 left, 180 back, -90 right, like the IMU. This is in `Steps`, `AutoRoutine`,
  `EasyAuto` and `AutoDrive`, and in the auto builder (its boxes and the Java it reads and writes).
  **To update an old auto:** a move at 0 or 180 does not change. Any other direction becomes its minus:
  `move("Park", 20, 90, 0.7)` (right) becomes `move("Park", 20, -90, 0.7)`, or `right("Park", 20, 0.7)`;
  `moveWithTurn(..., 305, ...)` becomes `moveWithTurn(..., 55, ...)` (the minus, or 360 minus it: 270 = left
  becomes 90). **Check every auto:** look at each `move(` and `moveWithTurn(` whose direction is not 0 or 180.
  Java that the auto builder wrote before this version counts clockwise too: change it the same way (if you
  load it into the new builder, its moves to the side show the wrong way round on the map until you do).
  Builder plans saved in the browser need nothing. INIT now names an auto's moves at an angle, with
  "since library v0.40.0, 90 = LEFT", for a few releases. **Why:** two rules for "90" were the most confusing
  part of an autonomous. TeleOp driving does not change, and the Drive Tuner's Strafe test still drives right.
  `MecanumMixer.fieldDirection(fieldCcwDeg, headingCcwDeg)` counts counterclockwise too.

### Added

- **Docs: the Actions.java page** (docs/five-files/04-actions-java.md): do you need it yet (the ready-made
  actions), the smallest file, a first action line by line (fire 3 with the intake running), the four steps, what
  each part can wait for, the action on a button and in an autonomous, the rules, checks and fixes. Its code is
  compiled: `examples/.../firstrobot/Actions.java` and `examples/.../cookbook/FiringActionRecipes.java`
  (CookbookTest runs its TeleOp and autonomous).
- **Docs: the autos/ page** (docs/five-files/05-autos.md): the smallest autonomous (it drives out of the start
  spot), line by line; why an auto's distances stay in its own file (each auto keeps its own numbers, and the auto
  builder can read and change them); tune the drive first (Tune and check, Drive Tuner, `calibrated = true`); what
  every auto gets; the first steps to add; checks and fixes. Its code is compiled:
  `examples/.../firstrobot/autos/FirstAuto.java` (a simulator test runs it).
- **Word steps for autonomous:** `forward`, `back`, `left`, `right` `(label, inches, power)` and `turnLeft`,
  `turnRight` `(label, degrees, power)`, in `Steps` (the five files' autos) and `AutoRoutine` (EasyAuto, the starter kit). The word says which way, so there is no angle to get wrong. The auto
  builder writes them for straight moves and turns, and reads them. `move` and `turn` stay, for any angle.
  Pictures: docs/images/autonomous-angles.svg (new) and robot-signs.svg (updated).

### Changed

- **Docs:** the Tunables.java page's "your own numbers" example is no longer an autonomous distance.

## v0.39.0 - 2026-11-09

### Added

- **Each part's buttons to add:** docs/modules/robot.md has a "buttons to add" block for every part with usual
  buttons (intake, lift, arm, claw, wrist, turret, launcher, indexer, hood, pieces), compiled in
  `examples/.../cookbook/UsualButtons.java`. The example `allbuttons/Controls.java` writes out every library button
  and every intake and launcher button, with a `free()` line for each free button. One-line button methods do exactly what a part's own buttons did: `robot.intake.inOn(g2.rt)`,
  `outOn(g2.lt)` (with `stopsWhen`, held 1 s: in anyway), `robot.launcher.speedOn(g2.dpadUp, g2.dpadDown)` (steps, trim,
  reset, last match's trim) and `tableOn(g2.dpadRight)`, beside the older `fireOn` and `spinOn`. `Intake.holdIn()`,
  `Launcher.step(direction)`, `repeatStep(direction)` and `repeatEnd()` are public too.
- **Encoder Check** (in Tune and check for every robot in five files, or `EncoderCheckOpMode` on its own): finds an
  encoder cable that is missing, in another motor's port, or counting backward. Hold A: each motor in Robot.java
  gets a short push (30% for 0.3 s), one at a time, with Robot.java's direction, and every motor port's count is
  read. Each motor shows OK, `NO COUNTS`, `counts on "X" instead` or `counts BACKWARD`. Each part is pushed toward
  the side where it has room (a lift up, a hood toward `posB`). A two-motor lift is pushed with both motors; an
  intake's missing encoder is fine; a port that reads an odometry pod or a CR servo turret's encoder is skipped; a
  read the hub fails says "could not read" instead of a fault. It cannot see a wrong `reversed()`: watch the part. `RobotDefinition.encoderMotors()` lists the motors. The simulator's scenarios can make the faults
  (`set encoder lift none`, `set encoder lift flywheel`). Guide: [Encoder Check](docs/tuning/02-wiring-checks.md#encoder-check-each-encoder-cable-in-its-own-port);
  community test SET-04.
- **goBILDA's StarterBot with mecanum wheels** (on a Strafer chassis), a fifth BIOBUZZ starter bot: the template
  `gobildastraferbot` (five files with goBILDA's own configuration names: `left_front_drive` and the others,
  `windmillServo`), its simulator robot file `sim/robots/starter-bot-gobilda-strafer.properties` (measured from
  goBILDA's STEP CAD), its scenario, and an autonomous, "goBILDA Strafer Bot Launch and Leave" (goBILDA's code has
  a TeleOp only). The test report form and 43 community tests list it as a kit bot.

### Changed

- **A part has no buttons until Controls.java has its lines** (`useStandardButtons()` is now false by
  default). Before, each part put its usual buttons on the gamepads by itself, hidden; now every button is a line
  you can read: the library's own (driving, BACK, GUIDE, START: always there) in `libraryButtons(...)`, everything
  else in `buttons(...)`. **Your code:** a `Controls.java` that relied on a part's own buttons loses them. INIT
  names each one ("Intake: usual buttons not in Controls.java: G2 RT (in (hold)), ..."): copy the part's lines
  from its new "buttons to add" in docs/modules/robot.md, or write `useStandardButtons()` returning `true` to get
  the old way back. The example robots and `:sim:newRobot` write each part's buttons out, and their tests check
  that the button maps did not change.
- **The Tunables reference has a block to copy for each part** ([tunables.md](docs/reference/tunables.md)): every
  section starts with the part's lines, most set to `DEFAULT` or `MEASURE`. New blocks for Camera, Lights and a piece
  sensor; the blocks are the cookbook's compiled code, checked by `tools/check_docs.py`.
- **The five files, one walkthrough page per file** ([docs/five-files/](docs/five-files/README.md)), starting with
  `Robot.java`, `Tunables.java` and `Controls.java`: the smallest files for a robot that drives (a simulator test drives it), every line explained, each part's
  attributes and numbers (needed or not, and the default), then how to add a part. Each page's code is a compiled program (`examples/.../firstrobot/`) or a cookbook recipe, and
  `tools/check_docs.py` keeps the page and the code the same.
- **Set up, one small page per step** ([docs/setup/](docs/setup/README.md)). Nine pages take a team from an
  empty laptop to a robot that runs its code: what you need, Android Studio, GitHub and the robot project,
  add the library, update the hubs, build and install, the robot configuration, every practice, and the
  Terminal. Each page does one job and ends with "Done when". "Add it to a project" moved to Set up 4. "Start
  from zero" keeps only reading Java and the first edit. The Quick start and the GitHub guide link to the
  setup pages instead of repeating them.

### Fixed

- **The autonomous builder guide lists every step:** `moveWithTurn`, `rememberHeading`, `turnBack`,
  `waitForGoal`, `aimAtGoal` and `readyToLaunch` were missing from its "Every method" table.

## v0.38.0 - 2026-11-08

### Added

- **A tilted camera gives the floor's bearing and distance** (`pitchDeg` in the camera's Tunables section; webcam and
  Limelight). A camera tilted up measured in its own tilted view: a goal off to the side read too few degrees (35
  degrees up: about 21 instead of 27.5), and its distance was the slanted line up to the goal. With `pitchDeg`, the
  aim turns the right amount at once, and the camera's distance agrees with the odometry's. New `CameraTilt`,
  `WebcamTags.pitchDeg(...)`, `LimelightTags.pitchDeg(...)`, `WebcamTags.convert(detection, pitchDeg)`. The
  simulator robot file's `pitch` comes from it. Without `pitchDeg`: no change. After setting it, make the shot
  table again (the distances change).

## v0.37.1 - 2026-11-08

### Fixed

- **The aim buzz now works when you aim by hand** (a robot with no turret): with aim mode off, `rumbleWhenAimed()`
  buzzes when the driver has turned the robot to face the goal the camera sees, the closer the stronger. Before, it
  buzzed only while the library turned the robot (aim mode on, or the quick turn on fire). New `Aim.buzzErrorDeg()`.
  The launcher's "aimed" check does not change. A robot with a turret: as before.

## v0.37.0 - 2026-11-08

### Added

- **Wait for the goal** (`waitForGoal(label)`, `waitForGoal(label, timeoutSec)`), an autonomous step: waits until
  the camera sees the goal and the goal is still (in view, moving less than 2 degrees and 2 inches, for 1 s: a
  tipped HIVE can swing), then goes on. For a start where the goal is not in view yet, e.g. behind the HIVE:
  wait for a tip, then fire. No time limit: it waits until `parkWithSeconds` takes over; with one, it goes on
  anyway and the report says "not seen". New optional Tunables in `Aim`: `goalSteadySec`, `goalSteadyDeg`,
  `goalSteadyIn`. In the auto builder: "+ Wait for the goal" (only for a robot with a camera that has
  `goal(...)`), with a "go on after X s" box.
- **Do the lighting test again** (`Camera.relight()`), for a button: aim the camera at a tag, press, and it tries
  every exposure (or pipeline) again. For a robot that started with no tag in view. In the match it takes up to
  5 s (`LightingSweep.RESTART_IN_MATCH_MS`), with no targets until it is done; if no setting sees a tag, it keeps
  the setting it had. The TeleOp screen shows the result.

- **A glitch filter for the camera's distance** (`DistanceFilter`), used by the launcher's speed from the distance
  (and its hood): the middle of the last 5 pictures, and a jump over 12 in is used only after 3 pictures in a row
  that agree within 4 in. After 0.5 s with no picture (a HIVE tip, the robot drove away) it starts over with no
  jump check. One or two bad pictures no longer change the flywheel speed. New optional Tunables in the launcher's
  section: `distanceMedianOf` (5; 1 = off), `distanceJumpIn` (12; 0 = off), `distanceJumpAgreeIn` (4).
- **Quick turn on fire** (`Tunables.Aim.aimOnFire = true`; off unless set), for a robot with no turret: with
  whole-robot aim off and the goal in view, a fire press turns the robot to the goal, fires once it is within
  `toleranceDeg` (or after `aimOnFireSec`, 0.5 s: a press always fires), and gives the turn back when the shots
  are done. The turn stick still wins. No goal in view, or while the launcher sprays: it fires as before. `Aim.aimsOnFire()`,
  `Aim.isTurningToFire()`; `errorDeg()`, `isAimed()` and the aim buzz follow the turn too.

### Changed

- Simulator: a HIVE now takes 2 s to tip (it was 0.5 s): real HIVEs tip slowly. Still an estimate
  (`tipSeconds` in `sim/fields/biobuzz-2026.rules.json`) until a real tip is filmed.
- The launcher's speed from the camera's distance now waits for 3 pictures (about 0.1 s) before it first uses
  the camera (the glitch filter); until then it uses the odometry's distance, or keeps the speed it has.
- `LightingSweep.restart()` during the match: with `giveUpAfterStartMs` 0 it now stops after 5 s (it could try
  forever with no targets), and with no tag seen it keeps the setting from before (it was the first one).

## v0.36.0 - 2026-11-06

### Added

- **Auto sheet (PDF) in the auto builder:** one page to show another team what an autonomous does: the field
  with the start spot, the whole route, the robot's outline after each step that moves it, a number where each
  step ends, and the steps in plain words ("Fire all pieces", "drive 42.8 in forward and left") with their planned
  times. Print it or save it as a PDF from the print window. In `setupcard.js` (`openAutoSheet`, `sheetMarkers`,
  `placeMarkers`, `numsLabel`, `sheetOutlines`, `sheetTime`) and `stepscore.js` (`sheetWords`, `actionWords`,
  `dirWords`), so the web builder can use it too.

### Changed

- Docs: "START" now says which start: ▶ on the Driver Hub, or the gamepad's START button. Example screens say
  "Press ▶". Five headings changed: the cookbook's "How do I run an action when the OpMode starts?", lesson 5's
  "7. An action when the OpMode starts", lesson 3's "6. The "held through ▶" guard", every-loop's "▶ start (once)"
  and the your-own-code page title (old links to them from outside the docs break).

## v0.35.0 - 2026-11-06

### Added

- **`Tunables.Drive.strafeCorrectionLeft`:** its own strafe correction for autonomous moves to the left, for a
  robot that slips more one way. Not written: `strafeCorrection` both ways, as before. The Drive Tuner has a
  **Strafe left** test that finds it.
- **`feeder().adjustPush(steps)`:** a D-pad trim for a servo feeder's push position during TeleOp (+ = a longer
  push, - = shorter), in steps of `Tunables pushStep` (0.01). Kept until the program ends; the screen shows the
  number to copy into `Tunables push`. For a push that stops getting the piece all the way.

## v0.34.0 - 2026-11-06

### Added

- **`Launcher.feedWheelOutWith(intake)`:** the feed wheel runs backward while that intake pushes out, so the
  pieces in the feeder come out too. A shot being fed wins.

### Changed

- **Field-centric on/off needs a double tap** (two presses within 0.35 s) of its button (Y, or the right stick click
  with one driver). One tap by accident turned the sticks around. The button map says `double-tap: field-centric on/off`.
- **A quieter INIT screen:** the "Starting numbers in use" line is now `Library starting values (DEFAULT): ...`,
  in the PRACTICE profile only, and it names the numbers (`Launcher.stepRpm`) left at a library guess. The
  parts catalog's numbers (the seller's, such as a servo's speed) and numbers not written are fine as they are:
  robot log only. Control gains worked out from the catalog (a flywheel's kF/kP, a lift's kP) stay on the screen in
  every profile: `Starting gains (worked out, not tuned): Launcher`. "Switch alliance : off" is gone (the line shows only when it is on). A part's button that
  Controls.java took or freed on purpose ("Intake in (hold): no button ...") goes to the robot log, not the screen.
- **Firing with the flywheel off:** a driver's fire press (`fire()`, the fire button) while the wheel is idle
  (switched off) spins it up, fires, and then goes back to idle by itself. Before, it stayed spun up after the
  shot. An autonomous's `fire(n)` and fire actions keep it spun up, as before. The on/off button pressed while
  such a shot spins up means "keep it on": the shot still goes.
- **`Tunables.Launcher.maxFiringQueue = 0` is allowed:** no queue, a press while a shot is on its way is ignored.
  Before, 0 counted as 1.

## v0.33.0 - 2026-11-06

### Added

- **Drive Tuner: a test power.** On the test list, D-pad left/right sets the power the Drive and Strafe tests
  drive at (0.3 to 1.0, starts at 0.5). Test at your autonomous moves' power: a faster robot slides further
  when it stops, so the numbers fit the power they were measured at. A new power must measure right again
  before `calibrated = true` shows; the results file says which power the numbers fit.
- **`Tunables.Drive.slowDownIn` (`AutoDriveConfig.slowDownIn`):** every autonomous move slows down over at least
  its last this-many inches, as well as its last 10%. With 6, a short move reaches its end about as slowly as a
  long one, so it slides about the same and ends where it should. 0 (the default) changes nothing.

## v0.32.0 - 2026-11-06

### Added

- **The screens name the buttons on YOUR controller (`ButtonNames`):** on a PlayStation-style controller (PS4,
  PS5, Etpark) the finders, Tune and check, the Hardware Check, the TeleOp button map and the tuning menu say
  × ○ □ △, L1 R1 L2 R2, SHARE, OPTIONS and PS instead of A B X Y, LB RB LT RT, BACK, START and GUIDE. Each
  gamepad has its own kind (the FTC SDK tells it once the controller is linked). In your own OpMode:
  `ButtonNames.watch(gamepad1, gamepad2)` and write `{A}` in a `RobotTelemetry` line. In a scenario:
  `set gamepad 1 ps`; on the simulator page a PS controller plugged into the laptop is seen by itself.
- **`new AutoDrive(opMode, driveConfig, autoConfig, imu, isActive)`:** the usual constructor with your own "keep
  going" check, for an OpMode that runs inside another one.

### Changed

- **▶ for the Driver Hub's start button:** the screens said "Press START" for the Driver Hub's start button
  and "hold START" for the gamepad's button. Now the Driver Hub's is always **▶** ("Press ▶ on the Driver
  Hub", "when ▶ is pressed") and START is only the gamepad button. A test that looks for "Press START" on a
  library screen must look for "Press ▶".

### Fixed

- **Drive Tuner inside "Tune and check":** the Drive, Strafe and Turn tests ended at once with `STOPPED`. The
  moves asked the tuner's own `opModeIsActive()`, which is always false inside the menu. They now ask the menu.
  The Drive Tuner in its own file was not affected.

## v0.31.1 - 2026-11-06

### Fixed

- **Finders guide, "A new servo part, step by step":** it still told you to use D-pad right and RB; now it uses the
  new step buttons (D-pad up/down moves, left/right picks the step).

## v0.31.0 - 2026-11-06

### Added

- **Finer servo steps in the finders (`NudgeStep`):** in the Servo Finder, Feed Stop Finder and Hood Finder, D-pad
  up/down moves the servo by the step and D-pad left/right makes the step smaller/bigger: 0.1, 0.05, 0.01, 0.005,
  0.001 (it starts at 0.05; the screen shows it). The smallest finds an exact spot, such as the gap two wheels
  squeeze a piece through.
- **A push servo's arm in the simulator:** `Indexer.servo(...)` takes an arm shape with its angle at rest and push
  (`looks(Shape.arm()...angle("rest", 0).angle("push", 40))`); it tilts with the servo, like a Positioner's arm.
  Pads or wheels can ride on it (`.on("feeder_arm")`). The robot module page shows a squeeze feeder.
- **Every goBILDA GripForce Gecko wheel in the parts catalog** (all 8 on goBILDA's page): new are
  `gobilda-gecko-32-rex` (32 mm, 30A) and the ultra-soft 15A ones, `gobilda-gecko-32-rex-15a`,
  `gobilda-gecko-48-rex-15a`, `gobilda-gecko-72-15a` and `gobilda-gecko-96-15a`.

### Fixed

- **The simulator and a short push:** a push servo that moves less than 0.15 (for example rest 0.5, push 0.4)
  never fired a piece in the simulator. `:sim:fromRobot` now writes where it pushes to (`feederPush=`), and a push
  counts once the arm is half way there.

### Changed

- **The servo finders' D-pad:** right/left no longer nudge by 0.01, and holding RB no longer makes a step 10 times
  finer. Use D-pad left/right to pick the step instead.

## v0.30.0 - 2026-11-05

### Added

- **Two servos on one part: `alsoServoReversed(name)` and `alsoServo(name)`** on a Claw, Wrist, Positioner and a
  servo Indexer, like `alsoMotor` for lifts. A claw with a servo for each finger, an arm with a servo on each
  side, or two feed arms that pinch together behind a piece. Both get the same position at the same moment;
  `alsoTrim` lines up the second. In Tune and check, the Servo Finder moves the second servo with the first.
  Also `PositionServo.withServo` and `ServoFeeder.withServo`, and `Launcher.feeder()` (the feeder given).
  `:sim:newRobot` makes one part on two servos from a left and a right servo (`claw_left`, `claw_right`).
- **Motor Direction Check in Tune and check** (`MotorDirectionCheckOpMode`): hold X, Y, A or B to spin one
  drive motor at 30%, set up as Robot.java says; each wheel must roll forward. No file to copy for the robot in
  five files any more.
- **Which way a servo turns:** the parts catalog says it where the seller does (`biggerTurns`: goBILDA's 2000
  servos turn clockwise as the number grows; REV and Axon do not say), the Servo Finder in Tune and check shows
  it as a hint, and the finders guide has a new **A new servo part, step by step** (the middle, the direction, the
  ends, two servos). Signs and units says plainly: there is no standard, so check each servo by test.

### Fixed

- **The Servo Finder in Tune and check and `reversed()`:** it now turns a servo the way Robot.java does, so the
  numbers it shows fit Tunables.java. Before, a reversed servo's numbers came out the other way round (1 - x).

## v0.29.0 - 2026-11-05

### Added

- **A feed wheel: `.feedWheel(Indexer.crServo("feeder_wheel"))` on the launcher**, for a robot whose wheel moves
  the pieces up to a push arm (the `feeder`). Only while firing (the default): the wheel runs `stageSec` before
  the arm pushes, and stops `stopSec` after the push starts (below 0: before it). Or `alwaysOn = true`: it runs
  while the launcher is spun up, and the arm pushes at once. The next shot waits until the wheel stops. In the
  simulator a push needs the wheel to run before the push begins.
- **A pretend clock for JUnit tests: `PretendClock` (testkit)**, and the library's clock `Time` (core). The robot's
  parts read `Time`, so a test moves the time by hand (`clock.addSec(0.2)`) instead of waiting: quick, and the
  same result on a slow computer. The library's own feed wheel and firing tests use it.

### Fixed

- **A pause (BACK) while a feed waited to push** (a feed stop opening, a feed wheel staging) dropped that shot.
  Now it fires after the pause, like the other shots that were waiting.

## v0.28.0 - 2026-11-04

### Added

- **A flywheel speed for one fire action:** `robot.launcher.fireAction(n, rpm)` and `fireAllAction(rpm)` fire at that
  speed, then go back to the usual one (`speedRpm` or the shot table). For a robot with no camera that shoots
  from more than one spot. The auto builder's fire actions get a **flywheel** box that writes it. Also
  `useSpeed(rpm)` / `useNormalSpeed()`.
- **TeleOp INIT menu:** gamepad 1's D-pad chooses the **Alliance** and the **Profile** in TeleOp's INIT, like an
  autonomous's menu (X / B still choose the alliance). A practice round often starts straight in TeleOp. A
  profile changed there sets the drive's power limit (`practiceMaxPower` or `maxPower`) and the debug lines
  at START. Off with `initMenu()` returning false (for your own INIT code on gamepad 1's D-pad).

### Fixed

- **Simulator scenarios:** `expect robot heading = -180 5` now passes at 178.6 (an angle goes the short way
  round). Before, a robot facing straight back could fail the check by 358 degrees.

### Changed

- **Auto builder: a tap drives the way the robot already faces.** A spot behind the robot now backs up to it.
  A tank drive makes the smaller turn first (its back toward a spot more behind), not a turn of more than 90
  degrees to face it; a mecanum robot already slid straight there. A new Pedro part to a spot behind gets
  "Drive backwards along it". Shared code: `stepscore.js` `stepsToPoint`, `pathcore.js` `newPartHeading`.

## v0.27.1 - 2026-11-04

### Changed

- **The finders guide: one order, the same as the Tune and check menu.** Its table, its "The order" diagram,
  its sections and the finders reference now all follow the menu (Hardware Check, Servo, Hood, Motor,
  Flywheel, Feed Stop, Drive, Odometry, Shot, Camera Fix, Piece; the Aim Tuner and the Characterizer, which
  keep their own file, sit where they belong). Each tool's section starts with what you need and when it is
  done. `tools/check_docs.py` now fails if the guide's order stops matching the menu.

### Added

- **Diagrams in the finders guide:** the Servo Finder's ends and positions, the Drive Tuner's floor (tape
  along the left wheels, 48 in, 5 ft of clear floor), where odometry pods sit (`offsetsMm`), and the Shot
  Tuner's distances. A short Camera Fix Check (alpha) section.

## v0.27.0 - 2026-11-04

### Added

- **Put a point between two in the auto builder** (Simple steps). Move the mouse over a drive's line on the map:
  a white dot with a plus slides along it. A click splits that drive in two there; then drag the new point, or
  add a step after it. Before, a click anywhere only added a step at the end.
- **Put a step between two in the auto builder's list.** A **+** shows between two steps; press it and the add
  buttons (and taps on the map) put steps there. It replaces the "add after the selected step" box.
- **Turn knobs on the auto builder's map.** After each turn step the map draws the robot facing the way it ends,
  with a yellow knob: drag it around to turn the step. Pedro parts that keep or turn a heading get one too.
- **Pedro paths: put a point between two** (the dot on a part, or **+ point**): the part splits in two, the same
  shape. `pathcore.js` `splitPart`.
- **More "Tap adds" choices in the auto builder:** Simple steps **an action** (at the nearest point on the route;
  on a line the drive splits there), and Pedro **turn to face** (the selected part ends facing the spot).
  `stepscore.js` `actionAt`, `pathcore.js` `facePart`.
- **Letters for actions in the auto builder:** points keep numbers on a dark round badge; actions get an orange
  diamond with a letter (A, B, C...) on the map and beside them in the list. Simple steps now show where each
  action happens on the map (click it to select its step); Pedro's actions along the path were numbered before.
- **A menu on the auto builder's map:** right-click (or press and hold on a touch screen) for what can be done
  there: add an action, put a point, add a step after, turn while driving, remove, drive or turn to face here.
- **`Steps.moveWithTurn(label, inches, directionDeg, headingDeg, power)`**: drive and turn at the same time
  (mecanum). In the auto builder: **turn while driving** on a drive (mecanum), else the robot drives, then turns.
- **`PedroPath.turnTo(startDeg, endDeg, from, until)`**: a turn on one stretch of a part, so a path can turn
  first, then drive, or drive, then turn. In the auto builder: the "when" list of "Turn from one heading to another".

### Changed

- **Dragging a point in the auto builder changes the turn too** (Simple steps, both drives). Before, a tank
  drive's point only moved forward and back along its line. Now the turn before the drive follows the point
  (a tank drive gets a turn when it needs one), and the other points stay where they were: the next drive is
  aimed at its point again (when at most one turn or turnTo is between them). The step numbers on the map are white on a dark badge, easier to read.
  Shared code: `stepscore.js` `dragPoint` and `splitMove` (crossbotics.com's path builder can use them too).

## v0.26.1 - 2026-11-04

### Fixed

- **Drive Tuner: the tape and the clear floor are now told apart.** Its screens said "Tape, 5 ft space", which reads
  like 5 ft of tape. Now: tape as long as the test drive (48 in), and 5 ft of clear floor ahead and to the right.
- **Finders guide, Drive Tuner: a clearer tape setup.** Start each test with the robot's left wheels along the tape
  and the front left wheel's front edge on a 0 mark: easier to push straight by hand, and to measure. It also says
  why there is no sideways push test.

## v0.26.0 - 2026-11-03

### Added

- **Drive wheels in the parts catalog.** 18 more wheels, read from the sellers' pages: the common mecanum, omni and
  traction wheels from goBILDA, REV, AndyMark and Studica. `Drive.wheel(id)` now works for a mecanum drive, for
  example `Drive.mecanum(...).wheel("gobilda-gripforce-mecanum-104")` (goBILDA's Strafer kit). The list:
  [parts catalog](docs/guides/parts-catalog.md).

## v0.25.0 - 2026-11-02

### Added

- **Tap, then hold the fire button to spray.** With `sprayEnabled = true`, a tap of RB and then a held second press
  SPRAYS while held. Every press still fires at once: RB never waits to see which gesture you mean. Tunables
  `sprayOnTapHold = false` turns the gesture off. Test SHOT-08.
- **Move the launcher's buttons in one line:** `robot.launcher.fireOn(g2.y)` and `spinOn(...)` in `Controls.java`
  (`null` = no button). Cookbook recipe "move-launcher-buttons".
- `spinAtStart(boolean)`, `spinsAtStart()`, Tunables `spinAtStart`.

### Changed

- **A launcher with its own feeder now spins up at START.** With an indexer or a feed stop, the wheel spins up right
  after START (autonomous and TeleOp), so the first shot does not wait; a spinning wheel cannot throw a piece the
  feeder has not pushed in. LB still lets it coast. Before, it waited for LB unless `Robot.java` said `.spinAtStart()`.
  To keep the old way: `spinAtStart = false` in the launcher's section of `Tunables.java`. A launcher the intake
  pushes into (`pushedBy` only) still waits for LB.
- **Turret bot example: the POLLEN table is 40 RPM lower.** It was tuned in the simulator while the wheel was still
  speeding up, so its shots left at the bottom of the "ready" band (about 40 RPM under the target). With the wheel
  at speed from START, those numbers shot long. If you copied them, check yours: a table tuned on a wheel that is
  still speeding up shoots long once the wheel is truly at speed.
- **The launcher's RB counts quick taps like `fire()`.** Before, a tap on RB while a shot was waiting did nothing,
  so four quick taps fired one piece. Now each press adds one shot, up to `maxFiringQueue` (default 4), the same as
  `fire()`. Holding RB still keeps firing, one piece after another; letting go keeps the taps' shots.

## v0.24.0 - 2026-11-02

### Added

- **Routes around field elements.** List keep-out boxes in `Robot.java` with `fieldMap(FieldMap.margin(13).keepOut(...))`.
  In an autonomous, `s.routeTo(...)` works out its way when the step starts, so a park after `parkWithSeconds` gets
  home from wherever the robot stopped. Not yet tried on a real robot.
- **TeleOp can drive to a spot by itself.** `route(...)` in `Controls.java` makes a job for a button, or for the new
  `atSecondsLeft(seconds, job)`. Any drive stick stops it at once, and it never waits. A route that a time starts
  waits up to 5 s for the driver to let go of the sticks. It uses only the pose: it cannot see another robot. Not yet
  tried on a real robot.
- `FieldMap` (with `lineIsClear`) and `RouteDriver` (with `checkLines`: it leaves a point early only if the line on
  is clear), `AutoDrive.followRoute`, `AutoRoutine.driveRoute`. Cookbook recipes, a section in lesson 7, test ODO-05.
- **Many quick taps on fire no longer pile up.** Each `launcher.fire()` still adds one shot, but at most
  `maxFiringQueue` shots wait (Tunables, default 4); more taps are ignored. Only waiting shots count: a piece being
  fed does not. A tap during a fire action stops the action and still fires its own shot. `fire(n)` and the fire
  actions have no limit. Test SHOT-07.

## v0.23.0 - 2026-10-31

**What matters for your robot**

- **HuskyLens support, not yet tried on a real camera.** `Camera.huskyLens("huskylens")` finds AprilTags, colors or
  one object. It says only the numbers you taught it, so you list which real tag each one is. Nothing changes if you
  do not use one.
- **Safety fixes, and Hold BACK works differently.** Stops now reach every motor, and a lift that times out no longer
  keeps pushing. With odometry, Hold BACK changes only what "forward" means for the driver: the pose stays. See Changed.

### Added

- `HuskyLensCamera` (vision) and `Camera.huskyLens(name)` with `tag`, `label`, `colors()`, `objects()`, and Tunables
  `hfovDeg` and `sizeIn`. Reads run on a helper thread. A goal works with 2 taught tags of a group in view.
- Simulator: `huskylens.NAME = ...` in the robot file, a pretend HuskyLens built on the SDK's own class, for tags and
  for taught pieces. `:sim:fromConfig`, `:sim:newRobot` and `:sim:fromRobot` know it.
- Hardware Check shows a HuskyLens and each box it sees. Cookbook recipe, a section in tutorial 18, test AIM-06.
- `AutoDrive.turn` and `turnTo` with a time limit.
- INIT names a Tunables field in a lift or arm section that looks like a gain, such as `kPP` for `kP`. It still runs.
- `tools/release.py` makes a release in steps that stop at the first problem. GitHub checks each release tag.

### Changed

- **Hold BACK to reset "forward" (with odometry): the pose stays as it was.** It used to write 0 into the pose's
  heading. Only what "forward" means for the driver changes now. "Set pose here" still fixes a wrong pose.
  A BACK reset now lasts for this run: after INIT again, "forward" comes from the pose.
- `PositionMotor.tunable`, `PositionServo.tunable` and `PidTunables.of` use `Tunable.fromCode`: a second part with
  the same name uses its own code values, unless the value was tuned.

### Fixed

- **Pause could start the intake again.** With a launcher `pushedBy(intake)` declared after the intake, pausing during
  a shot sent the intake its power again, and it ran until you resumed.
- **Opening the tuning menu left trigger-driven parts on.** `releaseAll()` now gives `bindTriggerAxis` code 0.
- **A lift that timed out in `goToStep` kept pushing.** It now holds where it is, and the report says "timed out".
- **Aiming with odometry went wrong after "forward" was reset** (see Changed).
- **One motor that failed could leave others on.** A stop now reaches every motor of a lift, intake and flywheel,
  and a failed send is sent again. A turret whose encoder read fails still stops.
- **`turnToward` and `turnTowardWithSweep` could run past their time limit,** up to the drive's own 10 s.
- Hardware Check: a slow distance sensor no longer holds up the buttons and the screen. It reads on a helper thread.
- A finder's save no longer waits for a save that is still writing.
- Simulator page: a lost link now grays the 3D view and tries again, requests can no longer pile up when the stream
  fails, and size results say when they come from guessed shapes.
- Simulator: only this computer's address is served (use `-Plan` for phones), the Built Auto no longer runs the last plan
  again from the Driver Hub's list, and the autonomous timer reads the game's rules.
- Stronger checks: `check_blocking` finds more kinds of waiting and lists the allowed methods one by one; `check_docs`
  matches whole names; `check_builder` compares the site's copies with the site's release and has a plan worked out by hand.
- Docs: safety lines for early arm and Hardware Check steps, and small fixes to pages that did not match the code.
- Simulator test: "every example stops with all motors off" could not fail, because it looked after the simulator
  had switched them off. It now looks before, with sticks and a trigger held.
- `Tunable.fromCode`: a tuned value still stays, and its reset now goes back to this program's code value.
- Docs: four live-tuning steps now say to copy the value back to `Tunables.java`. Five pages said a tuned value is
  lost at a build, INIT or restart. It is not: the hub keeps it, and it wins over a later edit in `Tunables.java`.
- Simulator guide: says the pretend IMU ignores how the hub is mounted.

## v0.22.0 - 2026-10-30

**What matters for your robot**

- **The auto builder keeps setup lines, and the simulator gets a shot angle box.** Load an auto, and a line like
  `robot.deployAtStart = false;` now stays and runs. Change a launcher's angle in Edit robot and copy the line.
  No code change needed.

### Added

- **Simulator, Edit robot: the shot angle.** Change each launcher's angle in the panel: the arrow follows it,
  **Try it** shoots with it, and the panel gives the `.shotAngle(...)` line to copy into `Robot.java`.
  [Edit robot](docs/simulator/03-make-it-match-your-robot.md#3-shape-the-parts-with-edit-robot)
- **Simulator, Control Hub: move the robot with numbers.** x, y, heading, the Face buttons and Snap, the same
  as the auto builder's start spot.

### Changed

- **Simulator: less text around the gamepads.** The help moved behind a **?** button. **Push the robot** is
  folded. The auto builder no longer shows the package: it comes from your Robot class.

### Fixed

- **Simulator: "Last used from another page" showed with no other page,** for example after a page reload.
  It now shows only while the other page is open, and it is shorter.
- **Simulator, auto builder: a loaded auto lost its setup lines with no warning.** `robot.deployAtStart = false;`
  above the steps was not read, so **Run** did not do it and the copied Java did not have it. Plain lines like
  this (`robot.NAME = true, false or a number`) are now kept, run and written back. Other lines in `steps()`
  and overrides such as `atInit()` are listed after Load as not carried over, and the note counts the comments
  inside `steps()` that are not kept. After Load, the copy list starts on **only the steps**.
  [The auto builder](docs/building-autos/06-auto-builder-steps.md)

## v0.21.1 - 2026-10-29

**What matters for your robot**

- **Two simulator fixes.** The Auto builder button opens again, and a tipped HIVE stays tipped in the picture.
  No code change needed.

### Fixed

- **Simulator: the Auto builder button did nothing** (since v0.20.2). A name was declared twice in the
  builder's page code (`builder.js`), so the browser did not load it. `tools/check_builder.mjs` now checks
  that every builder file parses.
- **Simulator: a tipped HIVE turned back in the 3D picture** right after it tipped (the game went on as
  tipped: the points, the pieces and the CELLs were right). The page gets the score part less often than
  the HIVEs, and an old "tipping" in it started the turn again from the tipped place. Each HIVE in the score
  part now says which CELL is up, and the page skips a turn that no longer matches.

## v0.21.0 - 2026-10-29

**What matters for your robot**

- **The aim goes to the CELL you can score in.** BIOBUZZ: the camera's goal is now always your HIVE's up
  CELL (its tags read right side up), never a down CELL. No code change: `goal("BLUE SCORING", "RED SCORING")`
  does it.

### Changed

- **The goal is our HIVE's up CELL, found by how its tags are turned.** Each HIVE has two CELLs; only the
  up one can be scored in, and a tip swaps them. The up CELL's tags read right side up, the down CELL's
  upside down. `Camera.goal()` (so aiming, the turret, the shot table's distance, the `Goal` line, LOCKED,
  the launcher's "aimed" checks, `aimAtGoal` and the auto builder) now gives our HIVE's group that reads
  right side up, "RED SCORING" or "RED AUDIENCE". Before, it was always "RED SCORING", the DOWN CELL at
  the start for red. A down CELL is never the goal, even when it is the only one in view (from under the
  HIVE): the Driver Station says `Goal : not seen (RED SCORING is upside down (a down CELL))`. The `Goal`
  line also names the CELL group in use. `camera.target("RED SCORING")` still gives that group.
  [Camera](docs/reference/parts/camera.md)
- **Added to the vision classes:** `TargetObservation.rollDeg` and `isUpright()` (the tag's turn in the
  picture; webcam: the SDK's `ftcPose.roll`; Limelight group: from the order of its tags in the row),
  `TagGroup.element`, `TagGroup.goalTarget(camera, name)` and `TagGroup.whyNoGoal(camera, name)`.
  [vision.md](docs/modules/vision.md#taggroup)
- **Three example robots now shoot with the ready-made steps.** `.readyToLaunch(...)`, `.aimAtGoal(...)`,
  `.action(robot.launcher.fireAllAction())`. `flywheelbot` turns the whole robot (with a 45 degree sweep
  when the goal is not in view), and aims before it gets ready; `turretbot` and `v2bot` wait for the
  turret to aim. `flywheelbot`'s G2 Y fires with `robot.launcher.fireAllAction()`, and its hand-written
  `Actions.fireThree` is gone. [Lesson 9, section 10](docs/add-to-robot/07-camera.md#controlsjava-its-buttons)
- **`flywheelbot` fires only when LOCKED on the goal** (`.requireReady("aimed", () -> aim().stage() == Aim.Stage.LOCKED)`):
  never blind, with the aim mode on or off. Its autonomous starts on the 2nd tile right of the center
  line (x 48), where its camera sees the up CELL, and drives 24 in.
- **`flywheelbot` shoots 75 degrees up (was 50), at 2300 rpm (was 2600).** A 50 degree shot came in too
  flat to drop into the CELL from any spot where the camera sees it. Tuned in the simulator: its
  autonomous scores 3 of 3 cleanly on blue and on red (about 98 % of pretend shots go in from that spot).
- **`turretbot`'s POLLEN shot table is tuned in the simulator.** Its autonomous starts at x 44, y -61.5 in,
  drives 20 in, turns 45 degrees left to face the HIVE, and scores all 4 shots cleanly on blue and on
  red. The NECTAR table is still example numbers.
- **Troubleshooting: a robot that turns and stops short in an autonomous move.** A corner touched a
  wall or a field part (for example the FLOWER next to a start spot at x 36). `move(...)` itself drives
  straight. [Troubleshooting](docs/troubleshooting.md#robot-behavior)

### Fixed

- **`turretbot`'s autonomous fires, on both alliances.** Its start spot was in words only, and from the
  spot the simulator used, the camera never saw the goal: 0 shots. `mirrorForRed()` stays `false`.
- **`v2bot`'s autonomous start spot fits in the simulator.** It was y -61.6 in, 0.1 in into the wall:
  the simulator said so and used another spot. Now y -61.5 in.
- **Simulator: the Limelight reports each tag's turn** (from the field file's printed "up", which a tipped
  HIVE turns over); before, it sent 0 for every tag.

## v0.20.3 - 2026-10-28

**What matters for your robot**

- **Clearer INIT errors:** a mistake found at INIT shows as plain lines on the Driver Station, with what to
  fix, not the FTC app's red crash line. Nothing moves until you press STOP.
- **Clearer messages:** the button clash messages and 13 others now say the line to change.
- No code change needed.

### Changed

- **A mistake at INIT is shown as plain lines on the Driver Station.** Before, the FTC app showed one red
  line that started with Java words (<samp>User code threw an uncaught exception: IllegalStateException - ...</samp>).
  Now the screen shows <samp>INIT STOPPED: the robot did not start.</samp>, the message, and
  <samp>Fix it, then press INIT again.</samp> Nothing moves until STOP. A mistake in your own code says
  where it is (<samp>NullPointerException in Robot.java line 42</samp>). Mistakes after START show as before.
  In EasyTeleOp, EasyAuto, the finders, the Hardware Check, Tune and check, and `robot.init(this)` in your
  own LinearOpMode. [Troubleshooting](docs/troubleshooting.md#driver-station-errors)
- **Clearer error messages.** `libraryButtons(...)` clashes now say the line to change (e.g.
  <samp>turn it off: lib.debug(null, null)</samp>). These also show your numbers or name the fix:
  `PositionServo.degrees(...)`, `Launcher.setDistance(...)`, `Intake.holds(...)`, `aimAtGoal(...)`,
  `AutoDriveConfig.actionTimeoutSec`, a servo turret's `homeSwitch(...)`, the INIT menu's `get(...)`
  (lists the real choices), the gamepad's `taps`, `heldFor`, `rumble` and `rumbleWhen`, `show(...)` in
  Controls.java, dead-wheel odometry's `ticksPerIn` and `trackWidthIn`, and a Shape's `axis(...)`.

## v0.20.2 - 2026-10-28

**What matters for your robot**

- **Tune and check:** one OpMode with every check and finder that fits your robot. Nothing to copy.
- **Firing is smarter:** a tap fires carefully; a held button fires a little faster; autonomous speeds up
  when time is short. No code change.
- **New, only if your robot has them:** a feed stop servo, an intake that pushes pieces into the wheel, an
  eject button, reverse drive, an aim that looks around for the goal.
- **Update library button:** updating to the next version takes one click.
- **Experimental, ignore for BIOBUZZ:** a "camera fix" for odometry. It is off, untested, and not for this
  season.

### Added

- **"Tune and check": every check and finder in one OpMode, always there.** The library adds it to the
  TeleOp list (group "Finders"); nothing to copy. INIT shows a menu of the Hardware Check and the finders
  that fit Robot.java (the Hood Finder only with a hood, the Shot Tuner only with a launcher...). D-pad
  picks, A opens the tool's INIT screen, START runs it; BACK in the tool's INIT goes back to the menu.
  Your own finder files still work. Not in it: the Aim Tuner and the Characterizer (they need your camera
  or lifts). [Guide](docs/tuning/01-tune-and-check.md#the-tune-and-check-menu)
- **Three shot modes.** The launcher chooses how strict it is before each piece:
  - CAREFUL: every piece waits until the wheel is at speed (as before).
  - QUICK: the first piece waits; the next ones go a little sooner (`quickBandRpm`, `quickMaxWaitSec`).
  - SPRAY: no wait for the speed band (the wheel must still turn at half its speed). Only with
    `sprayEnabled = true`: then also in TeleOp's last `sprayLastSec` (5 s).
  The Driver Station says `Fire: QUICK (12 s left)`; `shotMode(...)` sets one by hand.
  [Firing](docs/reference/parts/launcher.md#firing-shot-modes-feed-stop-piece-path)
- **A feed stop: `.feedStop("feed_stop")` on the launcher** (only if the robot has one). Hold at START
  (never in INIT), open for each piece, closed when the shot is seen (or after `feedStopOpenSec`); in SPRAY
  open until the last piece. The **Feed Stop Finder** (in Tune and check) finds `feedStopHold` and
  `feedStopRelease`. The simulator holds the pieces back while it is closed (`stop=` in the robot file).
- **The piece path: `.pushedBy(intake)` on the launcher** (only if the intake must push the pieces in). For
  each piece the intake runs in, even when the driver has it off, then goes back to what it was doing.
  Add the intake before the launcher in Robot.java.
- **Ready to launch:** `.readyToLaunch("Ready", 3)` in an autonomous and the auto builder
  (`robot.launcher.readyAction(3)`): spin up and wait until ready. `fallbackDistanceIn` (Tunables) is the
  distance to use before the camera has seen a goal.
- **Eject:** `robot.launcher.ejectAction()`: one piece out at a low speed (`ejectRpm` 600, `ejectSec` 1).
- **Alliance trim:** `redTrimPercent`, `blueTrimPercent` in the launcher's Tunables (0 = none); the Speed
  trim line shows it.
- **Firing stats** on the debug lines (PRACTICE profile only): each piece's mode, speed, drop, recovery and
  gap, and the volley's average and worst (`launcher.getShotStats()`).
- **Aim at the goal with a sweep:** `.aimAtGoal("Aim", 4, 45)` (and in the auto builder). Not in view: the
  robot turns slowly up to 45 degrees each way to find it, then aims; never seen, it turns back.
- **Remember heading, turn back:** `.rememberHeading("label")` and `.turnBack("label", 0.5)` (and in the
  builder). Without odometry pods it uses the IMU: better than nothing.
- **Reverse drive:** `g1.x.toggle(robot.reverseDriveMode()).rumble()`: the back is the front.
- **Webcam live view:** a webcam shows its picture in the PRACTICE profile (Driver Station > Camera
  Stream), never at an event. A Limelight: plug it into a laptop and open its web page.
- **The real field in 3D for every team.** The simulator's 3D view now shows BIOBUZZ's real field parts
  (made from FIRST's field CAD) in every project, not only where the robot file named a model.
- **Setting up Limelight lighting pipelines:** a new step-by-step guide.
  [Guide](docs/guides/limelight-lighting.md)
- **An "Update library" button in Android Studio** (next to Simulator and Simulator tests; it appears at the
  next Gradle sync). It gets the version list from GitHub, switches the `ftc-helper-lib` folder to the
  newest release, and prints what changed since your version (the CHANGELOG parts). It commits nothing,
  and it stops when files inside `ftc-helper-lib` are changed. `-PlibVersion=v0.20.1` picks a version (or
  goes back). Terminal: `./gradlew :sim:updateLibrary`.
- **"A newer version is out."** The Simulator button asks GitHub once a day. When a newer release is out,
  the Run window and the simulator page (under the Driver Hub) say so. Offline it says nothing;
  `-PnoUpdateCheck` turns it off.
- **Experimental (ignore for BIOBUZZ): camera fix.** ALPHA, NOT TESTED ON A ROBOT, off by default.
  `cameraFix(camera)` corrects the odometry from a Limelight's AprilTag position. BIOBUZZ's tags move with
  the HIVE, so it is not for this season; your robot is not affected. [Camera fix](docs/modules/odometry.md#camera-fix-alpha)

### Changed

- **A held fire button now fires QUICK** (the first piece at speed, the next ones a little sooner). A tap is
  CAREFUL, as before. In an autonomous, firing switches to QUICK by itself when CAREFUL would not fit before
  the park time. To keep every shot CAREFUL: `robot.launcher.shotMode(ShotMode.CAREFUL)`.
- **The aim button turns whole-robot aim on only with the goal in view** (last season's rule): a press with
  no goal leaves it off (one buzz with `.rumble()`). Code that calls `robot.aimMode().on()` is not checked.
- **"Aimed" no longer flickers:** once LOCKED (or AIMED) it stays so until the error passes `toleranceDeg` +
  `lockMarginDeg` (2 + 1 degrees). A launcher's "aimed" check may now pass up to 3 degrees off.

- **The score counts like a referee.** HIVE TIPs count when they happen, LEAVE and AUTO PARK at the end of
  AUTO; pieces in the CELLs, FLOWERs and GARDENs and TELEOP PARK only at the end of the match (they change
  all match long). Until then the score bar shows them gray ("+10": if the match ended now). When TeleOp
  ends the score is FINAL and held. Click a side: AUTO, TELEOP and FOUL, as on FIRST's score calculator,
  and the RANKING POINTS (SWARM, POLLINATOR 1 and 2) with the count toward each.
- **Ready-made features: `robot.features()`.** The library works out from Robot.java what it can do for
  your robot, and says what is missing for the rest. New with it: the launcher's **`fireAction(n)`**
  ("Fire 2") and **`fireAllAction()`** actions; **`s.aimAtGoal("Aim", 3)`** in an autonomous (the whole
  robot turns to the goal, or a following turret aims; never blind); and the TeleOp line
  **`Goal : LOCKED (camera, 52 in, 0.8 deg off)`**: not seen, seen, in range (of the shot table), LOCKED,
  also `robot.aim().stage()` for lights. The auto builder shows the list ("What this robot can do"), puts
  the ready actions first and has "+ Aim at the goal" for a robot that can aim.
- **Auto builder: Load an existing auto** (at the top). It reads an autonomous written with Steps from
  your TeamCode into the builder (and lists what it could not read). Your file is not changed. Names in the
  steps (`Tunables.Auto.parkSeconds`, `START_X`, `turnToField(PARK_HEADING)`) are worked out from your compiled
  code, and the Java written back keeps the `Tunables` names.
- **The start spot follows the rules and the real tiles.** It must touch the field wall (G304): a spot
  away from every wall goes to the nearest one, and a check refuses it. The map draws the real field
  (141.17 in, tiles of 23.53 in, each seam with its 0.4 in band of interlocking teeth, from the field CAD),
  snapping also lines a side up with the teeth's edge, and the line under the spot names the tile
  ("Centered on tile 4 from the left"). Turn the start with a yellow knob, the Face arrows or 15° buttons; a
  tap on the start robot no longer adds a step.
- **Clearer words in the auto builder:** "Red's side: Rotated 180° (like BIOBUZZ) / Mirrored" (the builder
  writes `mirrorForRed()` for you). "Robot (your Robot.java)" is plain text when your code has one Robot
  class, and a list ("Best match" first) only when it has several.
- **The start spot lines up along a side wall too** (tile middle, seam, teeth edge), and **the note for the
  drive team says where in the tile**: "Our wall, tile 3 from left, centered, facing field", "... left edge
  on seam", "... near edge at teeth".
- **The auto builder lists your actions.** An Action or Start something step is a list of what your
  code has (`Actions.fireAll(robot)` to shoot, `Actions.deployIntake(robot)`...), with "type your own..."
  at the end. Before, it was a text box, and the browser hid every name but the one already in it.
- **Start over in the auto builder:** beside Undo, it removes every step (or every Pedro part).
- **The start spot is easy to place.** A dragged robot stays inside the field walls, goes against a wall
  that is near, and lines up with a tile middle or seam ("Snap to the walls and the tile lines", on at
  first). A line measures the spot like a tape (each side from its wall, the back from your wall). A step
  that leaves the field names the wall it hits, and says when the start spot itself is past the wall.
- **Edit robot: Every part out** puts each moving part at its pose farthest from the start (an intake
  deployed), and a yellow arrow shows each launcher and the way its shots leave.
- **An autonomous starts a fresh match in the simulator.** On the page, INIT of an autonomous puts every
  game piece back where the match starts them (with the preload) and the robot on its start spot, so you
  can run an auto again and again with no Reset field. A TeleOp's INIT keeps the field as the autonomous
  left it.
- **The library's build files use `name = value`** (for example `compileSdk = 30`): the old form stops
  working in Gradle 10.
- **Fewer warnings when the simulator starts.** The simulator's own build no longer prints "source value
  8 is obsolete" (and Android's longer version of it on a new Java) or "A restricted method in
  java.lang.System has been called". They were harmless; a real problem now stands out. A few from
  Android's own build tools remain ("Deprecated Gradle features were used", "SDK processing").

## v0.20.1 - 2026-10-26

### Changed

- **A shorter INIT screen.** The parts on starting numbers (the library's or the parts catalog's) are one
  short line now: `Starting numbers in use (fine for a first test; measure them later): Intake,
  Launcher, Claw`. Before, each part had a long line, and the warnings and the button list scrolled out
  of view. Each value and where it came from: the tuning menu, and the robot log.
- **A tidier simulator toolbar.** The 3D view's toolbar has how to look on the left (View, Layers) and
  what to do on the right (Tests, Edit robot, Auto builder). "Show", "Field CAD model" and "Camera view"
  are in the View menu now; a hidden 3D view has a "Show it" button.
- **A missing device in the simulator says what to do there.** When the code asks for a device the
  robot file does not have, the error now says that in the simulator the configuration is the robot file,
  and how to add the device (or start with the Simulator button), not only "check the configuration on
  the Driver Station".

## v0.20.0 - 2026-10-24

### Added

- **How many pieces the robot holds, per kind.** `Intake.holds(n)` is now the one number for the
  simulator and the robot: the piece count (`Pieces`) says "full" at it unless its `max` says another.
  New: `holds(n, "NECTAR")` for one kind, `0` = it cannot take that kind (goBILDA's starter bot:
  `.holds(4).holds(0, "NECTAR")`); with `holds(n)` too it is a mix. The simulator's intake does not take a
  piece that does not fit (robot file: `limits=NECTAR:0`), `Pieces.isFullFor(kind)` tells, and INIT warns
  above the game's limit (4 at a time). The Quick start has a new step: count how many fit, by hand.

- **A launcher's feeder can be `optional()`**, like any part: without it in the configuration, INIT goes
  on, the launcher spins, and firing feeds nothing (the pieces get to the wheel another way).

### Changed

- **Preload pieces that do not fit wait on the tiles** behind the robot, touching it (as the rules
  allow), instead of disappearing. Without `holds(n)` the simulator now guesses 4 (it was 3).

## v0.19.0 - 2026-10-24

### Added

- **The Simulator button opens the page.** When the simulator is ready, http://localhost:8780 opens in
  your browser. If no browser opens, the address in the Run window is a link: click it. In the Terminal,
  `./gradlew :sim:run -Popen` does the same (without `-Popen` nothing opens, as before).
- **Your own code at each step of an OpMode.** Next to `atStart(...)` and `everyLoop(...)`, `Robot.java`
  now has `atInit(...)` (once in INIT), `duringInit(...)` (the INIT loop, until START) and `atStop(...)`
  (the end, after the motors stop), and `show("label", value)` for a line on the Driver Hub. In
  `define()` they count for every OpMode; in `Controls.java`'s `buttons(...)` or a new `atInit(robot)`
  in an autonomous, for that OpMode only. See the new guide "Your own code at INIT, START, every loop
  and STOP".
- **Your own OpMode with the library's robot.** A plain `LinearOpMode` can use `Robot.java`:
  `robot.init(this)`, `robot.initLoop()`, `robot.start()`, `robot.update()`, `robot.stop()`, and
  `robot.driveWith(gamepad1)`. The parts keep their safety, actions still never wait. Example: the
  lesson robot's `OwnTeleOp.java` ("Lesson Bot: own OpMode" in the simulator).
- **The battery while tuning.** The tuning menu shows the battery, warns below 12.5 V, and notes the
  volts with each change: the copy lines say `Lift: kF = 0.06   // tuned at 12.7 V`, and the INIT list
  of tuned values says it too. The Drive Tuner, the Characterizer and the Shot Tuner show the battery
  and warn when it is low (the Flywheel Finder already did). Every finder writes the battery at START in
  the results file. **Why:** a power tuned on a low battery is too strong on a charged one.
- **Pick your road (Quick start).** The Quick start now starts with three roads: an unchanged starter
  bot (goBILDA, REV DUO, AndyMark Robits, Studica), a changed starter bot, and your own robot. Each road
  lists its steps in order, from adding the library to a first autonomous. New sections: make the robot
  configuration, measure the numbers with the finders (before the first drive), and a first
  autonomous. The starter bots page has each starter bot's configuration names, and what to change when
  you changed the robot (with team 8938's robot 1 as an example).
- **The simulator page says more.** A red bar at the top says when the simulator is not running and how to
  start it again (the page connects again by itself). A stopped OpMode says "press INIT to run it again".
  The gamepads say that your own USB or Bluetooth controller works, and a controller you plug in is chosen
  for gamepad 1 (or 2) if it is still on-screen. The Robot panel says "drag the robot on the map" first; the
  push buttons are now **Push the robot** (for the Drive Tuner's push test) and **Start over** holds Back
  to start and Reset field.

### Changed

- `RobotDefinition` has new methods: `init`, `initLoop`, `start`, `update`, `stop`, `show`, `driveWith`,
  `atInit`, `duringInit`, `atStop`, `wasStarted`. If your `Robot.java` has a method with one of these
  names and no parameters (for example your own `stop()`), rename yours.
- **The REV starter bot's poker positions are `MEASURE`.** `Tunables.PollenServo` `up` and `down` were
  guesses (REV publishes no numbers): INIT now stops until the Servo Finder gives yours. **Why:** a guess
  could swing the poker into the frame. The simulator's REV robot file has stand-ins, so it still runs.

### Fixed

- **Simulator: an autonomous with its start spot in words only.** For an autonomous like the starter kit's
  "Score and Park", INIT now puts the robot on the chosen alliance's side (before, a BLUE autonomous stayed
  on the RED spot), and the Driver Hub says to drag it to the exact spot. At START the simulator remembers
  that spot for this autonomous, and puts the robot there next time (for the other alliance, the same spot
  on its side). Or give the spot in inches in the code: `s.start("...", x, y, heading)`.
- **Simulator: an autonomous with an error stays chosen.** Before, an error in INIT switched the Driver Hub
  to the autonomous's TeleOp, so pressing INIT again ran the TeleOp.

## v0.18.4 - 2026-10-24

### Fixed

- **The simulator buttons now show in Android Studio.** Android Studio does not read the `.run` folder
  that v0.18.3 used. Now the library adds the two buttons at each Gradle sync, in the project's
  `.idea/runConfigurations` folder (only the missing ones; that folder is not in git, so each laptop gets
  them at its first sync). You do nothing: pick **Simulator** next to the green Run button. On a laptop's
  first sync of a project, close the project and open it again to see them.
  A `.run` folder from v0.18.3 can be deleted. `simulatorButtons=false` in `gradle.properties` turns
  this off. `:sim:newRobot` and `:sim:installButtons` write to the same folder.

## v0.18.3 - 2026-10-24

### Added

- **The simulator runs code that still has `MEASURE` numbers.** `:sim:fromRobot` writes a stand-in line in
  the simulator's robot file for each `MEASURE` in Tunables.java, for example
  `tunable.IntakeDeploy.deployed = 0.5` (the library's default for that number). At INIT the simulator
  uses it in place of `MEASURE` and says so under the Driver Hub; when the OpMode stops, the number is
  `MEASURE` again. So you can try your robot code in the simulator (`:sim:run` and scenario files) before
  the robot is measured. The real robot never reads the robot file: it still stops at INIT. When you
  write the real number, the code's number wins and the line goes away. A scenario's `set tunable` still
  wins over a stand-in. See the simulator guide, "MEASURE in the simulator".
- **Simulator buttons in Android Studio.** Pick **Simulator** (or **Simulator tests**) in the list next to
  the green Run button and click Run: no Terminal, no `JAVA_HOME`, no `local.properties` in
  `ftc-helper-lib`. The red Stop button stops the simulator. The buttons are two files in your project's
  `.run` folder: `./gradlew :sim:installButtons` adds them (or copy them from `ftc-helper-lib/sim/run-buttons`),
  and `:sim:newRobot` adds them to a new project. Commit the `.run` folder. See "Add the library", step 7.
- **The robot file is made at each start.** `:sim:run` and `:sim:scenario` (and the buttons) first make
  `simulator/robot.properties` from Robot.java, like `:sim:fromRobot`, and print
  `Robot file made from Robot.java: simulator/robot.properties`. Your own lines are kept, as before, and so
are numbers you write on `TODO` and stand-in lines. When the code changes another marked line, it prints
the change and keeps the old file as `robot.properties.bak`. A robot file you wrote by hand is not changed. If the
  file and the code disagree, the simulator says why and uses the file as it is. `-PnoFromRobot` skips this
  step. `:sim:fromRobot` still works alone.
- **Run all tests on the simulator page:** **Tests > Run all tests** runs every test in `simulator/scenarios`,
  one after another, each on a fresh simulator like `:sim:scenario`, and shows passed or failed for each,
  with the failed lines. Changed your code? Stop the simulator and start it again first.

## v0.18.2 - 2026-10-24

Safety fixes: the Hardware Check no longer jumps a servo; `set tunable` lets simulator tests stand in for
numbers you have not measured yet; the simulator feeder fires one piece per feed.

### Added

- **`set tunable` in simulator tests:** `set tunable IntakeDeploy.deployed 0.6` sets a Tunables number for
  one scenario file. So a test runs before you measure the number on the robot (a `MEASURE` stops INIT).
  Put it before `init`. At the end of the file the number goes back to the value in your code. A wrong
  name fails and says what exists. See the simulator guide, "Scenario files", and start lesson 10.

### Fixed

- **Hardware Check: a servo no longer jumps on the first press (safety).** A servo cannot tell where it
  is. Before, the first press sent about 0.5, and the servo swung there from wherever it was (into the
  frame, on some robots). Now you first choose a start point near where the servo sits (D-pad, bumpers,
  X; nothing moves), then A moves it there. The same as the Servo Finder.
- V2 robot: `Tunables.Wrist.travelSec` is 0.45 s (was 0.3). A full 0-to-1 move is 270 degrees: 0.41 s for
  this servo, so 0.3 s said "arrived" too early.
- Cookbook, speed trim recipe: `batteryCompensation = false` (was `true`). It is off until it is proven on a
  real robot, like the library's default.
- goBILDA starter bot: Y and the autonomous fire 4 pieces (was 3). Every robot starts with 4 preloads
  (game manual G304.G).
- **Simulator: a feeder fires one piece per feed, even on a busy computer.** A motor or CR servo feeder
  (like the goBILDA bot's windmill) now sends one piece each time it is turned on and, only if it keeps
  running, one more every 0.3 s from 0.45 s on. Before, it sent one at once and one more every 0.3 s while it
  ran, so a feeder set to 0.3 s per piece sat exactly on the edge: when the computer was busy and the OpMode's
  loop turned it off a few ms late, an extra piece flew. A recorded autonomous test then wrote
  "launched >= 4" for an autonomous that fired 3, and failed when it was run again (it failed now and then
  on GitHub). Keep a motor or CR servo indexer's `feedSec` under 0.45 s for one piece per feed.
- The Gradle console (and so the GitHub log) shows a failed test's whole message, not only the line number.
- GitHub: a push to `docs-live` runs only the docs checks, not the whole build (docs/contributing.md).


## v0.18.1 - 2026-10-23

Short comments in the example code; the explanations moved into the docs, as (+) notes next to the code.

### Changed

- **Example code keeps only the essential comments** (what a line is, units, the configuration name,
  "measure this", safety, a `more:` link). The explanations moved into the docs: in the Cookbook, the
  lessons, the starter-bot and starter-kit guides, as **code annotations**: on crossbotics.com a small
  (+) at the end of a code line opens its note; on GitHub the notes are a numbered list under the box.
  Nothing is lost: every explanation is in the docs next to the code it explains.
- New docs sections for the starter bots' code (REV, AndyMark, Studica), the starter kit's files and the
  V2 robot's buttons (guides/interlocks.md).
- `tools/check_docs.py`: annotation markers `(1)!` (taken out when a box is compared with its Java file,
  kept by `--fix-cookbook`; each box with markers needs its numbered list), and example comments at most
  3 `//` lines in a row or 8 lines of `/** */`. `docs/commenting-style.md` says how.

## v0.18.0 - 2026-10-23

"Edit robot" in the simulator: shape your robot with the mouse and copy the Java. Better guessed
shapes; arms, turrets and hoods take `looks(...)`; simulator tests that run together no longer fail at random.

### Added

- **Edit robot** in the simulator page: shape your robot with the mouse (drag, arrow keys or numbers in mm),
  check every pose against the 18 in start cube and the 18 x 24 in, 29 in tall rules (a part that sticks
  out turns red), and copy the `.looks(...)` Java for each changed part into `Robot.java`. **Try it** uses
  the new shapes in the running simulator (in memory only). The simulator holds still while you edit.
  See the simulator guide, "Edit robot: shape your robot".

### Changed

- **Better guessed shapes in the simulator robot file.** A part with no `looks(...)` still gets a guessed
  shape marked `TODO measure`, but the guess now starts from what the code knows: the chassis
  (`chassisMm`), the height (`heightMm`), the other parts (a claw on the end of the lift, arm or wrist; the
  flywheel on the turret), the parts catalog (the flywheel's size) and Tunables (an arm's angles, a lift's
  counts). The intake roller sits across the front, low, so the robot picks up pieces it drives onto; a
  lift sits at the back, a turret on top in the middle. The guesses keep the robot inside the 18 in start
  cube and 29 in at full reach, and do not overlap at the start. Each note says what was guessed. Nothing
  changes on the real robot.
- **Arm, Turret and Hood take `looks(...)`** like the other parts that move (they always wrote a guess
  before). New: `Shape.turret()` for a turret. An arm shape on an Arm turns with its motor (Tunables
  degrees); on a Hood it follows the hood's angles (`angleA`/`angleB` or the calibration table).

### Fixed

- **Scenario tests that passed alone but failed in a set** (`./gradlew :sim:scenario` with a folder or
  several files: about 1 run in 3 on a team robot). Nothing was carried over from the file before; the
  test lines ran ahead of the physics. The physics moves the robot every 10 ms on its own thread, and in
  the second or third file (the computer warmed up) a line right after INIT could look at the robot
  before the physics had run once: an intake put down by hand (push servo not in the configuration) was
  still up, and a TeleOp started at once was not yet on its INIT spot, so it missed the piece in front of
  it. Now `expect`, `print` and `start` lines first wait for one whole physics step (about 10 ms), and
  START puts the robot on its INIT spot first in every simulator (the command line and the simulator
  page did not; only the JUnit test did). A new test runs two files in one run, in both orders, with the
  physics slowed down on purpose, and checks that no OpMode or physics thread is left from the file
  before.

## v0.17.5 - 2026-10-23

`DEFAULT`, the short name; every example names its parts; Tunables comments fixed.

### Added

- **`DEFAULT`**, the short name for `DEFAULT_FROM_CATALOG` (the same word: code with the old name keeps
  working). INIT messages, the docs and every example now write `DEFAULT`. The docs section is now
  "DEFAULT and MEASURE".
- Tunables guide: "Always name the part" (where to write `.part(...)` and why).

### Changed

- **Every example robot, Cookbook recipe and lesson names its parts** (`.part(...)`, or the motor id in
  the brackets), so `DEFAULT` starts from the real part and the simulator moves it like the real one.
  The goBILDA, REV and AndyMark starter bots use their kits' parts; the Studica starter bot now uses
  Studica's Maverick motors and servo (`Motors.custom`, `Parts.customServo`, numbers from Studica's
  pages) instead of goBILDA stand-ins.

### Fixed

- **Field numbers explained right:** comments on `goalX`/`goalY`, `parkX`/`parkY` and `resetX`/`resetY`
  said "inches from your wall"; they are inches right of the field's center (x) and from the center
  toward the far wall (y, negative = your half), as in lesson 7.
- Tank-drive example robots (and lesson 1): `strafeCorrection` says it is not used (a tank drive
  cannot strafe).
- Turret `min`/`max` comments: one plain comment each (furthest right, furthest left).
- The double-tap and hold recipe shows a real change (0.45 s, 0.4 s) instead of the defaults; the
  shift-key recipe's text matches its example.

## v0.17.4 - 2026-10-22

The Cookbook says which file each piece of code goes in.

### Changed

- **Cookbook:** every code box says which file it goes in (`Robot.java`, `Tunables.java`,
  `Controls.java`, `Actions.java`, `autos/YourAuto.java`...), as the box's title. `tools/check_docs.py`
  works the file out from where the recipe sits in the cookbook's Java and checks every box (rule 8);
  `--fix-cookbook` writes the titles.
- Tests: the recorded-autonomous simulator test puts its replay report in the failure message (it
  depends on timing and failed once on GitHub).

## v0.17.3 - 2026-10-22

Every Tunables section in the docs and the example robots: one number per line with a short comment,
and each part's name in the robot configuration said next to its line.

### Changed

- **Cookbook:** every recipe that adds a part shows the part's whole `Tunables.java` section: one
  number per line with a short comment, `MEASURE` for the numbers only your robot can give (a lift's
  `min` and `max`, a claw's positions...), `DEFAULT_FROM_CATALOG` for the rest. New sections for the
  intake, wrist, named-position servo, indexer and turret recipes. A new box, "How a recipe's section
  reads", explains the style and the names.
- **Names:** each part line in the Cookbook, the example robots and the lessons says that the name in
  quotes is the device's name in the robot configuration (Driver Station), and the section name is that
  name in CamelCase. The Tunables guide's "When you add a part" says it too.
- **Example robots and lessons 1, 2, 4, 6, 7, 9:** `Tunables.java` one number per line with comments;
  `DEFAULT_FROM_CATALOG` where the number was the library's default (same values: nothing behaves
  differently). They keep real numbers (no `MEASURE`), so they still run in the simulator.
- `tools/check_docs.py` rule 7: a recipe's Tunables section needs a comment on every number, and
  safety numbers (min, max, posA, posB, homeAngle, interlock zones) written as `MEASURE`.
- Tests: the cookbook robots get sample numbers in place of `MEASURE` (`CookbookSamples`).

## v0.17.2 - 2026-10-22

Docs only: find a Tunables setting by what you see on the robot.

### Added

- Tunables guide: "Find a setting by what you want" (what you see on the robot, the setting that fixes
  it, which way to change it) and "When you add a part" (steps from Robot.java to Tunables.java).
- Lesson 1 says that `autos/` is a folder with one file per autonomous.
- Possible later work: a guide for your own code at INIT, at START and every loop.

## v0.17.1 - 2026-10-22

Starting values from the parts catalog, the DEFAULT_FROM_CATALOG and MEASURE words, parts not in the
catalog, Record a test in the simulator and lesson 10. A flywheel with no kF and a lift with a part
now start with numbers worked out from the motor: see "Changed".

### Changed

- The example robots' and Cookbook files' comments use plain `-` and `1.` lists instead of HTML tags
  (`<ul>`, `<li>`, `<p>`, `<b>`), so they read naturally in the editor. `tools/check_docs.py` keeps it
  that way. The library's own javadoc is unchanged.
- **Start lesson 5 no longer teaches scenario files** (`score-high.sim`, `my-test.sim`): simulator tests are now
  their own advanced lesson (10). The simulator itself stays in every lesson ("Try it in the simulator").
  The cookbook's "How do I test my code with a script?" starts with the recorder.
- **A flywheel with no `kF` now uses defaults from the parts catalog, not the hub's own gains**
  (P 10, I 3, F 0: with no F the wheel only crept up to speed). F = 32767 / the motor's top speed in
  counts per second, P = F / 10, I = P / 10: a goBILDA 6000 RPM motor gets kF 11.7, kP 1.17, kI 0.117. A
  written `kP`/`kI`/`kD` is now used even without `kF` (before, it was ignored). **What to do:** nothing to
  keep working; run the Flywheel Finder and write its numbers. Battery compensation stays OFF by default,
  and stays off without your own `kF` (with a note).
- **An unwritten `speedRpm` is 60% of the motor's top speed** (3600 for a 6000 RPM motor), not 2600: room
  for the speed control to recover after a shot, and a slow motor (1620 RPM) no longer stops INIT with
  "speedRpm = 2600 is above the motor's top speed". **What to do:** if you relied on 2600, write
  `speedRpm = 2600`; better, find your speed with the Shot Tuner.
- A launcher, an arm, a motor turret and the drive need their motor's counts per turn: a custom motor
  without them stops in Robot.java with how to give them.
- The example robots without a seller's tested numbers (flywheelbot, turretbot, v2bot, revbot, studicabot,
  quickstart, the cookbook, the lesson robot's lift) write `DEFAULT_FROM_CATALOG` instead of copied numbers
  (goBILDA's flywheel gains, the lift's defaults). The goBILDA starter bot keeps goBILDA's own (P 40,
  F 12.5), with a comment.
- `:sim:newRobot` writes `DEFAULT_FROM_CATALOG` and `MEASURE` lines (its robot stops at INIT until the
  `MEASURE` numbers are found with the finders), and no `speedRpm = 2600`.

### Added

- **Record a test in the simulator** (docs/reference/scenario-files.md#the-recorder): **Tests > Record a test** over
  the 3D view writes down what you do on the page (the OpMode, INIT, the alliance, every button and stick from
  any gamepad source, the waits, the robot or a piece moved by hand) as a scenario file. **Stop recording**
  suggests the checks from what the simulator sees: goal checks ticked (the autonomous finishes, its steps are
  done, pieces shot or scored, no error), details not (the exact end spot, screen lines), every number
  editable. **Save** writes `simulator/scenarios/NAME.sim` in the robot project (Download with
  `-PteamCode=none`); **Run it now** plays it back on the page: PASSED or FAILED with the failed line. After
  a change made on purpose, **The change was on purpose: update the test** measures one more run and shows
  the new numbers of the failed checks before saving.
- **Start lesson 10: Test your robot code** (advanced, docs/tests/01-record-a-test.md): why
  tests, record one, read it line by line, tolerances, goals not details, a few good tests, update after a
  planned change, run them all with one command; laptop JUnit tests for programmers.
- `./gradlew :sim:scenario` with no `-Pfile` in a robot project runs every test in `simulator/scenarios`;
  `-Pfile=` also takes a folder. Several files end with a list of which passed.
- `RobotDefinition.freshRobotApp()`: for tests and the simulator, forgets what one program leaves for the
  next (alliance, pose and report, turret angles, launcher trims, tuned numbers in memory).
- Community test SIM-04 (record a test, break it, update it). Example: `sim/scenarios/recorded-gobilda-auto.sim`.
- **`DEFAULT_FROM_CATALOG` and `MEASURE`** (docs/guides/tunables.md#default_from_catalog-and-measure): two
  words to write in `Tunables.java` in place of a number you do not have yet (`import static
  com.crossbotics.ftchelper.robot.Starting.*;`), so every setting is in the file from day one.
  `DEFAULT_FROM_CATALOG` = the library's default, from the part's numbers where it can (the same as no line,
  but visible); INIT lists each value and its source (`Launcher: defaults from the catalog
  (gobilda-5203-6000): kF 11.7, ...`), and the tuning menu shows the source next to the value. On a safety
  number (a lift's `min`/`max`, a hood's stops...) INIT stops. `MEASURE` = a number to find on the robot:
  INIT stops and names the tool (`Tunables.Lift.min = MEASURE: find it on the robot: ... Motor Finder, X`).
  `:sim:newRobot` and the templates write every part's settings this way.
- **Parts not in the catalog** (docs/reference/robot-java.md#parts-not-in-the-catalog): `Motors.custom(id,
  countsPerRev, freeRpm)`, `Motors.unknown(id)`, `Parts.customServo(id, rangeDeg, secPer60Deg[, pulse
  range])`, `Parts.unknownServo(id)`. The id works wherever a catalog id goes; the defaults come from its
  numbers; `:sim:fromRobot` writes them (`ticksPerRev=`, `rpm=`, `rangeDeg=`, `secPer60=`). Numbers not
  known (or no `.part(...)`): general defaults, and INIT says so and how to do better. Cookbook: "My motor
  isn't in the catalog".
- **Defaults from the parts catalog** (docs/reference/tunables.md#first-run-what-you-get-before-tuning): a lift
  with `.part(...)` scales its unwritten `kP`, `kD`, `slowZone` and `tolerance` to the motor's counts per
  turn (the plain defaults are for a goBILDA 312 RPM motor); a Claw, Wrist, Positioner, Hood, servo Turret
  or servo Indexer with `.part(...)` times its moves from the servo's catalog speed at the hub's 5 V
  (`travelSec`, `pushSec`, `returnSec`; a goBILDA torque servo needs 1.13 s for 0 to 1, not 0.3).
- INIT notes: a Claw, Wrist, Positioner or servo Indexer on the library's guessed positions; a motor turret
  on the default range (`using the default range -90 to 90 deg: write your own min and max`); with no
  Tunables class at all, each part's own notes (its defaults) still show.
- `Flywheel.startingPidf(topTicksPerSec)` and `flywheel.startingGains()`: REV's starting gains (F =
  32767 / top counts per second, P = F / 10, I = P / 10), the Flywheel Finder's math.
- The parts catalog's servo speed in the library: `Parts.ServoPart.secPer60Deg` (at 4.8 V when the seller
  gives it) and `fullMoveSec(fullRange)`; `Tunable.source(words)`.
- Community tests SHOT-06 (first spin-up with the defaults) and SET-03 (the two words, own parts).

### Fixed

- **Several scenario files in one `:sim:scenario` run carried state from one to the next** (a TeleOp test
  after an autonomous test used the turret angle the autonomous ended at, a launcher's trim, numbers tuned
  in an earlier file, the saved settings file). Each file now starts like a robot just turned on, with the
  Tunables numbers as the code wrote them and an empty settings file.

A robot works sensibly on its first run, before anything is tuned: where Robot.java names a part's motor
or servo, the numbers you have not written start from the parts catalog, and INIT says which, where they
came from and the tool that tunes them. A number you write always wins.

## v0.17.0 - 2026-10-22

Some things work differently: INIT now stops on misspelled or leftover lines in Tunables.java, BACK
pauses at the press, the launcher's D-pad changed, and a few names that are new in this version
changed before the release. Read "Changed" below (each entry says what to do), or the release notes'
"Before you update". Battery compensation is new and OFF by default.

### Added

- **A lift or arm on two motors** (docs/reference/parts/lift.md#two-motors-on-one-lift-or-arm):
  `Lift.slide("lift_left").alsoMotorReversed("lift_right")` (or `alsoMotor` when both turn the same way;
  `Arm` too). Both motors get the same power in the same loop: every command, the stick, stop, pause,
  limits, interlock rules and actions. Only the first motor's encoder is read; the Tunables section is the
  first motor's name. Underneath: `SafeMotor.alsoPowers(motor)`. `:sim:fromRobot` writes
  `motor.lift_right = lift, ..., with=lift_left, mirrored=true` and the simulator turns one slide with both
  motors (each carries half the gravity). Cookbook: "How do I run one lift on two motors?".
- **Your own code with the robot's loop:** `robot.addOwn(part)` (a `Subsystem`: updated after the library's
  parts, stopped at STOP and at pause) and `robot.everyLoop(() -> ...)`
  (docs/reference/robot-java.md#your-own-code-every-loop).
- **A test kit for teams' JUnit tests** (docs/modules/testkit.md): `com.crossbotics.ftchelper.testkit` with
  `PretendDevices` (give it to `robot.setup(...)`), `PretendMotor`, `PretendServo`, `PretendCRServo`,
  `PretendPinpoint`, `PretendTelemetry`; `robot.startForTests()` (START in a test) and `robot.checkTunables()`
  (INIT's Tunables name checks without a robot). In the library, so TeamCode needs no extra Gradle lines.
  Example: `examples/src/test/.../v2bot/V2botTest.java`; tutorial 13 section 7; docs/tests/03-checks-before-practice-and-matches.md rewritten
  for the five files.
- **A warning for a misnamed Tunables section:** a section no part reads that is named like a part's kind
  (`Tunables.Launcher` for a launcher on `shooter`) or spelled almost like a part's section shows at INIT:
  `!! Tunables.Launcher is not read by any part: your launcher's section is Tunables.Shooter (its device name
  "shooter" in CamelCase). Move the numbers there`. A warning, not a stop (a section no part reads may be the
  team's own). `:sim:fromRobot` prints the same checks as INIT. Every module's "Section:" line in
  docs/guides/tunables.md now says "the device's name in CamelCase".
- **"Did you mean" in more places:** an interlock field named after the part's kind (`liftAbove` for the
  device `lift_left`: "did you mean liftLeftAbove?"), a claw's `closd` ("closd -> closed?"), an unknown
  position name in `goTo` ("did you mean level?"). `util.Spelling` does it.
- `RobotTelemetry.warnFirst(text)`; `launcher.Turret.servoStartAngle()`, `addWarnings(t)`;
  `MatchMemory.setPlacement(pose, note, asWritten)`, `placementAsWritten()`; `Tunable.forgetAllForTests()`.

- **Simulator: the auto builder** (docs/building-autos/06-auto-builder-steps.md), the "Auto builder" button over
  the 3D view: build an autonomous on the field, as Simple steps (any drive) or a Pedro path (follow or
  driveTo steps, with PathAt), edit it on a field map or in the 3D view, and press Run. The simulator runs it
  with the team's real code (their Robot class, parts and Actions, the real `Auto`/`Steps` and Pedro follower)
  through its own "Built Auto" OpMode (POST /auto), real time, as RED or BLUE. A purple plan robot drives the
  plan in step with the real one; a table shows each step's report word and how far off the plan it ended, the
  score, and fixes to apply (a 0.3 s wait after a drive before a turn, hold a path's end). Then Copy Java
  (the same as the web path builder's for the same plan), Save scenario (optionally with the end the run really
  reached), and the start note for the drive team ("Write it for me") with a printable setup card. It reads
  only `robot.part::method`, `() -> robot.part.method(...)`, `Actions.name(robot, ...)` and similar, with plain
  values (BuiltCode): nothing else can be called from the page. The plan, checks, Java and scenario come from
  the web builder's files (pathcore.js, stepscore.js, mapdraw.js, setupcard.js), now kept in the library as
  their source; `node tools/check_builder.mjs` (in CI) checks the output against the web builder's and the
  site's copies when it finds them.

- **Simulator: Layers over the 3D view** (docs/guides/how-the-simulator-works.md#layers): camera sight lines to the tags,
  each with the reason it is not seen (out of view, too slanted, too small, lighting setting, and
  "blocked?" when a field part is in the way of a tag the camera model sees); a floor map of where the
  camera can see tags (the robot as it faces now, or turned any way; `GET /seemap`); the predicted shot
  arc with its peak height (the launcher's speed and angle now, the same air as a real shot, no contacts);
  ball trails; the path lines; a robot size box with the 18 in start cube. Each choice is remembered in the
  browser. Also striped balls that show their spin.
- **Simulator: a View menu with all four sides** (keys 1 to 8, remembered in the browser): Drivers (your
  alliance's wall, and it says which), Red wall, Blue wall, Audience side, Far side, From above, Follow
  robot, and a HIVE close-up.
- **Simulator page: the Match panel** (Control Hub, "Match"; with a rules file): RED and BLUE totals with a
  breakdown on click, the period clock and whether NECTAR is allowed (G410), each FLOWER's owner and stack
  (and an owner ring over each FLOWER in 3D), the shot verdict tally and the last shots (the verdict shows
  over the piece and colors its trail), a Scatter switch, a Hit rate button with its Good/Risky/Poor
  verdict, and foul notices. A score bar over the 3D view. The stream sends the game on its own, only when
  it changes (at most 5 a second); each verdict now names its piece (`shots[].ball`). A tipping HIVE
  turns smoothly in step with the simulator's turn.
- **Simulator: `sim/.../simview.js`**, the page's drawing helpers (gliding between updates, the striped
  ball, labels) in a small file another page can load too.
- **A servo's full range: `.fullRange()`** on `Claw`, `Wrist`, `Positioner`, `Hood.servo`, `Turret.servo` and
  `Indexer.servo` (and `ServoSetup.fullRange()` / `pulseRange(lowUs, highUs)` / `setPulseRange(...)`,
  `PositionServo.fullRange()` / `pulseRange(...)` / `isFullRange()` for the building blocks). The FTC SDK
  sends 600-2400 microseconds for positions 0 to 1 (`PwmControl.PwmRange.defaultRange`); most FTC servos
  take 500-2500, so a goBILDA 2000 servo turns 270 of its 300 degrees. With `.fullRange()` the part sends
  the servo's whole pulse range at INIT (the catalog part's, else 500-2500 us) and 0 to 1 turns all 300.
  Nothing changes without it. A servo that cannot change its pulse (not a REV hub servo) keeps its range
  and INIT says so. Measure positions after turning it on (they point elsewhere with the new range).
  The Servo Finder has the same switch (Y while choosing a servo; its lines then say `.fullRange()`), and
  the Hood Finder uses the hood's. Docs: [Full range](docs/modules/hardware.md#full-range), the cookbook's
  "How do I get my servo's full range?", tutorial 02, lesson 4, troubleshooting.
- **Parts catalog: servo pulse ranges** (`pulseMinUs`, `pulseMaxUs` in `sim/parts/parts.json`, checked
  against the sellers' pages; `Parts.servoPart(id)` with `rangeDeg`, `sdkRangeDeg()`,
  `degreesOver(lowUs, highUs)`). The parts page shows each servo's range on the hub and its full range.
- **Simulator: servo pulse range.** A simulated servo is a `PwmControl` like the hub's: the code's
  `setPwmRange` changes how far 0 to 1 turns it, and each INIT sets it back to 600-2400 us. A robot file's
  `servo.NAME = ..., pwm=500-2500` says the code uses the full range (`:sim:fromRobot` writes it).
- **Tests:** every example robot INITs on its simulated robot with no error (`ExampleRobotsInitTest`), the
  `Tunables.java` that `:sim:newRobot` writes INITs too, and the field check and full range have their own
  library tests.
- **Parts not on the robot yet, at events:** in the COMPETITION profile a part that is off (marked
  `optional()`, device not in the configuration) is a loud `!!` warning at the top of INIT
  (`COMPETITION: "intake_deploy" not in the configuration: IntakeDeploy is OFF (optional part). On the
  robot? Check its name in the configuration, then INIT again`) and `!! OFF` on the button map, because
  a misspelled configuration name would otherwise only be a quiet note. PRACTICE keeps the note. Its
  numbers are hidden from the tuning menu (`Not on the robot (hidden): IntakeDeploy`; saved values kept):
  `Tunable.shown()`, `Tunable.hideGroup(group, hidden)`, `Tunable.hiddenGroups()`, `isHidden()`.
- **Simulator: the game's rules and score** (`sim/fields/biobuzz-2026.rules.json`, typed from the
  manual next to the CAD-made field file; docs/guides/simulator.md "Game rules and the score"). Pieces that
  fall into a FLOWER stay on its stack; the scoring volume between the middle and top rings, the FLOWER
  owner (top-most NECTAR, 2 points a piece), the bottom NECTAR bonus, G410 (NECTAR before the last 60 s: a
  MAJOR FOUL), NECTAR stuck at the bottom (9.7, G418), a full FLOWER, HIVE TIPs, pieces in up CELLs,
  GARDENs, LEAVE and PARK, all from what the simulator sees, with a live score by alliance (AUTO and TELEOP
  from the Driver Station's clock). Without a rules file nothing changes.
- **Simulator: each shot's verdict** (clean, rim, other HIVE, frame, miss): a line-by-line port of the
  turret shot simulator's `judge()` (`SimCellJudge`), checked against it on 600 shared shots
  (`SimCellJudgeTest`: they agree on every one).
- **Simulator: shot scatter and a hit rate.** `scatter=realistic|rough` on a `shoot.` line (or each part:
  `scatterSpeed=`, `scatterAngle=`, `scatterAim=`, `scatterSpin=`; `wear=PIECE:%` for ball-to-ball wear), a
  page switch for every launcher (`/cmd action=scatter`, scenario `set scatter`), and `GET /hit-rate`: 400
  pretend shots from the robot as it is now, judged like real ones (Good 80 %+, Risky, Poor).
- Scenario checks `expect points "red" >= 20` and `expect clean >= 1`; `print pieces` shows points and verdicts.
- `/state` has a `game` object for the page: clock, score, FLOWER stacks and owners, HIVE tip progress,
  the last 20 shot verdicts, the scatter and the fouls.
- **Tunables reference** (`docs/guides/tunables.md`): every number the library reads from
  `Tunables.java`, one table per part (Drive, Odometry, Aim, Buttons, Intake, Lift and Arm, Claw/Wrist/
  Positioner, Turret, interlock rules, Launcher, Indexer, Hood, Camera, PieceSensor, Lights: 133 fields).
  Each row: what it does, units, default (or REQUIRED: INIT stops without it), whether it is in the
  tuning menu (at once, or from the next INIT), which finder measures it, and when to change it. The top
  explains section names, what INIT checks (including the misspelled-field stop below), units, and how
  to copy a finder's lines. Linked from each part in
  `docs/modules/robot.md`, lesson 1 and the README.
- **`tools/check_tunables.py`** (in CI): reads the robot package's code, lists every field it reads
  (`--list`), and fails when the reference misses a field, names one the code no longer reads, or has a
  wrong default, Live or REQUIRED cell; also when an example robot's `Tunables.java` (or the one
  `:sim:newRobot` writes) has a field its part never reads.
- **Docs: several autonomous modes, and choosing one** (docs/guides/autos.md): one OpMode per plan or
  one OpMode with an INIT menu, a decision table, shared steps in a `Routes.java`, names and groups for
  the Driver Station, three worked examples (tested in the simulator), scenario files that choose in the
  menu, and a match-day checklist. Cookbook: the whole files in `cookbook/autos` (`Routes`,
  `NearPreloadPark`, `NearCycle`, `ChooseInInit`), tested by `CookbookTest`.
- **Docs: Git and GitHub for FTC teams** (docs/guides/github.md): the words, a team workflow, and every
  step for the command line and GitHub Desktop (clone with submodules, commit, push, pull, branch, merge,
  a conflict, undo), what never to commit, student privacy, and backups before an event.
- **Docs: keeping the library up to date** (docs/02-keep-up-to-date.md): why, how to hear about a release
  (Watch > Releases), how to read the CHANGELOG, updating with the command line or GitHub Desktop, the
  checks after an update (robot file, scenarios, robot), when not to update, and going back.
- **The start spot can be an INIT menu choice:** a `start(...)` (or `parkWithSeconds(...)`) inside an
  `onlyIf(...)` is used only when that option is chosen. The steps are read again in INIT whenever a menu
  line changes, so the "Place robot" note, the simulator's robot and the odometry's start follow the menu.
- `tools/check_docs.py` also checks a cookbook recipe shown in a guide (the same `<!-- recipe: name -->` marker).
- **Parts not on the robot yet** (`Module.optional()`): `add(Positioner.servo("intake_deploy").optional())`
  in Robot.java. While its first device is not in the robot configuration, INIT goes on with one note
  (`"intake_deploy" not in the configuration: IntakeDeploy is off (optional part)`) instead of stopping,
  and the part is off: commands ignored, `isPresent()` false, telemetry `-`, "done" questions true and
  "busy" ones false. Actions skip it (and the waits right after a step that only used missing parts) and
  go on; `Action.skipped()`, and an autonomous's report says `skipped IntakeDeploy (not on the robot)`.
  Its suggested buttons, `toggle(part)` and a new `Button.needs(part...)` / `Stick.needs(part...)` are
  off, shown on the button map as `- off: IntakeDeploy not on the robot`. An interlock rule with it is
  off and needs no Tunables (`Interlock.isOff()`); its Tunables section may be missing or unfinished; a
  missing following turret leaves whole-robot aim free. A launcher that is off takes its feeder and hood
  with it; a part that is there must have all its devices (half a part still stops). Not for the drive.
  A non-optional missing device's message now ends with how to mark it optional.
  `RobotDefinition.checkConfiguration(hardwareMap)` lists Robot.java's devices missing from the
  configuration; the Hardware Check shows it with `robot()`. Finders explain a missing optional part.
  Simulator: `missing = a, b` in the robot file and `set device NAME missing|present` in a scenario; a
  part that a missing servo would push over starts down. Guide: docs/modules/robot.md, "Parts not on the
  robot yet"; cookbook recipe; scenario `part-not-in-configuration.sim`.
- **Interlock rules** (`robot.Interlock`, `robot.Zone`): `keepApart("TurretLift", turret.zone(),
  lift.zoneAbove())` in Robot.java keeps two parts from ever being in their zones at the same time (a
  turret over the back while a lift is up; an arm and an intake; a wrist and a low lift). Any number of
  rules between any parts with a position (Turret, Lift, Arm, Claw, Wrist, Positioner, Hood), or
  `Zone.when(words, condition)` for your own sensor. Zones in `Tunables.<rule>` (`<part>From/To`,
  `<part>Above`, `<part>Below`, optional `<part>Margin`), read once at INIT (not live, on purpose) and
  checked there (missing numbers, empty zones, zones outside or covering a part's range). Enforced every
  loop for every command (buttons, sticks, actions, autos, a following turret, shooting on the move):
  whoever is in its zone first keeps it, the other waits two margins outside its own (target kept); a
  turret takes the other way round if its range allows; both in: each may only move out. Measured
  position for motors, a time estimate for servos, an unhomed turret counts as anywhere. A held turret
  is never `isAimed()`. One Driver Station line per rule while it holds something. Guide:
  docs/guides/interlocks.md; four cookbook recipes.
- **Every kind of turret in the five files:** `Turret.servo(name)` (a position servo, `posA/angleA/posB/angleB`),
  `Turret.crServo(name).encoder(port, countsPerRev)` (a REV Through Bore on a motor port) or
  `.analogEncoder(port)` (an absolute encoder, `encoderOffset`), `continuous()` (a slip ring: no limits,
  the shortest way), `homeSwitch(name)` (a touch sensor or a magnetic switch as a Digital Device: homes at
  START, slowly, with a timeout and a Driver Station line, and sets its angle again each time it passes
  the switch; `homeAngle`, `homeDirection`, `homingPower`, `homingTimeout`), `startAngle` (no switch),
  `isHomed()`, `isHeld()`. TeleOp starts from the angle the last program ended at (`keepAngle`, 5 minutes,
  also a TeleOp started again); with nothing carried, TeleOp's INIT says to turn the turret to
  `startAngle` and INIT again. Ranges +/-90, +/-180, +/-190 tested. The low-level `launcher.Turret` gained
  power/encoder suppliers, a servo mode, continuous mode and a fence. New page: docs/guides/turret-setup.md
  (questions, the lines for each answer, four worked examples, how to find each number).
- **The V2 example robot** (`examples/.../v2bot`): a turret shooter (team 8938's turret v8.1GB: a
  magnetic home switch, +/-190 degrees, a servo hood), odometry, a piece count, and a Viper-Slide lift with
  a wrist and a claw, the lifter's steps as actions (grab, score in a FLOWER, stow) and the TurretLift
  interlock. Simulator tests.
- `Lift`, `Wrist` and `Claw` take `looks(...)`: a lift's `Shape.slide()...travelMm(mm)` (its counts per inch
  from `min`..`max`), a wrist's arm `on(lift)`, `Shape.claw()` `on(wrist)`.
- Simulator robot file: `touch.NAME = MOTOR, at=C, width=W` (a switch part way along, e.g. a turret's
  home switch), `analog.NAME = MOTOR, offsetDeg=D` (an absolute encoder), `motor.NAME = ..., drivenBy=CRSERVO`
  (an encoder turned by a CR servo).
- **Community testing:** a test list in `testing/` (50 tests: setup, driving, odometry, Pedro paths and
  `PathAt`, the INIT-menu start spot, aiming, every kind of turret, shot tables, speed trim, battery
  compensation, the hood, shooting on the move, game pieces, lights and the alliance at INIT, interlock
  rules and their stop distance, a two-motor lift, a servo's full range, optional parts, buttons, the
  simulator and its auto builder, the test kit, the docs). Each test says what the robot needs, which starter
  bots fit, safety, setup, numbered steps, a pass rule with numbers, what to write down, and what to do if
  your robot is different. `tools/check_tests.py` checks it (in CI) and writes `testing/catalogue.json`
  for crossbotics.com, where teams pick tests that fit their robot. GitHub issue forms: Test report, Docs
  feedback, Bug report (no blank issues). An optional AI triage workflow (`.github/workflows/triage.yml`,
  guide `.github/triage.md`; off without the `ANTHROPIC_API_KEY` secret) labels new issues, links test
  reports to their test, looks for duplicates and asks for missing facts; it never closes or runs code.
  `tools/make_labels.sh` makes the labels. How it works: [testing/README.md](testing/README.md).

- **Shooting on the move (optional, off by default until tuned on a real robot):** `Tunables.Aim.shootOnMove = true`
  with `flightSec` (+ optional `flightSecPerIn`, `maxLeadIn` 24) aims at a virtual goal (the goal minus
  the shooter's speed x the flight time) and brings an old camera picture forward to now (the robot's
  turn and move since; its age from the camera's timestamp, or `cameraLatencyMs`). The turret, whole-robot
  aim, `isAimed()` and the launcher's distance all use it. Works with a turret (camera on it or on the
  body, or odometry only) and with a fixed shooter; `shooterForwardIn, shooterLeftIn` and
  `cameraForwardIn, cameraLeftIn` say where they are from the robot's center. `Aim.movingShotMode()`
  (a button can switch it), `isMovingShot()`, `lead()`; the Driver Station says
  `Aim: moving shot: lead 12.3 deg, 18 in`. The math: `vision.MovingShot`. Lesson 9 section 14, a
  cookbook recipe.
- `PoseTracker.velocityX()`, `velocityY()`: which way the robot moves over the field (in/s);
  `useClock(...)` for tests.
- **A launcher hood** (`robot.Hood`): `Launcher.flywheel(...).hood(Hood.servo("hood"))` (or
  `Hood.motor("hood", motorId)`, a motor with an encoder). The shot tables get a third number,
  `{inches, rpm, hood}`, blended between rows like the speed, per table (two-number rows still work: the
  hood is then set by hand). The launcher waits for the hood before it feeds (a servo hood: a time
  estimate from `travelSec`; a motor hood: its encoder within `tolerance`). `Tunables.Hood`: `posA`, `posB`
  (the two hard stops, needed: every angle is kept between them), optional `angleA`, `angleB` (without
  them the hood works in servo positions or ticks, and the table holds positions), or a `calibration`
  table of {position, angle} rows for a linkage; `startAngle` (at START), `stepAngle`, `byHandPerSec`,
  `trimMax`; a motor: `kP`, `maxPower`, `tolerance`. Suggested operator stick: left stick Y, a hood trim
  while the table sets the angle (double-tap D-pad down clears it with the speed trim), else the angle by
  hand. `setAngle`, `goToStart`, `step`, `byHand`, `trimBy`, `setTrim`, `resetTrim`, `trim`, `angle` (now),
  `targetAngle`, `isAtTarget`, `followsTable`, `shotAngles(atA, atB)` (simulator). INIT stops on a row outside the hood's
  range or a table that mixes two- and three-number rows; a hood column with no hood is an INIT note.
- **Hood Finder** (`finders.HoodFinderOpMode`): the hood's two stops (servo nudge, or a motor moved by
  hand), the angles you measured (hold LB + D-pad), points for a calibration table; prints the
  `Tunables.Hood` lines. Examples: `turretbot/HoodFinder.java`, cookbook `HoodFinder.java`.
- `mechanism.AngleDevice`: anything that goes to an angle and says when it is there; `PositionServo`
  is one, and any one can be the plain launcher's hood. `launcher.Launcher.hoodOffset(a)`,
  `getHoodOffset()`, `hoodDeadband(a)`, `getTable()`; `ShotTable.hasHood()`.
- Shot Tuner: with a five-files hood, Y has HOOD (steps of 1/5 and 1/50 of its range), it starts from the
  table's hood at the distance, and the `Tunables.java` line has the hood column. `ShotPoints(hasHood, hoodDecimals)`.
- Simulator: `shoot.NAME = ..., hood=SERVO, hoodAt0=A, hoodAt1=B` (the shot angle follows the hood
  servo); `:sim:fromRobot` writes it from `Hood.shotAngles(...)`. `:sim:newRobot` puts a servo called
  "hood" on the launcher.
- The turret robot example has a hood (team 8938's turret: a Torque servo through 5.4:1, 0-25 deg),
  three-number shot tables, a Hood Finder, and lesson 9 a section on the hood; cookbook: "How do I add a
  hood to my launcher?" and "How do I find my hood's stops and angles?".

- Docs: a box in lesson 9, robot.md and launcher.md says battery compensation is OFF by default (not yet
  proven on a real robot), how to turn it on (`batteryCompensation = true`), and a 4-shot test to check it.

- **Every library button can move or be freed.** `Controls.java` (and `EasyTeleOp`) get
  `libraryButtons(LibraryButtons lib, Pad g1, Pad g2)`: `lib.pause(...)`, `resetForward`, `debug(key, with)`,
  `slow` (a trigger or a button), `slowToggle`, `fieldCentric`, `buttonMap`, `tuningMenu`, `setPose`,
  `switchAlliance(key, with)`, `allianceInInit(blue, red)`, `swapSticks(true)`; `null` frees a button.
  The defaults are unchanged. Clashes stop INIT with the button's name. New classes
  `teleop.LibraryButtons` and `teleop.Key` (a `Pad.Button` is a `Key`); `Pad.guide` (gamepad 2's GUIDE
  is free for teams); `DriverControls.swapSticks(boolean)`; `EasyTeleOp.driveSpeed()`, `showNote(text)`,
  `switchAlliance()`, `allianceChanged(now)`, `setPoseJob()`, `libraryKeys()`, `libraryJobs(...)`,
  `keyWords(job)`, `standardLibraryButtons()`. With the library's slow freed, `slow()` works with two drivers.
- **Set pose here:** on a robot with odometry, park on the reset spot, let go of the drive sticks and
  hold gamepad 1 START 1 s, in INIT (before the match) or during it: the pose becomes
  `Tunables.Odometry.resetX, resetY, resetHeading` (written for BLUE; RED mirrored like the start spot,
  unless `Tunables.Odometry.mirrorForRed = false`). Two buzzes and `Pose set: ...`; while driving or with
  whole-robot aim on: `Pose NOT set: stop first`. START + A/B (pairing a gamepad) never sets it. INIT
  shows the button, the spot and the mirroring used (`Reset spot for RED: ...`). From code or an
  action: `robot.resetPose()`, `robot.resetPose(x, y, heading)`. `PoseTracker.unsetPose()`.
- **Switch the alliance during TeleOp (optional, off by default):** `lib.switchAlliance(g1.start, g1.back)`
  in `libraryButtons` turns it on; then holding START, then BACK, 1.5 s switches. Both gamepads
  buzz twice, the screen says `Alliance now RED (was BLUE)`, and the camera's goal, the aim's goal point,
  `robot.alliance()` and `MatchMemory` (`changeAlliance(a)`) follow. The odometry pose follows too: on a
  mirrored field it is mirrored in place (x and heading flip); on a turned field (`mirrorForRed = false`,
  BIOBUZZ) it counts as not set, so the odometry aim is off until "set pose here" (the note says so).
  INIT's `Switch alliance` line says whether it is on.
- **INIT says when a library job has no button:** `No pause button` (warning), `No slow button`
  (warning, `Controls.java`), `No field-centric button` (a line).
- **Launcher speed trim that works with shot tables.** `robot.launcher.trimBy(+2)` makes every shot
  speed (the table's or `speedRpm`) 2% faster; `setTrim(percent)`, `resetTrim()`, `trim()`. Kept to
  +/- `Tunables.Launcher.trimMaxPercent` (15), the same for every table, 0 at every INIT, shown as
  `Speed trim: +3%  READY` (the launcher's first line). With speed from the distance, the operator's
  D-pad up/down trims by `trimStepPercent` (1%), held: one more step every 0.25 s (after 0.5 s);
  double-tap D-pad down = no trim (with a fixed speed: back to `speedRpm`). Never past the motor's top
  speed (`(motor limit)`, `atMotorLimit()`). Last time's trim is remembered until the robot app restarts
  and offered at INIT (`Trim last time: +3% (double-tap D-pad up after START to use it)`,
  `lastTrimOffered()`, `useLastTrim()`), never applied by itself. The Shot Tuner never uses it.
  `launcher.Launcher.speedScale(s)` / `getSpeedScale()` / `getShotRpm()` underneath.
- **Flywheel battery compensation.** `Flywheel.batteryCompensation(volts, nominalVolts)` scales the hub's
  F gain by nominalVolts / the battery (read every 0.25 s, the highest reading of the last second
  (`BATTERY_FILTER_SEC`) so a dip under load does not raise F, sent only on a 2% change, kept to x0.8..x1.3),
  so a low battery gets back to speed after a shot as fast as a full one; warns under 11.5 V. OFF by
  default in the robot in five files: `batteryCompensation = true` with `kF` turns it on
  (`Tunables.Launcher.nominalVolts`, default 12.8). Off until teams have tested it on real robots. The Flywheel Finder now records the battery voltage
  (`nominalVolts = 12.6` in its line) and runs step 2 with the compensation. `Hw.batteryVolts(hardwareMap)`,
  `Hw.batteryReader(hardwareMap)` (never waits: the hubs are asked on the library's helper thread; the
  launcher and the Flywheel Finder use it), `Devices.batteryVolts()`, `Devices.batteryReader()`,
  `Flywheel.getBatteryVolts()`, `getFScale()`, `hasBatteryCompensation()`, `noBatteryCompensation()`.
- **Shot Tuner: tune the way teams do.** At each distance shoot 3-5 per speed and mark each shot
  A = HIT or B = MISS; the screen shows `Hits at 2550: 3/4` and every speed tried there, and X saves the
  speed with the best hit ratio. The distance is averaged over half a second of fresh readings; each
  shot keeps the flywheel speed measured as it was fed (a "sagged" shot is flagged, and the saved
  `ShotTable` lines carry `// 4/5 in, measured 2531 RPM`); the speed starts from the table you already
  have at that distance; `Points: POLLEN 3, NECTAR 0  (4-6 per table)` says when you are done. Each
  shot keeps the speed, hood angle and distance it was fired with; with a hood each speed and hood
  angle is its own try (the winner is saved with its hood). Left stick click undoes the last HIT / MISS,
  right stick click drops the last unmarked shot (a dip with no piece); unmarked shots from a spot the
  robot left are dropped. `ShotPoints.Tally` (`mark(rpm, hoodDeg, ...)`, `unmark`, `best()`, `tries()`),
  `ShotPoints.Trials`, `ShotPoints.DistanceAverage`, `ShotPoints.save(..., measuredRpm, hits, shots)`,
  `saved()`, `size()`, `ShotTunerOpMode.sagLimitRpm(rpm)`.
- Aim safety checks: `Aim.odometryProblem()`, `Aim.disagreement()`, `Tunables.Aim.maxGoalDistance` (170)
  and `cameraOdometryAgree` (6); INIT shows the alliance and the `mirrorForRed` choice.
  `PoseTracker.isPoseSet()` and `setHeading(deg)`. `Tunables.Turret.outOfRangeHold` (10).
  `launcher.Turret.getTolerance()`, `degreesOutOfRange(deg)`. `Launcher.table(name)`, `speedRpm()`.
- `Launcher.tableFor(table, kinds...)`: game-piece kinds that share a shot table, so
  `.tableFrom(pieces.nextKind()).tableFor("nectar", "RED_NECTAR", "BLUE_NECTAR")` lets the next piece pick
  its table; "NONE" and "UNKNOWN" keep the table in use.

- **Start things along a path:** `PathAt` in a `follow` (or `driveTo`) step starts something once, at
  a place along the path, while the robot keeps driving: `PathAt.inchesLeft(12, ...)`,
  `PathAt.fraction(0.5, ...)`, `PathAt.inchesDone(...)`, `PathAt.part(2, ...)` (where part 2 of a
  `then` path starts) and `PathAt.near(x, y, withinIn, ...)`. Each takes a name and a command, or an
  action. If the path ends early, the report says which did not start (`STALLED, not fired: Spin up`).
  Mistakes (a fraction of 2, a part the path does not have) stop INIT. The Pedro example starts its
  intake halfway; lesson 8, the pedro module page and a cookbook recipe show it.
- `PathFollower`: `totalIn()`, `partNow()` and `parts(path)`, with defaults, so an add-on written
  before them still works. `PathJob`: `totalIn()`, `partNow()`. `AutoRoutine.followPath` and
  `driveTo` take a list of `PathEvent`s.
- **Game pieces: which piece is where, how many, which fires next.** `Pieces` (robot in five files):
  `Pieces.kinds("POLLEN", "RED_NECTAR", "BLUE_NECTAR").comingIn(sensor).readyToFire(sensor).max(4)
  .startsWith(4, "POLLEN")`. Each new piece the intake sensor sees counts one in (with its kind), each
  indexer feed one out; `count()`, `next()`, `isFull()`, `isEmpty()`, `nextIs(kind)`, `held()`, and hooks
  `nextKind()` (a `Supplier<String>`, e.g. for a shot table per kind), `whenFull()`, `whenEmpty()`,
  `whenNextIs(kind)` (conditions for LEDs, buzzes, waits); by hand `pieceIn(kind)`, `pieceOut()`, `clear()`,
  `set(kinds...)`; the sensors: `comingInSensor()`, `readyToFireSensor()`. `PieceSensor.color(...)` (REV Color Sensor V3:
  color + distance), `PieceSensor.distance(...)` (REV 2m Distance Sensor: tells sizes apart, not
  colors), `PieceSensor.camera(...)` (a second webcam with the SDK's PredominantColorProcessor); also
  usable alone. Their numbers (each kind's hue or mm, `nearMm`, tolerances, `steadyMs`) in Tunables.
- **Piece Tuner** (`PieceTunerOpMode`): each piece sensor's live readings; measures each kind and EMPTY
  and writes the Tunables lines to copy.
- `Intake.stopsWhen(condition)`: never runs in while it is true (e.g. full), pushing out still works.
  `Indexer.onFeed(runnable)`: your code runs at each feed.
- Simulator: pretend piece sensors, `color.NAME = at=ready|intake` and `distance.NAME = at=..., acrossMm=150`;
  `:sim:fromRobot` writes them, `:sim:newRobot` turns a REV Color Sensor V3 or 2m Distance Sensor in the
  configuration into a `PieceSensor` line. Cookbook: a "Game pieces" section.
- **Aiming helpers** (so the drivers can focus on driving and firing), in the robot in five files;
  [robot.md: Aim](docs/reference/parts/aim.md), [lesson 9](docs/add-to-robot/05-launcher.md)
  sections 8-11, and four cookbook recipes ("Aiming and shooting"):
  - **The odometry as a backup for the camera:** with an `odometry(...)` line and the goal's place in
    the new `Tunables.Aim` (`goalX`, `goalY`, in `driveTo`'s numbers; `mirrorForRed` like autonomous),
    a turret that `follows(camera)` and a launcher's `speedFromDistance(camera)` use the odometry's
    direction and distance while the camera does not see the goal. The Driver Station says which
    (`following: camera` / `odometry`). No camera: `Turret.followsOdometry()`,
    `Launcher.speedFromOdometry()`. `robot.aim()` gives the goal (`goal()`, `source()`,
    `fromOdometry()`); `TargetObservation.ODOMETRY` marks a goal worked out from the odometry.
  - **Whole-robot aim** (no turret): `g1.rb.toggle(robot.aimMode())` in `Controls.java`. While on, the
    robot turns to face the goal and the driver keeps forward and sideways; the turn stick still wins.
    Numbers in `Tunables.Aim` (`turnKp`, `turnKd`, `maxTurnPower`, `minTurnPower`, `toleranceDeg`,
    `cameraOffset`). `DriverControls.turnAssist(...)` is the hook under it.
  - **The aim buzz:** `g2.rumbleWhenAimed();` buzzes while the aim (a following turret, or whole-robot
    aim) is within `Tunables.Aim.rumbleDeg`, the closer the stronger (last season's on-target buzz).
  - **One shot table per game piece:** every `speedByDistance...` table in `Tunables.Launcher` is a
    table named by the rest of its name (`speedByDistancePollen` = "pollen"). Switch with
    `robot.launcher.useTable("nectar")` (a button, an action, an autonomous), `nextTable()` (the
    launcher's new suggested button, operator D-pad right, with two or more tables), or let code choose:
    `tableFrom(() -> name)` (ready for a game-piece sensor). `startTable(name)` picks the first. The
    Driver Station shows the table and where the distance came from. A wrong name warns, never stops.
  - **Shot Tuner:** tunes one table at a time (Y to `TABLE`, then the D-pad) and prints each table's
    line for `Tunables.java`; takes the distance from the odometry when the camera does not see the
    goal (the robot starts at `startSpotIn()`); says the next step on screen and to copy the lines into
    `Tunables.java`.
- Examples: `turretbot` has a POLLEN and a NECTAR table and buzzes gamepad 2 when on target;
  `flywheelbot` has a webcam and whole-robot aim on G1 RB.
- **Lights:** a colored light the drivers can see, in the five files. `lights = add(Lights.gobilda("light"))`
  (goBILDA RGB Indicator Light 3118-0808-0002, on a servo port) or `Lights.blinkin("blinkin")` (REV Blinkin
  LED Driver REV-11-1105 and its LED strip). Rules in `Controls.java`, the first true one wins:
  `robot.lights.show(LightColor.GREEN).when(robot.launcher::isReady)`, `.blinking()`, `.whenStarts(...)`
  (a 0.5 s flash each time something starts), `.inLastSeconds(20)`, `otherwise(color)`, and `flash(color)`
  from a button or an action. Eight colors (`LightColor`), mapped per light from the sellers' tables.
  Blinking stops at 5 times a second (FTC R202 J). Never waits. The simulator shows the light's color
  (`light.NAME = gobilda` / `blinkin` in the robot file; `:sim:fromRobot`, `:sim:fromConfig` and
  `:sim:newRobot` write it). Cookbook recipes, a Lights section in docs/modules/robot.md, and the turret
  example robot uses one.
- `Lights`: `show(color).whenCountGoesUp(count)` flashes each time a number goes up:
  `() -> robot.launcher.part().getShotsFired()` gives one flash per piece really fired (`fire(3)`: three).
  The cookbook, lesson 9 and the turret example use it instead of `whenStarts(robot.launcher::isShooting)`.

- **The alliance on the light at INIT** (on by default on every robot with `Lights`): before START the
  light is solid RED or BLUE for the alliance picked, and blinks white once a second until one is picked;
  a 1 s flash of the alliance at START (TeleOp after autonomous: the one it got) and when the alliance is
  switched in TeleOp. Then the rules. Off: `allianceAtInit = false` in the light's Tunables section, or
  `lights.allianceAtInit(false)`; other colors: `allianceColors(blue, red)`; a Blinkin pattern of your own
  for a color: `blinkinPattern(color, pattern)`. The game manual has no rule against an alliance-colored
  light (R202 F/J, R401, R402 checked): the old "not with a light" advice is gone. Cookbook recipe,
  robot.md "The alliance at INIT", lesson 9 section 13.
- Simulator: a camera can ride a turret, arm or slide: `on=turret` on its `camera.`/`limelight.` line
  (measured with the turret at 0). `:sim:fromRobot` writes it when a turret `follows(camera)` (camera on
  the turret), and puts the default flywheel shape on the turret too, so the shots go where it points.
- Simulator: TeleOp stops at the end of its 2:00, like the real Driver Station with its TeleOp timer on (a
  "2:00 TeleOp timer" box turns it off; the clock counts down; scenarios: `set teletimer off`).
- TeleOp: holding "set pose here" on a robot without odometry shows a short note ("needs odometry")
  instead of doing nothing.
- The Launcher line says what it waits for: `Launcher : WAITING_READY  left 1  waits for: turret aimed`
  (it was only on the debug lines).

### Changed

- **The auto builder cannot make a strafe for a tank drive** (before, it only warned). No Strafe button, a
  drive's direction is forward or back only, a tap on the map adds a turn and a drive, and a dragged end
  stays on the robot's front line. A strafe already in the steps when the Robot code has a tank drive (a
  mecanum plan, the lesson's example, a saved plan) becomes a turn, the drive and a turn back, listed in a
  box above the steps. The Built Auto refuses a strafe on a tank robot at INIT ("a strafe ..., not possible
  on a tank drive") and runs nothing. The shared `stepscore.js` has the rules for both builders
  (`tankSteps`, `stepsToPoint`, `dragMove`), and `fromJava(src, { drive: 'tank' })` turns pasted strafes into
  a turn and a drive and lists them; `moveWithTurn` in pasted code is now listed as left out, never skipped
  silently. docs/guides/simulator.md, "The auto builder".

**Names changed before release (new in this version, so only code written from `main` needs it):**
- Hood: `angle()` is now where the hood IS (measured, or the servo's time estimate, like `Turret.angle()`);
  where it is going is `targetAngle()`; `currentAngle()` is gone; `isArrived()` is `isAtTarget()`;
  `Tunables.Hood.homeAngle` is `startAngle` (INIT says "did you mean startAngle") and `home()` is
  `goToStart()`, `homeAngle()` is `startAngle()`. **What to do:** rename them in your code and Tunables.
- Launcher speed trim: `trimPercent(x)` is `trimBy(x)` and `speedTrim()` is `trim()`, the same names as the
  hood's trim. **What to do:** rename them.
- Pieces: `added(kind)` is `pieceIn(kind)`, `removed()` is `pieceOut()`, `intakeSensor()` is
  `comingInSensor()`, `readySensor()` is `readyToFireSensor()` (like `comingIn(...)`, `readyToFire(...)`).
- Intake: one question, `isPushingOut()`, now also true while `reverse()` is held; `isRunningOut()` is
  gone. **What to do:** use `isPushingOut()`.
- `mirrorForRed` is one setting for the whole robot (autonomous routes and start spot, the aim's goal
  point, TeleOp's reset spot): `Tunables.Aim.mirrorForRed`, else `Tunables.Odometry.mirrorForRed`, else
  your autonomous's `mirrorForRed()` (a TeleOp uses the last autonomous's), else true.
  `RobotDefinition.mirrorForRed()`. INIT shows where the choice comes from and warns when two places
  differ. An `Auto` without its own `mirrorForRed()` now reads the robot's setting. **What to do:** on a
  turned field (BIOBUZZ) write `mirrorForRed = false` once, in `Tunables.Aim` (the turret example does).

**Safety (from the outside review):**
- The interlock rules look before any START command is sent (a hood going to its `startAngle`, a turret
  homing, an `atStart` action): a START command into a zone the other part is in waits at the fence.
- A part whose position is not known (a turret before homing, a servo hood never sent anywhere) does not
  move at all while the other part of a rule is in its zone: a turret waits to home while the lift is up
  (`TurretLift : Turret waits (not homed yet): Lift is above 620 counts; move Lift out of its zone
  first`), and homes once the lift is out (its homing time limit waits too).
- A target on the far side of a zone (the way there crosses it) asks for the zone like a target inside it
  (before, the part waited below the zone for ever).
- A servo hood's first move, and a `PositionServo`'s, counts as "anywhere in its range" until the whole
  move's time is over, also after a new target in the middle of it.
- A motor hood keeps to the interlock's power caps (it brakes before its fence) and holds where it is when
  the action moving it is canceled; the launcher's `stop()` stops a motor hood too.
- `AutoDrive.move()` (and `moveWithTurn` without a final turn) brakes at the distance and waits until the
  robot has stopped rolling, at most 0.3 s (mechanisms keep updating, STOP still works).
- `driveTo`: the stuck check counts at most 0.1 s per loop, so one very slow loop is not "stuck" (the
  time limit is unchanged); the smallest powers near the point are wheel powers, so it no longer ends
  STALLED a little short at the practice power limit (`practiceMaxPower` 0.4).

**INIT and the Driver Station:**
- `Launcher: battery compensation on, nominalVolts not written: assuming 12.8 V (the Flywheel Finder shows
  yours; batteryCompensation = false turns it off)`, shown only when you turned compensation on.
- INIT notes for numbers that were used differently from what is written: `kP`/`kI`/`kD` without `kF`
  (not used), `trimMaxPercent` over 50 (50 is used), `goalX` without `goalY` (no goal point), `resetX`
  without `resetY` (no reset spot), and a number outside its allowed range (`Tunables.Claw.open = 1.2 is
  outside its allowed range 0 to 1: 1 is used`; it is no longer listed as a "tuned value to copy").
  `Tunables.Aim.cameraOffset` on a robot with a turret: INIT says the turret reads its own.
- A turret with no `startAngle` whose range does not include 0 (min 10, max 170) no longer stops INIT: it
  counts from the middle of its range, with a note. A `startAngle` written outside the range still stops.
- A servo turret no longer reads `kP`, `kI`, `kD`, `maxPower`, `slowZone`, `slowZonePower` (no menu
  entries, no notes).
- The carried turret angle's INIT line says what to do if the turret was moved by hand: turn it to
  `startAngle`, stop the OpMode in INIT and INIT again (an INIT stopped before START forgets the carried angle).
- A job in Controls.java on a button a part suggested: INIT says the part's job has no button
  (`Launcher fire one; hold: keep firing: no button (G2 RB is your "score high" in Controls.java)`).
- While paused, field-centric on/off and slow on/off wait too (G1 Y toggled field-centric while paused).
- An action that fires says how many: `Fire all: done (0 fired)` (also in the autonomous report).
- `Odometry not checked (Tunables.Odometry.checked = false): driveTo and path steps ...` at an autonomous's INIT.
- After the alliance is switched in TeleOp on a turned field: "the pose is not set for RED (the alliance
  was switched)", not "the pose was never set".
- The button map no longer doubles a gesture's words (`held 1 s: piece count = 0`).
- The hood stick (and `step`) moves the hood itself while the table does not set the angle (no goal seen
  yet); before, it changed a trim you could not see.
- The INIT stop for an unknown Tunables field adds "A number for your own code belongs in your own
  section (e.g. Tunables.Auto)".

**Changed since v0.16 and not listed before:**
- A launcher with `speedFromDistance`: operator D-pad up/down are the speed trim (they were free), D-pad
  right is "next shot table" with two or more tables, and a fixed speed's tap fires at the release.
- INIT stops on `nominalVolts` outside 9 to 14 V, and on a `speedByDistance` row with more than 3 numbers
  (it was ignored).
- Every `speedByDistance...` field is a shot table: a leftover copy becomes a table ("old", "2") and adds
  D-pad right. **What to do:** delete old copies.
- New Driver Station lines: `Speed trim`, `Shot table` / `Shot distance`, "waits for:" on the Launcher line,
  `Turret : 12 deg following: camera`. Scenarios that check exact launcher text may need the new words.
- Turret: INIT stops when `max` is not more than `min`; a motor turret without a switch shows "no angle
  from a program before ..." in TeleOp; `gearRatio(x)` with x 0 or less throws.
- New INIT lines on every Controls.java robot: the alliance switch, the set-pose button and spot, RED
  mirroring, "no field-centric button".
- Mecanum with odometry and no IMU: G1 Y is field-centric (a team job on `g1.y` now stops INIT).
- Simulator: TeleOp stops at 2:00 by default (`set teletimer off` in a scenario for longer runs).
- Robot file: a `touch.X` line naming a missing motor stops with a message.
- A non-number field (boolean, String) inside a Lift or Claw section stops INIT (it is not a named position).

- `Auto.newRobot()` is `protected` (it was private): the simulator's Built Auto gives its own robot. Teams never
  need it.

- **Simulator: smooth motion.** The page now gets where everything is 50 times a second on one stream
  (`GET /stream`, server-sent events; was: asking `/state` 10 times a second) with the simulator's own
  clock, and draws between two updates, so the robot and the balls glide instead of jumping (a falling
  ball now moves in every frame, not one in seven). The OpMode list is sent only when it changes
  (`GET /opmodes`), so each update is about 11 KB instead of 16. Gamepad updates reuse their connection
  (keep-alive) and get a short `200 ok` instead of `204` (no more "canceled" requests in the browser's
  network panel). The camera picture is redrawn 15 times a second at a smaller size instead of doubling
  every frame's work. A camera on a turret now moves with the turret in the 3D view. `/state` keeps
  every field it had (plus `t`, `epoch`, `pieceTypes`, `arcs`, each camera's `sight`, `fast`).
- **INIT now stops on a Tunables field that no part reads, in every part's section** (before: only a
  Lift, Arm, Claw, Wrist or Positioner name that looked like a setting). A typo like `inPowr` in
  `Tunables.Intake`, `goalx` in `Tunables.Aim` or `nominalVolt` in `Tunables.Launcher` used to be quietly
  ignored (the part used its default). Now: `Tunables.Intake.inPowr is not a setting of Intake (did you
  mean inPower?): the robot would quietly ignore it. Fix the name (capitals count) or delete the line.
  Known: inPower, outPower`. It checks Drive, Odometry, Aim, Buttons, every part and every interlock
  rule; named positions, piece kinds, `speedByDistance...` tables and a rule's `<part>From`... still pass.
  **If your robot stops at INIT after updating:** fix the field it names, or delete it (a number for your
  own code belongs in your own section, like `Tunables.Auto`, which is never checked). The lists live in
  `robot/TunableFields.java`; `tools/check_tunables.py` checks them against the code.
- **Servo degrees in the parts catalog and the simulator** now match what the hub really sends: positions
  0 to 1 turn a catalog servo over the SDK's 600-2400 us, so a goBILDA 2000 servo turns 270 degrees in
  the simulator (was 300), a REV Smart Robot Servo 243 (was 270), an Axon MK2 324 (was 360), unless the
  code uses `.fullRange()`. Simulated servo speeds in positions per second change to match, and so does
  an arm shape's default angle at position 1. On the real robot nothing changes. Measured numbers
  (positions, `posA`/`posB`, `angleA`/`angleB`, calibration tables, a shape's two `angle(...)`s) are
  not affected. A team parts file without `pulseMinUs`/`pulseMaxUs` keeps its `rangeDeg` as before.
- **v2bot example: its interlock is now turret and wrist** (`keepApart("TurretClaw", turret.zone(),
  wrist.zone())`, `Tunables.TurretClaw`: turret 147 to 217 degrees with a 12 degree margin, wrist 0 to 47 degrees as servo
  positions 0 to 0.274). Team 8938's pincer model (2026-10-22) found the claw within 2 mm of the
  v8.1GB turret only while the wrist is between 3 and 44.5 degrees, at any lift height, so the lift needs
  no zone. The wrist's positions now use 270 degrees over 0 to 1 (the hub's normal range; the wrist needs
  only 145). Its actions: Grab turns the turret forward first (the wrist goes to pick-up inside its zone)
  and follows again after; Score no longer turns the turret. The interlocks guide's turret and lift
  example stays as a general example.
- **Simulator: a HIVE takes 0.5 s to tip** (the rules file's `tipSeconds`, an estimate): its CELLs turn on a
  moving body, carrying their pieces and pushing what they meet, instead of jumping; it counts as tipped
  when the turn ends (10.5.1). `SimPiecesTest.aPieceDroppedIntoAFlowerScores` now checks the piece stays in
  the FLOWER (it used to be taken off).
- An autonomous's `steps(...)` is read in INIT again each time the drivers change a menu line (it was
  read once in INIT and once after START). No step runs in INIT, as before. Before, a `start(...)`
  inside an `onlyIf` was used whatever the choice (the last one written won).
- docs/contributing.md: each release also gets a GitHub release (so "Watch > Releases" sends an email).
- Dead-wheel odometry now gives `speedInPerSec()` and `turnDegPerSec()` (worked out from how far the
  robot moved between loops, smoothed); they were always 0.
- `launcher.Launcher.setDistance` moves the hood only when the table has hood angles (a table made with
  `add(distance, rpm)` used to send the hood to 0), and only for a change over `hoodDeadband` (0.25), so
  a jittery camera distance no longer keeps the hood "moving". `hood(...)` takes any `AngleDevice` and
  `getHood()` returns one (was `PositionServo`).
- `ShotPoints.Tally.summary()` and the Shot Tuner's marks show the hood as
  "2550 @ hood 10" (any scale, not only degrees); tries are told apart to 0.001 (was 0.1).
- `Launcher.resetTrim()` (double-tap D-pad down) also clears the hood trim.
- **Pause acts at the press of BACK** (it was at the release, because BACK also has "hold: reset
  forward"): a panicking driver holding BACK gets the stop at once. Held 1 s it also resets "forward"
  (field-centric) and stays paused; a tap goes on (going on is always at the release, so holding BACK
  never starts the robot). `EasyTeleOp.pauseState()` (Controls.java gives it) turns this on.
- **START + BACK: press START first.** A pair with the pause button in it (the debug lines; the alliance
  switch when it is on) now forms only when the other button (START) went down first, or in the same
  loop. BACK pressed first is always a plain pause (held 1 s it still resets "forward"); START joining
  later does nothing that press (no debug lines, no switch, no "set pose"). Before, BACK first paused
  the robot and START joining took the pause back, so the robot stopped for the gap (often 0.1-0.3 s)
  and drove on. The button map says `START: then BACK: debug lines` and `BACK: after START: ...`;
  INIT says `hold START, then BACK, 1.5 s to switch`. Other pairs work in either order, as before.
- A pair's quick job (BACK + START: debug lines) always runs when the buttons are let go.
- The examples' `Tunables.Odometry` say `mirrorForRed = false` (BIOBUZZ's turned field); the whole-robot
  aim recipe holds to aim (`g1.rb.hold(robot.aimMode()::on, robot.aimMode()::off)`), with the toggle second.

- With the alliance switch on START + BACK, the debug lines toggle when the pair is let go (not at the
  press). GUIDE is on the button map (`G1 GUIDE: button map; hold 1 s: tuning menu [library]`), and the
  BACK and START lines list every library job on them.
- `Aim odometry: the pose was never set` now says how to set it with the button.
- The launcher's operator D-pad: a tap is one step (fixed speed: `stepRpm` up or down; speed from a table:
  the speed trim), held it repeats 4 times a second, and a double-tap of D-pad down goes back (trim 0, or
  `speedRpm`). A tap runs when the button is let go (it may still become a hold or a double-tap).
- `PedroFollower.remainingIn()` is now the distance left along the WHOLE path (all its parts), measured
  from the robot's closest point on the path. It was Pedro's distance for the part it steers along now,
  which Pedro may switch well before the join. The Driver Station's `Path: 18 in to go` uses it too.
- `Lights` never changes color twice within 0.1 s (`Lights.MIN_CHANGE_SEC`), across rules, flashes and
  blinking, so a rule that flips every loop or flash after flash stays at 5 on-offs a second at most
  (FTC R202 J). `blinking(n)` takes any number above 0, at most 5 (its message said 0.5 to 5).
- Docs: `PathAt` examples use parts the example robots have (`"Spin up", robot.launcher::spinUp`), not
  `Actions.spinUp(robot)`, which no example defines; `fraction` is of the WHOLE path; lesson 8 shows a
  time limit with `PathAt`. Lights docs: the `LightColor` import, a whole-robot aim rule, and R402 as advice
  (the alliance color goes on the ROBOT SIGNS).
- Game pieces: a feed counts its piece out once it has gone (the ready sensor sees it leave, or the
  feed ends without a jam), not when it starts; `next()` names the piece after the one being fed.
  `Indexer.isFeeding()`. While the intake pushes out, pieces leaving past the intake sensor count out
  and nothing counts in. Two touching pieces of the same kind count as two when the distance dips
  between them (`gapMm`, default 8). Pieces suggests a button: hold G2's left stick button 1 s = count
  0. `Intake.inAnyway()`, `heldBackSec()`; `isPushingOut()` is also true while `reverse()` is held; with `stopsWhen`, holding the in-button
  (RT) 1 s runs in anyway, and the Driver Station warns after 2 s held back. `PieceSensor.isWorking()`,
  `arrivals()`, `readings()`. Docs: the drivers, not the count, are responsible for G407.
- Shot Tuner buttons: A = HIT, B = MISS, X = save (the best speed here), hold BACK 1 s = delete the point
  here (was A = save, X = delete, B = stop shooting: let go of RT, or LB, to stop). `startRpm()` now
  defaults to automatic (the table's speed at the distance, else `speedRpm`, else 3000).
- `robot.aimMode()` on a robot whose turret follows the goal stops at INIT: turret-following and
  whole-robot aim are separate modes (both chased the same error and swung back and forth).
- TeleOp's "hold BACK: forward = away from you now" changes only the odometry's heading
  (`setHeading`), so it does not count as setting the pose.

- The example and cookbook lights keep away from red and blue (purple = following the goal / intake on,
  orange = following off / pushing out), so no rule looks like the alliance. The turret robot's
  "following" was BLUE, which looked like the BLUE alliance on a RED robot.
- A Tunables number that is not written: the INIT note now says `not written: library defaults used
  (fine)` instead of `missing`. The turret, cookbook, goBILDA and flywheel examples' Tunables now have the
  optional `slowZone`, `slowZonePower`, `outOfRangeHold` (Turret) and `shotIntervalSec` (Launcher) lines.
- `:sim:fromRobot` writes a camera tilted 30 degrees up (was 20): BIOBUZZ's tags are up to 50 in high on
  a raised CELL, and BLUE's goal starts there.
- "next shot table (...)" in the help and the Shot Tuner's table list are in capitals, like the Driver
  Station's `Shot table: POLLEN`.
- Simulator: the pose line says it is in the field frame (seen from the red wall), and the start-spot line
  says it is the alliance's own frame (as `s.start` takes it).
- **goBILDA starter bot's autonomous** (`goBILDA Bot Launch and Back Up`) has a start spot: its back
  against our wall, left of center (`-56, -63, 0`; the simulator puts it there), and its last step is
  `Away from the wall` (forward), not `Back up` (backward from the goal). **What to do:** a scenario or
  a note that says `Back up` needs the new step name; put the robot with its back to your wall.
- Cookbook, several autos: the recipes are whole files with their `package` and `import` lines
  (`cookbook/autos/`: `Routes.java`, `NearPreloadPark.java`, `NearCycle.java`, `ChooseInInit.java`,
  `LeaveTheStart.java`), so the simulator lists them too. The FAR start drives off the wall first
  (`Tunables.Auto.offWallInches`): sliding along the wall it drove into the FLOWER. The cycle and the park
  go backward (the old park drove toward the HIVE frame). The autos guide's scenario checks `expect bumped none`
  and `expect robot x`, `y`.
- Cookbook: the optional part's action is `Actions.deployIntake` (shown); every Tunables recipe that adds
  to a section you already have (shoot on the move, shot tables, speed trim, the hood's table) shows only
  the lines, and says which section; shoot on the move is `false` until tuned; one shot table per piece
  says which table starts (`main`, else the first by name) and the next-piece recipe is tested; the
  "two buzzes for a NECTAR" recipe watches both colors; light flashes are short enough to count two
  quick shots, and an action's "done" flash is not the color of the rule under it. New recipes: switch
  the alliance in TeleOp, a servo turret, aim with the odometry only, venue lighting
  (`autoPipelines`), a Blinkin pattern, a shorter start delay (`maxStartDelaySec()`), one number per
  alliance (`alliance().pick`), last match's trim from a button (`useLastTrim`), the pose action, the
  deploy action. The Hood Finder recipe shows its imports.

### Fixed

- **A servo turret now moves before its first target.** Its angle was unknown (NaN) until a command, so the
  stick did nothing, the Driver Station showed "NaN deg", and an interlock rule counted it as "in its zone"
  and held the other part for ever. Now it is sent to `startAngle` at START (the middle of its range when
  there is none; in TeleOp after autonomous, where autonomous left it), the stick starts from there, and
  `startAngle` is checked against its range.
- **An interlock held by a part whose position is unknown says so:** `TurretLift : Lift held at 110 counts:
  Turret angle unknown (not homed yet)` (also when that part only counts as in its zone because it is unknown).
- **Pause stops every part, also the team's own:** a `Subsystem` added with `robot.all().add(...)` was not
  stopped at pause (and not updated), so a power it sent stayed on (a second lift motor at 0.06 power while
  paused). Pause now calls `stop()` on everything in `all()` that is not the library's.
- **The turret shows one line:** the module's line with `AIMED` only when it is aimed (while following: at a
  goal seen now); before, a second line from the turret inside said "0.0 deg AIMED" with no goal.
- A servo part with no command yet shows `not sent yet`, not `-` (that means a part not on the robot).
- COMPETITION's "part is OFF" warning is at the very top of INIT, above every other warning.
- The simulator's "Start spot ... overlaps" message shows the team's own numbers from `start(...)`, not
  the turned field frame's.
- Docs: the stop-distance wording is the same in robot.md, interlocks.md and tunables.md; robot.md's Steps
  table shows `waitSeconds(label, seconds)` (an Action's has no label); FTC Dashboard is banned at events
  (R704.D); docs/guides/use-only-what-you-need.md no longer suggests overriding ControlMap's `everyLoop`.
- **Simulator: the tuning menu saves.** `SettingsFile` always wrote `/sdcard/FIRST/ftc-helper` (no such
  folder on a laptop: "SAVE FAILED.", and the profile and tuned values were lost at each restart). It now uses
  the same data folder as the finder results (`SettingsFile.folder()`, the `ftchelper.dataDir` setting the
  simulator sets; `/sdcard/FIRST/ftc-helper` on a robot).
- **Simulator: `:sim:scenario` with several files** started each file with the last one's match memory (its
  autonomous report, "Forward : from autonomous", the alliance). Each file now starts a fresh match.
- **Simulator: `:sim:fromRobot`** writes an intake's `holds=` from `Pieces.max(n)` when the intake does not
  say (it wrote the guess 3), replaces a size guess it wrote before (`robot.lengthIn = 18`) once the code gives
  `chassisMm(...)` (a measured line is kept), and puts new parts after its last line instead of adding another
  "added from Robot.java" block each run.
- **Simulator: game pieces.** The preload is never more than the intake holds (`holds=3` started with 4), and
  an intake running out (`spitOut`, reversed) pushes the held pieces back onto the field, newest first.
- **Simulator: the Pinpoint works its pose out like the real one**: from its pods as wired (`odometry.reversed`)
  and the directions and offsets the code gives it. A pod wired backward that Robot.java does not reverse now
  counts the robot's forward move backward (the Odometry Tuner's "counted BACKWARD"), and wrong offsets move
  the pose in a spin. Before, the pose ignored both.
- **Simulator: a short stop is a stop.** `setPower(0)` then a new power before the next physics step was no
  stop at all (the next move kept the old speed and the hub's old speed-control state). The motor now brakes
  (or coasts) for as long as it was stopped, and the speed control starts again from nothing.
- **Simulator: START right after INIT starts from the INIT spot**: the start spot is put in place before START
  is taken (it was done by the physics thread a moment later, so a quick START could start from the old spot).
- **Auto builder: an action is checked before anything is called.** A plan naming a command where an action
  goes (`robot.intake.in()`) ran it during INIT before saying it was not an Action. Now every name in the plan
  is found and type-checked first (an action must give an `Action`), and nothing runs if one is wrong.
- **Auto builder (simulator):** the command and action suggestions, a new step's first guess and "TeleOp next"
  come from the chosen Robot class (its parts, named positions, Actions and TeleOp; `GET /auto` lists them),
  not lesson 6's claw and `Actions.scoreHigh`; a new plan has no steps; an action's time limit starts at 10 s
  (5 s was too short for an 8 s "fire all"). "+ Drive" and the other buttons add at the end ("add after the
  selected step" to insert). Run resets the field and the preload and clears the last run's results. "With the
  end from the last run" works only after a run where every step was done (not STALLED), and says why when it
  is off. The Pedro "Copy the Java" has the imports it needs (`PedroPath`, `PathAt`). The steps scenario checks
  every step by its number in the report (`expect step 3 done`: actions and repeated names too), skips the end
  checks with a comment for a plan that leaves the field, and says it was made by the simulator's builder. The
  default Pedro note fits one line (44 characters). The Java has no `preselectTeleOp` guess when no TeleOp is
  known.
- **Simulator page:** choosing "Keyboard" for a gamepad lets go of the list, so the keys drive at once. The
  OpMode list starts on the OpMode running now (after a reload) or the TeleOp whose Robot class fits the robot
  file, not the first name. A TeleOp in INIT before the alliance is chosen stands on BLUE's spot and the view
  looks from the blue wall, as the TeleOp says ("Alliance : BLUE until you choose"); it was on RED's spot with
  the red view. The plain robot box is gray (it was blue for both alliances; red still means a bump). The
  score bar says it can be clicked, the Layers menu links to the guide, and a launcher that throws over the
  robot's back shows "shoots backward, 33 deg up" (not "147 deg up").
- **Hood Finder:** an angle is used for one place only (stop B no longer gets stop A's angle when none was
  measured there); an angle at only one stop is not written (the screen says which stop needs one); the
  screen shows posA/posB OR a calibration table, never both (both stop INIT), and the table needs both stops'
  angles; a table whose angles do not keep going one way is not shown (INIT would stop) and the screen says
  so; undo says what it removed (no stale "Point 2").
- **Odometry Tuner:** the Spin test needs 3 turns, as it says (it took 1); the Loop test needs the robot to
  have gone at least 24 in from the mark (standing still passed).
- **Motor Finder:** a position saved outside the two ends gets a warning; the help and guide say the power goes
  off at the ends and the mechanism coasts a little past (not "stops at them").
- **Shot Tuner:** X with shots not marked yet asks to mark them; with none marked it warns and saves the speed
  now only on a second X within 3 s; "Moved more than 4 in" (it said "Moved 4 in" after 6.7 in); a hood angle
  shows 1 decimal in the marks and "Tried here" (22.7, not 22.674).
- **Drive Tuner:** once the Drive (and on a mecanum the Strafe) test measures 48 within 0.5 in it shows
  `Tunables.Drive: calibrated = true`; the screen keeps updating while a test drives (it froze).
- **Hardware Check:** GUIDE (or hold START 1 s) opens a help page like the finders' (motors stop while open).
- **Aim Tuner:** whole-robot aim also shows `Tunables.Aim: cameraOffset = ...`; the guide says it (and the
  Characterizer) is set up with `robotConfig()` (`new Robot().robotConfig()` for the robot in five files).
- **Lesson 8 / simulator:** Pedro's tuning library (`com.pedropathing:tuning`) is added to the simulator's
  build by itself when `build.dependencies.gradle` (or `TeamCode/build.gradle`) has it, so `:sim:run` builds a
  TeamCode with Pedro's tuner files.
- **Scenarios:** `expect light NAME = COLOR` reads what a light shows (`expect servo` on a light says so), and
  `expect step N done` reads the autonomous report.

- **Interlock rules: a fast part no longer coasts into its zone when loops are slow.** A held part waited
  a fixed two margins from its zone, so how far it coasted past depended on the loop time: the v2bot's
  turret (about 680 degrees a second) needed `turretMargin = 12`, and in a busy test run it still ended
  inside its zone ("both in their zones"). Now the rule measures each motor part's speed every loop (its
  encoder) and works out its **stop distance**: speed x (2 x the slowest of the last 25 loops + half of
  the new optional `<part>StopSec`, default 0.15 s). A part kept out may only use the power that lets it
  stop in time (it slows down near its waiting point, and brakes when it must), and a part that could not
  stop before its zone any more counts as in it (the other part waits). Top speeds come from the motor
  (`Turret.motor`, `Arm.motor`, `Lift.slide(...).part(...)`) or the fastest measured. The margin is now
  extra safety, not room to coast: the v2bot uses the default (3 degrees) and waits at -137, 6 degrees
  outside its zone, also with the computer under full load; the cookbook shows `liftStopSec` instead of `liftMargin = 80`.
  New for the building blocks: `PositionMotor.fence(lo, hi, upPower, downPower)` and
  `Turret.fence(lo, hi, upPower, downPower)` (launcher). Who yields is unchanged. Tests: slow uneven
  loops (60 to 120 ms) with heavy pretend motors never end in the zone; the v2bot simulator test waits on
  conditions with generous time limits and checks the zone at every look.
- Docs: `docs/modules/robot.md` said only a Lift or Arm has numbers INIT requires; also a Hood's
  `posA`/`posB`, a servo Turret's `posA`/`angleA`/`posB`/`angleB`, a Turret's `homeAngle` with a home
  switch, and an interlock rule's zones. Its tuning-menu table missed Aim, Buttons, Hood, PieceSensor,
  Lights and most Turret fields: replaced by the reference's Live column. The Camera section said its
  numbers could be changed in the tuning menu (they cannot); Camera and PieceSensor said an untouched
  `Tunables.java` value wins at the next INIT (a value saved on the hub wins: copy it back because the
  file is the record). `Tunables.Aim.cameraMaxAgeMs` (150 ms) was not documented.
- Simulator: a camera on a turret stayed fixed to the chassis, so a turret that follows the goal turned
  to its limit, or stopped 55 degrees off while saying AIMED, and the shots missed.
- Simulator: moving the robot by hand (the alliance's start spot at INIT, a drag on the map, `set pose`)
  changed the IMU's reading: TeleOp zeroes it at INIT, so a robot put on its spot read minus its old
  heading. Like the odometry, the IMU does not see a hand move now.
- `Launcher gave up: ...` and the turret's `target out of range` warnings stayed on the Driver Station for
  good: the launcher's clears after 5 s (a jam stays while jammed), the turret's 1 s after nothing asks
  for a target past its limits (following off, or the stick took over).
- Debug lines showed `NaN` before anything was sent (`Turret target : NaN deg`, `ClawFold pos : NaN`, the
  hood's position): they show `-`.
- Simulator: loops ran 100 000 times a second (`Loop : 0.0 ms`); each telemetry update now takes at least
  2 ms, about a real hub's loop.
- Simulator: a servo pusher (indexer) held out longer than 0.3 s sent a second piece; it sends one per push.
- Simulator page: a fast double-click on an on-screen gamepad button (under 0.12 s) was one long press;
  it is two presses now (a double-tap).
- The camera lighting test's INIT tip "add a line that is not there" now reads "set these (add any that
  are not there)": the lines are often already in Tunables.
- Simulator: the pretend Pinpoint and OTOS gave their speed turned with the robot; like the real ones
  they now give it over the field.
- After an alliance switch in TeleOp, the odometry pose stayed in the old alliance's numbers, so the
  odometry aim pointed at a mirrored spot and field-centric "forward" was wrong (see Added).
- With two drivers, `lib.slow(null)` then `g2.rt.slow()` read gamepad 1's RT: it reads gamepad 2's now.

- `PedroFollower`: on a path that comes back along the same line (out 24 in, then back), the progress
  followed the outbound leg back to 0, so `PathAt` things on the return leg fired late or never. Where
  two places on the path are equally close it now picks the one ahead of the last progress, and never
  falls back more than 3 in.
- `AutoRoutine.followPath`: the path's length was first read on the second loop, so a path done in its
  first loop had length 0 at the end and `PathAt.inchesDone(1)` never fired. It is read after `start()`
  and again before the end check.
- `PieceSensor.distance`: the REV 2m Distance Sensor (up to 0.2 s per reading) is read on a helper
  thread, so the loop never waits; a reading older than 0.25 s is thrown away.
- A color or distance sensor missing from the robot configuration no longer stops INIT: it warns and
  sees nothing (like a missing camera).
- A piece camera that stops streaming, or sends no new picture, no longer keeps its last answer: after
  0.5 s with no new reading any piece sensor sees nothing and warns; Pieces does not count with it.
- A jammed or stopped feed no longer counts a piece out (the count said 3 with 4 inside: a 5th piece,
  rule G407).
- A piece backed out through the intake and taken in again was counted twice, and one pushed out
  never counted out (the intake could stay held back by `stopsWhen` for the whole match).
- The ready sensor was not trusted again when the next piece arrived sooner than `steadyMs` after the
  last one left; now a new steady reading is enough.
- A feed that ended (and counted its piece out) while the ready sensor's answer still showed that piece
  put it back in the count: after a counted feed the sensor is trusted again only when it reads empty or
  a new steady reading begins (Codex review). A jammed feed trusts it at once.
- The launcher's battery compensation asked the hubs for the voltage in the loop (a few ms every
  0.25 s): it now uses `Hw.batteryReader` (Codex review).
- Cookbook: the Shot Tuner and Piece Tuner recipes are whole files with their imports (the Piece Tuner
  is its own file, `cookbook/PieceTuner.java`, no `static`); "stop the intake when full" says to put
  the Pieces line above the intake line; the light recipe names the `Lights` / `LightColor` imports.
- Lesson 9 and robot.md: a worked example to fold a trim into the table, one battery example
  (12.6 V tuned, 11.5 V: F x 1.10), the 12.8 V default, the Shot Tuner on gamepad 1 (D-pad left/right
  picks the table, hold BACK 1 s deletes a point), "hit ratio", "sagged" and "blended" explained.
- Piece Tuner: measures only new readings (20 readings, about half a second, in both finders pages).
- `Aim.isAimed()` and `Turret.isAimed()` for a following turret: true only while the goal is seen NOW
  (a fresh picture or the odometry), the turret is homed and in range and the goal error is within the
  tolerance. Before, a turret that had reached its last target stayed "aimed" after the goal was lost,
  so a launcher gated on it could fire while the chassis turned away (Codex review, P1).
- A turret following the odometry with the goal behind the robot no longer swings from one limit to
  the other as the heading wobbles: more than `outOfRangeHold` (10) degrees past a limit it holds where
  it points and says "goal out of turret range (behind the robot: holding)"; it follows again within 5.
- A wrong or unset pose no longer aims the robot: the odometry backup is off until the pose was set
  (autonomous, or `setPose`), with a Driver Station warning; also off while it puts the goal farther
  than the field allows (170 in); and a warning when the camera's and the odometry's distances differ
  by more than 6 in.
- Lesson 9: one `Tunables.Aim` block (sections 9-11) and the `mirrorForRed` default explained (true;
  BIOBUZZ needs false); links to the Shot Tuner file; one spelling for the `> Table` menu.

## v0.16.0 - 2026-10-21

Nothing old stops working. Some lesson pages have new names and numbers (listed under Changed): old
links to them on the website change. A camera missing from the configuration no longer stops INIT.

### Added

- Simulator: the field map and the 3D view draw the running `follow` step's path (orange, dashed) and
  where the robot really went in its last 30 s of driving (green), with a **Clear lines** button and a
  **Path lines** box. `PedroFollower.plannedPoints()` gives the path as points (read-only).
- The Pedro example's `PedroConstants` are now numbers measured on the simulated robot (the measuring
  steps of Pedro's Foresight tuner, run in the simulator), not Pedro's Quickstart sample numbers.
- **Kit bot templates:** the REV DUO FTC Starter Bot, the AndyMark Robits BIOBUZZ StarterBot and the
  Studica FTC Starter Bot in five files (`examples/.../revbot`, `andymarkbot`, `studicabot`), with each
  seller's configuration names, next to `gobildabot`. A simulator test runs each one's TeleOp and
  autonomous on its robot file. AndyMark's catapult (no catapult part: an `Indexer` on its motor) and
  Studica's Maverick motors and 2:1 flywheel gear (goBILDA motors stand in) are said plainly in the files.
- `docs/templates.md`, **Pick your template**: which code to start from for your robot, and how to copy
  it into TeamCode. Linked from the README, the Quick start, Start from zero and the tutorials page.
- **Venue lighting** (camera settings that suit the light where you are): in INIT the camera tries a
  few settings, counts the pictures that see AprilTags with each, and keeps the best one. A tie goes
  to the first setting; if no tag is seen, it keeps trying through INIT. At START it stops and keeps
  the best setting so far (the first one if none saw a tag), so nothing aims with a trial picture
  (have a tag in view at INIT). Settling starts when the camera has really switched; a setting the
  camera refuses, or a pipeline that sends no pictures ("no pictures from pipeline 2 (missing?)"), gets
  no score and is skipped. It never waits (switches go to a background helper).
  - Limelight: `LimelightTags.autoPipelines(0, 1, 2)` (one pipeline per kind of light; a picture
    counts only if that pipeline made it). Ported from the team's 2025-26 `LimelightPipelineAutoSelector`.
  - Webcam: `WebcamTags.autoExposure()` (the camera's own exposure, then 3, 6 and 12 ms) or
    `autoExposure(ms...)`, with `.gain(g)` (default: the camera's highest), using the SDK's
    `ExposureControl` and `GainControl`; "auto" gets the camera's own gain back.
  - `LightingSweep`: the helper behind both (`lighting()` gives it: `status()`, `scores()`,
    `problems()`, `restart()` for a retry in the match, `newSession()` when the camera restarts).
  - Five-files robot: `Camera.limelight(...).autoPipelines(0, 1, 2)` / `Camera.webcam(...).autoExposure()`.
    The result is on the Driver Station at INIT, with the two `Tunables` lines (Java, ready to paste)
    that skip the test next time. Optional Tunables: `autoLighting`, `lightingSettleMs`,
    `lightingPictures`, `lightingMinPictures`, `lightingAfterStartMs` (default 0: stop at START), and
    for a webcam `exposureMs` and `gain`.
  - A camera missing from the robot configuration no longer stops the OpMode: the `Camera` module
    warns at INIT and sees nothing. A camera still not working 3 s into INIT is a warning too.
  - Modules can do quick work in the INIT loop (`Module.initLoop`; the camera keeps reading pictures).
  - Simulator: `goodPipelines=1|2` (Limelight) and `goodExposureMs=4-10` (webcam) make a pretend
    camera find tags only with those settings.
- Example robot 2 (turretbot) uses `autoPipelines(0, 1, 2)`; Lesson 9 (the shooter lesson) teaches it.
- **Cookbook** ([docs/cookbook/README.md](docs/cookbook/README.md)): about 70 short "how do I...?" answers in ten
  topics (driving, buttons and gestures, mechanisms, actions, autonomous, odometry and driveTo, Pedro
  paths, telemetry, tuning and finders, simulator). Each has a few lines of code to copy, one "why"
  sentence and links to the lesson and module page. The code lives in compiled Java
  (`examples/.../cookbook/`, one file per topic, `@Disabled` OpModes); `tools/check_docs.py` fails if a
  page block and its `// recipe:` region differ (`--fix-cookbook` copies them over), and the simulator
  test `CookbookTest` INITs and runs every cookbook OpMode. The page starts with a "Coming from Blocks"
  table and the five files shown whole (from a small cookbook robot), and its scenario example runs as
  `sim/scenarios/cookbook-intake.sim`. Checked with two persona reviews (a student who never coded, a
  Blocks student). Linked from the README, the lessons index, the reference, the quick start and the
  module pages.

### Changed

- Cookbook (review fixes): what `.part(...)` is and when it is needed; the tank drive's `reversed`;
  pick a free button (the parts' standard buttons, `free()`); `-PteamCode` in the scenario command;
  CR servo, operator, CamelCase and GUIDE (tap: button map, hold: tuning menu) explained; Blocks table
  rows for a sensor `if`, a driver choice, `repeat`, servo positions and `waitForStart`; a new
  "repeat steps" recipe (a `for` loop in an action, as in andymarkbot); why the Odometry Tuner is its
  own file. From Blocks to Java: `repeat 3 times` now says the same.
- The simulated Pinpoint and OTOS give a fresh pose at every read (moved on by the speed since the last
  physics step), like the real ones, which update much faster than the physics. Before, a fast loop (Pedro's
  tuners) saw the robot stand still between the physics steps (100 a second).
- **The main track's order:** 1 five files, 2 drive, 2b check the hardware, 3 buttons, 4 intake/lift/claw,
  5 actions, 6 first autonomous, then the lessons your robot needs: 7 odometry, 8 Pedro paths (optional),
  9 a shooter, a camera and a turret (for robots that shoot).
- **Renamed lesson pages** (their web addresses change): `docs/tutorials/22-robot-in-five-files.md` is now
  `docs/five-files/README.md`; `start/08-odometry.md` is now `start/07-odometry.md`;
  `start/09-paths-with-pedro.md` is now `start/08-paths-with-pedro.md`; `start/07-shooter-and-camera.md`
  is now `start/09-shooter-and-camera.md`.
- Under-the-hood tutorial 09 is now called "Autonomous by hand with AutoDrive" (same file), so it is no
  longer a second "Your first autonomous".
- Docs: the Quick start points kit bots to Pick your template first; the hardware check page is called
  "Check the hardware (lesson 2b)" everywhere; the under-the-hood tutorials are marked optional; mentions
  of tutorials 01 and 09 say "under-the-hood", so they are not read as lessons 1 and 9.
- Kit bot templates: REV's poker must be folded by hand before INIT (the code does not move it at INIT);
  the guessed servo positions (REV poker, Studica flap) say to find them with the Servo Finder before the
  first TeleOp; REV and Studica `Tunables` have a commented `kP, kI, kD, kF` line for the Flywheel Finder.
- `WebcamTags.exposure(ms, gain)`: a gain of -1 now means the camera's highest gain.
- `Steps.follow(...)` runs through the new `AutoRoutine.followPath(label, PathJob, seconds)` (the
  same behavior; `PathJob` is the small plug a path-following module fills in).
- Docs: FTC Dashboard, FTControl Panels and Pedro's tuner are for practice only: rule R704.D bans them
  at events, with the steps to take them out. The Pedro lesson and module page list odometry next to
  the mecanum drive as a requirement, and link the new Pedro Path Builder web page.
- Docs: `docs/design/swerve.md` (a study: swerve support is deferred) and `docs/design/possible-work.md`
  (ideas put off on purpose).

## v0.15.0 - 2026-10-21

Nothing old changes: odometry and the pedro module are new. Only a robot with an `odometry(...)` line
uses odometry, and only a project that adds the `pedro` folder gets Pedro Pathing.

### Added

- **Odometry** (package `com.crossbotics.ftchelper.odometry`): where the robot is on the field, from a
  goBILDA Pinpoint (`PinpointOdometry`), a SparkFun OTOS (`OtosOdometry`), or three or two dead wheels
  (`DeadWheelOdometry`). Every kind is a `PoseTracker`: one pose in the drivers' frame (x right, y away,
  heading 0 = facing away, counterclockwise +, the same as the autonomous start spot), `setPose`,
  `isReady` and plain status words ("X pod not found: check its cable"). It updates first every loop,
  before every part; a Pinpoint costs one I2C read per loop.
- `Robot.java`: one line, `odometry(Odometry.pinpoint("pinpoint").offsetsMm(-84, -168))` (or `otos(...)`
  `.mountIn(...)`, `threeWheels(...)`, `twoWheels(...)`), and a `Tunables.Odometry` section (`checked`,
  and an OTOS's `linearScalar` / `angularScalar`).
- `robot.pose()`: the robot's place every loop (also a `Pose` line on the Driver Station).
- `driveTo(label, x, y, heading, power[, tolerance])` in autonomous (`Steps`, `AutoRoutine`,
  `AutoDrive`): drives to a field point and turns at once (mecanum), correcting all the way; it slows
  in proportion in the last 8 inches so it stops on the point. Written for BLUE, mirrored like the start
  spot. Done within the tolerance (1 in) and 2 degrees; while the heading is off it turns with at least
  0.08 power (or `AutoDriveConfig.turnMinPower`, if set). Stuck: the usual stall rule far from the point,
  and less than 0.1 in of progress in 2 s in the last 8 inches. Skipped on a real robot, with a report
  line, until `Tunables.Odometry.checked = true`. A short odometry glitch is waited out (the robot holds
  still up to 0.2 s); still not ready, the step ends with `NO_ODOMETRY` (Pinpoint fault, OTOS not
  answering: re-checked once a second). After a `driveTo` that did not finish, the autonomous goes on
  with its next steps. On a tank drive, `driveTo` stops at INIT with a message (not in the match).
- The pose starts at the autonomous start spot; the end pose goes to TeleOp, which starts the
  odometry there, and field-centric "forward" comes from the odometry's heading. A pose set while the
  Pinpoint is still calibrating (TeleOp's INIT) is kept and written as soon as it is ready.
- Autonomous INIT shows the odometry's status: `Odometry: Pinpoint ready`, or a warning such as
  `Odometry (Pinpoint): X pod not found: check its cable`, so a missing pod is seen before START.
- `.reversed(...)` in the odometry line: names add up over several calls, a Pinpoint takes `"X"` or
  `"x"`, and a name that is not a pod stops INIT (`a Pinpoint's pods are "x" and "y"`).
- `Odometry.custom(devices -> yourPoseTracker)`: your own pose source (it must use the library's frame);
  `driveTo`, `robot.pose()` and TeleOp use it like the built-in kinds. No simulator device for it.
- The **Odometry Tuner** (`OdometryTunerOpMode`): Forward, Left, Spin and Loop tests: which way each
  pod counts, the offsets (or track width), an OTOS's distance scale, and a loop check for `checked`.
  Only the numbers to change are shown (`.offsetsMm(...)`, `.trackWidthIn(..).perpForwardIn(..)`...), so
  `.reversed(...)` and the pod type stay as written; also saved in `finder-results.txt`. The Spin test
  measures the turn from the Pinpoint's own heading (dead wheels and the OTOS: the IMU, so they need
  `.imu(...)` in `drive(...)`, or the tuner stops at INIT). A Forward push more than 10% off says
  "was it really 48 in?" (a test mistake).
- Simulator: a pretend Pinpoint, OTOS and dead wheels from the robot's true motion, with noise
  (`odometry.scaleError`, `odometry.driftDegPerMin`); `:sim:fromRobot` writes the `odometry` lines.
  `:sim:newRobot` and `:sim:fromConfig`: a goBILDA Pinpoint or SparkFun OTOS in the robot configuration
  becomes the odometry (the `Robot.java` line with a `Tunables.Odometry` section, or the robot-file line).
- Docs: [Lesson 8: Odometry](docs/add-to-robot/09-odometry.md) (which device to buy, wiring, the
  tuner, `driveTo`, TeleOp hand-off), a labeled
  [BIOBUZZ field map](docs/images/biobuzz-field-map.svg) in the lesson's frame (made by
  `tools/field_map.py` from the simulator's field file) and the [odometry module](docs/modules/odometry.md); `driveTo` in
  the [autonomous builder](docs/building-autos/04-drive-to-points.md#drive-to-a-point-driveto), the
  Odometry Tuner in the [finders guide](docs/tuning/09-odometry-tuner.md).
- Example: `odometrybot` (lesson 8's robot: a Pinpoint, `ToTheGoal` autonomous with `driveTo`, its
  TeleOp and Odometry Tuner), with a simulator test.

### Added: Pedro Pathing (the pedro module)

- A new **`pedro` folder** (`com.crossbotics.ftchelper.pedro`), added to a robot project with two
  Gradle lines (docs/modules/pedro.md). It brings Pedro Pathing 3.0.2; teams that do not add it never
  download Pedro.
- `Robot.java`: `follower(Pedro.follower(PedroConstants.foresight))`. Pedro uses the `drive(...)` names
  and directions and the `odometry(...)` pose (one odometry, tuned once). It drives only while a path
  runs; the drive motors are plain power during a path and put back after it.
- `follow(label, path[, seconds])` in autonomous (`Steps`): waits until Pedro is at the end; the report
  says `timed out`, `STALLED` or `NO_ODOMETRY`; skipped until `Tunables.Odometry.checked`; a path of the
  wrong kind stops INIT.
- `PedroPath`: lines and curves in our field numbers (the same as `driveTo`), with `turnTo`,
  `keepHeading`, `facePath`, `facePathBackwards`; mirrored for RED like every step. Pedro's own paths
  work too (Pedro's frame, not mirrored).
- `PedroPath.then(...)` (several parts with no stop between them), `.maxSpeed(fraction)` per part,
  `.facePoint(x, y)`, and `.holdEnd([seconds])`: the robot holds the end point while the next steps
  run; the next driving step (`driveTo`, `move`, `turn`), the next path, the end of the OpMode or the
  time limit (5 s by default) ends the hold (`AutoRoutine.beforeDriving(...)`, `PathFollower.isHolding()`).
  A `PedroPath` never changes (every method returns a new one); `then` stops INIT when a part does not
  start where the last one ended.
- `PedroTuning`: Pedro's Foresight tuner (from Pedro's Quickstart) on Robot.java's drive and odometry.
- `PathFollower` (core): the small plug a path-following module implements; `RobotDefinition.follower(...)`,
  `makeOdometry(...)`; `Drive.isReversed(...)` is public.
- Example `examples/.../pedrobot`; the simulator runs Pedro too.
## v0.14.0 - 2026-10-21

One change can stop INIT on purpose: a lift or arm without `min`/`max`, or a setting name with a typo, in
`Tunables.java`. The message says what to fix.

### Changed

- Holding BACK (or tapping it in an EasyTeleOp without a pause job) resets field-centric "forward" only
  while field-centric driving is on. In robot-centric driving it does nothing and says why for 3 s.
- A lift or arm must write `min` and `max` in `Tunables.java`, and a name that looks like a setting
  (`Max`, `kp`, `maxPowr`) stops INIT. Before, `Max` quietly became a position and `max` stayed the
  library's default (a lift could drive past its real top).

### Added

- Docs: [Start from zero](docs/start-from-zero.md) (students who never coded: the robot pieces, Android
  Studio, a first build, reading Java, the Terminal) and [From Blocks to Java](docs/blocks-to-java.md)
  (you never write the loop; a block-to-Java table). For experienced programmers:
  [What runs every loop](docs/guides/every-loop.md) and [Use only what you need](docs/guides/use-only-what-you-need.md).
  Lessons: your own robot's simulator commands, the never-wait rule, and a scenario test of your own.
- `show(label, value)` in `Controls.java`: your own value on the Driver Station every loop.
- A gesture job that takes too long (a `sleep()`) shows a Driver Station warning that names the fix.

### Fixed

- From the reviews (Codex, Fable, and three personas: a student who never coded, a Blocks student, a
  veteran): a lift's `update()` reads its encoder and switches fresh every loop (a reading is used again
  for at most 3 ms); past a soft limit the power is checked and sent every loop; the turret homes on a
  fresh count; a required `min`/`max` must be a real number; capitals and `_` (`MAX`, `k_P`) always stop
  INIT, near names (`maxPwr`) only when the real setting is missing (so `slowZone2` next to `slowZone` is
  a position); `SpinMotor` re-sends its power too. The slow-job warning says "button job". A scenario
  compare with a word explains how to check words (`expect screen has "Label : true"`).
- Loop time: `SafeMotor` (lifts, arms) and the turret read their encoder once per loop instead of up to
  seven times. `SafeMotor` sends its limited power again every 25 loops, so a power written straight to
  the motor cannot stick.
- The "update took N ms" warning now goes away 5 s after the last slow update (it stayed until the end).
- Lifts and arms read each limit switch once per loop too.
- Loop time in the TeleOp debug lines (START + BACK): `Loop: 12.3 ms (81 Hz)`.
- Quick start template: the package-line note is after the package line (a beginner who replaced the
  first line got two package lines and "class, interface, or enum expected").

## v0.13.0 - 2026-10-21

Nothing old stops working, with one change: with `oneDriver = true`, your own `g2` lines move to gamepad 1.

### Added

- Docs from a "new student" walk-through: a laptop setup box (Java, `local.properties`, Windows), every lesson
  snippet with its imports, which robot you build (your own; the lesson robot is the worked example),
  Java ideas (lambda, `::`, chaining, generics) explained where first used.
- [The button menu](docs/controls/README.md): every way a button can work in `Controls.java`, as a menu
  (which button, how it starts, what it does, feedback).
- Gestures, several on one button: `tap`, `hold` (with other gestures: from 0.3 s), `doubleTap`,
  `tapThenHold` (last season's "spray"), `taps(n, ...)`, `heldFor(sec, ...)`. A job runs at once unless
  a longer gesture starts the same way. Times in `Tunables.Buttons` (`tapGapSec` 0.35, `holdSec` 0.3),
  live in the tuning menu. The button map lists each gesture.
- Pairs: `g2.back.with(g2.y, job)` (hold the shift key, press the other button).
- Feedback: `.rumble()` / `.rumble(n)` on any job or gesture (a toggle: 2 buzzes = on, 1 = off);
  `g2.rumbleWhen(test)` buzzes each time the robot's test becomes true. `Launcher.isSpinning()`.
- Simulator: a buzz shakes the gamepad picture; a real controller or a phone buzzes too.
- Lesson robot: the claw buzzes, and LB has two gestures (tap: grab and lift; held 1 s: lift down).

### Changed

- `toggle(onEnable, onDisable)` in `Controls.java` keeps its on/off state itself (same behavior).
- With `oneDriver = true`, your own `g2` lines in `Controls.java` now go on gamepad 1 too (like the parts'
  buttons), so one driver can reach them. Before, they stayed on gamepad 2.

### Fixed

- `Controls.java`: a hold's stop job (`hold(job, stopJob)`) now runs even while the robot is paused,
  so a part a hold started (an intake) no longer starts again when the pause ends.

## v0.12.1 - 2026-10-21

Nothing old stops working.

### Added

- [Quick start](docs/pick-your-start/README.md): a driving robot in 30 minutes. The five files come from your robot
  configuration (`:sim:newRobot`) or from a new copy-in template (`examples/.../quickstart`) whose lines
  to change are marked STEP 1 to 8. A simulator test drives the template and runs its autonomous.

### Changed

- `:sim:newRobot`'s `Controls.java` comment describes BACK (tap: pause; hold: reset forward) and GUIDE
  (tap: button map; hold: tuning menu) as they work now.
- Docs: the tuning menu opens after START (INIT, START, then hold GUIDE 1 s); lessons 4 and 6 said INIT only.
- The quick start template says what else to delete when a robot has no intake.
- Docs: every page reviewed for a student new to Java (each Java idea and technical word explained where it
  is first used, steps numbered, a "why" for each choice), then checked line by line against the code.
  About 20 wrong statements fixed on the way (e.g. the simulator's keyboard works only after you set the
  gamepad to "Keyboard"; the Servo Finder needs its start point before X and B).

### Fixed

- Robot in five files: a `Tunables.java` section that no part reads (like `Tunables.Auto`) no longer
  overwrites a value your code sets while it runs; the menu writes into the field only when its value changes.
- Two robots in one project with the same tunable name (like `Auto/leaveInches`): each robot now gets
  its own code value, unless the value was tuned. New: `Tunable.fromCode(...)` (the robot in five files
  uses it; `Tunable.number(...)` is unchanged).
- Parts catalog page: the "Top speed (counts/s)" column showed 28 instead of 2800 for the REV UltraPlanetary motors (and 308 instead of 3080 for the NeveRest Orbital 3.7). The simulator was not affected.
- Shot Tuner: the line to copy now compiles: `public static double[][] speedByDistance = {{48, 2550}};   // in Tunables.Launcher`.

## v0.12.0 - 2026-10-21

Nothing old stops working.

### Added

- Finders: every finder also shows (and saves in `finder-results.txt`) the lines for the robot in five
  files, so nobody translates by hand: `Tunables.Claw: P1 = 0.210, P2 = 0.770` (Servo Finder),
  `Tunables.Lift: min = 0, max = 2580, P1 = 1200` (Motor Finder; `Robot.java: add .reversed()` when
  needed), `Tunables.Launcher: kP = ..., kF = ...` (Flywheel Finder), `Robot.java: .wheelMm(100.0)` and
  `Tunables.Drive: strafeCorrection = 1.120` (Drive Tuner), `Tunables.Launcher.speedByDistance = {{48, 2550}, ...};`
  (Shot Tuner, without a hood), `Tunables.Turret: cameraOffset = -1.5` (Aim Tuner, with a turret). The
  section is the device's name in CamelCase. New: `FinderResults.tunablesLine(...)`, `ShotPoints.tunablesLine(...)`.
- `DriveTunerOpMode.robot()` and `ShotTunerOpMode.robot()`: the robot in five files in one line,
  `@Override protected RobotDefinition robot() { return new Robot(); }`. The Shot Tuner then uses the
  robot's first launcher, camera and drive (its turret stays still, its "fire when aimed" checks are off).
- Robot in five files: the `Tunables.java` sections that no part reads (like `Tunables.Auto`) are in
  the tuning menu too ("Auto/parkInches"). The menu's value is written into the field, so the team's
  code reads it as usual; a saved value is used from the next INIT (an autonomous needs no rebuild).
  INIT lists the values to copy back into `Tunables.java`, as for every tuned value.
  Only non-`final` numbers; true/false settings and tables stay as written.
- Examples: `lessonbot/DriveTuner.java` (lesson 6) and `turretbot/ShotTuner.java` (lesson 7), both `@Disabled`.
- `launcher.Launcher.clearReadyChecks()`: removes every `requireReady` check.

### Changed

- `DriveTunerOpMode.robotConfig()` and `ShotTunerOpMode.createLauncher()` are no longer abstract (they
  come from `robot()` by default). Code that overrides them works as before.
- Lessons 4, 6 and 7, the finders guide and reference: copy the `Tunables.` lines; the hand
  translation is gone.

## v0.11.2 - 2026-10-21

Nothing old stops working.

### Fixed

- `Lift.slide(...).part(id)`: the simulator now uses that motor (before, it always wrote a 312 RPM motor).

### Added

- Tutorials: a **main track** of 7 lessons on the robot in five files (lesson 1 is tutorial 22; new
  lessons in `docs/tutorials/start/`: drive, buttons, intake/lift/claw, actions, first autonomous,
  shooter and camera), built on a new example robot (`examples/.../lessonbot`, run by a simulator test).
  Tutorials 01-21 are now the "under the hood" track. The README, "Add it to a project", the starter kit
  and the new-season guide point to the main track first.

### Changed

- The two-driver slow trigger's label says what it does: "slow (squeeze: the further, the slower)".
- The untuned-drive message points to the main track's lesson 6.
- Docs: the reference is online at crossbotics.com/ftc-helper/reference ([Reference](docs/reference/javadoc.md)).
- `:library:reference` writes an empty web-font file, so the pages no longer ask for a missing one.

## v0.11.1 - 2026-10-21

Nothing old stops working.

### Added

- Docs: [The autonomous builder](docs/building-autos/README.md), the complete guide to `Auto` and
  `Steps`, built on a tested example (`examples/.../gobildabot/autos/AutoCookbook.java`, run by a
  simulator test with each menu choice).
- `./gradlew :library:reference`: a searchable reference (web pages) of every public class and method
  ([Reference](docs/reference/javadoc.md)).

### Changed

- Docs: "Keep time to park" explains `parkWithSeconds` (robot module, tutorial 22, easy autos).
- Docs checked against the code (three outside checks): about 40 wrong or out-of-date statements fixed
  (module pages, guides, tutorials, simulator), and missing items added: a table of every simulator
  command and option, every robot-file setting with its default, and the five-files button methods
  (`tapOrDoubleTap`, `slow`, stick `free`/`says`) and part commands.

## v0.11.0 - 2026-10-20

**The Java package has a new name: `com.crossbotics.ftchelper`** (it was `io.github.jasoncross.ftchelper`).
The library now lives at github.com/crossbotics/ftc-helper-lib, and the package name follows the
crossbotics.com domain, so it stays right even if the code moves again. Nothing else changed: same
classes, same methods, same behavior.

### How to update your robot code

1. Update the submodule to v0.11.0 (see [Keep it up to date](docs/02-keep-up-to-date.md)).
2. In Android Studio: **Edit > Find > Replace in Files** (Ctrl+Shift+R, Cmd+Shift+R on a Mac). Find
   `io.github.jasoncross.ftchelper`, replace with `com.crossbotics.ftchelper`, scope **TeamCode**,
   **Replace All**.
3. Build. Red imports left over mean a file still has the old name: run step 2 again.

Robot files for the simulator (`.properties`) and scenario files do not name the package, so they do not
change.

### Changed

- Package `io.github.jasoncross.ftchelper` → `com.crossbotics.ftchelper` in the library, examples,
  simulator, tools, docs and tutorials. The Android namespaces and the simulator's Gradle tasks follow.

## v0.10.2 - 2026-10-20

Nothing old stops working.

### Added

- Tuning menu: B lists the changed values as lines to copy into `Tunables.java` (also in the robot log);
  `Tunable.changedAsCode()`.

### Fixed

- Saving settings on the hub cannot leave a half-written file after a power cut: it writes a new file,
  syncs it, then swaps it in.

## v0.10.1 - 2026-10-20

Nothing old stops working. The library moved to github.com/crossbotics/ftc-helper-lib (old links
forward there).

### Added

- Simulator 3D view: rollers and wheels have dark stripes, so you can see them turn and which way. A
  roller glows green while it takes pieces in and orange while it pushes them out; a flywheel or other
  spinner glows yellow while it turns; a passive part (gravity, springs) blinks while it moves.
- Simulator: the Control Hub's Robot, Motors, Servos & switches and Cameras panels can each be shown or
  hidden; the shown ones stack, and the browser remembers the choice.
- `Pad.Button.slow()`, for one driver: on a trigger (`g1.lt.slow()`) the robot drives slower the further it
  is pulled, down to `slowSpeed`; on a button, slow while held. `DriverControls.update(gamepad, speed)`.
- Simulator: an intake takes pieces in at every roller and spinner (`collect.intake = shape=intake+left_spinner+...`),
  so side spinners that reach into a FLOWER's opening can take its bottom POLLEN.
- Simulator 3D view: double-click the robot (no program running, or in INIT) to move it by dragging and
  turn it with a ring. The robot's spot shows under the map as an `s.start(...)` start spot.
- Simulator 3D view: the in-the-robot badge says when the robot is full (it takes no more pieces).
- Simulator physics: a FLOWER's bottom POLLEN is a real piece the robot can knock out (the next one drops
  in); rollers and spinners drag the pieces they touch at their surface speed; the robot rolls over a
  FLOWER's thin floor plate.
- `Shape.soft()` / `soft=yes`: a soft roller (tubing) that bends past the field; pieces still touch it.
- Parts catalog: goBILDA Boot-Wheel 72 mm (`gobilda-boot-72-rex`, 3615-4008-0072).
- README: a simulator section with a picture.
- README: how the library is made (experience plus AI: Claude, Codex, cross-model checking). Every docs page
  and the simulator page say it is a work in progress and link to GitHub issues for feedback.
- Simulator page: the Driver Hub looks like the Driver Station app (Auto/TeleOp lists, one INIT/play/stop
  button, battery, gamepad lights) and the on-screen gamepads look like real controllers.
- The GUIDE button map leaves out the free buttons (INIT still lists them).
- `./gradlew :sim:run -Pport=8781`: another port, to run two simulators at once.
- **GUIDE shows the button map** in a Controls.java TeleOp (a tap; tap again to close); holding GUIDE
  1 s opens the tuning menu (`EasyTeleOp.buttonHelp()`).
- **BACK pauses the robot** in a Controls.java TeleOp: every part stops at once on brake, the wheels hold,
  actions wait; BACK again and each goes on as before (`robot.pauseAll()`, `resume()`, `togglePause()`).
  Holding BACK 1 s resets "forward" (`EasyTeleOp.backTap()`). STOP brakes every motor too.
- **RB fires one; hold it to keep firing** (the launcher's standard button: `fireWhileHeld()`,
  `ceaseFire()`). `tapOrDoubleTap(tap, doubleTap)` for any button. `Shape.reversed()`: a roller that
  turns the other way from its motor. `Shape.tiltDeg(deg)` (robot file `tilt=`): a part mounted at an
  angle on its parent. `Intake.isPushingOut()`. `Launcher.spinAtStart()`: at speed from START.

- **TeleOp chooses the alliance in INIT** when autonomous did not pass one (gamepad 1: X = BLUE, B = RED;
  also to change it), and shows autonomous's report. `MatchMemory.hasAlliance()`, `rememberReport()`,
  `lastReport()`.
- Simulator: when an autonomous ends, the Driver Station chooses its `preselectTeleOp`, like the real one.
- **An autonomous names its start spot** with its note: `s.start(note, x, y, heading)` (EasyAuto:
  `startSpotIn()`), seen from your wall (written for BLUE; RED as the routes). The simulator puts the robot there in
  INIT for the chosen alliance. `MatchMemory.placement()`, `setPlacement()`, `fieldPose()`.
- The BIOBUZZ examples say the field is turned half a turn between the alliances (`mirrorForRed()` false).
- Simulator: a TeleOp with no autonomous before it puts the robot at its alliance's default spot once the
  drivers choose the alliance; drag the robot on the field map (and turn it with the mouse wheel) while
  no program runs or in INIT.
- Simulator: the Drivers and From-above views are from the alliance in use (autonomous's INIT menu, or
  TeleOp's choice): `MatchMemory.chosen()` / `setChosen()`.

### Changed

- **Autonomous ends when its steps are done**, even with time left, so the Driver Station moves to the
  TeleOp at once (the report is shown at the end, in the robot log and in TeleOp's INIT).
- An autonomous with an untuned drive (`calibrated` / `calibrationConfirmed` false) shows "AUTONOMOUS IS
  OFF: the drive is not tuned yet" on the Driver Station and does nothing, instead of stopping with an
  error. In the simulator it runs anyway, with a warning, so autos can be tried before tuning.
- The 3D view turns a fast wheel slowly (at most 1.2 turns a second), so its direction shows; the real
  speed is in the telemetry.

### Fixed (outside review)

- While paused (BACK), buttons and sticks do nothing: before, a button could start a part (a CR-servo
  feeder) with nothing updating it to stop.
- STOP stops every part even if one fails to pause (an unplugged motor); the first error is reported after.
- Shots still waiting when the robot pauses are fired after it goes on (before, they were dropped).
- Simulator: a field file stack with no pieces no longer stops the physics.
- An autonomous whose profile is changed in INIT to one with an untuned drive shows "AUTONOMOUS IS OFF"
  instead of stopping with an error.
- `EasyAuto.alliancesOnOneWall()` (new, default false): on a field where both alliances' drivers stand at
  one wall (DECODE), the simulator puts BLUE's start spot at that wall, not the far one.
- `Pad.Button.slow()` with two drivers stops at INIT with a message (before, it did nothing).
- `MatchMemory.clear()` also forgets the start spot and the chosen alliance.
- TeleOp INIT: START+B (pairing a gamepad) no longer picks RED.
- Simulator: a FLOWER's bottom piece counts as knocked out when it leaves where it rests (not the field
  file's spot, which may be in a wall).

## v0.10.0 - 2026-10-20

Nothing old stops working: a Robot.java without parts or shapes writes the same simulator lines as before.

### Added

- **Shapes and parts in Robot.java** ([docs/modules/robot.md](docs/reference/robot-java.md#shapes-and-parts)):
  `part(id)` gives a part's motor or servo by its catalog id, `looks(Shape...)` how it looks and where it
  sits (`Shape.roller`, `flywheel`, `arm`, `slide`, `box`), and `./gradlew :sim:fromRobot` writes them into
  the simulator robot file with no TODO shape guesses. Intake, Positioner, Launcher and Indexer take shapes. Also
  `chassisMm`, `heightMm` and `fixed(...)` on the robot, `Drive.wheel(id)` and `wheelsAtMm`,
  `Intake.holds(n)`, `Launcher.shotAngle(deg)`.
- **Wheels and rollers in the parts catalog** (`Parts`, `sim/parts/parts.json`): goBILDA Gecko 48 and
  72 mm, Hogback 96 mm, Offset surgical tubing rollers 60 and 90 mm. A shape takes its size from here.
- **Passive parts in the simulator** (`passive=yes`): moved by gravity or springs, not the code; the
  size rules try their whole range. `drop=SERVO>0.6`: a part a servo pushes over falls to its stop and
  stays (an intake folded up at the start).
- **Scenarios:** `expect shape NAME OP VALUE` (an arm's angle, a slide's inches).
- The flywheelbot example names its parts and draws its robot, with a folding intake.
- `Shape.flywheel()` for a launcher wheel not in the catalog (with `diameterMm` and `lengthMm`).
- `robot.tallestIn` in the robot file (written by `heightMm`): a part the shapes do not draw still counts
  in the size rules.
- Checked when the robot file is made: a shape setting that does not fit its shape, riding `on` a part
  with no shape, an intake with no roller, one `Shape` in two parts, two parts with one name in the
  robot file, a `shotAngle` outside 0 to 180. Each stops with the part's name.
- The robot-file skill puts sizes and shapes in Robot.java for a team that writes its robot in five files.

## v0.9.0 - 2026-10-19

Nothing old stops working: the starter kit and every class from v0.8 build and behave the same. The new
way to write a robot (the robot in five files) is added next to it; tutorial 22 shows how to start.

### Added

- **The robot in five files** (package `robot`, [docs/modules/robot.md](docs/reference/robot-java.md),
  [tutorial 22](docs/five-files/README.md)): `Robot.java` says what is on the robot
  (`RobotDefinition`: `drive(...)` and one `add(...)` per mechanism), `Tunables.java` holds every number
  (one section per part), `Controls.java` is the TeleOp and the button map (`ControlMap`), `Actions.java`
  holds moves that use several parts (`Action`), and each autonomous is a list of `Steps` (`Auto`).
- **Ready-made modules:** `Drive` (mecanum or tank), `Intake` (motor and/or CR servos, on at the start),
  `Lift`, `Arm`, `Claw`, `Wrist`, `Positioner`, `Turret` (follows the camera's goal inside its limits),
  `Launcher` (spin up, fire, speed from the camera's distance), `Indexer` (servo, CR servo or motor) and
  `Camera` (Limelight or webcam, the alliance's goal). Each brings its Tunables section with safe
  defaults and its standard buttons.
- **Tunables:** the numbers tuned most are in the tuning menu (which ones, and when they apply:
  docs/modules/robot.md); INIT lists the values tuned on the
  robot that differ from Tunables.java, as lines to copy back. Missing numbers fall back to defaults
  (INIT notes them); a tuned position stays inside its safe range.
- **The standard button map**, with a one-driver switch (`oneDriver` in Controls.java), checked at INIT
  (two jobs on one button, a job on a driving button) and shown on the Driver Station in INIT.
- **Actions** never block, claim the parts they use (the driver moving a part stops them), stop with a
  reason when a wait times out, and run the same in TeleOp and autonomous. **Modes** for always-on rules
  (a turret following, a launcher's speed from distance).
- `./gradlew :sim:newRobot`: the five files from the robot configuration. `./gradlew :sim:fromRobot`:
  the simulator robot file from Robot.java (generated lines marked, the team's lines kept, a device
  described differently stops it).
- Examples: goBILDA's starter bot rewritten in five files (`examples/.../gobildabot`), and two more robots
  (`flywheelbot`, `turretbot`); all three run in the simulator's tests.
- `AutoContext.note(text)`: a custom step can put a note on its report line.
- `EasyTeleOp`: `onStart()`, `addInitTelemetry(...)` and `fieldCentricButton()`. `EasyAuto`:
  `addInitTelemetry(...)`. `DriverControls.update(gamepad, slow)`. `ControllerBindings`:
  `bindTriggerRelease`, `bindTriggerToggle`.
- Simulator: a flywheel's feeder can be a servo (an indexer that pushes); a claw that closes toward 1
  (`grab.... closedAbove=`).

## v0.8.1 - 2026-10-17

Nothing changes for a robot project that pulls this version. Everything here is in the simulator.

### Added

- **The HIVEs tip.** Each CELL is an open box (floor, back, sides and roof, from the field CAD: about
  20 x 14 in open, 12 in deep), so a shot goes in, rolls to the back and stays. When the pieces resting
  in a HIVE's up CELL weigh 187 g or more (the team's field tests; the 3 staged NECTAR are 123 g, so the
  3rd POLLEN tips it) the HIVE turns 60 degrees: the other CELL comes up, the pieces fall out and the 8
  AprilTags on its CELLs move with it, so cameras see them where they are now. The field file's new
  `hives` list gives each HIVE's pivot, which CELL starts up, the CELL shape, the tipping weight and its
  tag IDs. In a match only LAUNCHED pieces may tip it (manual 10.5.1, G417); the simulator does not
  referee that.
- The page shows the pieces in each up CELL and the tips (Control Hub, Robot tab); with a field model
  its HIVE parts turn, without one the CELLs are drawn as plates.
- A piece that goes over a wall is taken off and counted ("left the field").
- Scenario checks `expect cell "Red" >= 1`, `expect tips "Red" >= 1`, `expect left >= 1`; `print pieces`
  lists them. Example: `sim/scenarios/hive-tips.sim`.
- **What the robot holds, on the 3D view:** a badge in the corner with a dot in each held piece's
  color, an empty dot for each free place (`holds=`) and the count.

### Changed

- The HIVEs are no longer solid blocks: a shot at a CELL used to bounce off, now it goes in. The 3 staged
  NECTAR in each up CELL are loose pieces resting in the CELL (they fall out when it tips).
- A piece is taken off the field as soon as it is past a wall (was 10 ft from the center).

## v0.8.0 - 2026-10-17

Nothing changes for a robot project that pulls this version: the library builds the same way and no
class was removed. Everything under "Simulator" runs only on a laptop, from the `ftc-helper-lib` folder.

### Added

- **Simulator** (`sim/`): a pretend Control Hub and Driver Hub on your laptop. `./gradlew :sim:run`,
  then open http://localhost:8780. Your real OpMode code runs with pretend motors, servos, switches,
  IMU and battery, and a robot on the season's field. The page fits one laptop screen: Driver Hub,
  the field in 3D with the gamepads under it, and the Control Hub in tabs. Gamepads: on-screen,
  keyboard, a real USB or Bluetooth controller, or a phone on the same WiFi (`-Plan`).
  Guide: [docs/guides/simulator.md](docs/simulator/README.md).
- Simulator physics (ode4j): the robot is a solid body pushed by its wheels as hard as their grip
  allows; it stops at and slides along walls and field parts, its wheels slip while it pushes, and its
  parts hit things too. `physics = simple` keeps a plain "a bump stops the move" rule. `robot.massKg`,
  `drive.grip`.
- **The robot file** (`sim/robots/*.properties`): every device under its configuration name, the
  motors and servos from the parts catalog, the robot's size, start pose, field and which side's motors
  are mirrored (`drive.mirrored`). In a robot project (`ftc-helper-lib/` next to `TeamCode/`) the
  simulator builds **your TeamCode**, lists only your OpModes and uses `simulator/robot.properties`;
  other libraries go in `simulator/sim-dependencies.gradle`. Iterative OpModes run too.
- **Parts catalog** (`sim/parts/parts.json`, page: [docs/guides/parts-catalog.md](docs/guides/parts-catalog.md)):
  common FTC motors and servos with the numbers from the sellers' pages and the date checked. A part
  not in it: `rpm=`/`ticksPerRev=` on a motor, `rangeDeg=`/`secPer60=` on a servo, or a team parts file.
- **Season fields** (`sim/fields/biobuzz-2026.json`, measured from the official field CAD): solid and
  overhead elements, 16 AprilTags, walls, tape and zones; the game pieces (POLLEN, NECTAR) where the
  match starts them (4 POLLEN in each GARDEN and each FLOWER, 3 NECTAR in each up CELL), the FLOWER tops
  as goals, and the 4-POLLEN preload. An intake at a FLOWER's bottom opening takes its POLLEN one by one.
- **Back to start, Reset field and Preloaded** on the page (and `preload = off`, `set preload`,
  `set field start`): start a practice run with or without the preload, or put the pieces back.
- **The field in 3D** on the page (three.js, bundled so it works offline): field, robot, tag squares,
  camera cones and pictures, Drivers / Audience / From above / Follow robot views; a team's own field
  model with `field.model`.
- **Robot shapes** (`shape.NAME = box|slide|arm|turret|claw|roller|flywheel`, moved by their motor or
  servo), drawn in 3D and used for the **size rules**: the 18 in start cube and 18 x 24 x 29 in now and
  at full reach (every pose tried), and nothing below the tiles. Scenario checks `expect size ...`,
  `print size`.
- **CAD models of the parts**: `robot.model`, `model=`, `baseModel=`, `cad.units`, `cad.axes`,
  `cad.origin`, `cadPose=` draw a team's STL or OBJ exports in place of the boxes; the size rules use
  them too; big models are simplified for the picture. `print cad` checks each model sits on its box.
- **Game pieces in the robot file**: `collect.` (an intake), `shoot.` (a flywheel shot: `angle=`,
  `share=`, `spin=`, `speed=`, or a `table=`), `grab.` (a claw). A flywheel's feeder may be a motor or
  a CR servo. Shots fly with air drag and spin. **Shot tables** replace the guesses with how your
  launcher really throws, with scatter.
- **Pretend cameras**: webcams (`camera.KEY = name=..., forward=, up=, pitch=`) that work with
  `WebcamTags` and the SDK's own `VisionPortal`/`AprilTagProcessor` (BIOBUZZ cluster detections, the
  SDK's ftcPose formulas); a pretend Limelight 3A (`limelight.KEY`) that `LimelightTags` and
  `getLatestResult()` code read.
- **Scenario files** (`.sim`, `./gradlew :sim:scenario -Pfile=...`): drive the simulator like a person
  and check what happens (screen text, motors, servos, position, bumps, pieces, cameras, size rules).
  Every scenario also runs as an automatic test; `sim/scenarios/` has examples.
- **Whole-OpMode tests** (`FinderSafetyTest` and others) run on every push (they found the v0.7.3 bug).
- **Robot-file skill** (`skills/robot-file/`): instructions an AI coding agent follows to build your
  robot file from your robot configuration, TeamCode, measurements, photos or CAD, then check it.
  `./gradlew :sim:fromConfig -Pconfig=...` drafts the file from the Control Hub's configuration XML.
  Guide: [docs/guides/robot-file-skill.md](docs/guides/robot-file-skill.md).
- **Four BIOBUZZ starter bots** (REV, goBILDA, AndyMark, Studica) as simulator robots and scenarios,
  with every number's source noted: [docs/guides/starter-bots.md](docs/guides/starter-bots.md).
- **CAD tools** (`tools/cad/robot_cad.py`, Python with build123d): read a whole-robot STEP file into a
  parts list with seller part numbers, find which motor drives what, and write one STL per moving
  group. **Launcher program** (`tools/launcher/launcher_lab.py`): works out how a flywheel launcher
  throws from the CAD and writes a shot table.
- **Characterizer** (`CharacterizerOpMode`, `CharacterizeMath`, starter kit `Characterizer.java`):
  measures how the drive, turning, lifts/arms and flywheels really move and fits their feedforward
  numbers (kS, kV, kA, kG, coasting); shows the lines to copy and saves each test's log.
  `./gradlew :sim:fit -Plog=... -Pwrite` puts the real numbers into your robot file.
- **`Feedforward`** (control): power = kS x sign(speed) + kV x speed + kA x speeding-up + kG, with
  battery scaling.
- **`TagGroup`** and `LimelightTags.groups(...)`: a Limelight also reports each row of tags as ONE
  target named like the webcam's cluster ("RED SCORING", ...), so `camera.target("RED SCORING")` works
  with either camera.
- CI runs the simulator tests and checks the parts page is current.

### Changed

- Tutorial 18 and the examples aim at a BIOBUZZ CELL group (they used last season's tag 20) and show
  "Targets seen".
- Docs: `distanceIn` is flat in the camera's own view; the SDK's BIOBUZZ cluster aiming point is about
  9 in beyond the tag row, not the CELL opening; a webcam reports a clustered tag only as its cluster.
- Finders: holding START opens help while running too (it only worked in INIT).
- Finder results and Characterizer logs go to the folder in the Java setting `ftchelper.dataDir` when
  it is set (the simulator uses it); on the robot the folder is unchanged.

### Fixed

- Characterizer safety: it stops when something pushes but does not move (each drive wheel on its own,
  a lift going up or down), when a lift move runs out of time, when a wheel turns the wrong way, at the
  lift's soft limits whatever the power, and on GUIDE or START; a drive roll ends at `maxDriveCounts()`
  from where it started; every motor is stopped even if one fails.
- Fit tool: keeps Windows line endings, notes and motor names with spaces; skips bad lines; leaves out
  poor fits (`-Pforce` uses them); never adds a motor; keeps a `.bak`.

## v0.7.3 - 2026-10-16

### Fixed

- **Every finder crashed at INIT in v0.7.2** (the help-key code called itself without end). Found by
  the new simulator on its first run. A test now covers it.

## v0.7.2 - 2026-10-16

### Fixed (Codex "Astra" and Fable reviews of the help page)

- After START and after help closes, a finder ignores gamepad 1's sticks, triggers and held buttons
  until they are let go once (`FinderOpMode.inputsReady()`), so a finger already down cannot restart
  a motor, a speed test, aiming or driving.
- Drive Tuner: GUIDE (or START) stops a moving test at once and opens help; the test is not measured.
  The help page uses the real test distance.
- Help also opens by holding START 1 s, for controllers whose GUIDE button never reaches the app.
- `helpLines()` has a default, so a team's own finder still compiles.
- Flywheel Finder: after help, the motor is back in step 1's set-up (a new top-speed test is right).
- `PositionServo` slow moves never jump the rest of the way after a pause in updates.
- Help wording: what really stops (motors; servos hold, the camera runs), LOW/HIGH end names,
  step sizes, homing after help; every finder's Javadoc names the help key.

## v0.7.1 - 2026-10-16

### Added

- Finders: **GUIDE = help page** (every button and the steps), in INIT or while running. While it is
  open, the finder's buttons pause and everything that moves stops. New `FinderOpMode.helpLines()`
  and `pause()`.

## v0.7.0 - 2026-10-16

### Added

- **Finders** (new package `finders`): ready-made OpModes that measure the numbers your code needs
  and show the code lines to copy (also saved in `/sdcard/FIRST/ftc-helper/finder-results.txt`):
  `ServoFinderOpMode` (servo ends and positions), `MotorFinderOpMode` (limits, positions, top speed),
  `FlywheelFinderOpMode` (top speed, speed-control gains, recovery time), `DriveTunerOpMode` (wheel
  size by push and drive tests, strafe correction), `ShotTunerOpMode` (builds the shot table: speed,
  hood, distance from the camera, single or continuous shots), `AimTunerOpMode` (camera offset).
  Shared parts: `FinderOpMode`, `FinderResults`, `FinderMath`, `Chooser`, `ShotPoints`.
- `Turret.cameraOffset(deg)`; `Launcher.getHood()`, `Launcher.hasTable()`; `Flywheel.getMaxRpm()`;
  `PositionServo.getTargetDegrees()`.
- Starter kit: `ServoFinder`, `MotorFinder`, `FlywheelFinder`, `DriveTuner`. Examples:
  `ExampleShotTuner`, `ExampleAimTuner`. Tutorial 21 and the [finders guide](docs/tuning/README.md).

### Changed

- `AimController.offset` docs: it is where the target sits in the camera's view when the launcher is
  aimed (left = +). The code is unchanged.

### Safety and correctness (Codex "Astra" and Fable reviews, before release)

- Servo Finder: nothing moves until you choose a start point and press A; the servo stays between
  the marked ends (LB to go past); a position outside the ends is noted.
- Flywheel Finder: the A press that chooses the motor does not start the wheel; X reverses the
  wheel; a backward encoder is reported instead of guessed as `.reversed()`.
- Shot Tuner: the flywheel is off at START (LB on); hold-RT shooting stops after B, a jam or a
  "gave up"; speed and hood stay inside the hardware's limits, and a hood never moved starts at a
  real angle.
- Drive Tuner: a stuck or timed-out move is not measured; the push test checks every wheel agrees
  and lets the wheels roll freely; new numbers are used at once; the moves run outside button actions.
- Aim Tuner: X homes a turret; LB stops the flywheel; the aim restarts fresh after A.
- Results: one device's lines no longer delete another's; the save result shows on the screen.

## v0.6.0 - 2026-10-15

### Added

- **`EasyTeleOp`** (new package `teleop`): a whole TeleOp where you add only your mechanisms, buttons
  and per-loop code. Driving, field-centric switch, "forward" from autonomous, match timer buzzes,
  tuning menu, debug telemetry, warnings and stopping everything come with it.
- **`RobotConfig`** (core): the drivetrain, autonomous tuning and IMU described once.
  `EasyTeleOp` and `EasyAuto` both read it from `robotConfig()`.
- **`DriverControls`** (drive): standard stick driving for mecanum and tank, slow trigger,
  field-centric switch. Usable on its own.
- Tutorial 20 (Easy TeleOp) and its program; module page `docs/modules/teleop.md`.

### Changed

- `EasyAuto`: `driveConfig()`, `autoDriveConfig()` and `createImu()` are no longer required; return
  `new RobotSettings()` from `robotConfig()` instead. Old autonomous code that overrides them still works.
- Starter kit: `RobotSettings` extends `RobotConfig`; `MainTeleOp` is built on `EasyTeleOp`
  (about 40 lines of code instead of 109, same buttons); `StarterAuto` uses `robotConfig()`.
  A tank drivetrain now needs only `DriveConfig.tank()` in `RobotSettings`.
- Tutorial `RobotSettings.config()`; tutorial 16 uses it and preselects tutorial 20's TeleOp.
- Debug telemetry: START + BACK together, in either order. BACK alone resets "forward" when it is
  let go, with one buzz, so the chord can never reset it by accident.
- Settings (tuning menu, profile) are saved on a background thread: the robot loop never waits.

### Fixed (Codex "Astra" and Fable reviews)

- `DriverHeading` no longer loses autonomous's heading on INIT, STOP, INIT again; it is cleared at
  START (`forgetSaved()`).
- `EasyAuto`: `startHeadingDeg()` is mirrored for RED like the routes. A missing IMU gives a clear
  message instead of a crash. An error while stopping no longer hides the program's own error
  (same in `EasyTeleOp`).
- Opening the tuning menu runs the "release" actions of held driver buttons
  (`ControllerBindings.releaseAll()`), so nothing started by a held button keeps running.
- `MecanumDrive` / `TankDrive`: one failing motor no longer keeps the others from getting their power (or stop).
- `DriverControls.drive(...)` and `tank(...)` for custom driving; `EasyTeleOp.configureDriving(...)`.
- The IMU is read for the debug heading line only when debug is on.

## v0.5.0 - 2026-10-15

### Added

- `DriverHeading` (drive): field-centric "forward" continues from where autonomous ended, so drivers
  do not need to reset it at the start of TeleOp. `EasyAuto.startHeadingDeg()` for robots that do not
  start facing straight away from their driver. `PoseStore.ageSec()`.

### Changed

- Starter TeleOp and tutorial 12's TeleOp start in robot-centric mode; Y turns field-centric on.
  Both use `DriverHeading`.

## v0.4.2 - 2026-10-15

### Changed

- Plain-language comments through the whole library, every example and tutorial program, and the
  code blocks in the docs, written for new programmers. Style: [docs/commenting-style.md](docs/commenting-style.md).
- Slow-code alarms (`getSlowActionWarning`, `getSlowUpdateWarning`) now go away 5 s after the last slow event.
- Starter TeleOp: hold START and press BACK for debug telemetry. BACK alone still resets "forward";
  with START held it no longer also resets it.

### Fixed

- `AutoRoutine`: a step cut short by the park time says "cut short (time for park)", not "done" or "timed out".
- `EasyAuto`: STOP in INIT no longer overwrites the alliance and heading saved for TeleOp. A profile
  change in INIT rebuilds the mechanisms too, not only the drive. `createSubsystems()` may return null,
  and if it throws, the wheels are still stopped.
- `MatchTimer`: a cue at exactly the full length runs; works with any clock value.
- `Flywheel`: the follower gets the `pidf` gains whether `pidf` is called before or after `follower`.
- `Launcher.shoot` with no shot speed says so at once ("no shot speed ...").
- `RobotTelemetry.setMinIntervalMs`: warnings from skipped loops are kept for the next send.
- `BackgroundWorker`: an error without a message is reported by its name, not "null"; a missing SDK
  class no longer stops the worker.
- `WebcamTags` / `LimelightTags`: `close()` then `start()` again works like new (exposure is sent again;
  the first Limelight frame is not taken for an old one).
- `HardwareCheckOpMode`: the first nudge of a servo with no known position starts from 0.5.
- Examples: tutorial 07's F gain and tutorial 17's manual speed cannot go below 0; tutorial 12's
  autonomous does nothing if STOP is pressed in INIT.

## v0.4.1 - 2026-10-15

### Fixed (non-blocking audit)

- `LimelightTags`: the pipeline switch and `setRobotHeading` are network requests that wait for an
  answer; they now run on a background thread, so they never slow the loop (heading: only the newest is sent).
- `WebcamTags`: manual exposure settings (USB requests) are applied in the background.
- `HardwareCheckOpMode`: IMUs are started in INIT, not in the loop.
- Tutorial 10: the start delay no longer uses `sleep()`; waiting loops call `idle()`.

### Added

- `BackgroundWorker` (util): slow jobs off the robot's loop.
- Slow-code alarms: `ControllerBindings.getSlowActionWarning()` (actions over 20 ms) and
  `Subsystems` warns when a part's `update()` takes over 25 ms.
- Every intentionally blocking method says BLOCKS in its Javadoc.
- Guide: [Non-blocking code](docs/guides/non-blocking.md). `tools/check_blocking.py`, run on every push.

## v0.4.0 - 2026-10-15

### Added

- **Mechanism helpers** (`mechanism`): `PositionMotor` (named positions, PID, limits, homing switch,
  slow zone, manual with hold, units, tunable), `SpinMotor` (in/out/stop, jam back-out),
  `PositionServo` (named positions, degrees, slow moves, arrival estimate), `SpinServo` (CR servo, timed runs, angle sensor).
- **Launcher kit** (`launcher`): `Flywheel` (RPM, hub speed control, ready with settle time, shot detection),
  `ShotTable`, the `Feeder` interface with `MotorFeeder` and `ServoFeeder`, `Turret` (degrees, safe way
  round inside limits, field-relative aim, homing), and `Launcher` (feeds only when every check is ready, gives up with a reason).
- **Vision** (`vision`): `TargetSource` interface, `WebcamTags` (SDK 12 single tags and clusters),
  `LimelightTags` (Limelight 3A), `TargetObservation` (bearing + = left), `AimController` (no aim on stale/missing targets).
- **Easy autonomous** (`auto`): `AutoRoutine` (named steps, mirroring for RED, park reserve, report),
  `EasyAuto` base class (INIT menu, placement text, timer, delay, cleanup, TeleOp hand-off), `AutoStep`, `AutoContext`.
  Mechanisms provide ready-made steps (`goToStep`, `startStep`, `shootStep`, `aimStep`...).
- **Match** (`match`): `Alliance`, `MatchTimer` (cues and gamepad buzzes), `InitMenu`, `MatchMemory`.
- **Core** (`core`): `Subsystem` interface and `Subsystems` group, `Profile` (PRACTICE/COMPETITION, saved), `SettingsFile`.
- **Tuning** (`tuning`): `Tunable`, `PidTunables`, `TuningMenu` (gamepad menu, PRACTICE only, saved on the hub).
- **Telemetry**: `RobotTelemetry` (standard and debug levels, warnings on top, rate limit).
- **Safety**: `JamDetector`.
- **Testing**: `HardwareCheckOpMode` (lists and tests every configured device).
- `AutoDrive.setStopCondition(...)`; the simulation constructor is now public.
- Examples: `ExampleDriveIntake` (mecanum + slow toggle + intake on at start, stop/start/reverse), the
  6-file **starter kit**, tutorial programs 14-19.
- Docs: module pages for every new package, guides (architecture, profiles, tuning, easy autos, testing
  procedures, new season, extending, the drive+intake example), the starter kit page, tutorials 14-19,
  diagrams (Mermaid and SVG).

### Changed

- Built and tested against FTC SDK 12.0 with the `Vision` artifact (compileOnly) for the vision classes.

### Checked

- Full outside reviews by Codex ("Astra") and Fable before release. Fixed from their findings:
  turret homing (already-on-switch, timeout with fault, slow manual before homing), out-of-range turret
  targets never count as aimed, `Turret.aimAtTarget` (fresh pictures only, each once), servo arrival
  estimate when the same target is re-sent, `Launcher.stop()` stays OFF (new IDLE state), cleanup that
  stops every part even if one throws (Launcher, EasyAuto, AutoRoutine), Limelight picture time
  includes its own latency, one distance meaning for both cameras (along the floor), old camera
  targets dropped after 500 ms, flywheel follower without an encoder is switched off, flywheel stop
  coasts, a new `shoot()` clears a feeder jam, `AimController.turnPower` uses the drive's sign
  (`ccwPower` added), `AutoRoutine` no longer mixes step-building and running waits, `EasyAuto`
  applies a profile changed in INIT and has `mirrorForRed()`, `PositionMotor.units()` order check,
  typo'd position names warn instead of crashing, missing switch names warn, hardware check stick
  deadband, tuning-menu buttons no longer also drive the robot in the examples.

## v0.3.0 - 2026-10-15

### Added

- **13 hands-on tutorials** in `docs/tutorials/`, from a first OpMode to a full robot structure and
  testing without a robot. Each has a complete program in `examples/.../tutorials/` that the build
  compiles, plus "Run it", "If something goes wrong" and "Try this" sections.
- Tutorial 12's example robot (`Robot`, `Lift`, `LiftHeights`, `Claw`, `MainTeleOp`, `MainAuto`) and
  tutorial 13's tests (`LiftHeightsTest`), run by the build.
- `tools/check_docs.py`: checks links, heading links, that every public class is documented, and that
  every tutorial program is used. Runs on GitHub with every push.
- Module pages link to the tutorials that teach them.

### Changed

- The old "first TeleOp" and "first autonomous" pages are replaced by tutorials 04, 05 and 09.
- Contributing: every change now also updates the tutorials (step 5 of 6).

## v0.2.0 - 2026-10-15

### Added

- **Standard (tank / differential) drive**, 2 or 4 motors: `TankDrive` (arcade and tank style),
  `DifferentialMixer`, `DriveConfig.type`, and the factories `DriveConfig.mecanum()`, `tank()`, `tankTwoMotor()`.
- `AutoDrive` works with standard drive too: `move` forward/back, `turn`, `turnTo`.
  Sideways moves and `moveWithTurn` give a clear error on a standard drive.
- `DriveConfig.validate()` and `hasBackMotors()`. `MecanumDrive` and `TankDrive` refuse the wrong config type.
- `ExampleTankTeleOp`. `MotorDirectionCheck` now works for every drive type.

### Changed

- Built and tested against FTC SDK **12.0** (the 2026-27 BIOBUZZ release). Still works with 11.2.1.
- README rules check now cites the 2026-27 manual (R304 reuse, R105 B hard stops).
- Package renamed to `io.github.jasoncross.ftchelper` (was `org.octobots.ftchelper` before the first push).

## v0.1.0 - 2026-10-15

First version. Built and tested against FTC SDK 11.2.1.

### Added

- **hardware:** `Hw` (device lookup with a list of real names on error), `MotorSetup`, `ServoSetup`, `ImuSetup`, `BulkReads`.
- **gamepad:** `ControllerBindings` (press, release, hold, toggle, trigger press/hold/axis, held-at-START guard),
  `StickShaping` (deadband, curve, slow-mode trigger), `ToggleRumble`, `AimRumble`.
- **drive:** `DriveConfig`, `MecanumDrive` (robot-centric and field-centric), `ReverseDrive`, `MecanumMixer`,
  `AutoDrive` with `AutoDriveConfig` (encoder moves, move-while-turning, IMU turns), `MotionMath`, `StallDetector`.
- **control:** `PidController` (with feedforward, integral limit, angle mode, tolerance), `SlewRateLimiter`.
- **telemetry:** `TelemetryHelper`.
- **safety:** `SafeMotor` (soft limits, limit switches, homing, slow zone, PID moves), `SoftLimits`.
- **util:** `MathUtil`, `Angles`, `LoopTimer`, `FieldPose`, `PoseStore`.
- Example OpModes: `ExampleTeleOp`, `ExampleAuto`, `MotorDirectionCheck`.
- Docs for every class and method, set-up and update guides, troubleshooting.

### Checked

- Outside review by Codex ("Astra") before release. Its 10 findings were fixed: AutoDrive power limit,
  no turning after a stall, one time limit for move-and-turn, true diagonal distance, safe homing for
  `SafeMotor`, slew reversal, PID derivative at the -180/180 seam, IMU start check, held-button guard,
  rumble docs. Robot simulation tests were added for `AutoDrive` and `SafeMotor`.

### Changed from last season's robot code

See [Coming from last season's code](docs/from-last-season.md).
