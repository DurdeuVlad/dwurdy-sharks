# The Dwurdy Sharks wiki

Made for <https://durdeuvlad.github.io/dwurdy-sharks/>. A push to `master` that touches the wiki, or a new release,
builds and publishes it (`.github/workflows/wiki.yml`). A pull request only builds it.

## Build it on your computer

```
pip install -r wiki/requirements.txt
cd wiki
mkdocs serve
```

Then open <http://127.0.0.1:8000/dwurdy-sharks/>. You need the git tags: `git fetch --tags`.

The build stops on a dead link, a missing picture, a heading that does not exist, an animal without a text, a
rewritten setting that no longer exists, or an em dash.

## Where things are

| Path | What it is |
|---|---|
| `docs/` | the pages written by hand |
| `species_text.py` | what the wiki says about each of the 32 animals; the animal pages are made from it |
| `docs/img/animals/` | the drawings: `<id>.webp` from the side, all to the same scale, and `<id>-turned.webp` |
| `tools/draw.py` | draws them from the mod's own models and textures; `tools/sizes.json` has the lengths in blocks |
| `content/pictures/` | pictures made in Blender (`.webp`, 1280 by 720). Never call them screenshots |
| `sharks_data.py` | reads health, bite, prey, oceans, recipes and settings from the release and makes the pages |
| `brand/`, `templates/` | the looks: a sea chart with buff land, pale shallows and magenta notes; `chart.js` filters the size chart |
| `shell/` | search, menu, page layout, checks. The same in the wikis of all Dwurdy mods |

## An animal is new or looks different

1. Run `python wiki/tools/draw.py` (needs Pillow and numpy).
2. Write a text for it in `species_text.py`.

The size is that of the model. The setting `bodyScale()` in the code only makes the hitbox bigger.

## It describes the released version

Health, bite, armor, speed, prey, oceans, recipes and all settings come from the newest `vX.Y.Z` tag, which is the
version for Minecraft 1.21.1. The words of a setting come from `docs/CONFIG.md`, unless `SETTING_TEXT` in
`sharks_data.py` has better ones. To preview the next version: `WIKI_REF=HEAD mkdocs serve`.

To be checked by hand at every release:

- the pages under `docs/`, and what each shark gives in `species_text.py` (`feed`);
- the number of settings in `docs/servers/commands.md` (`/dwurdysharks config` tells it);
- versions of Minecraft, loaders and GeckoLib in `docs/servers/install.md`, `mkdocs.yml` and `docs/servers/rules.md`.

## At every release: the version history

`/history/` shows players what each version has, what came later and what is broken in it. It is made from
`versions.txt`; how to write an entry stands at the top of that file.

1. Write the entry of the new version from its release notes, one per version number, and leave the date empty. It stays
   hidden until the tag exists. A tag without an entry only gets a link to its release notes, and the build says so.
2. If a version is only for one Minecraft version, or a line only true there, start the line with `[1.20.1]`.
3. Go through the `?` lines at the top: a problem that is fixed now becomes a `!` line of the new version, one that was
   found becomes a new `?` line.

## Credit

The mod is based on Ben's Sharks by benndevs / PaoloBen (LGPL-3.0). Keep the credit on the front page and in the footer.
