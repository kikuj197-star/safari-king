# Safari King

Client-side visual enhancements for Minecraft 26.1.2 on Hypixel SkyBlock.

Features are location-gated and only inspect entities and chunks already sent
to the client:

- Haunted Safari: Hideonwall, Hideyho, and Duplico
- Cavern Safari: Snoozle entities already sent to the client, Scrappy, and Rockmite Mounds
- Forest Safari: Hideonfloor
- Current Critter Safari biome: Floor Drop String displays
- Galatea: Hideonleaf
- Torrhus Canyon: Hideonsun and Pangolins
- Crystal Hollows: static structure reward chests; powder-mining chests are excluded
- Crystal Hollows: both Key Guardian structures and both Corleone structures, identified from fixed blocks before mobs spawn
- Crystal Hollows: Jungle Village building blocks, Odawa and village inhabitants
- Fairy Grotto: Jasper blocks and Butterflies
- Crystal Hollows: lava surfaces at Y >= 64, with orange through-wall fill and outlines
- Glacite Mineshafts: unopened Lapis, Tungsten, Umber, and Vanguard corpses through walls
- Jerry's Workshop Glacial Cave: Frozen Treasures inside ice, visible through walls. Packed Ice is blue, Enchanted Ice purple, and Enchanted Packed Ice red; other treasures are green.

Use `/safariking` or Mod Menu to configure individual helpers.

Use **Crystal Hollows settings...** for independent switches for structure chests,
Key Guardian, Fairy Grotto, Jungle Village, Corleone and high lava. Scans cover
loaded chunks within at most twelve chunks of the player, process up to four
candidate sections per tick, and support structures spanning chunk borders.
Required blocks must all match; markers disappear when those blocks change or
unload. No locations are written to disk or retained across servers.

Tracked entities use Minecraft's vanilla glow pass, so their outline remains
visible behind blocks. Highlighted
targets are kept renderable up to 128 blocks when the server has sent them.
Entity highlights disappear when the entity is no longer present on the client.
Block scanning keeps only temporary samples for loaded chunks. Haunted matching is deliberately strict so
one Hideonwall or Hideyho cannot highlight its surrounding animation entities.

This mod does not move the player, use items, capture mobs, or send gameplay
commands. Hypixel modifications are used at your own risk.
