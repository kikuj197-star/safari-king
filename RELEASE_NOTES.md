# Safari King 1.6.0 - Minecraft 26.1.2

- Glacial Cave treasure blocks now use reward-specific colors: Packed Ice blue, Enchanted Ice purple, and Enchanted Packed Ice red. Identification uses SkyBlock item IDs with name and item-glint fallbacks.

- Backported the Crystal Hollows helpers from Safari King 2.2.0.
- Both Key Guardian structures and both Corleone structures are identified from fixed block combinations, before mobs spawn. Matching blocks are visible through walls.
- Added Jungle Village building and inhabitant highlights, Fairy Grotto Jasper and Butterfly highlights, and lava surface highlights at Y >= 64.
- Added a dedicated Crystal Hollows settings page with individual switches.
- Loaded sections are scanned with a per-tick budget; adjacent lava surfaces are merged. Required blocks are revalidated and samples are cleared when leaving the island or changing servers.

This build targets Minecraft 26.1.2. The separate Safari Critter Stats mod remains compatible with this visual-helper branch.
