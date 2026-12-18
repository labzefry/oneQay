#!/usr/bin/env python3
"""Exercise the PR #999 squash classification without network or repository writes."""

import json
import os
from pathlib import Path
import runpy
import unittest
from unittest.mock import patch


PROOF = runpy.run_path(str(Path(__file__).with_name('verify-onboarding-mail-successor.py')))
BASE = PROOF['BASE']
REPO = PROOF['REPO']
CANDIDATE = '1' * 40
SQUASH = '2' * 40


class VerifySquash(unittest.TestCase):
    def setUp(self):
        self.event = {
            'before': BASE, 'after': SQUASH, 'ref': 'refs/heads/main',
            'repository': {'full_name': REPO}, 'forced': False, 'deleted': False,
        }
        self.pr = {
            'number': 999, 'merged': True, 'merge_commit_sha': SQUASH,
            'base': {'repo': {'full_name': REPO}, 'ref': 'main', 'sha': BASE},
            'head': {'repo': {'full_name': REPO}, 'ref': PROOF['BRANCH'], 'sha': CANDIDATE},
        }
        self.git = {
            ('rev-list', '--parents', '-n', '1', SQUASH): f'{SQUASH} {BASE}'.encode(),
            ('rev-parse', 'FETCH_HEAD'): CANDIDATE.encode(),
            ('rev-parse', f'{CANDIDATE}^{{tree}}'): b'same-tree',
            ('rev-parse', f'{SQUASH}^{{tree}}'): b'same-tree',
        }

    def verify(self):
        def output(command):
            if command == ['gh', 'api', f'repos/{REPO}/pulls/999']:
                return json.dumps(self.pr).encode()
            self.assertEqual(command[0], 'git')
            return self.git[tuple(command[1:])]

        with patch.dict(os.environ, GITHUB_REF='refs/heads/main', GITHUB_SHA=SQUASH):
            with patch('subprocess.check_output', side_effect=output), patch('subprocess.run') as run:
                result = PROOF['verify_push'](self.event)
                run.assert_called_once_with(['git', 'fetch', '--no-tags', 'origin', 'refs/pull/999/head'], check=True)
                return result

    def test_exact_merge(self):
        self.assertEqual(self.verify(), (SQUASH, CANDIDATE))

    def test_forced_push(self):
        self.event['forced'] = True
        with self.assertRaisesRegex(ValueError, 'PUSH_CONTEXT_INVALID'):
            self.verify()

    def test_wrong_parent(self):
        self.git[('rev-list', '--parents', '-n', '1', SQUASH)] += b' unexpected-parent'
        with self.assertRaisesRegex(ValueError, 'SQUASH_PARENT_INVALID'):
            self.verify()

    def test_unmerged_pr(self):
        self.pr['merged'] = False
        with self.assertRaisesRegex(ValueError, 'MERGE_ID_INVALID'):
            self.verify()

    def test_checkout_must_match_final_pr_head(self):
        self.git[('rev-parse', 'FETCH_HEAD')] = b'unexpected-head'
        with self.assertRaisesRegex(ValueError, 'SQUASH_TREE_INVALID'):
            self.verify()

    def test_tree_drift(self):
        self.git[('rev-parse', f'{SQUASH}^{{tree}}')] = b'changed-tree'
        with self.assertRaisesRegex(ValueError, 'SQUASH_TREE_INVALID'):
            self.verify()


if __name__ == '__main__':
    unittest.main()
