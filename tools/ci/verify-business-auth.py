"""AUTH: exact source and workflow delta for historical regression runners."""
import hashlib
import json
import os
from pathlib import Path
import subprocess

ORIGINAL_BASE = '0e8620a4984dd6e241791b9609595c52eb91bf03'
ORIGINAL_APP = 'b4c63adc44e13321da832eb827dbfd3c75b78354'
REPO = 'labzefry/oneQay'
ORIGINAL_DELTA = 'f794daecb143ded5dbe129acf1eee3f8d0b7f97709eb901fc9be0aae8c4d7330'


def git(*args):
    return subprocess.check_output(['git', *args])


def require(ok, reason):
    if not ok:
        raise SystemExit('AUTH: ' + reason)


event = json.loads(Path(os.environ['GITHUB_EVENT_PATH']).read_text(encoding='utf8'))
# Each successor has a separate immutable comparison. Never infer eligibility from branch alone.
current = (event.get('number') == 1011 or event.get('before') == '53d248508fc8c7fe1de266c43bf5f8bcc8504dc0')
if current:
    BASE = '53d248508fc8c7fe1de266c43bf5f8bcc8504dc0'
    APP = 'aeb9a50c2ea106f1586f73807f08f6708433903d'
    DELTA = 'f400f0d9af9a4754a714f646d790845fe5e422974fd0b7a75d1792f392e7db6e'
    number, branch = 1011, 'release/windows-0.2.10'
    tree = b'ef5350200825a1bed0cc594b13122faf25916fa6'
else:
    BASE, APP, DELTA = ORIGINAL_BASE, ORIGINAL_APP, ORIGINAL_DELTA
    number, branch = 1006, 'feature/social-auth-turnstile'
    tree = b'45d6a31fd44827bb4b5cd4dea05a74ba662a455f'

head = git('rev-parse', 'HEAD').decode().strip()
require(os.environ['GITHUB_REPOSITORY'] == REPO, 'unexpected repository')
if os.environ['GITHUB_EVENT_NAME'] == 'pull_request':
    pr = event['pull_request']
    require(event['number'] == number and pr['head']['repo']['full_name'] == REPO
            and pr['head']['ref'] == branch
            and pr['head']['sha'] == head and pr['base']['ref'] == 'main'
            and pr['base']['sha'] == BASE, 'unexpected PR or checkout')
    git('merge-base', '--is-ancestor', APP, head)
else:
    require(os.environ['GITHUB_EVENT_NAME'] == 'push' and event['ref'] == 'refs/heads/main'
            and event['before'] == BASE and event['after'] == head
            and git('show', '-s', '--format=%P', head).decode().strip() == BASE,
            'unexpected squash')

# Bind paths, modes and complete Git blob IDs. Exclude only this script to avoid self-reference.
delta = git('diff', '--raw', '--no-abbrev', '--no-renames', '-z', BASE, head,
            '--', '.', ':(exclude)tools/ci/verify-business-auth.py')
require(hashlib.sha256(delta).hexdigest() == DELTA, 'unreviewed source or workflow change')
require(git('rev-parse', 'HEAD:apps').strip() == tree,
        'application tree mismatch')
git('diff', '--exit-code', BASE, head, '--', 'apps/web/database', 'apps/web/bootstrap',
    'composer.json', 'composer.lock')
if not current:
    git('diff', '--exit-code', BASE, head, '--', 'apps/web/package.json', 'apps/web/package-lock.json')
migrations = git('ls-tree', '--name-only', 'HEAD:apps/web/database/migrations').splitlines()
require(sum(p.endswith(b'.php') for p in migrations) == 27, 'migration count')
for file in ('composer.json', 'composer.lock'):
    old, new = [json.loads(git('show', ref + ':apps/web/' + file)) for ref in (BASE, head)]
    if current:
        require(old == new, 'WIN-0210 unexpected dependency change')
        continue
    if file == 'composer.json':
        require(new['require'].pop('firebase/php-jwt') == '7.0', 'JWT requirement')
    else:
        jwt, = [p for p in new['packages'] if p['name'] == 'firebase/php-jwt']
        require(jwt['version'].lstrip('v') == '7.0.0', 'JWT version')
        new['packages'].remove(jwt)
        for item in (old, new):
            item.pop('content-hash')
    require(old == new, 'unexpected Composer change')
if current:
    git('diff', '--exit-code', BASE, head, '--', 'apps/web', 'packages', 'apps/pos-desktop/src-tauri/src',
        ':(exclude)apps/web/package.json', ':(exclude)apps/web/package-lock.json')
    manifest, lock = [json.loads(git('show', head + ':apps/web/' + path))
                      for path in ('package.json', 'package-lock.json')]
    require(manifest['dependencies']['axios'] == lock['packages']['']['dependencies']['axios']
            == lock['packages']['node_modules/axios']['version'] == '1.23.0'
            and lock['packages']['node_modules/es-toolkit']['version'] == '1.54.0', 'npm security fixes')
    for path in ('package.json', 'package-lock.json', 'src-tauri/tauri.conf.json',
                 'src-tauri/Cargo.toml', 'src-tauri/Cargo.lock'):
        path = ':apps/pos-desktop/' + path
        prev, candidate = [git('show', ref + path) for ref in (BASE, head)]
        require(prev != candidate and prev.replace(b'0.2.9', b'0.2.10') == candidate, 'version-only metadata required')
print('Exact delta, dependencies and 27 migrations verified')
