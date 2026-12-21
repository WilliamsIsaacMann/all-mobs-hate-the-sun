# All Mobs Hate The SUN

Hostile mobs catch fire in direct sunlight. Server-side only: no client rendering, no packets,
no config.

The sun burns hostile mobs (`Monster` on modern versions, `EntityMob` on 1.12.2) when the level's
own daylight predicate says the sun is up and the mob is exposed to the sky. Mobs that are in
water or rain, in powder snow, already burning, or standing under cover are left alone. Ignition
is eight seconds of fire, exactly like the reference implementation.

## Variant matrix

| Minecraft | Fabric | Forge | NeoForge |
|---|---|---|---|
| 1.12.2 | - | `1.12.2-forge` | - |
| 1.20.1 | `1.20.1-fabric` | `1.20.1-forge` | - |
| 1.21.1 | `1.21.1-fabric` | `1.21.1-forge` | `1.21.1-neoforge` |
| 1.21.4 | `1.21.4-fabric` | `1.21.4-forge` | `1.21.4-neoforge` |
| 1.21.8 | `1.21.8-fabric` | `1.21.8-forge` | `1.21.8-neoforge` |
| 1.21.11 | `1.21.11-fabric` | `1.21.11-forge` | `1.21.11-neoforge` |
| 26.1.2 | `26.1.2-fabric` | `26.1.2-forge` | `26.1.2-neoforge` |
| 26.3 | `26.3-fabric` | `26.3-forge` | `26.3-neoforge` |
| 26.4 | `26.4-fabric` | `26.4-forge` | `26.4-neoforge` |

NeoForge did not exist before 1.20.2, so older versions are Fabric/Forge only. Each directory is
a self-contained Gradle project; there is no root build.

## How the port works

- Shared decision core: `SunRules.shouldIgnite(sunUp, wet, snow, alreadyBurning, seesSky)` is
  copied into every variant.
- The modern hook polls every loaded level twice per second from the loader's server tick event
  (`ServerTickEvents.END_SERVER_TICK` on Fabric, `ServerTickEvent` on Forge/NeoForge) and iterates
  loaded entities, so no mixins are needed on any loader.
- 1.12.2 uses Forge `LivingEvent.LivingUpdateEvent` per entity, matching the original per-tick
  reference most closely.
- Daylight uses the level's native predicate: `Level.isDay()` up to 1.21.4, `Level.isBrightOutside()`
  from 1.21.8 (the same method after its rename), and `World.isDaytime()` on 1.12.2.
- Ignition is `Entity.setRemainingFireTicks(160)` on modern versions (the exact effect of the
  reference's `igniteForSeconds(8)`) and `Entity.setFire(8)` on 1.12.2.

## CI

- `.github/workflows/build.yml` builds all 24 cells and verifies both the product and testmod jars.
- `.github/workflows/behavior.yml` launches the real game per cell with a CI-only probe mod
  (`itamio.allmobshatesun_test`): a creeper must ignite in direct sun, and must NOT ignite under a
  roof, in water, in powder snow, in rain or at night. Negative-control legs run the probe without
  the product and must observe the missing ignition. 1.12.2 boots a dedicated Forge server with a
  Mineflayer player.

Everything is built and tested only on GitHub Actions.

## License

MIT (see `LICENSE`).
