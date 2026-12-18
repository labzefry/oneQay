#!/usr/bin/env bash
set -euo pipefail

PROFILE="${1:?Archive profile is required}"
case "$PROFILE" in
  onboarding-recovery)
    source=c2e3e3b5a05e9729a478f432c9751d4b4297bcfe
    digest=0ff66f92e9c692d9e6e1a53ac0adaedf9a8315ae0b765ef521872b9fd4effe36
    run=39429509409
    packager=onboarding-recovery
    test=onboarding-recovery
    ;;
  shift-close)
    source=302379bd7e474f082bdfada13d434802edcedc68
    digest=0580e2d0a5b1add98094670682b50cfa4565e2885a20ca7750935c04d7c71613
    run=39419053849
    packager=shift-close
    test=pos-routing
    ;;
  pos-enterprise)
    source=5f2acf1aec6c6cc9a5cbab128c312141fe0301c4
    digest=2affa64eab82930aaa21b58424cd88553c94d3e9813d39207cf3bd79af26d263
    run=39356620709
    packager=pos-enterprise
    test=pos-enterprise
    ;;
  pos-routing)
    source=c52bb6095ed0f95de4fd19632dbab4966f9b2abb
    digest=859c3c13734dda21f704a32f47cdd7f075bbe9e5920a265443479a505992d076
    run=39362719306
    packager=pos-routing
    test=pos-routing
    ;;
  *) echo 'Unknown archived release profile.' >&2; exit 2 ;;
esac
short="${source:0:12}"
prefix=".oneqay-ci-archive/production-$short"
printf '%s  %s\n' "$digest" "$prefix.tar.gz" | sha256sum -c -
zip -j "$RUNNER_TEMP/certified.zip" "$prefix.tar.gz" "$prefix.tar.gz.sha256" "$prefix.manifest.json"
python3 "tools/production/package-oneqaydev-$packager.py" --certified-zip "$RUNNER_TEMP/certified.zip" --source-sha "$source" --run-id "$run" --output-directory "$RUNNER_TEMP/qualified"
php "tools/production/tests/oneqaydev-$test-package.php" "$RUNNER_TEMP/qualified/oneqaydev-pos-update-$short"
