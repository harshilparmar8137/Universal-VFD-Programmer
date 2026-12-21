# Universal VFD Programmer

Android app foundation for Neelkanth crane-drive parameter references.

## Included in v1 foundation
- Offline model-wise parameter reference based on user-supplied spreadsheets/PDF.
- Search by parameter code, value or description.
- Copy/share a parameter backup text file.
- Opens a web search for the selected model's official programming manual.
- GitHub Actions builds a debug APK artifact.

## Drive profiles
ABB ACS380; Yaskawa GA700; Schneider ATV310, ATV320, ATV340, ATV71; Yaskawa V1000.

## Important limitation
This first build is a parameter-reference and backup utility. It does not yet perform USB/OTG serial detection, Modbus RTU reads/writes, live-drive backup/restore, or automatic cross-model parameter conversion. Those require validated model-specific communication settings, register maps, scaling, access rules and hardware testing. Never write parameters based only on a similar model's list.
