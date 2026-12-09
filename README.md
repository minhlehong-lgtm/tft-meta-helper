# TFT Meta Helper

> **An Android companion app for Teamfight Tactics (TFT)** — Real-time meta tier list, interactive hex team builder, augment advisor, and quick reference tools tailored for **Set 19: Prismatic Tour (Patch 19.1c)**.

---

## Author & Contact

- **Author:** LêMinhTFT
- **Riot ID:** `Ayminh #yasuo`
- **Facebook:** [minh99812002](https://www.facebook.com/minh99812002/)
- **Feedback & Bug Reports:** `minhdz9981@gmail.com`

> *Built strictly for entertainment and community purposes — non-commercial project.*

---

## Key Features

1. **Meta Trends (Tier List):**
   - Covers **42 Set 19 meta compositions** ranked by tier (`S`, `A`, `B`) with practical stats: *Average Placement, Pick Rate, Win Rate, Top 4 Rate, and Total Games*.
   - In-depth composition guide organized into **4 views**: *Overview (hex positioning, late-game variants, core items)*, *Leveling Roadmap & Item Holders*, *Item Priority*, and *Flex Tips & Counters*.
   - Built-in **Refresh** button to pull the latest meta updates directly inside the app.
2. **Interactive Team Builder:**
   - Large `4×7` TFT hexagonal board with **full-hex champion portraits**, star badges, and equipped item icons.
   - **Long-press drag-and-drop** for both champions (from the 6-column roster tray) and items (up to 3 per unit) directly onto hex cells; tap champions in the roster to inspect skills/stats without accidentally adding them.
   - **2-Column Trait Synergy Panel** with official trait icons and active breakpoint highlights, smart synergy suggestions, persistent local comp saving, and **team code import/export**.
3. **Augment Advisor:**
   - **3-Augment Comparison:** Pick up to 3 in-game augments by stage (`2-1`, `3-2`, `4-2`) to get synergy-aware rankings and tactical *When to Pick / When to Reroll* advice.
   - **Augment Directory:** Filter by tier (**Silver**, **Gold**, **Prismatic**) and search by effect.
4. **Quick Reference (Items • Champions & Traits • Roll Odds):**
   - **Items (171 Total):** Full Set 19 catalog covering **Craftable Core (52), Radiant (37), Artifacts (32), Trait Emblems (21), and Trait/Special Items (19)** with component filtering and recipe tooltips.
   - **Champions & Traits:** Complete roster of **94 champions** (including 7-cost units and **32 Unlockable Champions**), filterable by cost (`1–7`), **Trait**, and **Unlockable** status, with toggleable ability descriptions & mana costs.
   - **Roll Odds & Pool Size:** Interactive level `3–10` shop odds slider and champion bag size reference.

---

## Strengths

- **120Hz Smooth UI & Instant Image Loading:** Powered by a tuned `Coil` image pipeline (25% memory cache, 100MB disk cache, hardware bitmaps, background tile preloading) and recycled `LazyColumn` grids tailored for modern Android flagships (OPPO ColorOS, Xiaomi HyperOS, etc.).
- **Lightweight & Offline-Ready:** Designed for one-handed portrait usage with `DataStore` caching for fast startup even on unstable connections.
- **Intuitive Controls:** Smooth directional tab transitions, direct drag-and-drop champion/item placement, and 1-tap transition from Meta comps to Team Builder.
- **Zero-Rebuild Data Updates:** Meta compositions and patch data sync automatically via GitHub without requiring APK reinstalls.

## Current Limitations

- **No Floating Overlay Mode Yet:** Runs as a standalone app (use Android split-screen or floating window mode while in-game).
- **Periodic Meta Sync:** Meta statistics refresh on scheduled sync cycles rather than live personal Riot Match History API integration.
- **Set Scope:** Currently tuned for **Set 19 (Patch 19.1c)**; niche late-game variations for low-pickrate comps may have minimal notes.

## Roadmap

- [ ] **Shareable Board Snapshots:** Export hex board setups as clean images for quick sharing.
- [ ] **Floating Window Overlay:** In-game quick-lookup overlay support.
- [ ] **Automated Set Transitions:** Expand sync pipeline for seamless future set rollouts.
- [ ] **Component-Based Comp Recommender:** Suggest top-performing meta comps from your current bench item components.

---

## Release History (Changelog)

### `v1.1.0` *(Latest)*
- **Performance & Animations:** Added directional slide/fade tab transitions, custom `Coil` memory/disk caching (`TftApp`), background preloading for all 94 champion tiles, and replaced heavy `FlowRow` layouts with recycled `LazyColumn` grids for 120Hz scrolling.
- **Expanded Item Arsenal (171 Items):** Added full Set 19 **Radiant (37)**, **Artifacts (32)**, **Trait Emblems (21)**, and **Trait/Special Items (19)** across both Builder and Quick Reference.
- **Revamped Team Builder UX:** Enlarged hex board with full-hex champion face portraits; added a **2-column Trait Panel** with official trait icons; switched the champion tray to a 6-column grid with unlock badges (tap to inspect skills, long-press drag to place on board); fixed an issue where moving units on the board opened the unit popup.

### `v1.0.0`
- **Initial Release for TFT Set 19 (Patch 19.1c):** OP.GG-inspired dark UI featuring 42 meta compositions with 4-tab detail views, interactive `4×7` hex Team Builder, 3-Augment stage comparator, 94 champions (including 7-costs & 32 Unlockables), shop roll odds & bag size tools, custom Teemo launcher icon, and Hextech motion splash screen.

---

## Installation (Android)

1. Open the **[Latest Release](../../releases/latest)** page on GitHub *(or browse older versions under **[All Releases](../../releases)**)*.
2. Download **`TFT-Meta-Helper-v1.1.0.apk`** directly under **Assets**.
3. Open the downloaded `.apk` on your Android device to install *(enable "Install unknown apps" if prompted)*.

*(Development builds are also available under the **[Actions](../../actions)** tab.)*

---

## License

Copyright © 2026 **LêMinhTFT**. Released under the [MIT License](LICENSE) for non-commercial community use.
