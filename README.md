# RU Blocker

RU Blocker is an Android X-Ray overlay prototype for inspecting the visible UI of one selected installed app.

## What it does
- Lists launchable apps installed on the device.
- Lets the user select one target app.
- Uses an explicitly enabled Android Accessibility Service to read the target app's **visible accessibility node tree**.
- Draws translucent cyan rectangles over the screen bounds reported for those accessible nodes.
- Leaves the selected app itself visible and its controls untouched.

## Setup
1. Install RU Blocker.
2. Select the app to inspect.
3. Open Android Settings from **Enable X-Ray Accessibility**.
4. Enable **RU Blocker X-Ray**.
5. Return to RU Blocker and open the selected app.

## Important limits
This is not a source-code viewer or a full APK decompiler. Android only exposes UI nodes that the target app makes available through Accessibility. Custom-drawn canvases, inaccessible controls, secure screens, and private app internals may not appear. The overlay cannot change the target app's own alpha/transparency; it adds a translucent outline layer above accessible UI elements.

The accessibility permission is powerful. Enable it only if you understand and want this inspection behavior. RU Blocker does not collect or transmit inspected content.

## Build
The GitHub Actions workflow builds a debug APK with JDK 17, Gradle 8.9, and Android SDK.
