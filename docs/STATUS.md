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

- Version 1 is built: presets, settings screens, keys, command, Mod Menu. The automated game test
  passes with and without Sodium. Waiting for a check in the real game.

## Next

- First pull request into `main`. GitHub only offers the manual runs (test build, release) once the
  workflow files are on `main`.
- Decorative blocks for the SkyBlock area presets, from checks in the game.
- Then the first release (stage 4 in `docs/PROJECT_PLAN.md`).

## Not tested on a real device or service

- Real graphics card (the automated test uses software rendering), shaders.
- The area presets on Hypixel, also together with Catharsis. The fixed gold proof looked right.

## Known bugs and open questions

- No licence chosen yet; `fabric.mod.json` says all rights reserved.
