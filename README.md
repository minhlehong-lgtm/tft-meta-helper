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
   - Authentic `4×7` TFT hexagonal board supporting **long-press drag-and-drop** unit repositioning.
   - **Drag-and-drop Item Tray** directly onto champions on the board (up to 3 items per unit), including **Trait Emblems** and star-level toggles (`1★ / 2★ / 3★`).
   - Automatic trait breakpoint calculation, smart champion suggestions to complete synergies, persistent local comp saving, and **team code import/export**.
3. **Augment Advisor:**
   - **3-Augment Comparison:** Pick up to 3 in-game augments by stage (`2-1`, `3-2`, `4-2`) to get synergy-aware rankings and tactical *When to Pick / When to Reroll* advice.
   - **Augment Directory:** Filter by tier (**Silver**, **Gold**, **Prismatic**) and search by effect.
4. **Quick Reference (Items • Champions & Traits • Roll Odds):**
   - **Items:** Full Set 19 item grid with component filtering; tap any item to inspect stats, 2-component recipe, and detailed effects.
   - **Champions & Traits:** Complete roster of **94 champions** (including 7-cost units and **32 Unlockable Champions**), filterable by cost (`1–7`), **Trait**, and **Unlockable** status, with toggleable ability descriptions & mana costs.
   - **Roll Odds & Pool Size:** Interactive level `3–10` shop odds slider and champion bag size reference.

---

## Strengths

- **Lightweight & Fast In-Game Lookup:** Designed for one-handed portrait usage with offline `DataStore` caching for instant startup even on unstable connections.
- **120Hz UI Performance:** Dark Hextech/OP.GG-inspired theme with optimized image loading and smooth scrolling on modern Android flagships (OPPO ColorOS, Xiaomi HyperOS, etc.).
- **Intuitive Controls:** Direct drag-and-drop item equipping and 1-tap transition from Meta comps to Team Builder.
- **Zero-Rebuild Data Updates:** Meta compositions and patch data sync automatically via GitHub without requiring APK reinstalls.

## Current Limitations

- **No Floating Overlay Mode Yet:** Runs as a standalone app (use Android split-screen or floating window mode while in-game).
- **Periodic Meta Sync:** Meta statistics refresh on scheduled sync cycles rather than live personal Riot Match History API integration.
- **Set Scope:** Currently tuned for **Set 19 (Patch 19.1c)**; niche late-game variations for low-pickrate comps may have minimal notes.

## Roadmap

- [ ] **Shareable Board Snapshots:** Export hex board setups as clean images for quick sharing.
- [ ] **Floating Window Overlay:** In-game quick-lookup overlay support.
- [ ] **Automated Set Transitions:** Expand sync pipeline for Artifacts, Radiant items, and seamless future set rollouts.
- [ ] **Component-Based Comp Recommender:** Suggest top-performing meta comps from your current bench item components.

---

## Installation (Android)

1. Open the **[Actions](../../actions)** tab on GitHub.
2. Select the latest successful **Build Android APK** workflow run.
3. Scroll down to **Artifacts** and download **`TFT-Meta-Helper-debug-apk`**.
4. Extract the `.zip` archive to get `app-debug.apk`.
5. Transfer `app-debug.apk` to your Android device and open it to install *(allow installation from unknown sources if prompted)*.

---

## License

Copyright © 2026 **LêMinhTFT**. Released under the [MIT License](LICENSE) for non-commercial community use.
