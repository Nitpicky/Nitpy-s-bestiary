# Nitpy's Bestiary

Creatures that really fight: telegraphed, animated attack patterns instead of contact damage, attack turns so a pack doesn't shred you in a second, and weapon properties with Break. NeoForge 1.21.1. Part of Nitpipi's modular overhaul. It runs on its own; Combat Overhaul's lock-on and spear work with it but are not required.

Design previews (made before coding): [Carrat Preview](https://claude.ai/artifact/JmhXdKg9SCKMkmo5DUbzvi).

## Build

GitHub Actions builds the jar on every push (`.github/workflows/build.yml`, artifact `bestiary-jar`). Locally: `./gradlew build`.

## Shared rules for every creature

- **No contact damage.** Creatures only hurt you through attack phases (`BestiaryCreature#strike`).
- **Attack turns (tokens).** Only token holders attack a player. Tokens = ceil(engaged creatures / `creaturesPerToken`), capped by `maxTokens`. The rest hold posts around you and dart between them. A token is handed back as soon as the attack reaches its recovery.
- **Contextual attack choice.** weight = base weight (rarity) × range fit × HP preference × repeat penalty; 0 while the attack is on its pack cooldown.
- **Weapon properties.** Slash beats Soft, Strike beats Armored, Stab beats Aerial. Items get their property from the item tags `bestiary:weapon_property/slash|stab|strike`; bare hands hit as Strike, arrows and tridents as Stab.
- **Three resistance levels.** Normal hit; effective hit (×1.5); Break: effective hits prime it, and while Broken every hit does ×3 and the creature can't take a token.
- **Players are Aerial while airborne**, so creature Stab attacks are effective on them.
- **Hit reaction.** Hitstop (animation freeze + shake), a white flash instead of the red tint, then a recoil scaled by the hit level. A pale pulse while Broken.
- **Vanilla particles and sounds only.**

All numbers are in the server config (`bestiary-server.toml`).

## Adding a creature

1. `entity/<name>/<Name>.java` extends `BestiaryCreature`: pick a `BodyType`, define action ids (ints the client animates), and in `registerGoals` create `combatGoal = new CreatureCombatGoal(this, <Name>Attacks.ALL)`.
2. `<Name>Attacks.java`: each attack is a `PhasedAttack(AttackSpec, phases)`. Use `Phase.windup` for the telegraph (interruptible), `Phase.active` for the dangerous part, `Phase.recover` for the punish window. `.invulnerable()` for phases where it can't be hit (underground, etc.).
3. Register the type in `registry/ModEntities`, attributes and spawn rules in `Bestiary`, a spawn egg in `ModItems`.
4. Client: a model extending `HierarchicalModel` that switches on `getAction()` and `actionSeconds()`, and a renderer extending `CreatureRenderer`. Register both in `client/BestiaryClient`.
5. Data: lang, loot table, biome modifier for spawns.

## Carrat

A carrot-rat (Nitpipi's model in `blockbench/Carrat.bbmodel`). It rests head-first in the dirt with its leafy tail out, each at its own angle.
- Day: ignores you. Hit one and the whole nearby pack pops out and flees, calms down, then each finds a new spot and digs back in.
- Night: wakes when you come near and alerts its pack, then hunts with attack turns.
- Soft (Slash is effective). All attacks are Stab.
- Attacks: **Pounce** (melee, preferred at high HP), **Dirt kick** (three clods, ranged, preferred at low HP), **Drill burrow** (rare, pack cooldown 15s): bores in spinning, tunnels after you, rumbles, erupts straight up, falls back nose-first and gets stuck for a moment.
- Spawns in packs of 3–6 in plains, meadows and forests. Drops 0–2 carrots.
