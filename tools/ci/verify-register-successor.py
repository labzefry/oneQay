"""Validate the frozen register patch for historical scope checks on PR 1001."""
import hashlib
import json
import os
from pathlib import Path
import subprocess

BASE = 'a822b5db61bcd3e0805797940c6ba4770d13bf69'
APP = '5c284484127384dd1448773199859a6c048d8134'
PREVIOUS = '238ca6bc3aa08ece3d013bbabfcdd3b7daa0916f'
WORKSPACE = '90f283948b26429a3f851ab3c3aacb55ec0ba35d'
REPO = 'labzefry/oneQay'


def git(*args):
    return subprocess.check_output(['git', *args])


def require(condition, reason):
    if not condition:
        raise SystemExit(reason)


pr = json.loads(Path(os.environ['GITHUB_EVENT_PATH']).read_text())['pull_request']
head = git('rev-parse', 'HEAD').decode().strip()
require(os.environ['GITHUB_EVENT_NAME'] == 'pull_request' and pr['number'] == 1001
        and pr['base']['repo']['full_name'] == pr['head']['repo']['full_name'] == REPO
        and pr['base']['ref'] == 'main' and pr['base']['sha'] == BASE
        and pr['head']['ref'] == 'agent/enterprise-photo-mobile-20261218'
        and pr['head']['sha'] == head, 'Unexpected register PR context')
git('merge-base', '--is-ancestor', BASE, APP)
git('merge-base', '--is-ancestor', APP, PREVIOUS)
git('merge-base', '--is-ancestor', PREVIOUS, WORKSPACE)
git('merge-base', '--is-ancestor', WORKSPACE, head)
# Only the verifier may change after the frozen PRINT-01-1 commit.
git('diff', '--exit-code', WORKSPACE, head, '--', '.', ':(exclude)tools/ci/verify-register-successor.py')
git('diff', '--exit-code', PREVIOUS, WORKSPACE, '--', '.github', 'tools/ci',
    ':(exclude)tools/ci/verify-register-successor.py')
git('diff', '--exit-code', BASE, head, '--', 'apps/web/database/migrations')
migration = 'apps/web/database/module-migrations/business/2026_12_18_000005_add_menu_product_photo.php'
require(git('diff', '--name-status', BASE, head, '--', 'apps/web/database/module-migrations')
        .decode().splitlines() == ['A\t' + migration], 'Unexpected module migrations')
manifest = 'tools/ci/register-workflows.json'
expected = json.loads(Path(manifest).read_text())
changes = set(git('diff', '--no-renames', '--name-only', APP, PREVIOUS).decode().splitlines())
policy = 'tools/ci/sprint253-successor-compatibility.sh'
require(hashlib.sha256(git('show', 'HEAD:' + policy)).hexdigest() ==
        '1ee5adbc49cd931730ac6a7a15af6634b810782da97f30488ba89ae170126a2a', policy)
allowed = {manifest, policy, 'tools/ci/verify-register-successor.py',
           'docs/operations/REGISTER_2026-12-18.md', 'docs/operations/INCIDENT_REGISTER.md'}
require(changes - allowed == set(expected), 'Unexpected changes after register snapshot')
for path, digest in expected.items():
    require(path.startswith('.github/workflows/') and path.endswith('.yml')
            and hashlib.sha256(git('show', 'HEAD:' + path)).hexdigest() == digest, path)
git('diff', '--exit-code', 'HEAD', '--', 'apps', 'src', 'packages', 'tests', 'tools/ci')
print('Verified register source, dependency locks, additive migration and workflow scope.')
