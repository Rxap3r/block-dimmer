# Status

Where the project stands, for the next session. Keep it under one page and replace old text.

**Don't write "released" or "in a pull request" here.** That is out of date the moment the owner
merges. Look it up instead:

```bash
git ls-remote --tags origin
```

```bash
git log --oneline origin/main..origin/dev
```

## In progress

- Stage 1, the proof: gold blocks fixed at 60% darker. Works in the automated game test with
  Sodium 0.9.4 and without it. Waiting for a check in the real game.

## Next

- Stage 2 in `docs/PROJECT_PLAN.md`, then the SkyBlock area presets (stage 3a).

## Not tested on a real device or service

- Real graphics card (the automated test uses software rendering), Hypixel, Catharsis, other
  resource packs, shaders.

## Known bugs and open questions

- The blocks of each SkyBlock area are not collected yet.
- No licence chosen yet; `fabric.mod.json` says all rights reserved.
