# Health Drain

Fabric mod that gradually lowers your **maximum hearts** over time. Designed for challenge runs and manhunt-style multiplayer.

Compatible with **Minecraft 26.2** and **Fabric Loader 0.19.3**, matching the latest [SpeedRunIGT](https://modrinth.com/mod/speedrunigt) release (`14.2+26.2.x`).

---

## Features

- Reduces **max health** on a timer (not just current HP)
- Configurable interval, starting hearts, minimum hearts, and hearts lost per tick
- Half-heart support (e.g. floor at `0.5`)
- On-screen countdown until the next heart loss
- Optional chat message + sound when hearts drop
- Progress is saved per player and kept on death
- Timer only advances while the world is ticking (paused singleplayer does not drain)
- **Target mode** for manhunt: only one named player is drained
- In-game config via Mod Menu (Cloth Config is bundled)

### Default behavior

| Setting | Default |
|---------|---------|
| Starting hearts | 10 |
| Interval | 90 seconds |
| Hearts lost per interval | 1 |
| Minimum hearts | 0.5 (half a heart) |
| Loss sound | Player Hurt |
| Target mode | Off (everyone is drained) |

---

## Dependencies

### Required

| Dependency | Version / notes |
|------------|-----------------|
| Minecraft | **26.2** |
| Java | **25+** |
| [Fabric Loader](https://fabricmc.net/use/) | **0.19.3+** |
| [Fabric API](https://modrinth.com/mod/fabric-api) | for **26.2** |

### Bundled

| Dependency | Notes |
|------------|--------|
| Cloth Config | Nested inside this mod’s JAR — no separate install needed |

### Optional

| Dependency | Notes |
|------------|--------|
| [Mod Menu](https://modrinth.com/mod/modmenu) | In-game config button (Mods → Health Drain) |
| [SpeedRunIGT](https://modrinth.com/mod/speedrunigt) | Compatible; not required |

---

## Install

1. Install **Fabric Loader 0.19.3+** for Minecraft **26.2**.
2. Install **Fabric API** for 26.2 into your `mods` folder.
3. (Recommended) Install **Mod Menu**.
4. Drop `healthdrain-1.0.0.jar` into the same `mods` folder.
5. Launch once so `config/healthdrain.json` is generated.

---

## Singleplayer setup

1. Install the dependencies and Health Drain as above (on your client).
2. Create or open a world.
3. Open **Mods → Health Drain** (or edit `.minecraft/config/healthdrain.json`).
4. Adjust settings as you like, for example:
   - Interval: `90`
   - Starting hearts: `10`
   - Minimum hearts: `0.5`
5. Leave **Target mode** off unless you specifically want only one account drained.
6. Play — you’ll see **Next heart: M:SS** above the hotbar, and max hearts will drop on schedule.

**Tips**

- Pausing the game pauses the drain (server isn’t ticking).
- Creative / Spectator pause the drain when **Only Survival / Adventure** is on.
- Drain progress is saved with the player and kept after death.

---

## Multiplayer setup

Health Drain runs on the **server side**. Clients need the mod for the countdown HUD and Mod Menu, but **who gets drained is decided by the server’s config**.

### Option A — LAN / Open to LAN (host world)

The host’s game *is* the server, so the host’s config applies to everyone.

1. **Host** installs Fabric Loader, Fabric API, Health Drain (and ideally Mod Menu).
2. **Other players** should also install Health Drain (+ Fabric API) so they see the countdown if they’re the target.
3. Host opens **Mods → Health Drain → Multiplayer**:
   - Enable **Target mode**
   - Set **Target player name** to the runner’s Minecraft username (case-insensitive)
4. Host opens to LAN / invites friends.
5. Only the named player loses max hearts; hunters are unaffected.

### Option B — Dedicated server

Client Mod Menu **does not** change the dedicated server. Edit the server config file.

1. Install on the **server**:
   - Fabric Loader for 26.2
   - Fabric API
   - Health Drain JAR → server `mods/` folder
2. Start the server once to generate `config/healthdrain.json`.
3. Stop the server (or edit carefully while running, then restart) and set manhunt options:

```json
{
  "enabled": true,
  "targetMode": true,
  "targetPlayerName": "RunnerUsername",
  "intervalSeconds": 90,
  "heartsLostPerInterval": 1.0,
  "startingHearts": 10.0,
  "minimumHearts": 0.5,
  "onlySurvivalAdventure": true,
  "notifyOnLoss": true,
  "showCountdownTimer": true,
  "lossSound": "HURT"
}
```

4. Restart the server (recommended after hand-editing).
5. **Players** should install Health Drain + Fabric API on their clients for the HUD/timer/sounds.
6. Only `targetPlayerName` is drained. Everyone else plays with normal max health.

### Manhunt checklist

- [ ] Target mode = `true`
- [ ] Target name matches the runner’s username exactly (ignoring case)
- [ ] Config is on the **host/server**, not only on a client joining a dedicated server
- [ ] Runner has the mod installed if they want the countdown HUD

If target mode is on but `targetPlayerName` is empty, **nobody** is drained.

---

## Configuration

### In-game (Mod Menu)

**Mods → Health Drain**

Tabs:

| Tab | Contents |
|-----|----------|
| **General** | Enabled, interval, hearts lost, starting/minimum hearts, Survival-only |
| **Multiplayer** | Target mode + target player name |
| **Display** | Countdown HUD, chat notify |
| **Audio** | Loss sound |

Mod Menu saves apply immediately to an integrated/LAN host.

### Config file

Path: `config/healthdrain.json`

```json
{
  "enabled": true,
  "intervalSeconds": 90,
  "heartsLostPerInterval": 1.0,
  "startingHearts": 10.0,
  "minimumHearts": 0.5,
  "onlySurvivalAdventure": true,
  "notifyOnLoss": true,
  "showCountdownTimer": true,
  "lossSound": "HURT",
  "targetMode": false,
  "targetPlayerName": ""
}
```

Heart values support halves: `0.5`, `1.0`, `1.5`, …

After hand-editing the file, restart the world or server so values reload cleanly.

### Options reference

| Option | Type | Default | Description |
|--------|------|---------|-------------|
| `enabled` | boolean | `true` | Master switch. Off = no drain, no timer. |
| `intervalSeconds` | int | `90` | Seconds between each max-health drop. |
| `heartsLostPerInterval` | number | `1.0` | Max hearts removed each interval. |
| `startingHearts` | number | `10.0` | Max hearts at the start of a run. |
| `minimumHearts` | number | `0.5` | Lowest max hearts allowed (`0.5` = half a heart). |
| `onlySurvivalAdventure` | boolean | `true` | Don’t advance the timer in Creative/Spectator. |
| `notifyOnLoss` | boolean | `true` | Chat message when max hearts decrease. |
| `showCountdownTimer` | boolean | `true` | HUD text above the hotbar: `Next heart: M:SS`. |
| `lossSound` | string | `"HURT"` | Sound on loss: `OFF`, `HURT`, `ANVIL`, `TOTEM`. |
| `targetMode` | boolean | `false` | If true, only `targetPlayerName` is drained. |
| `targetPlayerName` | string | `""` | Username of the player to drain (case-insensitive). |

### Loss sounds

| Value | In-game label | Effect |
|-------|---------------|--------|
| `OFF` | Off | No sound |
| `HURT` | Player Hurt | Vanilla hurt sound |
| `ANVIL` | Anvil | Anvil land |
| `TOTEM` | Totem | Totem of Undying |

---

## How the timer works

- Counts **game ticks** on the server (20 ticks ≈ 1 second).
- Singleplayer pause → timer pauses.
- When max hearts hit the minimum, draining and the countdown stop.
- Non-targeted players (target mode) never see the countdown and keep full normal max health from this mod’s perspective.

---

## Building from source

Requirements: **Java 25+**

```bash
./gradlew build
```

On Windows:

```bat
gradlew.bat build
```

Output JAR:

```text
build/libs/healthdrain-1.0.0.jar
```

---

## Releases

This repo uses GitHub Actions to build and publish releases.

### Create a release

1. Update `mod_version` in `gradle.properties` (for example `1.0.0`).
2. Commit the version bump.
3. Create and push a version tag:

```bash
git tag v1.0.0
git push origin v1.0.0
```

4. The **Release** workflow builds the mod and attaches the playable `healthdrain-*.jar` to a GitHub Release named **Health Drain 1.0.0**.

You can also draft a release in the GitHub UI with tag `v1.0.0` — pushing the tag is what triggers the workflow.

### CI

Pushes and pull requests to `main` run the **Build** workflow to verify the project compiles.

---

## Compatibility notes

- Built against the same Fabric Loader / Minecraft version as current SpeedRunIGT for 26.2.
- Soft-depends on Mod Menu; the mod runs fine without it (use the JSON config).
- Cloth Config is bundled; you normally do not need a separate Cloth Config JAR.

---

## License

MIT — see [LICENSE](LICENSE).
