# Architect Calculator

A focused, offline Android calculator for architects and site work, extracted
from the Vishwakarma/ArchitectOS calculator workflow.

## Features

- Standard expressions with parentheses and operator precedence
- Feet and inches input (`10′ 6″`)
- Automatic running-length, area, and volume detection
- Simultaneous metric and imperial results
- Flat Carbon-inspired interface with the HC Works orange accent
- Portrait phone layout, haptic keypad, and no network permission

Examples:

- `10′ 6″ × 20′` → 210.00 ft² / 19.51 m²
- `3 × 4 × 5` → 60.00 m³ / 2,118.88 ft³
- `(2 + 3) × 4` → 20.00 m²

## Build

On macOS or Linux:

```sh
./gradlew testDebugUnitTest assembleDebug
```

On Windows:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Identity

- App name: Architect Calculator
- Package: `in.hcworks.architectcalculator`
- Developer: Human Centric Works
- Website: https://hcworks.in

Developed by Holagundi Works · [office@hcworks.in](mailto:office@hcworks.in) · Made in Hosapete 🇮🇳
