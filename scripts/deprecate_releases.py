#!/usr/bin/env python3
# Marks all GitHub releases of a major version with a tag, e.g. "[DEPRECATED]" or "[END-OF-LIFE]".
# An existing replaceable tag is swapped for the new one. Runs in dry run mode unless DRY_RUN=false.
#
# Usage:
# GITHUB_TOKEN=xxx DRY_RUN=false MAJOR_VERSION=X TAG="[END-OF-LIFE]" python scripts/deprecate_releases.py
import json
import os
import sys
import urllib.error
import urllib.request

API_BASE_URL = "https://api.github.com"
REPO = "Adyen/adyen-android"
REPLACEABLE_TAGS = ["[DEPRECATED]", "[END-OF-LIFE]"]
TIMEOUT_SECONDS = 60


def _request(method, url, token, body=None):
    headers = {
        "Accept": "application/vnd.github+json",
        "Authorization": f"Bearer {token}",
    }
    data = None
    if body is not None:
        data = json.dumps(body).encode()
        headers["Content-Type"] = "application/json"
    request = urllib.request.Request(url, data=data, headers=headers, method=method)
    with urllib.request.urlopen(request, timeout=TIMEOUT_SECONDS) as response:
        return json.loads(response.read().decode())


def _fetch_all_releases(token):
    print("Fetching all releases...")
    releases = []
    page = 1
    while True:
        url = f"{API_BASE_URL}/repos/{REPO}/releases?page={page}&per_page=100"
        releases_page = _request("GET", url, token)
        if not releases_page:
            break
        releases.extend(releases_page)
        page += 1
    print(f"Found a total of {len(releases)} releases.")
    return releases


def _new_title(name, tag):
    base_title = name
    for existing_tag in REPLACEABLE_TAGS:
        if base_title.endswith(existing_tag):
            base_title = base_title[: -len(existing_tag)].strip()
            break
    return f"{base_title} {tag}"


def _update_release(release, token, major_version, tag, dry_run):
    # Returns False if the update failed, True otherwise.
    name = release.get("name") or release.get("tag_name") or ""
    if not name.startswith(f"{major_version}."):
        print(f'- Skipping "{name}" (not version {major_version}.x).')
        return True

    new_title = _new_title(name, tag)
    if name == new_title:
        print(f'- Skipping "{name}" (already has the correct tag).')
        return True

    if dry_run:
        print(f'- [DRY RUN] Would update "{name}" to "{new_title}".')
        return True

    print(f'- Updating "{name}"...')
    try:
        _request("PATCH", f"{API_BASE_URL}/repos/{REPO}/releases/{release['id']}", token, {"name": new_title})
    except urllib.error.URLError as e:
        print(f'  Failed to update "{name}": {e}')
        return False
    print(f'  Successfully updated to "{new_title}".')
    return True


def main():
    token = os.environ.get("GITHUB_TOKEN")
    major_version = os.environ.get("MAJOR_VERSION")
    tag = os.environ.get("TAG")
    dry_run = os.environ.get("DRY_RUN") != "false"

    if not token or not major_version or not tag:
        print("Error: GITHUB_TOKEN, MAJOR_VERSION and TAG environment variables must be set.")
        sys.exit(1)

    if not major_version.isdigit():
        print(f"Error: MAJOR_VERSION must be numeric (found: {major_version}).")
        sys.exit(1)

    if tag not in REPLACEABLE_TAGS:
        print(f"Error: TAG must be one of {REPLACEABLE_TAGS} (found: {tag}).")
        sys.exit(1)

    if dry_run:
        print("*** DRY RUN MODE ENABLED: No actual changes will be made. ***\n")
    print(f'*** Applying tag "{tag}" to releases of version {major_version}.x ***\n')

    releases = _fetch_all_releases(token)
    print("\nStarting release update process...")
    all_updated = True
    for release in releases:
        if not _update_release(release, token, major_version, tag, dry_run):
            all_updated = False

    if not all_updated:
        print("\nOne or more releases could not be updated. Please check logs.")
        sys.exit(1)
    print("\nProcess complete!")


if __name__ == "__main__":
    main()
