"""Read-only checks for the public Infinity Index catalog."""
import json
import os
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import Request, urlopen

base = os.getenv("COMIC_VINE_PROXY_URL") or Path("catalog.url").read_text().strip()
if not base.startswith("https://"):
    raise ValueError("Live checks require HTTPS")
origin = "https://pocketpowered.github.io"


def read(path):
    request = Request(base.rstrip("/") + "/" + path, headers={"Origin": origin})
    try:
        with urlopen(request, timeout=15) as response:
            assert response.headers.get("Access-Control-Allow-Origin") == origin
            data = json.load(response)
            assert data.get("status_code") == 1 and data.get("results"), path
            print("Verified", path)
            return data["results"]
    except HTTPError as error:
        print("Catalog failure", path, error.code)
        raise


issue = read("issues?limit=1&field_list=id")[0]
assert read(f"issue/4000-{issue['id']}")["id"] == issue["id"]
search = "search?query=Spider-Man&resources=character&limit=5&field_list=id,name&page="
first = read(search + "1")
second = read(search + "2")
assert first[0]["id"] != second[0]["id"], "Search repeated the first page"
print("Verified issue details and distinct search pages")

mixed = read("search?query=Spider-Man&limit=20&field_list=id,name,resource_type,volume,issue_number,real_name,publisher,count_of_issue_appearances,start_year,count_of_issues,aliases,image&page=1")
assert any(item.get("resource_type") == "character" for item in mixed)
releases = read("issues?sort=store_date:desc&field_list=id,name,volume,issue_number,store_date,image&limit=32")
assert any(item.get("store_date") and item.get("volume") for item in releases)
print("Verified discovery fields and mixed catalog search")
