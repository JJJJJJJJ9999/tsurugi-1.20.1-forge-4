# Tsurugi (Muramasa-style power armor) – Forge 1.20.1 + NeoForge 1.21.1

Two sibling projects with identical gameplay:

- `tsurugi-forge-1.20.1/` – Forge 47.3.0, Java 17, ForgeGradle 6
- `tsurugi-neoforge-1.21.1/` – NeoForge 21.1.172, Java 21, ModDevGradle

## Build

```
cd tsurugi-forge-1.20.1      # or tsurugi-neoforge-1.21.1
gradle wrapper --gradle-version 8.8   # once, if you have no wrapper
./gradlew build               # jar ends up in build/libs/
./gradlew runClient           # to test
```

**Not compiled yet.** I had no network access, so neither project has been built or run.
Expect to fix a few API mismatches. The plugin versions (`net.neoforged.moddev` 1.0.21,
NeoForge 21.1.172) may also need bumping to current ones.

## Gameplay

**Crafting**
- **Tsurugi Core**: 4 iron ingots (corners), 4 redstone (edges), 1 diamond (center).
- **Tsurugi Briefcase (Mass-Produced)**: the core surrounded by 8 leather. The briefcase is the item you carry and use.

**Carrying the briefcase** (anywhere in the inventory) turns on the sensors, range 40 blocks (64 when piloting).
Flagged entities get a see-through outline box, plus an action-bar summary and a chime for new threats:

| Colour | Meaning |
|---|---|
| Orange | Hostile (`Enemy` or MONSTER category, so modded mobs are included) |
| Red | Any mob targeting a player, or aggressive |
| Yellow | Acting: swinging its arm (mining/attacking, including other players and modded miners), a player who just broke a block, an Enderman carrying a block |
| Magenta | Danger: fusing creeper, lit TNT |

Your own pets, team members and player-made iron golems are ignored.

**Keys**: `V` call/dismiss the Tsurugi, `R` hold for flight and thrusters, `G` toggle sensor ESP (through walls on/off; default on), `X` hold to fire the arm cannons.

**Boarding**: right-click the briefcase, or press `V`. You get the four armor pieces and the Type-00 blade.
Displaced armor goes back to your inventory. Disengage the same way. Suit pieces cannot be dropped, and the
suit dissolves if you lose the briefcase.

**Size and camera**: a piloted player is 20% bigger (model, hitbox and camera height), so you stand taller than normal and need to crouch through 2-high gaps.

**Movement**: +50% speed, a jump of about 5.6 blocks (clears 5), and 5 blocks of step height. All of it needs power.

**Boosters**:  and four booster pods sit on the back. While you hold `R` and have power, they shoot flame and smoke.

**Armor**: 24 armor points, 4 toughness, 0.2 knockback resistance, unbreakable. Fall damage is cut heavily
(first 20 blocks free, then 25%). Elytra-style wall crashes do 25% damage. The chest frame is an elytra, so
jump in the air to glide.

**Flight and thrusters**: hold `R`. On the ground you launch upward; once airborne you enter elytra flight and the thrusters accelerate you in the direction you look (releasing `R` keeps you gliding). Flame, smoke and sound effects play.

**Arm cannons**: hold `X` to auto-fire energy rounds (4 shots per second, 6 damage each, 64 block range, hitscan with a tracer) from alternating arms. Ammo is free, but every shot costs 0.15 exhaustion on top of the normal drain, about 11 extra hunger points per minute of continuous fire.

**Blade, left click**: a long slash that follows your flick. Flick the mouse horizontally, vertically or
diagonally just before clicking and the cut takes that orientation (snapped to 0/45/90/135 degrees; with no flick
it's the diagonal downward cut).
- Cuts a line about 9 blocks long, 2 blocks deep, following the surface.
- Cuts almost everything: dirt, wood, stone, deepslate, concrete, glass. It will not touch bedrock and other unbreakables, obsidian-class blocks (hardness 50 or more), ores, ancient debris, or block entities (chests, furnaces, spawners). Cut blocks drop their items.
- Breaks go through `destroyBlock`, so claim and protection mods can veto them.
- Hits every living thing in the blade's plane within about 8.5 blocks.
- Damage is 20 at a standstill and rises with your speed, +20 per block/tick (sprinting is about +6; boosting or gliding reaches the 40 cap). The cap is 40, and the action bar shows the number ("Impact 31").
- The blade is 20 attack power as a plain weapon (out of power), with +4.5 reach.
- 0.6 s cooldown.

**Power**: runs on your hunger bar.
- Wearing the suit: 0.002 exhaustion per tick, which is about 0.6 hunger per minute.
- Gliding: 0.15 exhaustion per second.
- Slash: 0.6 exhaustion, plus 0.03 per block cut.
- Arm cannons: 0.15 exhaustion per shot.
- Thruster: 0.02 exhaustion per tick (about 6 hunger per minute of continuous boosting).
- Below 5 hunger points, the thruster, slash and flight shut down. This protects you from starving.
  Armor stays on, and the blade behaves as a normal heavy sword.
- Creative mode is free.

Balance constants are at the top of `TsurugiSuit` and `SlashHandler`.

## Known limitations

- Textures are generated placeholders: pixel-art icons and a procedural armor skin.
- Wings: the vanilla elytra wings show while the suit is powered, because the chest frame counts as an elytra.
- Armor you were wearing is returned to the inventory on boarding, but is not re-equipped on disengage.
- Slash direction comes from client mouse movement and is trusted by the server.
- Config uses constants, not config files.
