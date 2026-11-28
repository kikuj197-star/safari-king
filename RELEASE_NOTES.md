# Safari King 2.2.0

- Glacial Cave treasure blocks now use reward-specific colors: Packed Ice blue, Enchanted Ice purple, and Enchanted Packed Ice red. Identification uses SkyBlock item IDs with name and item-glint fallbacks.

- Added Crystal Hollows structure block highlights for both Key Guardian rooms and both Corleone rooms. Detection works before mobs spawn and highlights the matching blocks through walls.
- Added Jungle Village building signatures and Odawa/tribe inhabitant highlights.
- Added Fairy Grotto Jasper block and Butterfly highlights.
- Added orange through-wall lava surface highlights at Y >= 64. Adjacent surface blocks are merged to reduce rendering overhead.
- Added a dedicated Crystal Hollows settings tab with independent switches for each feature and the existing structure-chest helper.
- Scans only loaded sections, with a fixed per-tick budget. Markers are removed when their required blocks change or unload, and cleared when switching servers or leaving Crystal Hollows.

Separate builds for Minecraft 26.2 and 26.3. Safari King includes Safari Critter Stats; install Safari King only.

---


# Safari King 2.1.0

- Added up to three teammate rows below the missing-critter HUD, showing the teammate's biome and its shared Safari collection progress.
- Loaded player positions update four times per second. Loot Share provides recent biome activity for distant teammates. `*` means last observed within 30 seconds; expired locations show `Unknown ?/?`.
- Party membership refreshes through the official Hypixel Mod API. Teammates do not need this mod, and the HUD sends no chat messages.
- Added a **Teammate progress** toggle in **Stats & HUD**. Leaving Safari or starting a new run clears party locations.
- Added the Safari King crown icon.

Separate JARs are provided for Minecraft 26.2 and 26.3. **Safari King includes Safari Critter Stats; do not install both mods.**

Requires Java 25, Fabric Loader, Fabric API and Hypixel Mod API 1.0.2+. Mod Menu is optional.

---


# Safari King 2.0.0

Safari Critter Stats is now built into Safari King for Minecraft 26.2 and 26.3.

**Do not install Safari Critter Stats alongside this release.** The Minecraft 26.2 mods duplicate capture counting, missing-critter HUD and party responses. Remove the standalone stats JAR first; Fabric now checks for this conflict.

- Capture and Loot Share statistics, total critters and shards, and unique-species tracking.
- Missing-critter HUD with automatic Safari biome detection and drag/scroll layout editor.
- Party queries: `!unique`, `!uniq`, `!missing`, `!miss`, `!total`, `!progress`, `!prog`.
- Region-specific queries, five-name output limit and one-second queued replies.
- Region completion announcements and elapsed times; counters reset for each Safari visit.
- Redesigned settings UI with Stats & HUD, Safari highlights and Other areas tabs.
- Existing Safari, Galatea, Torrhus, Crystal Hollows, Mineshaft and Glacial Cave visual helpers.

Requires Java 25, Fabric API, Fabric Loader and Hypixel Mod API 1.0.2+. Mod Menu is optional.

Pick the asset for your exact Minecraft series. The 26.2 and 26.3 files are separate builds.
