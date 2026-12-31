# Stopwatch for Android

A small, completely offline analogue stopwatch inspired by the Classicfoo timer. The monochrome dial has a red sweeping second hand, a digital centisecond readout, Start/Pause/Resume, Reset, and up to 1,000 lap splits. The newest lap appears first.

Timing comes from Android's monotonic elapsed realtime clock, not the display refresh rate or wall clock. State is saved locally at each control action and when leaving the screen. A running stopwatch continues while backgrounded, screen-locked or after an app-process restart on the same boot; a device reboot safely pauses at the last saved checkpoint rather than inventing a duration. No permissions, network access, notifications, or background service are required.

Builds and signed debug APKs are published with GitHub Actions for Obtainium. On a Java 17 system, the pure timing tests run using the commands in the workflow.
