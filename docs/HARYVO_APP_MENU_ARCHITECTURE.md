# HARYVO Universal VFD Programmer — Product & Menu Architecture

## Product direction
An original, professional industrial-electrical application. Use references only for feature inspiration; do not copy another app's screen layouts, iconography, wording, or visual identity.

## Experience principles
- Online-first account access with offline-capable technical content and tools.
- Admin-controlled user provisioning: no public self-registration.
- A single Admin role can create, edit, deactivate, reset, and revoke users.
- Standard users can use permitted tools and their own records, but cannot manage accounts.
- Premium, restrained industrial visual system: deep graphite/navy surfaces, warm amber accent, clear typography, consistent custom line/duotone icons, generous spacing, accessible contrast.
- Do not claim live VFD read/write until a supported adapter/protocol implementation has been built and tested on hardware.

## Authentication and roles
### Sign-in
- Username + password login screen.
- The visible administrator username is `admin`.
- Do not hardcode the administrator password in source code or ship it in the APK.
- Provision the first administrator securely in Firebase Authentication / trusted backend, then map the account to an Admin role using protected server-side claims or protected role data.
- Firebase Authentication normally signs in with email/password; if the product requires username/password, implement a secure username-to-auth-identity mapping on a trusted backend. Never query or expose a public user directory to resolve passwords.
- Disable public account creation. Only Admin can create accounts through a trusted backend function.
- Enforce role permissions in Firestore Security Rules and backend functions, not only by hiding UI controls.
- Require internet for sign-in, account creation, role changes, and cloud sync. Previously downloaded/offline-approved content and local tools may remain available after a successful sign-in, subject to a configurable session policy.

### Admin menu
1. User Management
   - Create user
   - View/search users
   - Edit display name / assigned username
   - Reset password / send secure reset flow
   - Activate / deactivate
   - Revoke sessions / disable account
2. Content Management
   - Review/import verified manuals and drive data
   - Publish content updates
3. Cloud & Audit
   - Backup/sync status
   - User activity and admin audit log
4. App Settings
   - Offline cache policy
   - Data/version information

### Standard user menu
- My profile
- My backups and crane folders
- Downloaded manuals
- Offline content status
- Sign out

## Primary navigation
Bottom navigation: Home | Library | Tools | Projects | Profile

## Home dashboard
- HARYVO brand header and global search
- Continue Recent Work
- Featured VFD Library entry
- Quick actions: Drive Fault, Manuals, Backup, Motor Calculator
- Work status summary: pending inspections, panel jobs, recent reports
- AI Assistant entry
- Sync/offline status indicator

## Main menu and submenus

### 1. VFD Library
- Browse by manufacturer
- Browse by series/model
- Filter by voltage, phase, kW/HP, current
- Drive overview and nameplate details
- Parameter groups
  - Basic setup
  - Motor data
  - Command/reference source
  - Digital/analog I/O
  - Protection
  - Communication
  - Special/application functions
- Fault and alarm list
- Related documents
- Related wiring diagrams
- Save model to favourites
- Download model pack for offline use

### 2. Manuals & Documents
- Manufacturer index
- Model/series index
- Document types: user, installation, programming, hardware, communication, service
- PDF viewer
- Download / remove offline copy
- Search within downloaded PDF where supported
- Version, language, source URL, publication date
- Report incorrect or missing document
- Import/admin publishing workflow
Only legally accessible, authentic manufacturer documents should be distributed. Do not scrape or repackage third-party copyrighted libraries without permission. DriveFault-style app is a discovery/reference source, not proof of redistribution rights.

### 3. Drive Faults
- Search by code or text
- Select manufacturer → series → model
- Fault description
- Possible causes
- Safe checks / diagnostic sequence
- Corrective action
- Related parameters and manual page reference
- Save to service notes
All technical entries must be model-specific and source-verified; show source and revision. Include safety warnings and never advise bypassing protective functions.

### 4. Drive Setup
- New drive setup wizard
- Motor nameplate entry / optional OCR scan
- Control mode
- Command source
- Speed reference source
- Acceleration/deceleration
- Limits and protection
- I/O assignment
- Communication settings
- Review checklist
- Save setup sheet
Actual parameter write requires supported hardware/protocol, explicit confirmation, and verified model compatibility.

### 5. Backup & Compare
- Create backup
- Select drive make/model
- Enter crane SR / project
- Save parameter list and notes
- Multiple backups per crane folder
- Compare two backups
- Copy selected values
- Restore/export
- Local storage
- Manual cloud upload/download and sync status
Never imply a backup was read from a connected drive unless a verified read operation occurred.

### 6. Motor Tools
- HP ↔ kW
- RPM ↔ synchronous speed / pole estimate
- Frequency and speed calculator
- Full-load current reference (clearly marked estimate; nameplate/manufacturer data takes precedence)
- Motor nameplate record
- Motor library
- Star/delta reference
- Cable / overload / protection calculators with assumptions and applicable standards shown

