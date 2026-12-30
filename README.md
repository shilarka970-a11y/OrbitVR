# OrbitVR Web Prototype

A mobile-first camera and hand-gesture interface.

## Features
- Live camera passthrough
- MediaPipe hand landmarks processed in the browser
- Pinch gesture to grab and move floating panels
- Air drawing while draw mode is enabled
- Floating browser preview and note panel
- Switch between front and rear cameras

## Run
Deploy with GitHub Pages, then open the HTTPS site in Chrome on Android. Tap **Start camera and tracking** and allow camera access. Good lighting helps tracking.

## Gestures
- Move your index finger to move the pointer.
- Pinch thumb and index finger on a panel title bar to drag it.
- Pinch a visible button to activate it.
- Turn on Air draw, then pinch and move to draw.

## Limitations
- This is a browser interface, not a system-wide Android launcher.
- It cannot control arbitrary installed Android apps.
- Some websites block iframe embedding; use **Open outside**.
- Camera access requires HTTPS and permission.
- Performance depends on the phone and browser.

## Privacy
The camera stream is processed in the browser. This prototype does not upload or record camera video. The MediaPipe runtime/model are loaded from CDN/Google hosting.

## Inspiration
Independent OrbitVR prototype inspired by the SK Vision concept: https://github.com/Sudhakaran7/SK-Vision
