import json
import urllib.request

# 1. Fetch the latest patch version
versions_url = "https://ddragon.leagueoflegends.com/api/versions.json"
with urllib.request.urlopen(versions_url) as response:
  latest_version = json.loads(response.read().decode())[0]

print(f"Fetching item data for patch {latest_version}...")

# 2. Fetch Data Dragon item.json
items_url = f"https://ddragon.leagueoflegends.com/cdn/{latest_version}/data/en_US/item.json"
with urllib.request.urlopen(items_url) as response:
  raw_items = json.loads(response.read().decode())["data"]

# 3. Premade Mappings: Item Tag -> Champion Classes
# Valid Riot classes: "Assassin", "Fighter", "Mage", "Marksman", "Support", "Tank"

GOOD_FOR_MAP = {
    # Physical / AD
    "Damage": ["Assassin", "Fighter", "Marksman"],
    "CriticalStrike": ["Marksman"],
    "AttackSpeed": ["Marksman", "Fighter"],
    "OnHit": ["Marksman", "Fighter"],
    "LifeSteal": ["Marksman", "Fighter"],
    "ArmorPenetration": ["Assassin", "Fighter", "Marksman"],
    "Lethality": ["Assassin", "Marksman"],  # Virtual tag from description
    # Magic / AP
    "SpellDamage": ["Mage", "Assassin", "Support"],
    "MagicPenetration": ["Mage", "Assassin"],
    "Mana": ["Mage", "Support"],
    "ManaRegen": ["Support", "Mage"],
    "AbilityHaste": ["Mage", "Fighter", "Assassin", "Support", "Tank"],
    "CooldownReduction": ["Mage", "Fighter", "Assassin", "Support", "Tank"],
    # Defense / Tank
    "Health": ["Tank", "Fighter", "Support"],
    "Armor": ["Tank", "Fighter", "Support"],
    "SpellBlock": ["Tank", "Fighter", "Support"],
    "HealthRegen": ["Tank", "Fighter"],
    "Tenacity": ["Tank", "Fighter"],
    # Utility / Movement
    "Aura": ["Support", "Tank"],
    "GoldPer": ["Support"],
    "Slow": ["Support", "Tank", "Mage"],
    "NonbootsMovement": ["Assassin", "Fighter", "Marksman", "Tank"],
    # Note: "GrievousWounds" intentionally omitted so buyer classes come from primary stats
}

GOOD_AGAINST_MAP = {
    # Physical / AD
    "Damage": ["Tank", "Fighter"],
    "CriticalStrike": ["Tank", "Fighter"],
    "AttackSpeed": ["Tank", "Fighter"],
    "OnHit": ["Tank", "Fighter"],
    "ArmorPenetration": ["Tank", "Fighter"],
    "Lethality": ["Marksman", "Mage", "Assassin", "Support"],  # Flat pen vs squishies
    # Magic / AP
    "SpellDamage": ["Marksman", "Mage", "Assassin", "Support"],
    "MagicPenetration": ["Tank", "Fighter"],
    # Defense / Resistances
    "Health": ["Assassin", "Mage"],  # Effective vs flat burst damage
    "Armor": ["Marksman", "Fighter", "Assassin"],
    "SpellBlock": ["Mage", "Assassin"],
    "Tenacity": ["Mage", "Support", "Tank"],  # Counters heavy CC classes
    # Utility / Anti-mechanics
    "Slow": ["Fighter", "Tank"],  # Kiting immobile melee classes
    "GrievousWounds": ["Fighter", "Support", "Tank"],  # Anti-heal vs sustain/enchanters
}


def get_effective_tags(item):
  """Combines Riot's native tags with virtual tags parsed from the description."""
  tags = set(item.get("tags", []))
  desc = item.get("description", "").lower()

  if "grievous wounds" in desc:
    tags.add("GrievousWounds")
  if "lethality" in desc:
    tags.add("Lethality")

  return tags


def map_classes(tags, mapping):
  """Resolves a set of item tags into a sorted list of unique champion classes."""
  classes = set()
  for tag in tags:
    if tag in mapping:
      classes.update(mapping[tag])
  return sorted(classes)


def get_uniqueness(item):
  tags = item.get("tags", [])
  description = item.get("description", "")
  has_components = len(item.get("from", [])) > 0
  builds_into_nothing = len(item.get("into", [])) == 0
  total_gold = item.get("gold", {}).get("total", 0)

  if "Boots" in tags:
    return "Boots"

  is_legendary = has_components and builds_into_nothing and total_gold >= 2000
  is_explicitly_unique = (
      "Unique" in description or "Limited to 1" in description
  )

  if is_legendary or is_explicitly_unique:
    return "Unique"

  return None


def is_valid_sr_equipment(item_id, item):
  """Filters out legacy items, mode variants, consumables, trinkets, and champion-locked items."""
  # 1. Must exist on current Summoner's Rift (map 11) and be purchasable in store
  if not item.get("maps", {}).get("11", False):
    return False
  if not item.get("gold", {}).get("purchasable", False):
    return False
  if item.get("inStore") is False or item.get("hideFromAll", False):
    return False

  # 2. Exclude non-standard / mode-specific item IDs (Arena, ARAM, Swiftplay)
  if int(item_id) >= 10000:
    return False

  # 3. Exclude champion-specific and ally-specific items (e.g., Kalista's Black Spear)
  if item.get("requiredChampion") or item.get("requiredAlly"):
    return False

  # 4. Exclude consumables, trinkets, and 0-gold utility tokens
  tags = set(item.get("tags", []))
  if item.get("consumed", False) or item.get("consumeOnFull", False):
    return False
  if "Consumable" in tags or "Trinket" in tags:
    return False
  if item.get("gold", {}).get("total", 0) <= 0:
    return False

  return True


# 4. Build the Summoner's Rift equipment list
items_list = []
seen_names = set()

for item_id, item in raw_items.items():
  if not is_valid_sr_equipment(item_id, item):
    continue

  name = item["name"]
  if name in seen_names:
    continue
  seen_names.add(name)

  effective_tags = get_effective_tags(item)

  items_list.append({
      "name": name,
      "gold": item["gold"]["total"],
      "uniqueness": get_uniqueness(item),
      ##"tags": sorted(effective_tags),
      "goodFor": map_classes(effective_tags, GOOD_FOR_MAP),
      "goodAgainst": map_classes(effective_tags, GOOD_AGAINST_MAP),
  })

items_list.sort(key=lambda x: x["name"])

# 5. Save to JSON
output_filename = "lol_items.json"
with open(output_filename, "w", encoding="utf-8") as f:
  json.dump(items_list, f, indent=2, ensure_ascii=False)

print(
    f"Saved {len(items_list)} current Summoner's Rift items to"
    f" {output_filename}!"
)