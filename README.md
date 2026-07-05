# Smart Classroom Device Orchestration System with Integrated Biometric Presence Verification

[![Android](https://img.shields.io/badge/Platform-Android-green)](#)
[![Language](https://img.shields.io/badge/Language-Java-orange)](#)
[![Status](https://img.shields.io/badge/Status-Completed-blue)](#)


A complete Android application for smart classroom orchestration that integrates biometric presence verification (face recognition), automated classroom locking, and Wi‑Fi fencing to improve security and attendance accuracy in educational settings.

Designed and developed in Android Studio using Java. Successfully tested with 10+ students in real classroom scenarios.

---

## Table of Contents
- Project Overview
- Key Features
- System Architecture
- Screenshots (placeholders)
- Prerequisites
- Installation & Setup (Android Studio)
- Usage
- Permissions & Privacy
- Testing & Validation
- Limitations & Future Improvements
- Contributing
- License
- Contact

---

## Project Overview
This project implements a Smart Classroom Device Orchestration System with integrated biometric face recognition for presence verification. It coordinates classroom access (locking/unlocking) and enforces virtual boundaries using Wi‑Fi fencing to ensure devices and access are restricted to authorized users and approved classroom networks.

Primary goals:
- Accurate and privacy-considerate student presence verification using on-device face recognition.
- Automated classroom locking/unlocking based on presence and authorization.
- Wi‑Fi fencing to detect authorized classroom network connection.
- Easy setup and deployment using Android Studio.

---

## Key Features
- Biometric Presence Verification
  - On-device face recognition to verify students before marking attendance.
  - Lightweight model and heuristics for classroom environments.
- Classroom Locking System
  - Lock/unlock classroom controls based on verification and admin rules.
  - Manual override for teachers/administrators.
- Wi‑Fi Fencing
  - Detect and enforce allowed SSIDs for classroom operations.
  - Prevent access when not connected to the approved network.
- Local Attendance Storage & Export
  - Secure local storage of attendance logs with option to export CSV.
- Student & Teacher Roles
  - Role-based UI and actions (student verification vs admin controls).
- Designed for Android (Java) and tested on physical devices.

---

## System Architecture
- Android App (Java)
  - UI Layer: Activities / Fragments for login, verification, admin dashboard, attendance reports.
  - Biometric Layer: Face capture, preprocessing, recognition engine (on-device).
  - Network Layer: Wi‑Fi SSID detection, optional server sync hooks.
  - Storage: Encrypted local DB or file-based logs, CSV export.

Optional components (extendable):
- Backend server for centralized attendance sync and management (not required for basic offline use).
- Remote admin dashboard (web) for multi-room monitoring.

---

## Screenshots
(Add screenshots in the repository at `assets/screenshots/` and update the paths below.)

- ![Login](assets/screenshots/login.png)
- ![Face Verification](assets/screenshots/verification.png)
- ![Admin Dashboard](assets/screenshots/admin_dashboard.png)

---

## Prerequisites
- Android Studio (recommended latest stable version)
- Java SDK compatible with the project (as configured in Gradle)
- Physical Android device (recommended) or emulator with camera support
- Optional: A classroom Wi‑Fi SSID for Wi‑Fi fencing tests

---

## Installation & Setup (Android Studio)
1. Clone the repository:

   git clone https://github.com/Gokul-2004-cm/Smart_Classroom_Device_Orchestration_System_with_Integrated_Biometric_Presence_Verification.git

2. Open Android Studio -> "Open an existing Android Studio project" and select the project folder.
3. Let Gradle sync and resolve dependencies.
4. Configure required project settings:
   - Check `minSdkVersion` and set an appropriate test device/emulator.
   - If using on-device model files, ensure they are placed in `app/src/main/assets/` as described in the project's `docs` or `assets` folder.
5. Connect an Android device or launch an emulator with camera support.
6. Run the app from Android Studio (Run > Run 'app').

---

## Usage
- Teacher/Admin flow:
  1. Open the Admin Dashboard.
  2. Configure classroom SSID(s) for Wi‑Fi fencing.
  3. Manage student profiles and enroll face data (if enrollment is manual in-app).
  4. Set locking policies and overrides.

- Student flow:
  1. Launch the app on a classroom device.
  2. Connect to the classroom Wi‑Fi.
  3. Use the face verification screen to authenticate presence.
  4. On successful verification, the app records attendance and triggers classroom unlocking if policy allows.

Example command to export attendance:

```bash
# From within the app: Export > Save CSV to Downloads
```

---

## Permissions & Privacy
This app uses sensitive device capabilities. Ensure you understand and request the following permissions at runtime:
- CAMERA — for face capture and verification.
- ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION — sometimes required for Wi‑Fi SSID access on newer Android versions.
- WRITE_EXTERNAL_STORAGE / READ_EXTERNAL_STORAGE (or scoped storage alternatives) — for exporting attendance CSVs.

Privacy best practices implemented/suggested:
- Face recognition performed on-device; avoid sending raw face images to external servers.
- Store only minimal biometric templates necessary for recognition, and encrypt stored templates and attendance logs.
- Provide admin controls to delete enrolled biometric data per student.
- Communicate clearly to students/parents how biometric data is stored and used; obtain explicit consent where required by local regulations.

---

## Testing & Validation
- The app was tested in classroom environments with 10+ students across multiple Android devices.
- Tests covered:
  - Face capture and recognition accuracy in typical classroom lighting.
  - Classroom locking/unlocking policies.
  - Wi‑Fi fencing detection across different SSID scenarios.
  - Attendance logging and CSV export.
- Recommended test checklist before deployment:
  - Enroll several student faces and try recognition at different angles and lighting.
  - Test lock/unlock scenarios with policy changes and manual overrides.
  - Confirm Wi‑Fi fencing behaves as expected with SSID changes or no network.

---

## Limitations & Future Improvements
- Current face recognition model is optimized for on-device speed; accuracy may vary by device and lighting.
- No centralized backend included out-of-the-box (consider adding for multi-classroom sync).
- Privacy: add stronger governance workflows for consent and data retention policies.
- Potential improvements:
  - Add liveness detection to reduce spoofing risk.
  - Support 2FA or teacher confirmation for high-security use cases.
  - Add remote admin web dashboard for monitoring multiple classrooms.

---

## Contributing
Contributions are welcome. Suggested ways to contribute:
- Report issues or feature requests via GitHub Issues.
- Submit pull requests with bug fixes or feature improvements.
- Add documentation, tests, or example datasets (with synthetic or consented data only).

When contributing, please:
- Fork the repository
- Create a feature branch
- Open a pull request describing your change

---

## License
Specify your license here (e.g., MIT, Apache-2.0). If you don't have one yet, consider adding a LICENSE file.

---

## Contact
Project maintained by: Gokul-2004-cm
- GitHub: https://github.com/Gokul-2004-cm
- For questions or collaboration, open an issue or pull request.


Thank you for using this project — good luck deploying your smart classroom solution! If you'd like, I can add a README banner image, generate badges, or tailor the Installation section to a specific Android Studio and Gradle configuration. Just tell me what you'd like next.