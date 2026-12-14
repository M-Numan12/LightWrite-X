# LightWrite X

**Intelligent Optical Communication and Offline Emergency Assistance System**

An offline-first Android application built in **Kotlin**, **Jetpack Compose (Material 3)**, **MVVM Clean Architecture**, **CameraX**, **Camera2 Torch API**, **Room Database**, **DataStore**, and **Fused Location Provider**.

---

## Opening & Running in Android Studio

1. Open **Android Studio** (Ladybug / Koala / Meerkat or newer with JDK 17+).
2. Click **File → Open...** and select the folder `c:\LightWrite-X`.
3. Wait for **Gradle Sync** to finish automatically (uses Gradle `8.9`, AGP `8.7.2`, Kotlin `2.0.21`, KSP `2.0.21-1.0.27`, `minSdk = 26`, `compileSdk = 35`).
4. Select an **Android physical phone** (recommended for flashlight + camera testing) or an **Android Studio Emulator** (API 26–35).
5. Click **Run ▶**.

> **Tip for testing on a single phone or Emulator:**
> - **Optical Receiver** includes a **Simulate Optical Signal** button to test live adaptive decoding and waveform visualization without a second phone.
> - **Emergency SOS** includes a **Simulate Impact** button to safely demonstrate the 15-second SOS countdown, cancellation, one-time GPS capture, SMS fallback, and Nearby Optical SOS without dropping your device.
> - **Performance Lab** includes a one-click **Adaptive vs Fixed Benchmark Suite** for FYP experimental evaluation.

---

## Architecture & Implemented Modules

- **`core/`**: Constants (`AppConstants`, `MorseConstants`, `EmergencyConstants`), Material 3 dark/light theme, permissions, utilities, and Jetpack Compose navigation.
- **`data/` & `domain/`**: Room database (`trusted_contacts`, `messages`, `emergency_events`, `communication_logs`, `app_settings`), DataStore preferences, repositories, and use cases.
- **`features/morse/`**: International Morse alphabet, bidirectional Text ↔ Morse converter, timing pulse generator, and Morse history.
- **`features/sender/`**: Camera2 LED torch transmitter with configurable dot unit duration (`100–500 ms`), optional CRC-8 checksum framing, visual pulse feedback, and quick Optical SOS.
- **`features/receiver/` & `features/recognition/`**: CameraX Y-plane ROI luminance analyzer, 3-point median `NoiseFilter`, hysteresis `AdaptiveThreshold` (with Fixed-threshold comparison mode), `SignalDetector`, `SignalProcessor`, and `PatternRecognizer`.
- **`features/fall_detection/`**: Accelerometer + gyroscope `ImpactDetector` (free-fall + high-G spike + post-impact stillness) running inside a foreground `FallDetectionService`.
- **`features/location/`, `features/sms/`, `features/emergency/`**: One-time GPS capture (never continuous tracking), direct `SmsManager` + safe `ACTION_SENDTO` SMS composer fallback, 15-second cancellable SOS countdown, and Nearby Optical SOS beacon.
- **`features/trusted_contacts/`, `history/`, `performance/`, `settings/`, `security/`**: Full CRUD trusted contacts, audit history with deletion controls, FYP Adaptive vs Fixed accuracy evaluator, Android Keystore AES-256-GCM `SecurePreferences`, and privacy/limitation disclosures.

---

## Important Safety & Platform Notes

- Remote SMS delivery requires cellular network service; without cellular service, use **Nearby Optical SOS** within optical line of sight.
- Sensors detect **severe phone impact**, not guaranteed human body falls.
- GPS coordinates are captured **once** upon SOS trigger (never tracked continuously).