### 7. Inspection
- Inspection templates
- Crane / panel / drive identification
- Electrical checklist
- Photo attachments
- Pass / fail / not applicable
- Observation and corrective action
- Inspector and date
- Signature / approval workflow (if enabled)
- Save draft offline
- Submit/sync online
- Export PDF

### 8. Panel Orders & Monthly Planning
- Monthly order register
- Order number / customer / panel description / quantity
- Order received date
- Slip issued checkbox + date
- Panel ready checkbox + date
- Pending material / work note
- TPI required / TPI date / status
- Responsible person
- Monthly totals and pending summary
- Month-end report export (PDF/Excel)

### 9. Reports
- Service report
- Installation / commissioning report
- Load test report
- Inspection report
- Panel production report
- TPI report
- Monthly summary
- Attach photos and supporting documents
- PDF / spreadsheet export
- Search and archive by crane SR, customer, date, and report type

### 10. Projects & Crane Folders
- Crane SR-wise folders
- Customer / site / capacity / crane type
- Electrical and mechanical document sections
- Drive backups
- Inspection and test records
- Photos
- Service history
- Pending actions

### 11. AI Assistant
- Ask in Gujarati, Hindi, or English
- Explain verified manual sections
- Explain model-specific fault codes
- Guide parameter setup with source citations
- Explain uploaded wiring diagrams
- Motor calculations
- Draft inspection/service reports from user-provided data
- Search the app's licensed/verified content library
- Show source, model, and confidence/limitations
AI must not invent parameter values, claim a live drive diagnosis without telemetry, or replace lockout/tagout and qualified electrical work. If no verified source is available, say so.

### 12. Electrical Tools
- Cable sizing reference
- MCB/MCCB selection reference
- Overload relay setting reference
- Contactor selection reference
- Transformer / control supply calculations
- Resistor / braking resistor reference
- Unit conversions
Each calculator must show inputs, assumptions, formula, result, and engineering caveats.

### 13. PLC / HMI
- Manufacturer/model library
- Manuals
- Fault references
- Ladder logic notes/library
- I/O list
- Project attachments
No PLC online programming until supported hardware and vendor protocol support are implemented.

### 14. Wiring & Diagrams
- Power circuits
- Control circuits
- Hoist / cross travel / long travel references
- VFD connection diagrams
- Brake and limit-switch circuits
- Load-cell wiring references
- Annotated project diagrams
Show voltage, terminal labels, model applicability, and source/revision.

### 15. USB / Communication
- Adapter compatibility list
- USB OTG detection
- Supported USB-serial chipsets
- Modbus RTU settings
- Connection diagnostics
- Read-only test first
- Live read/write only after protocol, safety, and hardware validation
- Connection logs

### 16. Settings & Support
- Profile and password
- Language
- Theme
- Download/cache management
- Sync settings
- App version and database revision
- Help / feedback
- Privacy and terms

## Content governance: complete VFD coverage
Target a broad, continuously maintained manufacturer/model catalogue. Do not claim “all drives” until the catalogue has been enumerated and verified. For every supported model, track:
- Manufacturer, series, exact model range, voltage class, rated power/current
- Firmware/revision applicability
- Official manual name, revision, language, source URL, rights/redistribution status
- Parameter dataset source and verification status
- Fault dataset source and verification status
- Wiring diagrams and page references
- Last reviewed date and reviewer
Provide a missing-model request workflow. Prioritize the brands/models used by the team, then expand systematically.

## App flow overview
Launch → Online Sign-in → Role resolution
- Admin → Admin Dashboard → User Management / Content Management / Audit / Settings
- User → Home Dashboard → VFD Library / Manuals / Faults / Setup / Backup / Motor Tools / Inspection / Orders / Reports / Projects / AI / Electrical Tools / PLC-HMI / Diagrams / USB
Offline after prior authentication → Local Home (cached permitted data + calculators + local records) → queue changes → reconnect → explicit/automatic policy-based sync.

## Delivery phases
1. UX foundation: brand system, splash, sign-in, dashboard, navigation, menu screens.
2. Secure account system: Admin bootstrap, role enforcement, admin-only user provisioning, audit.
3. Core offline library: model catalogue, verified manuals, parameters, faults, search/download.
4. Records: backups, crane folders, inspections, panel orders, reports.
5. Calculators and AI grounded in verified content.
6. Hardware communication: supported adapters and tested protocols; read-only before write.
7. QA: access-control tests, offline/online sync tests, PDF/export tests, and real-device hardware tests.

## Definition of done
- No public self-registration.
- Admin-only account creation enforced server-side.
- No credentials hardcoded in the APK or repository.
- Every published technical record has traceable source/revision.
- Offline behaviour is clearly labelled and tested.
- Cloud sync handles conflicts and failures visibly.
- No live drive operation is advertised until verified on supported hardware.
- APK build and install test pass.
