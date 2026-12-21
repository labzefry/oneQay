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
current = (event.get('number') == 1009 or event.get('before') == '5186086819839d7c5e97085f86368c33d23c5de6')
if current:
    BASE = '5186086819839d7c5e97085f86368c33d23c5de6'
    APP = '3ca85a4527c895d2174b948252b23fc716f42539'
    DELTA = 'd06785db43a82040c556af40940efd025ae4dd1d46374f84bbde762d3a6d938c'
    number, branch = 1009, 'fix/google-iat-window'
    tree = b'6834775a2c5cf0dd5b9765723ee5615c92c0a343'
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
    'composer.json', 'composer.lock', 'apps/web/package.json', 'apps/web/package-lock.json')
migrations = git('ls-tree', '--name-only', 'HEAD:apps/web/database/migrations').splitlines()
require(sum(p.endswith(b'.php') for p in migrations) == 27, 'migration count')
for file in ('composer.json', 'composer.lock'):
    old, new = [json.loads(git('show', ref + ':apps/web/' + file)) for ref in (BASE, head)]
    if current:
        require(old == new, 'AUTH-03 dependencies must be unchanged')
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
print('AUTH-01 exact delta, dependencies and 27 migrations verified')
