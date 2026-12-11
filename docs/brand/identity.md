# VYRO — Brand identity (source of truth: vyro-brand-sheet.png)

**Tagline:** CREATE. SHARE. EXPLODE.
**Essence:** A global social platform where great content reaches everyone.
**Pillars:** Global Community · Viral Reach · Discover More · Connect Deeper

| Token | Name | Hex |
|---|---|---|
| Black | Deep Black | `#0A0A0A` |
| White | Pure White | `#FFFFFF` |
| Graphite | Graphite | `#4A4A4A` |
| Silver | Silver | `#D1D1D6` |

**Typography:** Montserrat (customized). Drop `montserrat_*.ttf` into `android/app/src/main/res/font/`
and switch `VyroFont` in `ui/Theme.kt`.

**Logo:** bold "V" crossed by an orbit with a satellite dot. Implemented as `VyroMark` (Compose Canvas)
and `res/drawable/ic_launcher_foreground.xml` (adaptive icon). Replace with the official vector export when available.

**UI language:** pure dark mode, monochrome, photo-first feed; stories row, post cards, 5-tab bottom bar
(Home · Search · Create · Reels · Profile).
