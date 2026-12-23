# HARYVO Universal VFD Programmer

Android application foundation for Neelkanth crane-drive engineering records and VFD parameter references.

## Current modules
- Splash and app access screen.
- Model-wise offline parameter reference and search.
- Parameter backup copy/share and crane backup folders.
- Motor and three-phase electrical calculators.
- Starter fault reference.
- Crane inspection checklist with shareable text report.
- **Drive SR.No database:** add, search, list, inspect deep details, brand-wise summary, export register, and append service-history notes. Records are currently stored locally on the device.
- **DBR preliminary calculator:** enter a drive serial number and engineering inputs to estimate theoretical resistance and duty-based average power. It explicitly does not select or approve a resistor part number.
- **Settings starter:** company/app display preferences, home-screen preference, language selection, session timeout preference, sync preferences and app information.
- GitHub Actions debug APK build.

## Drive profiles currently seeded
ABB ACS380; Yaskawa GA700 and V1000; Schneider ATV310, ATV320, ATV340 and ATV71.

## Important engineering and security limits
- Parameter data is reference-only. Confirm exact model, firmware, application and manufacturer manual before changing a drive.
- DBR calculation is preliminary. Final resistor selection requires the exact drive manual's minimum resistance, peak/continuous braking power, duty cycle, braking-unit compatibility, thermal protection and wiring requirements. Never install a DBR from this estimate alone.
- The current Drive SR.No register and inspection records are local. The settings screen stores preferences; cloud backup, admin-controlled user provisioning, biometric lock, notification scheduling, PDF/photo attachment workflow and production-grade sync are not yet implemented by these starter modules.
- The existing cloud backup feature uses Firebase Authentication/Firestore for crane backup folders. Do not treat that as proof that every new module is cloud-synced.
- This build does not perform live USB/OTG serial detection, Modbus RTU reads/writes, live-drive backup/restore or automatic cross-model parameter conversion. Those require validated model-specific communication settings, register maps, scaling, access rules and hardware testing.
- Never write parameters based only on a similar model's list. Use qualified personnel and approved site safety procedures.

## Build
GitHub Actions runs `gradle --no-daemon assembleDebug` and uploads the debug APK artifact.
