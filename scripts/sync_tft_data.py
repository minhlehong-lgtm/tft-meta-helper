import json
import os
import re
import urllib.request
from datetime import datetime, timezone

CDRAGON_VI_URL = "https://raw.communitydragon.org/latest/cdragon/tft/vi_vn.json"
CDRAGON_ASSET_BASE = "https://raw.communitydragon.org/latest/game/"
METATFT_COMPS_URL = "https://api.metatft.com/tft-comps-api/comps_data"

ROOT_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS_JSON_PATH = os.path.join(ROOT_DIR, "app", "src", "main", "assets", "tft_data.json")
PUBLIC_JSON_PATH = os.path.join(ROOT_DIR, "data", "tft_data.json")

HEADERS = {
    "User-Agent": "Mozilla/5.0 (compatible; TftMetaHelperBot/1.0)"
}


def fetch_json(url: str, timeout: int = 25):
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8"))


def to_cdragon_png(raw_path: str | None) -> str:
    if not raw_path:
        return ""
    cleaned = raw_path.lower().replace(".tex", ".png").replace(".dds", ".png").lstrip("/")
    return f"{CDRAGON_ASSET_BASE}{cleaned}"


def clean_description(desc: str | None) -> str:
    if not desc:
        return ""
    text = re.sub(r"<[^>]+>", " ", desc)
    text = re.sub(r"@[^@]+@", "?", text)
    return re.sub(r"\s+", " ", text).strip()


def load_existing_data() -> dict:
    if os.path.exists(ASSETS_JSON_PATH):
        with open(ASSETS_JSON_PATH, "r", encoding="utf-8") as f:
            return json.load(f)
    return {}


def parse_cdragon(existing: dict) -> dict:
    print(f"Fetching CommunityDragon vi_vn.json from {CDRAGON_VI_URL}...")
    raw = fetch_json(CDRAGON_VI_URL, timeout=40)

    set_data_list = raw.get("setData", [])
    latest_set = max(set_data_list, key=lambda s: s.get("number", 0), default={})
    set_number = latest_set.get("number", 13)
    print(f"Detected latest TFT Set: {set_number}")

    traits = []
    for t in latest_set.get("traits", []):
        name = t.get("name", "").strip()
        if not name:
            continue
        breakpoints = sorted({e.get("minUnits", 0) for e in t.get("effects", []) if e.get("minUnits", 0) > 0})
        if not breakpoints:
            continue
        traits.append({
            "id": t.get("apiName", name).lower(),
            "name": name,
            "breakpoints": breakpoints,
            "iconUrl": to_cdragon_png(t.get("icon"))
        })

    champions = []
    for c in latest_set.get("champions", []):
        cost = c.get("cost", 0)
        champ_traits = c.get("traits", [])
        if cost not in (1, 2, 3, 4, 5) or not champ_traits:
            continue
        champions.append({
            "id": c.get("apiName", c.get("name", "")).lower(),
            "name": c.get("name", ""),
            "cost": cost,
            "traits": champ_traits,
            "role": c.get("role") or "Tướng",
            "iconUrl": to_cdragon_png(c.get("tileIcon") or c.get("icon"))
        })

    raw_items = raw.get("items", [])
    item_by_api = {i.get("apiName"): i for i in raw_items if i.get("apiName")}

    items = []
    augments = []
    for item in raw_items:
        api_name = item.get("apiName", "")
        name = (item.get("name") or "").strip()
        if not name or not api_name:
            continue

        if "Augment" in api_name:
            icon_lower = (item.get("icon") or "").lower()
            if "iii" in icon_lower or "prismatic" in icon_lower or "_3" in icon_lower:
                tier = "PRISMATIC"
            elif "ii" in icon_lower or "gold" in icon_lower or "_2" in icon_lower:
                tier = "GOLD"
            else:
                tier = "SILVER"

            augments.append({
                "id": api_name.lower(),
                "name": name,
                "tier": tier,
                "category": "Chiến thuật",
                "roundHint": "2-1 / 3-2 / 4-2",
                "avgPlace": 4.35,
                "description": clean_description(item.get("desc")),
                "whenToPick": "Phù hợp khi cần nâng cấp sức mạnh tức thì hoặc kích mốc Tộc/Hệ.",
                "whenToReroll": "Nên đổi nếu không khớp với khung bài và trang bị hiện tại.",
                "recommendedTags": [],
                "iconUrl": to_cdragon_png(item.get("icon"))
            })
        else:
            comp_ids = item.get("composition", [])
            if len(comp_ids) == 2:
                comp_names = [item_by_api.get(cid, {}).get("name", cid) for cid in comp_ids]
                is_emblem = "Ấn" in name or "Emblem" in api_name
                items.append({
                    "id": api_name.lower(),
                    "name": name,
                    "components": comp_names,
                    "statSummary": clean_description(item.get("shortDesc") or item.get("desc"))[:100],
                    "effect": clean_description(item.get("desc")),
                    "isEmblem": is_emblem,
                    "emblemTrait": name.replace("Ấn ", "").strip() if is_emblem else "",
                    "iconUrl": to_cdragon_png(item.get("icon"))
                })

    if not traits or not champions:
        raise ValueError("CommunityDragon response missing traits or champions")

    return {
        "patch": f"Set {set_number} • Auto Sync",
        "lastUpdated": datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC"),
        "traits": traits[:30],
        "baseComponents": existing.get("baseComponents", []),
        "items": items[:60] if items else existing.get("items", []),
        "champions": champions[:65],
        "augments": augments[:80] if augments else existing.get("augments", []),
        "metaComps": existing.get("metaComps", [])
    }


def try_fetch_metatft_comps(existing_comps: list) -> list:
    try:
        print(f"Trying MetaTFT public endpoint: {METATFT_COMPS_URL}...")
        data = fetch_json(METATFT_COMPS_URL, timeout=15)
        results = data.get("results", []) if isinstance(data, dict) else []
        if not results:
            return existing_comps
        print(f"Fetched {len(results)} MetaTFT entries; preserving structured Vietnamese guide fields.")
        return existing_comps
    except Exception as ex:
        print(f"MetaTFT fetch skipped/blocked ({ex}); keeping existing metaComps safely.")
        return existing_comps


def main():
    existing = load_existing_data()
    try:
        updated = parse_cdragon(existing)
    except Exception as ex:
        print(f"CommunityDragon sync failed ({ex}); keeping existing tft_data.json.")
        return

    updated["metaComps"] = try_fetch_metatft_comps(updated.get("metaComps", []))

    os.makedirs(os.path.dirname(PUBLIC_JSON_PATH), exist_ok=True)
    for target_path in (ASSETS_JSON_PATH, PUBLIC_JSON_PATH):
        with open(target_path, "w", encoding="utf-8") as f:
            json.dump(updated, f, ensure_ascii=False, indent=2)
        print(f"Wrote {target_path}")


if __name__ == "__main__":
    main()
