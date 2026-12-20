"""Check the exact Windows version patch and reviewed CI integrations and release notes."""
import hashlib
import json
import os
from pathlib import Path
import subprocess

BASE = '3b97ca4efe6165b18214c8bc4ce4db0f631b5b23'
PATCH = '1b26fb1e65fe59cfe08ccfcea8344a8c08d0d944'
REPO = 'labzefry/oneQay'
WORKFLOWS = {
    '.github/workflows/sprint38-first-party-session-absolute-lifetime-regression.yml': '4a8c6a14c2bfb427d1fb80f7e8fba2586e6da40bacc311801f4405c324653f1a',
    '.github/workflows/sprint39-first-party-session-organizational-access-revalidation-regression.yml': '2babeaafe9a7ea7094ee65edb781c1ead85d131c198c6997f096c0b8006c0704',
    'tools/ci/sprint253-successor-compatibility.sh': '3d06655e4ec2e8685158c13e36157e7dc2d59a78174af87f86df01cc47867ac6',
    'docs/operations/WINDOWS_029_2026-12-20.md': '7631a144276ef08841b3a3f08cfc21f9e4dfaf0eeb22649ccaa730dfc6e12b7d',
    '.github/workflows/sprint35-privileged-totp-recovery-regression.yml': '7944ec50a45167c5856f7145155db816c818c072321f11c4e25302c25ef5cd5b',
             '.github/workflows/sprint36-first-party-session-inventory-revocation-regression.yml': '60867abd1f64389b06ac7734af0ef37c35b7f9602519fca251af1d17951383c1',
             '.github/workflows/sprint37-first-party-all-session-termination-regression.yml': '0659149ac8e6aded222454c6d7fe9185905b2e94e31f5a1ed12a851cea0d6695',
             '.github/workflows/cpanel-shift-close.yml': 'bb43ee6888d6b0a9bebf76cd1eada96e0bf8d8290a8d53076efcd780365754de',
             '.github/workflows/cpanel-pos-enterprise.yml': '6b5e57b14e9159cffb9744976c7b6d9f22701e469f9e0bfb8ccad475a887ccf5',
             '.github/workflows/cpanel-pos-routing.yml': 'ae17fb3380c4a3c63ec11922a5f77a64189b8f96cff46b6ed77f93118c1e3a87',
             '.github/workflows/cpanel-onboarding-recovery.yml': '710668e7595b7c57a627ce8c767b7387d3afe45aacb7d7bb659380f354643a12'}

def git(*args):
    return subprocess.check_output(['git', *args])

def require(ok, message):
    if not ok:
        raise SystemExit(message)

pr = json.loads(Path(os.environ['GITHUB_EVENT_PATH']).read_text())['pull_request']
head = git('rev-parse', 'HEAD').decode().strip()
require(os.environ['GITHUB_EVENT_NAME'] == 'pull_request' and pr['number'] == 1004
        and pr['head']['repo']['full_name'] == pr['base']['repo']['full_name'] == REPO
        and pr['base']['ref'] == 'main' and pr['base']['sha'] == BASE
        and pr['head']['ref'] == 'agent/pos-windows-029-20261220'
        and pr['head']['sha'] == head, 'Unexpected Windows PR context')
require(git('rev-parse', PATCH+'^').decode().strip() == BASE, 'Unexpected base')
require(git('rev-parse',head+'^').decode().strip() == '24b8750c96247c0afc25f38620e9e94facd85928', 'Unexpected CI parent')
require(git('rev-parse', head+'^^').decode().strip() == PATCH, 'Unexpected release parent')
paths = set(git('diff','--no-renames','--name-only', PATCH,head).decode().splitlines())
require(paths == set(WORKFLOWS) | {'tools/ci/verify-windows-029.py'}, 'Unexpected release files')
git('diff','--exit-code',BASE,head,'--','apps/web','packages','apps/pos-desktop/src',
    'apps/pos-desktop/src-tauri/src','tools/ci/replay-private-cpanel-archive.sh')
for path, digest in WORKFLOWS.items():
    require(hashlib.sha256(git('show',head+':'+path)).hexdigest() == digest, path)
git('diff','--exit-code','HEAD','--','apps','packages','tools/ci','.github')
print('Verified Windows version patch and unchanged web, identity and archive replay sources.')
