# MythicPowers (Paper 1.21.11)

On their first join, every player goes through **the Awakening**: a ritual in front of them that rolls 1 of 20 powers
(see below). Most powers have 2 abilities, 1 ultimate and 1 passive; Erebus has 4 abilities and an ultimate. The rarest rarity is **???**: it holds only Erebus, and 1 roll in 100 lands on it.

## The Awakening (how a power is rolled)
It plays in the world in front of the player, in four acts:

1. **The ladder.** The rarities light up rung by rung, from Common at the bottom to ??? at the top, each with its
   real chance (`★★★★★★ ??? 1.0%`). The player's soul streams out of their chest and gathers into an orb of light
   on the bottom rung.
2. **The climb.** The soul charges up (shaking, pulling in light, a rising tone, the next rarity's name flickering) and
   breaks through to the next rarity, again and again, up to the one that was rolled. Every charge looks the same, so
   nobody can tell when it will stop, and sometimes it charges one more time and fizzles: "…so close". From Epic up a
   heartbeat joins in, from Legendary up lightning crackles down onto it, and the player's own sky turns to dusk, then
   night, then a storm. Players nearby see how high it got ("Steve's power is awakening: MYTHIC").
3. **The choosing.** Every power of that rarity bursts out of the soul and circles it like a roulette, the one under
   the ▼ glowing with its name below. One by one they are knocked out ("✖ Glacier") until only one is left. Erebus
   swallows the others in a black hole (??? has only Erebus, so seven other powers circle it to be swallowed),
   Starfall smashes them with meteors, Umbra burns them away under a black sun.
4. **The bond.** The power's abilities appear around it by name and sink into it one by one, then it flies into the
   player's chest: the title, the chat card and (for rare rolls) the server announcement.

A boss bar follows the whole roll: the rarity reached (one notch per rarity), then the powers left, then the power.
Sneaking skips straight to the bond (the power is decided before anything is shown, so skipping or quitting can't
change it). The scene moves closer in tight spaces and shrinks under low ceilings. Settings under `roll:` in
config.yml: `style` (`awakening`, or `wheel` for the classic spinning wheel), `skippable`, `dramatic-sky`, and
`erebus-intro`, `starfall-intro`, `umbra-intro` for those three endings. Reverse Cards and admin rerolls (also rigged
ones) use the same roll; a reroll opens with "FATE REWRITTEN" instead of "THE AWAKENING".
All visuals are custom, with no Minecraft blocks or particles as the main effects. They are drawn with coloured light panels in
each power's exact colours: laser beams, light pillars, spark rings, flashes, ghost silhouettes and glowing floor sigils.
Projectiles, black holes, meteors and orbiting crystals use the power's own custom-textured orb.
The HUD and menus show each player's own keybinds (swap-offhand and sneak), so a player who rebinds F to G sees G.

Every power and ability type has its own custom-textured icon: a black hole, a blood moon, a chronosphere and so on.
These are textured heads, so no resource pack is needed. They show in the Awakening, in the menus, on the hotbar bar
and inline in chat (`/power list`).

Extra effects:
- A sigil under your feet, a crown of round orbs, a pulse of light and the ability name floating above you on every cast.
- Ultimates fire a pillar of light into the sky, and nearby players see what you cast.
- An X-shaped flash of light shards and a ring of light on every hit, and rings bursting out of every explosion.
- A "soul shatter" with your power's icon rising where you kill a player.
- Glowing orbs of your power (its custom icon) that always circle you: 3 by default (Erebus twice as many),
  `vfx.aura-orbs` sets how many.
- Sparks of your power's colour drifting up around you (and a glowing ring at your feet from an intensity of 1.8).

`vfx.intensity` (1.0 by default since 1.20.0) sets how many effects every power makes. From 1.8 up, every power also
gets extra layers: twin beams, double implosions and a halo on every cast. Above 2.0, more intensity adds effects more
slowly (Erebus's 10 makes about 4.5× the sparks of a normal power). `vfx.max-sparks-per-tick` (50 by default) caps how many
flying sparks the whole server makes per tick, and `vfx.max-live-effects` (800 by default) caps how many effects can be
on screen at once (sparks and glows, and since 1.16.0 also beams, pillars, flashes and Erebus's black holes), so the
biggest ultimates (like Starfall's finale) don't lag the server or the players. With `vfx.auto-reduce` (on by default)
the plugin also watches the server: while a tick takes 40 ms or more on average every effect limit is halved, from 50 ms
it is quartered and the light around players pauses, until the server catches up. Only the looks are skipped, never
what an ability does. Still laggy? Lower `vfx.intensity` or `vfx.aura-orbs`, or try `vfx.style: vanilla`.
Orbs and sparks are hidden for players who are invisible or vanished (vanish plugins).

You can turn each effect off under `vfx:` in `config.yml`.

## Per-world settings (works with Multiverse-Core)
Admins can turn the whole plugin on or off for each world with `/power settings`:

- `/power settings` lists every world (vanilla and Multiverse) with a clickable **[Turn on] / [Turn off]** button.
- `/power settings disable [world]` turns powers off. With no world name, it uses the world you are standing in.
- `/power settings enable [world]` turns them back on, and `/power settings toggle [world]` switches them.

In a **disabled** world:
- nobody rolls: the first-join spin, `/power`, `/power roll` and `/power reroll` all wait
  until the player is in an enabled world;
- abilities can't be cast, and the F key just swaps hands like normal;
- passives (potion effects, no fall damage, rebirth, poison immunity, heal on kill) are off;
- the cooldown HUD, orbiting orbs and ambient effects don't show;
- kills there don't count toward unlocks, and abilities can't hit anyone standing in it.

Players keep their power. It comes back the moment they walk, portal or `/mv tp` into an enabled world.
The setting is saved by world name in `config.yml` under `disabled-worlds`, so it also works for Multiverse
worlds that aren't loaded yet. MythicPowers loads after Multiverse-Core (`softdepend`) but doesn't need it.

## Settings menu (one menu for everything)
Admins see a **⚙ Server Settings** button in the `/power` menu (also in the Codex). It opens one menu with
**everything**, so nothing needs a command or editing config.yml by hand, and there's no restart:

- **Every setting** in `config.yml`: rolls, rarity chances, unlock kills, damage, protection, ultimates,
  effects, passives, controls, HUD, visual effects, Reverse Card, and a folder for every power. For each power:
  on/off, roll chance (the folder shows the real chance, like "1.0%, about 1 in 100"), visual intensity, unlock
  kills, its passive, and for every ability: on/off, name, damage (in hearts), finale damage (for big final blasts),
  cooldown (in seconds), radius, range, duration and the effect it puts on enemies.
- **🌍 Worlds**: click a world to turn powers on or off there (Multiverse worlds too, even ones that aren't loaded).
- **👥 Players**: click an online player to give them a power, reroll it, do a rigged reroll (you pick what the
  wheel lands on), remove it, set their kills, reset their cooldowns or give them Reverse Cards.
- **⟳ Reload config.yml**: after you edited the file by hand.

Admins in a world where powers are off get the settings menu when they type `/power`. `/power config` and
`/power settings` still work and open the same menus.

Settings added in 1.8.0:

| Setting | What it does |
|---|---|
| `powers.<name>.abilities.<slot>.enabled` | Turn a single ability off. Casting it just says it's turned off |
| `powers.<name>.abilities.<slot>.effect` | What the ability does to whoever it hits: NONE, SLOW, ROOT, BLIND, DARKNESS, WITHER, POISON, BURN, FREEZE, LEVITATE, WEAKNESS, NAUSEA, KNOCKUP, PULL, LIFESTEAL, GLOW, SILENCE or RANDOM |
| `powers.<name>.passive.enabled` | Turn a power's passive off (potion effects and specials like no fall damage) |
| `powers.<name>.passive.effects` | The passive's permanent potion effects, like `[SPEED 2, STRENGTH 1]` (2 = level II), `[]` for none |
| `effects.<effect>-seconds` / `-level` | How long each effect lasts and how strong it is (slow, root, blind, darkness, wither, poison, burn, freeze, levitate, weakness, nausea, glow) |
| `effects.knockup-strength` / `pull-strength` | How hard Knock-up launches and Pull drags enemies |
| `vfx.hit-rings` / `cast-crown` / `ambient-sparks` | Turn the rings on hits, the crown of orbs on casts, and the drifting sparks on or off |
| `vfx.aura-orb-size` / `aura-orb-distance` | How big the orbs circling each player are and how far out they fly |
| `roll.starfall-intro` | Turn Starfall's meteor intro on the wheel on or off (`roll.strikedown-intro` before 1.26.0) |

| Item | How to change it |
|---|---|
| 📁 Folder | Click to open |
| On/off | Click to switch |
| Number | Left click +, right click -. Shift+left click opens a number pad: ±0.01 to ±100, reset, or type an exact number |
| Choice (like an ability's effect) | Left click: next option, right click: previous, shift+left click: type it |
| A passive's potion effects | Its own menu: left click a potion effect for +1 level, right click for -1 (0 = off) |
| Unlock kills | Its own menu: the kills each ability needs, +1/-1 per click (shift: ±5) |
| Announced rarities | Its own menu: click a rarity to switch it |
| Text (ability names, the card's item) | Click, then type the new value in chat |
| Anything | Shift+right click resets it to the default |

Every setting says what it does: its comment from your `config.yml`, the plugin's own comment if your file is older
than the setting, or a built-in explanation. Every power and ability setting is explained, including what radius,
range and duration mean for that ability's type (a wall's radius is half its width, a decoy's range is how far it
walks, and so on). Damage also shows hearts, and durations show seconds.
Changes are saved and applied immediately, like `/power reload`.
You can also jump straight to a section with `/power config damage`, or to a power with `/power config power erebus`.

Since 1.22.0 every page of the menu also has:

| Button | What it does |
|---|---|
| 🔍 Search | Type a word (like `cooldown`, `erebus`, `burn` or `lag`) and see every setting that matches, wherever it is. Also `/power config search <words>` |
| ✎ Changed settings | Every setting that isn't at its default, with the folder it's in. Shift+right click one to reset it. Also `/power config changes` |
| ↶ Undo | Takes back your last change (up to 30), including a whole folder reset |
| ⚠ Problems | Mistakes in config.yml: typos, wrong values, settings that don't exist. Click one to go to it; shift+right click a setting that doesn't exist to delete it. Also `/power config problems` |
| ↺ Reset this folder | (top right, in a folder with changes) Puts everything in the folder back to its default. Shift+click |

Changed settings are gold with a ✎, and every folder says how many settings changed inside it. A power's folder lists
its abilities with their damage and cooldown, and an ability's folder shows its damage, final blast, cooldown, radius,
range, duration and effect at a glance. Numbers can't be set outside what they allow (like 0 to 1 for armor bypass).

## Editing config.yml by hand
`config.yml` explains itself: a header with the units (hearts, seconds, ticks, blocks) and a table of contents, then 14
numbered sections where every setting says what it does and its default. At the bottom, every power has a block that
says its rarity, roll chance and passive, and every ability a block with its name, type and description; each ability
line ends with what that number means for it (`radius: 4.0  # Half the wall's width in blocks`), and timed durations
show their seconds. The plugin rewrites those comments each time it loads, so they always match your numbers (it
never changes a number).

After `/power reload` (and in the console at startup) the plugin lists any mistakes it finds: a setting that doesn't
exist (with "did you mean ...?"), text where a number belongs, an effect or option that doesn't exist, a number out of
range, an unlock list that's too short. Each one uses its default until it's fixed, and admins see a clickable notice
when they join. A file that can't be read at all is never overwritten. The first time 1.22.0 starts it keeps a copy of
your old file as `config-before-1.22.yml` and gives your file the new explanations (your values stay the same).

## Reverse Card (craftable reroll)
A red **⟲ REVERSE CARD ⟳** lets a player reroll their own power. Craft it with 8 netherite ingots around a
nether star (the star the Wither drops):

```
N N N
N ★ N      N = netherite ingot, ★ = nether star
N N N
```

Right-click the card to use it up. A red "REVERSE!" flash plays, then the power wheel spins again. You always get a
different power from the one you had, and your player kills are kept. The card won't work while you're rolling or in
a world where powers are disabled (`/power settings`). If you walk into one during the flash, you get the card back.
It can't be used as paper in other recipes.
Admins can give cards with `/power givecard [player] [amount]`. Settings are under `reroll-card:` in config.yml.
Without a resource pack the card is a glowing piece of paper with a red name. If you add a pack with a real
reverse-card texture, put its number in `reroll-card.custom-model-data`.

## ??? : Erebus, the rarest power
**???** is the rarity above Mythic (★★★★★★), and **Erebus** is the only power in it. Unlike the other rarities it has
a straight chance: **1 roll in 100** (1%) lands on ???, whatever the other weights are; they share the other 99%.
Change it with `rarity-weights.SECRET` in config.yml or Rarity Weights › ??? in `/power config` (a percent from 0 to
100). Rerolls use the same chance, but never land on the power you already have.

**Erebus is the strongest power of all**: 5 abilities that hit the hardest (5 hearts a hit, half a heart more than any
other power, and Devourer of Stars' two final blasts do 3 hearts each), 10× the effect intensity of a normal power (its own
cap is 20) and effects only it has: a small black hole over your head, twice as many orbs, a black hole with void
lightning on every cast and every hit, and its own roll intro (`roll.erebus-intro`). `vfx.erebus-extra-sparks-per-tick`
gives Erebus extra sparks once the server-wide `vfx.max-sparks-per-tick` is used up. When someone rolls it, the whole
server sees "??? HAS AWAKENED".

Keys for Erebus: hold Shift and tap F 1 to 4 times for abilities 1 to 4, and 5 times for the ultimate (with the
classic controls: F · Shift+F · Shift+F F F · Shift+F F, and F F for the ultimate). Default unlock kills: 0 / 5 / 10 /
15 / 25. You can change them under `powers.erebus.unlock-kills`. `power-guide.html` lists every ability with its numbers.

## Umbra and Starfall
Umbra and Starfall were in the top rarity with Erebus until 1.26.0; now they are **Mythic**, so they roll like every
Mythic power (weight 4, about 1.1% each) and hit like one (4.2 hearts a hit). Since 1.28.0 they also have 3 abilities
like every Mythic power (2 abilities and the ultimate; they had 5). They kept their ultimates and their effects: Umbra
has 3× the effect intensity of a normal power and Starfall 6×.

| Power | Passive | Abilities | Ultimate |
|---|---|---|---|
| ◉ **Umbra** | Solar Fury: Strength I | **Burning Gaze** (a ray of corona fire that burns), **Moon's Maw** (a small eclipse that drags enemies in and blinds them) | **Dying Star**: a burning black sun whose flares sweep the ground and whose pulses throw everyone back, then it explodes like a dying star |
| ⚡ **Starfall** | Skyborn: Speed II, Fire Resistance, Strength I and no fall damage | **Skybrand** (brands up to 5 enemies, then lightning strikes each one), **Meteor Mace** (a cone of lightning that silences) | **Heavenfall**: a black hole and a black sun circle each other in the sky, lightning strikes down every enemy nearby, meteors fall on every enemy player within 100 blocks, then the two collide in one colossal blast |

Rolling Starfall on the wheel plays its own intro instead of the normal one: two meteors fall out of the sky and
smash the wheel, it explodes, and a huge "⚡ STARFALL ⚡" appears where it was. Starfall players also crackle
with lightning all the time, and lightning slams down onto every hit they land.

Starfall's meteors reach as far as its ultimate's range (`powers.starfall.abilities.3.range`, 100 blocks by
default). Every enemy player in that range (the 40 closest) gets meteors dropped around them. The meteors follow the
same rules as every ability: no damage where PvP is off, in worlds where powers are disabled, or to creative players.

## Every power plays differently
No two powers of the same rarity share an ability type (powers of different rarities can). Besides beams, projectiles,
shockwaves, dashes, teleports, vortexes, barrages, chains, prisons, eruptions, auras, marks, cataclysms and waves,
1.6.0 added nine new types:

| Type | What it does | Used by |
|---|---|---|
| Boomerang | Thrown where you look, flies back to you and hits everything both ways | Zephyr, Nightfall, Odinson |
| Trap | Hides where you look and springs when an enemy steps close, dragging everyone nearby in | Graviton |
| Wall | A wall of light in front of you: enemies who touch it are thrown back, arrows bounce off it | Tremor, Geode, Seraph |
| Tether | Links you to the enemy you look at, hurts them every half second and drags them back if they run | Nightfall |
| Totem | Summons an orb on a stem of light that shoots the closest enemies every half second | Tremor, Nightfall, Tengu |
| Leap | Jump up and slam down where you look, with no fall damage | Tremor, Graviton, Ashborn, Odinson |
| Ray | A beam you keep pouring out for a few seconds; it follows your aim | Ember, Umbra |
| Decoy | You turn invisible and leave a glowing double that explodes | Wraith |
| Black Sun | Umbra's ultimate (Dying Star): sweeping corona flares, pulses that throw everyone back, then a supernova | Umbra |

1.16.0 added two more:

| Type | What it does | Used by |
|---|---|---|
| Cone | A blast that hits everyone in a cone in front of you at once (walls block it) | Tengu, Starfall |
| Tornado | A whirlwind that travels along the ground the way you look, drags enemies in and hits everyone inside every half second | Tengu |

Updating to 1.6.0: the 35 abilities that changed type got new names and numbers. Their old settings in `config.yml`
(`powers.<power>.abilities.<slot>`) are reset to the new defaults automatically the first time 1.6.0 starts.
Every other setting stays as you had it.

## Config
Every power has its own section under `powers:` in config.yml, filled in automatically. Each section has:
on/off, roll chance, visual-effect intensity, unlock kills, and the name, damage, cooldown, radius, range and
duration of every ability. An ability's `damage` is in hearts and is exactly what one hit does (`finale-damage` is
exactly what its final blast does, for abilities that have one); its `cooldown` is exactly how many seconds it takes
to recharge. Nothing is multiplied on top; the only limit is `damage.max-per-cast` (7❤ by default): one cast never takes
more than that from one player, so nothing one-shots (0 turns it off). Global options include `vfx.intensity`, effect durations,
passive settings and worlds where powers are disabled. Apply changes with `/power reload`.
If config.yml has a mistake (like a missing space after `:`), the plugin says so in the console and never saves over
the file. `/power reload` keeps the current settings until the file is fixed. If the server starts with a broken
config.yml, the default settings are used until you fix it and run `/power reload`.

## Controls
**F** (Swap Item With Offhand) swaps items between your hands like normal Minecraft: weapons, shields, totems,
anything. Abilities are cast by holding **Shift** while tapping F:

| Key | Action |
|---|---|
| **F** | Swaps hands, like normal |
| **Shift + F** | Ability 1 |
| **Shift + double-tap F** | Ability 2 (unlocks at 5 player kills) |
| **Shift + triple-tap F** | Ultimate (unlocks at 20 player kills) |
| `/power cast 1/2/3` | Same, for keybind mods |

Erebus taps 1 to 4 times for abilities 1 to 4 and 5 times for the ultimate. Ability 1 fires about a third of
a second after the tap, because the plugin waits to see if more taps follow.

`controls.layout: classic` brings back the controls from before 1.17.1, where F alone casts ability 1 (so F can't swap
hands): F = ability 1, Shift + F = ability 2, Shift + double-tap F = ultimate. Kill requirements, the double-tap speed
and kill-farm protection are set in `config.yml` (`unlock:` and `controls:`).

`unlock.reset-kills-on-death` (1.28.0, off by default; also in `/power config` → Unlock): when it's on, a player who
dies loses all their kills, so their abilities lock again until they get the kills back. Only deaths in worlds where
powers are on count. They get a message telling them how many kills they lost.

### Your own keybinds
Those are the keys everybody starts with. Each player can give every ability their own key with `/power keybinds`
(or Controls in the `/power` menu): it shows every ability with its key. Clicking one opens a list of keys and a
**Press a key** button: click it, press the key (or Shift combo, or 2-3 taps) you want, and it is saved. Picking a key
another ability already has swaps the two. The list has 52 choices (counting "no key"), on two pages:

| Keys | Notes |
|---|---|
| F (1-3 taps), Shift + F (1-3 taps) | F on its own still swaps hands unless 1 tap of F casts something |
| Shift + 1 to 9 | While sneaking that hotbar key casts instead of picking the slot |
| Shift + mouse wheel up / down (1.24.0) | The hotbar slot doesn't move. While sneaking, the number key next to your slot counts as a scroll too |
| Shift + Q, Shift + left click at the air | Q needs an item in your hand; hitting a mob doesn't count as a click |
| Shift + right click at the air (1.24.0) | Needs an item in your hand, and the item isn't used; clicks on blocks still build |
| Shift + Jump, Shift + Sprint | |
| 2 or 3 taps of Shift (3 taps: 1.24.0) | With both in use, a double-tap waits a moment to see if a third tap comes |
| Shift + double-tap W, A, S or D (1.24.0) | You only shuffle a little, so it rarely goes off by accident |
| Double-tap A, S or D (1.24.0) | A dash, like in other games. Not W: double-tapping W is how you sprint |
| Double-tap Jump or Sprint (1.24.0) | Holding Jump down doesn't count |
| Sprint (Ctrl) + F, Q, left click, right click, 1 to 9, mouse wheel up / down (1.25.0) | The sprint key works like a second Shift: these count while it is held and Shift isn't. Sprint + Q casts instead of dropping the whole stack. With toggle sprint on, it counts as held while sprinting is toggled on |
| Shift + double left click / double right click at the air (1.25.0) | With both a single and a double click in use, one click waits a moment for a second. Holding the right button down counts as a double click |
| Hold Shift for 1 second, standing still (1.25.0) | Pressing Shift again, letting go or walking cancels it. Standing still while sneaking (at a ledge) casts it too |
| No key | Only `/power cast` works |

How fast the taps must be is `controls.double-tap-ticks`. A player's keys are saved on them and stay when they log out; "Back to the server's keys"
undoes them. Players see that whole list with their own key names in the "Keys you can choose" book of
`/power keybinds`, on the "Press a key" button, in chat while "Press a key" waits (a countdown shows above the hotbar),
and when they hover `/power keybinds` in `/power help` or in the message after rolling a power.

Any key works, but Minecraft only sends a server the keys that have a Minecraft control on them (swap hands, drop,
attack, use, sneak, jump, sprint, walk forwards/left/backwards/right, hotbar 1-9, and the mouse wheel). For a key like R, a player first puts one of those controls on R in
Options → Controls → Key Binds (for example "Swap Item With Offhand"), then presses R in "Press a key". When nothing
arrives, the plugin explains this in chat. Every menu and the HUD show each player's own keys.
`controls.custom-keybinds: false` turns picking off, so everyone uses `controls.layout` and `/power keybinds` only
shows the keys.

## Trust
`/power trust <name>` (or the Trusted Players button in `/power`) keeps your abilities off a player: no damage, no
effects, no pulls or knockback, and their pets are safe too. Offline players can be trusted as well. It works one way,
so the trusted player gets a message with a [Trust them back] button. Each player's list is saved on them.
`trust.enabled: false` turns it off for everyone; `trust.max-trusted` limits how many players one player can trust
(0 = no limit).

## Commands
Players need `mythicpowers.use` (everyone has it by default) to cast abilities, roll, open the menu and use Reverse Cards.
Take it away with a permissions plugin to keep someone from using powers.

- `/power` (aliases `/powers`, `/mp`): opens your power menu (abilities, live cooldowns, lock status, passive), or spins if you have no power yet
- `/power list`: every power in chat, only you see it. Hover a power for its full details.
- `/power keybinds` (or `/power keys`): see the key for each of your abilities and change it
- `/power trust <player>`: your abilities never hurt that player (or their pets) anymore; `/power untrust <player>`
  undoes it, `/power trusted` lists who you trust, and `/power trust` alone opens the Trusted Players menu
- `/power info`, `/power hud`, `/power roll`
- `/power recipe`: opens a menu showing how to craft the Reverse Card (you can't take anything out of it)
- Admin (`mythicpowers.admin`): `/power reroll [player]`,
  `/power reroll set <player> <power>` (the roll plays as usual but ends on the power you pick), `/power set <player> <power>`, `/power reset <player>`,
  `/power resetcd [player]`, `/power kills <player> [amount]`, `/power reload`,
  `/power settings [enable|disable|toggle] [world]`, `/power givecard [player] [amount]`, `/power config [section]`

## Damage vs armor
Abilities go through the normal damage event (so claim/region plugins still work). Any damage that armor,
Protection IV or Resistance removed is then put back. With `damage.armor-bypass: 1.0` (the default), full Prot IV netherite
takes the same ability damage as no armor. Lower the value in `config.yml` (for example `0.6`) if that is too strong.

Every ability's damage is set in its power's folder, in hearts: `powers.<power>.abilities.<slot>.damage: 4` means every
hit does exactly 4❤, to players and mobs alike. Nothing is multiplied on top and nothing caps it. Abilities that end in a
big final blast (vortexes, cataclysms, tethers and the ultimates of Erebus, Umbra and Starfall) also have `finale-damage`:
exactly what that last blast does. Rarer powers start with harder hits. Cooldowns are exactly their seconds, counted from
the cast, and a change counts straight away, even for a cooldown that is already running (only Grimoire's passive makes its own
cooldowns shorter). An ability's `duration` (in ticks, 20 = 1 second) is exactly how long it lasts, and Aeon's Backtrack takes
you exactly that far back (before 1.16.0 timed abilities were at least 1 second long, ultimates 2, and a rewind stopped
at 6 seconds).

The default numbers (1.20.0 balance) give every power real damage, and nothing one-shots a player: one cast never
takes more than 7❤ from a player (`damage.max-per-cast`), even an ultimate they stand in the whole time, so it takes two
abilities to kill someone at full health. The rarities are close together, so a Common power still hurts:

| | Common | Rare | Epic | Legendary | Mythic | ??? (Erebus) |
|---|---|---|---|---|---|---|
| One hit | 3❤ | 3.3❤ | 3.6❤ | 3.9❤ | 4.2❤ | 5❤ |
| An ultimate's hit | 4❤ | 4.3❤ | 4.6❤ | 4.9❤ | 5.2❤ | 6❤ |

Erebus and Starfall have Strength I since 1.20.0 (it was III and II, which made a sword crit almost a one-shot); Erebus
got Resistance I instead.

A boomerang does 60% of a hit each way and a wall 60% per touch. Several missiles or waves share 130% of a hit. An
ability that keeps hitting (vortexes, auras, rays, barrages...) spreads 120% of a hit over its whole duration (an
ultimate 160%), never under half a heart per hit, and a final blast does half a hit. Cooldowns are 12 to 36 seconds for
abilities and 2 to 3 minutes for ultimates. Updating moves every damage, final blast, cooldown, passive and effect limit
that is still at its old default to these numbers; numbers you changed yourself stay.

The protection against fast kills (`damage.protection`) is off by default, because it makes some hits smaller than
their number. With `enabled: true`, ability damage beyond 10❤ in 4 seconds is reduced by 50% (`burst-cap: 10`,
`burst-reduction: 0.5`), but never below half a heart per hit (`min-per-hit: 0.5`), and a player above half health
can't die to a single hit. All of these are in hearts.

Updating to 1.15.0: each power's `max-damage-per-hit` is gone, and so are the hidden 1.5x-6x bonus hits inside some
abilities. The first time 1.15.0 starts it writes a `finale-damage` for every ability with a final blast, worked out from
your old settings, so those blasts hit players exactly as hard as before. It also turns the protection off; turn it back
on in `/power config` if you want it.

Updating to 1.13.0: older versions multiplied every ability's damage by `damage.multiplier`, the rarity and the power's
`damage-multiplier`, and cooldowns by `cooldowns.multiplier` and the power's `cooldown-multiplier`. Those settings are
gone. The first time 1.13.0 starts, it works out the real damage (in hearts) and cooldown of every ability from your
old settings and writes them in, so abilities hit players and recharge exactly as before.

## The 20 powers
| Rarity | Chance | Powers |
|---|---|---|
| ??? | 1% | Erebus |
| Mythic | 5.5% | Pandora, Aeon, Odinson, Umbra, Starfall |
| Legendary | 7.4% | Cipher, Ashborn, Tengu |
| Epic | 19.6% | Seraph, Nightfall, Graviton, Grimoire |
| Rare | 22.9% | Wraith, Vampire, Geode |
| Common | 43.6% | Ember, Glacier, Tremor, Zephyr |

1.26.0 gave every power a new name:

| Now | Before | | Now | Before |
|---|---|---|---|---|
| Erebus | Void | | Seraph | Light |
| Starfall | StrikeDown | | Nightfall | Dark |
| Umbra | Eclipse | | Graviton | Gravity |
| Pandora | Chaos | | Grimoire | Arcane |
| Aeon | Chrono | | Wraith | Shadow |
| Odinson | Thor | | Vampire | Blood |
| Cipher | Null | | Geode | Crystal |
| Ashborn | Phoenix | | Ember | Inferno |
| Tengu | Susanoo | | Glacier | Frost |
| Tremor | Terra | | Zephyr | Gale |

Players keep their power (a player who had Void has Erebus, and is told so once when they join), and commands still
accept the old names (`/power set Steve void`). The first time 1.26.0 starts it keeps a copy of your file as
`config-before-1.26.yml`, then moves every power's folder in config.yml to its new name (`powers.void` →
`powers.erebus`) with every number in it, and renames `roll.void-intro`, `roll.strikedown-intro`,
`roll.eclipse-intro` and `vfx.void-extra-sparks-per-tick` the same way. The old Voidborn weight becomes the 1% ???
chance, Umbra's and Starfall's damage that was still at the old default moves to the Mythic one, and Starfall's first
three abilities start with their new numbers. Anything else you changed stays.

1.27.0 gave every ability and every passive a new name too (bold = the ultimate):

| Power | Passive | Abilities |
|---|---|---|
| Erebus | Primordial | Spear of Nothing · Starless Step · Hungering Shards · Unbeing · **Devourer of Stars** |
| Starfall | Skyborn | Skybrand · Meteor Mace · **Heavenfall** |
| Umbra | Solar Fury | Burning Gaze · Moon's Maw · **Dying Star** |
| Pandora | Mischief | Jinx Chain · Wild Tide · **The Box Opens** |
| Aeon | Borrowed Time | Time Needle · Backtrack · **Frozen Hour** |
| Odinson | Odin's Blood | Thunder Throw · Bifrost Leap · **Ragnarök** |
| Cipher | Encrypted | Redact · White Noise · **Zero Field** |
| Ashborn | From the Ashes | Cinder Flight · Pyre Dive · **Ashen Sky** |
| Tengu | Mountain Spirit | Wing Slash · Feather Fan · **Storm Torii** |
| Seraph | Halo | Dawnbreak · Sanctuary · **Choir of Spears** |
| Nightfall | Dusk Stalker | Crimson Sickle · Night Leash · **Scarlet Moon** |
| Graviton | Weightless | Crater Drop · Gravity Snare · **Collapsar** |
| Grimoire | Quickcast | Rune Darts · Binding Glyph · **Final Chapter** |
| Wraith | Unseen | Hollow Twin · Veil Strike · **Ghost Waltz** |
| Vampire | Lifedrinker | Bloodletting · Bite Mark · **Bloodfeast** |
| Geode | Crystalline | Shard Trail · Prism Wall · **Amethyst Tomb** |
| Ember | Kindled | Scorch Beam · Firebreath · **Magma Rain** |
| Glacier | Frozen Hide | Hailstone · Cold Snap · **Deep Freeze** |
| Tremor | Stoneskin | Stone Bulwark · Groundbreaker · **Titan Pillar** |
| Zephyr | Windrunner | Slipstream · Air Razor · **Hurricane** |

What they do didn't change. The first time 1.27.0 starts, every ability name in config.yml that is still the old
default gets its new name (a name you typed yourself stays), and `passives.spellweaver-cooldown-reduction` becomes
`passives.cooldown-reduction`.

1.28.0 cut Umbra and Starfall to 3 abilities like every Mythic power. Umbra lost Penumbra and Ring of Fire, Starfall
lost Bolt Rush and Cloudburst. The first time 1.28.0 starts, the abilities they kept move to their new slot in
config.yml with every number you set (Umbra: Moon's Maw 4 → 2, Dying Star 5 → 3; Starfall: Meteor Mace 3 → 2,
Heavenfall 5 → 3), and their 5-number unlock-kills becomes `default` (ability 2 at 5 kills, the ultimate at 20), or
keeps your own numbers for the abilities that are left.

1.21.0 took twenty powers out: Astral, Tempest, Verdant, Tidal, Fate, Gorgon, Soul, Venom, Nebula, Abyss, Quantum,
Nightmare, Prism, Anansi, Hydra, Quetzalcoatl, Anubis, Ouroboros, Banshee and Kitsune. Their settings are cleared from
`config.yml` the first time 1.21.0 starts, and a player who had one of them gets a new spin the next time they join.
