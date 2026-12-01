# HV Switch — floating launcher switcher for X08A

A tiny companion app (12 KB source / 25 KB APK) that puts **two floating buttons** on the
X08A screen, so you can hop between HomeView and the stock Xiaomi launcher without touching
the power key.

![screenshot](screenshot.png)

## Why

On the X08A the power key cannot do both jobs at once:

- Mapping `key 116` to `HOME` allows desktop toggling, but the key no longer wakes the device
  (Android 9 only wakes on global keys such as `POWER`, and those never reach the app layer)
- Keeping the native `POWER` mapping keeps wake working, but then there is no way to toggle desktops

So the switch is moved off the power key entirely: a persistent overlay with one button per
launcher. This is a standalone companion; it does not touch HomeView or the system partition.

## What it does

| Button | Action |
|---|---|
| 🏠 (white house) | `io.github.wegooo_cell.homeview/.HomeActivity` |
| ◉ (Mi Home mark) | `com.xiaomi.micolauncher/.Launcher` |

- Two 54dp dark circles, vertically centred on the right edge, 8dp apart
- Real vector icons (no bitmaps): outline house + Mi Home glyph traced to a path
- Runs as a foreground service (`START_STICKY`), restarts on `BOOT_COMPLETED`
- Only permission needed at runtime: `SYSTEM_ALERT_WINDOW`

## Install

```sh
adb install HVSwitch.apk
adb shell cmd appops set dev.pro8.hvswitch SYSTEM_ALERT_WINDOW allow
adb shell am start -n dev.pro8.hvswitch/.MainActivity
```

## Build

Requires `ANDROID_HOME` (build-tools 35, platform android-28) and `JAVA_HOME` (JDK 17).
No Gradle; a single Python script drives aapt2 → javac → d8 → zipalign → apksigner.

```sh
python build.py
```

## Notes

- **Self-signed.** The published APK is signed with a throwaway key
  (`SHA-256 FF:1F:91:97:70:B6:AC:38:A1:14:08:DC:29:0F:90:67:E2:44:B9:1F:E8:82:AA:AE:E5:74:55:CA:F7:4B:EF:31`).
  If it is ever shipped properly it should be signed with the HomeView release key instead.
- Icons are `VectorDrawable` paths, so they stay sharp at any size. The Mi Home mark was
  traced from the official logo and then eroded ~1px so its stroke weight matches the house
  (both land on ~3px at 30dp).
- Both icons are optically centred (bbox offset is intentionally asymmetric: house +0.5px,
  Mi Home −1.0px) rather than geometrically centred.
- The button positions are hard-coded (`Gravity.RIGHT | CENTER_VERTICAL`, `x = 8dp`); making
  them draggable would be the natural next step.
