# scripts — Agent Reference

## build_atlas.py

Packs source textures from `app/src/main/res/drawable-nodpi/` into a single atlas PNG and prints updated UV constants.

**Run:** `python scripts/build_atlas.py` (requires `pip install pillow`)

**Output:**
- `res/drawable-nodpi/texture_atlas.png` — 1024×512 RGBA atlas (power-of-2 sized)
- Printed Java constants to paste into `TextureAtlas.java`

**When to re-run:** Only when a source texture file changes size or is replaced. The UV constants in `TextureAtlas.java` must match the atlas layout — update both together and commit together.

**V-offset formula:** `vOffset = (atlasH - texH) / atlasH` — accounts for `TextureLoader`'s vertical bitmap flip. Do not change this to `0` or `texY / atlasH`.

## dev.py

Developer utilities menu. Wraps `gradlew` and `adb` commands for use from VSCode terminal without Android Studio.

Uses Git Bash (`C:\Program Files\Git\bin\bash.exe`) explicitly — not WSL bash — so that Windows path formats work correctly with JAVA_HOME injection.
