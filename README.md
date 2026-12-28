# Wizard TD

A tower-defense game built in Java with the [Processing](https://processing.org/) library. Place wizard towers along the path to stop waves of monsters from reaching your wizard's house, using a mana economy to build and upgrade towers between waves.

## Running

```bash
./gradlew run
```

or build a standalone fat jar:

```bash
./gradlew shadowJar
java -jar build/libs/scaffold-1.0-all.jar
```

## Controls

| Key | Action |
|---|---|
| `T` | Toggle build mode, then click an empty tile to place a tower |
| `1` | Toggle upgrade mode: tower range |
| `2` | Toggle upgrade mode: tower firing speed |
| `3` | Toggle upgrade mode: tower damage |
| `M` | Cast the mana pool spell (raises mana cap and regen rate, cost increases with each use) |
| `P` | Pause / resume |
| `F` | Toggle fast-forward (2x speed) |

The same actions are also available by clicking the matching buttons in the sidebar. Only one of build/upgrade-range/upgrade-speed/upgrade-damage mode can be active at a time — selecting one deselects the others.

## Gameplay

- Monsters spawn in waves and follow the shortest path (A*) from their spawn point to the wizard's house.
- Each tower automatically fires fireballs at monsters within range, at a rate determined by the tower's firing speed.
- Killing monsters and passive regeneration grant mana, which is spent on placing and upgrading towers and casting the mana pool spell.
- Losing all mana (going negative) ends the game in defeat; clearing all waves ends it in victory.
- Wave count, monster stats and tower costs are configured in `config.json`; the map layout is read from the `layout` field there (e.g. `level3.txt`).

## Tests

```bash
./gradlew test
```
