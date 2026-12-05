# Visual review tools

Offline renders of Dark Torch's visuals, for review without a client. Needs numpy and Pillow.

1. Unpack the `vanilla-ref` branch somewhere (`MC_REF_DIR`, default `/home/user/vref`).
2. Build the twins: `python3 tools/dark_assets.py <gen dir> <MC_REF_DIR>` (`DT_GEN`, default `/home/user/dt-out/gen`).
3. Run each sheet: `python3 tools/review/sheet_<name>.py <out dir>`.

Sheets: items, twins (vanilla, dark, abyssal), mobs, armour, abaddon (boss and angel gear, ported from the client
renderers), darkness (top-down maps from the mod's light rules), fluids (plus look-alike scores).
Nothing from Minecraft is stored here.
