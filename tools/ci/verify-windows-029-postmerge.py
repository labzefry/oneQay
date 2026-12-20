"""Lab | zefry. Bound PR #1005 to the reviewed CI files and release report."""
import hashlib
import json
import os
from pathlib import Path
import subprocess

BASE = "fc6b9199687ba77d0acc5e542601e9f47cfe78c6"
REPORT = "docs/operations/WINDOWS_029_POSTMERGE_2026-12-20.md"
CHECK = "tools/ci/verify-windows-029-postmerge.py"
EXPECTED = {
    ".github/workflows/cpanel-onboarding-recovery.yml": "099d4a9fe64e8b3cae3325ad47621feb201a4dea9bbbb77570a2547c2a5ddac7",
    ".github/workflows/cpanel-pos-enterprise.yml": "7dd048353ca5679368ba5288bb729d1f16f0215fe9605d36e1e7dbf2d91a1175",
    ".github/workflows/cpanel-pos-routing.yml": "1bae576fb7d56ea31b97ef21e9b110eb9970aee984528a0e328fcac83445ee01",
    ".github/workflows/cpanel-shift-close.yml": "ebc82cdf45f46295dcfbcea73ef50e1392e522cf38e4e94a8504b233a6ba764a",
    ".github/workflows/sprint35-privileged-totp-recovery-regression.yml": "24df0594681b53e46a88d5d734359e5a4b06e13e737b0fa1d2f5f10f01d1280e",
    ".github/workflows/sprint36-first-party-session-inventory-revocation-regression.yml": "fd36b143a7676bc5e5f239ac02dc12b315ccc9651f532edae3b7552cf9465046",
    ".github/workflows/sprint37-first-party-all-session-termination-regression.yml": "5a670fdbc6f239a1ae0def4465afba2b959525cac788dc30a97769d642336e40",
    ".github/workflows/sprint38-first-party-session-absolute-lifetime-regression.yml": "4ecec70cc5dcb5fdf3abde20d49756d930239c5a34d881b00cfe5c77738cbcd1",
    ".github/workflows/sprint39-first-party-session-organizational-access-revalidation-regression.yml": "3a4a30c93c3e275f37925df9dfc7faa443617b3562740106955d0833808ed693",
    "tools/ci/sprint253-successor-compatibility.sh": "75d9ac4ae9150370844d54031c2397dfdfff8d6c3631f38c6e6067371cc73a26",
}


def git(*args):
    return subprocess.check_output(["git", *args])


def require(condition, message):
    if not condition:
        raise SystemExit(message)


pr = json.loads(Path(os.environ["GITHUB_EVENT_PATH"]).read_text())["pull_request"]
head = git("rev-parse", "HEAD").decode().strip()
require(os.environ["GITHUB_EVENT_NAME"] == "pull_request" and pr["number"] == 1005
        and pr["base"]["repo"]["full_name"] == pr["head"]["repo"]["full_name"] == "labzefry/oneQay"
        and pr["base"]["ref"] == "main" and pr["base"]["sha"] == BASE
        and pr["head"]["ref"] == "fix/windows-029-postmerge-20261220"
        and pr["head"]["sha"] == head, "Unexpected postmerge context")
git("merge-base", "--is-ancestor", BASE, head)
paths = git("diff", "--name-only", "--no-renames", BASE, head).decode().splitlines()
require(set(paths) == set(EXPECTED) | {REPORT, CHECK}, "Unexpected postmerge files")
for path in paths:
    require(git("ls-tree", head, "--", path).startswith(b"100644 blob "), path)
    if path in EXPECTED:
        require(hashlib.sha256(git("show", head + ":" + path)).hexdigest() == EXPECTED[path], path)
git("diff", "--exit-code", "HEAD", "--", ".github", "tools", "apps", "packages")
print("Verified postmerge CI scope and unchanged application and archive replay")
