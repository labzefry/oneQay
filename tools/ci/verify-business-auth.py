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
current = (event.get('number') == 1010 or event.get('before') == '495eb78cce7e5bdb4feae3f4990bde4a70e8a508')
if current:
    BASE = '495eb78cce7e5bdb4feae3f4990bde4a70e8a508'
    APP = '3ca3f44e8f96640a1d9b4f6e1520de1c5d6deb24'
    DELTA = 'd726f992b887ad45279c090daa9cffe50fe1c7dac155ced4fbcf680009345d2d'
    number, branch = 1010, 'fix/web-activity-feedback'
    tree = b'a0bc1565f6068495d51fcb13addc1669123a9fd2'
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
        if file == 'composer.lock':
            for lock, version, ref in (
                (old, '2.10.15', '6834fd5fd833f721fdfe2786b91a06516a47acd9'),
                (new, '2.11.1', '8e4f42619bc20a38add5d6b901420d5fea19b98d'),
            ):
                package, = [p for p in lock['packages'] if p['name'] == 'league/commonmark']
                require(package['version'] == version and package['source']['reference'] == ref
                        and package['dist']['reference'] == ref, 'CommonMark patch mismatch')
                lock['packages'].remove(package)
        require(old == new, 'UX-01 unexpected dependency change')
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
