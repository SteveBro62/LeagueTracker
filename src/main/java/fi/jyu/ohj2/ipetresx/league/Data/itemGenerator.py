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
GOOD_FOR_MAP = {
    # Physical / AD
    "Damage": ["Assassin", "Fighter", "Marksman"],
    "CriticalStrike": ["Marksman"],
    "AttackSpeed": ["Marksman", "Fighter"],
    "OnHit": ["Marksman", "Fighter"],
    "LifeSteal": ["Marksman", "Fighter"],
    "ArmorPenetration": ["Assassin", "Fighter", "Marksman"],
    "Lethality": ["Assassin", "Marksman"],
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
}

GOOD_AGAINST_MAP = {
    # Physical / AD
    "Damage": ["Tank", "Fighter"],
    "CriticalStrike": ["Tank", "Fighter"],
    "AttackSpeed": ["Tank", "Fighter"],
    "OnHit": ["Tank", "Fighter"],
    "ArmorPenetration": ["Tank", "Fighter"],
    "Lethality": ["Marksman", "Mage", "Assassin", "Support"],
    # Magic / AP
    "SpellDamage": ["Marksman", "Mage", "Assassin", "Support"],
    "MagicPenetration": ["Tank", "Fighter"],
    # Defense / Resistances
    "Health": ["Assassin", "Mage"],
    "Armor": ["Marksman", "Fighter", "Assassin"],
    "SpellBlock": ["Mage", "Assassin"],
    "Tenacity": ["Mage", "Support", "Tank"],
    # Utility / Anti-mechanics
    "Slow": ["Fighter", "Tank"],
    "GrievousWounds": ["Fighter", "Support", "Tank"],
}

# Mutually exclusive item families (max 1 per family in an inventory)
EXCLUSIVE_FAMILIES = {
    # Completed & Epic Shared Families
    "Hydra": {
        "Tiamat",
        "Ravenous Hydra",
        "Titanic Hydra",
        "Profane Hydra",
        "Stridebreaker",
    },
    "Lifeline": {
        "Hexdrinker",
        "Maw of Malmortius",
        "Sterak's Gage",
        "Immortal Shieldbow",
        "Archangel's Staff",
        "Seraph's Embrace",
    },
    "Immolate": {"Bami's Cinder", "Sunfire Aegis", "Hollow Radiance"},
    "Spellblade": {
        "Sheen",
        "Trinity Force",
        "Lich Bane",
        "Iceborn Gauntlet",
        "Bloodsong",
    },
    "Stasis": {
        "Seeker's Armguard",
        "Zhonya's Hourglass",
    },  # Shattered Armguard is unpurchasable
    "Eternity": {"Catalyst of Aeons", "Rod of Ages"},
    "Annul": {"Verdant Barrier", "Banshee's Veil", "Edge of Night"},
    "Dirk": {"Serrated Dirk"},
    "Blight": {
        "Blighting Jewel",
        "Void Staff",
        "Cryptbloom",
        "Bloodletter's Curse",
    },
    "Fatality": {
        "Last Whisper",
        "Lord Dominik's Regards",
        "Mortal Reminder",
        "Serylda's Grudge",
        "Black Cleaver",
        "Terminus",
    },
    "Tear": {
        "Tear of the Goddess",
        "Manamune",
        "Muramana",
        "Archangel's Staff",
        "Seraph's Embrace",
        "Winter's Approach",
        "Fimbulwinter",
    },
    # Starter / Role Quest Families
    "Starter": {
        "Doran's Blade",
        "Doran's Ring",
        "Doran's Shield",
        "Doran's Bow",
        "Doran's Helm",
        "Cull",
    },
    # Glory family (Dark Seal + Mejai's)
    "Glory":{
      "Dark Seal",
      "Mejai's Soulstealer", 
    },
    "Support": {
        "World Atlas",
        "Runic Compass",
        "Bounty of Worlds",
        "Celestial Opposition",
        "Dream Maker",
        "Zaz'Zak's Realmspike",
        "Solstice Sleigh",
        "Bloodsong",
    },
    "Jungle": {"Scorchclaw Pup", "Gustwalker Hatchling", "Mosstomper Seedling"},
}

# Precompute all Boot IDs (Tier 1, Tier 2, and Feats of Strength Tier 3 upgrades)
boot_ids = {
    item_id
    for item_id, item in raw_items.items()
    if "Boots" in item.get("tags", [])
}
for item_id, item in raw_items.items():
  if any(parent_id in boot_ids for parent_id in item.get("from", [])):
    boot_ids.add(item_id)


def get_effective_tags(item):
  tags = set(item.get("tags", []))
  desc = item.get("description", "").lower()

  if "grievous wounds" in desc:
    tags.add("GrievousWounds")
  if "lethality" in desc:
    tags.add("Lethality")

  return tags


def map_classes(tags, mapping):
  classes = set()
  for tag in tags:
    if tag in mapping:
      classes.update(mapping[tag])
  return sorted(classes)


def get_uniqueness(item_id, item):
  name = item["name"]
  desc = item.get("description", "").lower()
  has_components = len(item.get("from", [])) > 0
  builds_into_nothing = len(item.get("into", [])) == 0
  total_gold = item.get("gold", {}).get("total", 0)

  # 1. All Boots (Tier 1, Tier 2, and Tier 3 Feats of Strength upgrades)
  if item_id in boot_ids:
    return "Boots"

  # 2. Mutually exclusive item families (Hydra, Lifeline, ArmorPen, etc.)
  for family_name, members in EXCLUSIVE_FAMILIES.items():
    if name in members:
      return family_name

  # 3. Standard Legendary items and Unique components
  is_legendary = has_components and builds_into_nothing and total_gold >= 2000
  is_unique_passive = (
      "<unique>" in desc
      or "unique" in desc
      or "limited to 1" in desc
      or "passive -" in desc
  )

  if is_legendary or is_unique_passive:
    return "Unique"

  return None  # Pure stat components (Long Sword, Ruby Crystal, etc.)


def is_valid_sr_equipment(item_id, item):
  if not item.get("maps", {}).get("11", False):
    return False
  if not item.get("gold", {}).get("purchasable", False):
    return False
  if item.get("inStore") is False or item.get("hideFromAll", False):
    return False
  if int(item_id) >= 10000:
    return False
  if item.get("requiredChampion") or item.get("requiredAlly"):
    return False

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
      "uniqueness": get_uniqueness(item_id, item),
      ##"tags": sorted(effective_tags),
      "good_for": map_classes(effective_tags, GOOD_FOR_MAP),
      "good_against": map_classes(effective_tags, GOOD_AGAINST_MAP),
  })

items_list.sort(key=lambda x: x["name"])

# 5. Save to JSON
output_filename = "items.json"
with open(output_filename, "w", encoding="utf-8") as f:
  json.dump(items_list, f, indent=2, ensure_ascii=False)

print(
    f"Saved {len(items_list)} current Summoner's Rift items to"
    f" {output_filename}!"
)