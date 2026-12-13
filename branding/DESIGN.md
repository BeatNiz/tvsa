# TVSA

Follow the [official JDF guide](https://gitlab.com/Jupiterdataflow/jdf-solutions/-/blob/main/DESIGN.md) and its Android section for all new UI. The default is JDF light. The original artwork and screenshots below document the earlier themes.

## TVSA product icon

The Android launcher and splash screen combine the official Jupiter artwork with a checked monitor at the lower right. Keep the original PNG and the in-app header unchanged. Position the foreground within the central 66-unit circle on the 108-unit adaptive canvas. The Android 13 themed icon uses a separate silhouette with negative space for the check. Notifications use the monitor alone for legibility at 24 px.

## Historical theme reference

### B-ATVSS — Jupiter edition

The global app logo and launcher foreground use the exact user-supplied Jupiter/monitor/checkmark PNG, preserved without image edits in drawable-nodpi/app_logo.png and branding/BATVSS-icon.png.

Android composes this transparent image over a navy #071A30 background. The adaptive foreground is centered with proportional 18% insets on every side, leaving room for launcher masks. Android supplies the round, squircle or other device-specific outline; no fixed border is baked into the artwork.

The app header uses the same image. The notification small icon remains monochrome as required by Android. The previous vector design is retained as BATVSS-icon-previous.svg for history only.

JDF Solutions reference: https://www.jdf.solutions/. Warm orange/peach palettes and serif headings retain the JDF-inspired appearance, with Light, Dark and System modes. App-owned text remains English.
