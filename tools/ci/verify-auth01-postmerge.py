"""Check PR 1007 against the certified AUTH-01 tree."""
import hashlib, json, os, subprocess
from pathlib import Path

BASE = '46b477637da48c199ccfc45b465f4d3f7563078b'
CHECK = "tools/ci/verify-auth01-postmerge.py"
EXPECTED = {
    ".github/workflows/cpanel-onboarding-recovery.yml": "85a27c187e0c63f151d76afadefedc730672c8fd3a235d0f7ffe5a9a73f0da74",
    ".github/workflows/cpanel-pos-enterprise.yml": "ea0671206a56ec975514842b6d6591ffcbd3ed4d594a8d01e3d4f4e0d337071a",
    ".github/workflows/cpanel-pos-routing.yml": "03ffc265226eceff9c97c87994154bdf938ad783a1e5ce0b51ce01a3895e13e6",
    ".github/workflows/cpanel-shift-close.yml": "265fafb71e0d7affb3b01dadb5d4c44a909559db1a83f00483c52054ee82efe2",
    ".github/workflows/sprint212-cpanel-no-ssh-durable-staging-target-qualification-regression.yml": "f16fc0dcdeffc4c356b061d1b1fc179f98559ba2cfe0d821c19ddff9f0b34f6d",
    ".github/workflows/sprint214-cpanel-no-ssh-guarded-deployment-execution-regression.yml": "0bdb10b7bb37e5fb6f9394320574da843426040d6363b5da8a921009bc8644c9",
    ".github/workflows/sprint268-dependency-security-remediation-regression.yml": "4361e1dcaaed35b8b3ebff9f404640822dcbfe721a25cd859f4de11114e33cf2",
    ".github/workflows/sprint35-privileged-totp-recovery-regression.yml": "fa85bd10aa8acbc16cb6032cb22a5b4ecbd6957c7d257e92fe49a792fdb553f7",
    ".github/workflows/sprint36-first-party-session-inventory-revocation-regression.yml": "86e0b00f30312a94848fb79ec73db052f0ca2aac9376680bac800249d6f7f519",
    ".github/workflows/sprint37-first-party-all-session-termination-regression.yml": "21b4346b8dcbdd276a337db462e32244168d0a458a13e30152b28cef5941a965",
    ".github/workflows/sprint38-first-party-session-absolute-lifetime-regression.yml": "2e8a2d9dabadddc1953f2d5a804e61a8770150ffaa5f4b7101ec16e0ce07d101",
    ".github/workflows/sprint39-first-party-session-organizational-access-revalidation-regression.yml": "36266d92cdb15bf9296a9a9da4c219124680ff374efde219a004289492da29db",
    "docs/operations/AUTH_01_2026-12-21.md": "46a09aef8337808048a56dd34e7402ca169accb42c4ab025eacdc036b56d6442",
    "tools/ci/check-cpanel-application-scope.sh": "cc72852ed120bede224cc736c342b7a5c5f6a24069f5ebcef44105cb0c3c18f6",
    "tools/ci/sprint253-successor-compatibility.sh": "95eff16c530df75ddccd5a6a8a5d459de898a4a84b9065e3d981ef88f7468ed9"
}


def git(*args):
    return subprocess.check_output(["git", *args])


def require(condition, message):
    if not condition:
        raise SystemExit(message)


pr = json.loads(Path(os.environ["GITHUB_EVENT_PATH"]).read_text())["pull_request"]
head = git("rev-parse", "HEAD").decode().strip()
require(os.environ["GITHUB_EVENT_NAME"] == "pull_request" and pr["number"] == 1007
        and pr["base"]["repo"]["full_name"] == pr["head"]["repo"]["full_name"] == "labzefry/oneQay"
        and pr["base"]["ref"] == "main" and pr["base"]["sha"] == BASE
        and pr["head"]["ref"] == "fix/auth01-workflow-length"
        and pr["head"]["sha"] == head, "Unexpected postmerge context")
git("merge-base", "--is-ancestor", BASE, head)
paths = git("diff", "--name-only", "--no-renames", BASE, head).decode().splitlines()
require(set(paths) == set(EXPECTED) | {CHECK}, "Unexpected postmerge files")
for path in paths:
    require(git("ls-tree", head, "--", path).startswith(b"100644 blob "), path)
    if path in EXPECTED:
        require(hashlib.sha256(git("show", head + ":" + path)).hexdigest() == EXPECTED[path], path)
git("diff", "--exit-code", "HEAD", "--", ".github", "tools", "apps", "packages")
print("Verified postmerge CI scope and unchanged application and archive replay")
