# Bundled fonts (design-spec §8)

Both bundled (never runtime-downloaded), variable, with the axes Dryft animates.

## `inter_variable.ttf` (OFL)
Inter variable (`opsz,wght`). Tabular figures via the `tnum` feature (see `theme/Type.kt`) so the
odometer's digit columns don't jitter. Source: google/fonts `ofl/inter`.

## `material_symbols_rounded.ttf` (Apache-2.0)
Material Symbols Rounded, variable — axes **FILL, GRAD, opsz, wght** (FILL drives the tab select
outlined→filled morph in `icon/DryftIcon.kt`). **Subset** from the full 15 MB font to only the glyphs
we use (62 KB). Codepoints live in the `DryftIcon` enum.

**When a new phase adds an icon:** add its codepoint to `DryftIcon`, then re-subset (keep all 4 axes):

```
# full font: github.com/google/material-design-icons  variablefont/MaterialSymbolsRounded[FILL,GRAD,opsz,wght].ttf
python -m fontTools.subset MaterialSymbolsRounded.ttf \
  --unicodes=<comma-separated hex codepoints, all icons> \
  --output-file=material_symbols_rounded.ttf \
  --layout-features='*' --name-IDs='*' --recalc-bounds
```

Current codepoints: e9b2 ea12 e666 ea19 f20b f0d3 e5c4 e8b8 e429 e868 e40a e9b0 e871.
