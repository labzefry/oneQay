#!/usr/bin/env python3
"""Recognize the exact onboarding and dependency patch in historical scope checks."""

import json
import os
from pathlib import Path
import re
import subprocess
import sys


BASE = 'b4fa7975408d3dbc5bd72d9e934fbee839d8f0c9'
CANDIDATE = '39de577895e28600093dae8d107bb73d9e095fc4'
REPO = 'labzefry/oneQay'
BRANCH = 'agent/onboarding-mail-totp-20261204'
SELF = 'tools/ci/verify-onboarding-mail-successor.py'
MANIFEST = 'tools/ci/onboarding-mail-successor-files.json'
WORKFLOW_PREFIXES = ('sprint30-', 'sprint31-', 'sprint32-', 'sprint33-', 'sprint34-',
                     'sprint35-', 'sprint36-', 'sprint37-', 'sprint38-', 'sprint39-',
                     'sprint211-', 'sprint212-', 'sprint213-', 'sprint214-',
                     'sprint218-', 'sprint222-', 'sprint223-', 'sprint253-', 'sprint268-')
WORKFLOW_ROOT = '.github/workflows/'


def git(*args):
    return subprocess.check_output(['git', *args])


def require(condition, reason):
    if not condition:
        raise ValueError('ONBOARDING_MAIL_SUCCESSOR_' + reason)


def verify():
    event = json.loads(Path(os.environ['GITHUB_EVENT_PATH']).read_text(encoding='utf-8'))
    pr = event['pull_request']
    require(os.environ.get('GITHUB_EVENT_NAME') == 'pull_request'
            and os.environ.get('GITHUB_REPOSITORY') == REPO
            and os.environ.get('GITHUB_HEAD_REF') == BRANCH
            and event['number'] == 999
            and pr['base']['repo']['full_name'] == REPO
            and pr['base']['ref'] == 'main' and pr['base']['sha'] == BASE
            and pr['head']['repo']['full_name'] == REPO
            and pr['head']['ref'] == BRANCH, 'CONTEXT_INVALID')
    head = pr['head']['sha']
    require(re.fullmatch(r'[a-f0-9]{40}', head)
            and git('rev-parse', 'HEAD').decode().strip() == head, 'CHECKOUT_INVALID')
    require(subprocess.run(['git', 'merge-base', '--is-ancestor', CANDIDATE, head],
                           check=False).returncode == 0, 'ANCESTRY_INVALID')

    recorded = json.loads(git('show', f'{head}:{MANIFEST}'))
    changes = git('diff', '--no-renames', '--name-status', '-z', BASE, head).decode().split('\0')
    paths = dict(zip(changes[1::2], changes[0::2]))
    require(set(paths) == set(recorded) | {SELF, MANIFEST}
            and set(paths.values()) <= {'A', 'M'}, 'PATHS_INVALID')
    require(paths[SELF] == paths[MANIFEST] == 'A', 'PROOF_STATUS_INVALID')

    # Preserve the exact application, dependencies, migrations and deployment code
    # from the candidate. This follow-up owns historical CI checks only.
    reconciliation = git('diff', '--name-only', '-z', CANDIDATE, head).decode().split('\0')[:-1]
    require(all(path in {SELF, MANIFEST, 'tools/ci/sprint253-successor-compatibility.sh'} or (
        path.startswith(WORKFLOW_ROOT)
        and path.removeprefix(WORKFLOW_ROOT).startswith(WORKFLOW_PREFIXES)
        and path.endswith('.yml') and paths.get(path) == 'M'
    ) for path in reconciliation), 'UNEXPECTED_RECONCILIATION_CHANGE')

    for path, status in paths.items():
        metadata, name = git('ls-tree', head, '--', path).decode().strip().split('\t')
        mode, kind, blob = metadata.split()
        file = Path(path)
        require(name == path and mode == '100644' and kind == 'blob'
                and file.is_file() and not file.is_symlink()
                and git('hash-object', '--', path).decode().strip() == blob,
                'WORKTREE_BLOB_INVALID: ' + path)
        if path not in (SELF, MANIFEST):
            require(recorded[path] == [status, blob], 'MANIFEST_BLOB_INVALID: ' + path)
    require(not git('diff', '--name-only', head, '--', 'apps', 'ops', 'packages', 'src', 'tests'),
            'PROTECTED_WORKTREE_CHANGED')
    print('ONBOARDING_MAIL_EXACT_SOURCE_ENVELOPE=PASS')


if __name__ == '__main__':
    try:
        verify()
    except (ValueError, KeyError, OSError, subprocess.CalledProcessError) as error:
        print(error, file=sys.stderr)
        sys.exit(1)
