import json
import urllib.request

# 1. Fetch the latest patch version from Riot Data Dragon
versions_url = "https://ddragon.leagueoflegends.com/api/versions.json"
with urllib.request.urlopen(versions_url) as response:
  latest_version = json.loads(response.read().decode())[0]

print(f"Fetching data for patch {latest_version}...")

# 2. Fetch the full champion dataset for that patch
champions_url = f"https://ddragon.leagueoflegends.com/cdn/{latest_version}/data/en_US/champion.json"
with urllib.request.urlopen(champions_url) as response:
  raw_data = json.loads(response.read().decode())["data"]


# 3. Map client difficulty (1-10 backend scale -> Easy / Medium / Hard)
def get_difficulty_label(raw_diff):
  if raw_diff <= 3:
    return "Easy"
  elif raw_diff <= 7:
    return "Medium"
  else:
    return "Hard"


# 4. Build a list of champions, sorted alphabetically by display name
champions_list = []

for champ_id, champ_info in raw_data.items():
  champions_list.append({
      "name": "".join(ch for ch in champ_info["name"] if ch not in ".' ").lower().capitalize(),
      "difficulty": get_difficulty_label(champ_info["info"]["difficulty"]),
      "classes": champ_info["tags"],
  })
  

champions_list.sort(key=lambda x: x["name"])

# 5. Save to a JSON file
output_filename = "champions.json"
with open(output_filename, "w", encoding="utf-8") as f:
  json.dump(champions_list, f, indent=2, ensure_ascii=False)

print(
    f"Successfully saved {output_filename} with {len(champions_list)}"
    " champions!"
)