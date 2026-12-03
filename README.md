# KillEffect

Paper 26.3 plugin. When a player kills another player, there's a chance (with a pity bonus
for dry streaks) of a rook-sacrifice effect plus a sound. Mobs never trigger it.

## Build via GitHub
1. Push this folder to a new GitHub repo (branch `main`). Keep the `pack/` folder in the repo.
2. Open the **Actions** tab, wait for the **Build** run, and download the `KillEffect` artifact.
3. Drop the jar in `plugins/`, start the server once, then edit `plugins/KillEffect/config.yml`.
4. Set `pack.url` to your repo's raw link, `https://raw.githubusercontent.com/<user>/<repo>/main/pack/KillEffect-pack.zip`
   (the repo must be public). The plugin sends the sound to players on join, no `server.properties` edits.

## Changing the audio
Replace `resourcepack/assets/killeffect/sounds/he_sacrifices_the_rook.ogg` (mono .ogg),
rebuild `pack/KillEffect-pack.zip` from the contents of `resourcepack/`, and put its new
`sha1sum` in `pack.sha1`.

## Tuning
`luck.base-chance: 1.0` to test, then back to `0.25`.
