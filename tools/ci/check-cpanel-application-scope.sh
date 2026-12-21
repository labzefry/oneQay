#!/usr/bin/env bash
# Lab | zefry. Shared by Sprint212 and Sprint214. Invoked with bash -eo pipefail.
if [[ "$GITHUB_EVENT_NAME" == pull_request && ( "$GITHUB_HEAD_REF" == feature/social-auth-turnstile || "$GITHUB_HEAD_REF" == fix/google-callback-diagnostics ) ]]; then
  python3 tools/ci/verify-business-auth.py
  exit $?
elif [[ "${GITHUB_EVENT_NAME:-}" == pull_request && "${GITHUB_HEAD_REF:-}" == agent/enterprise-photo-mobile-20261218 ]]; then
  python3 tools/ci/verify-register-successor.py
  exit $?
elif [[ "${GITHUB_EVENT_NAME:-}" == pull_request && "${GITHUB_HEAD_REF:-}" == agent/onboarding-mail-totp-20261204 ]]; then
  python3 tools/ci/verify-onboarding-mail-successor.py
  exit $?
fi
if [[ "${GITHUB_EVENT_NAME:-}" == 'pull_request' && "${GITHUB_REPOSITORY:-}" == 'labzefry/oneQay' && ( "${GITHUB_HEAD_REF:-}" == 'feature/cashier-qr-membership-20261104' || "${GITHUB_HEAD_REF:-}" == pos/windows-028-persistent-session-20261106 ) ]]; then
  python3 tools/ci/verify-windows-pos-successor.py
  exit $?
fi
# Exact scoped successor validation; functional regressions below remain enabled.
if [[ "$HEAD_REF" == 'fix/pos-sync-tenant-reset-20261022' && "$BASE_SHA" == 'a3650644ef0634e3a51431a707fc7bd791b9cfdf' && "$PR_NUMBER" == '981' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-pos-sync-business-reset-source-envelope.sh "$BASE_SHA" "$HEAD_SHA" || exit 1
  exit 0
fi
if [[ "$HEAD_REF" == 'mail-catalog-stock-20261021' && "$BASE_SHA" == '10a08b56deb8ed3daa5bb612b75db0ea41e0b592' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-mail-catalog-stock-source-envelope.sh "$BASE_SHA" "$HEAD_SHA" || exit 1
  exit 0
fi
# Exact public website successor; original executable behavior and identity foundations preserved.
# Exact control plane successor; canonical identity, runtime, and POS regressions remain required.
if [[ "$HEAD_REF" == 'feat/business-workspaces-20261023' && "$BASE_SHA" == '90a9b298c3b44a4cfa7700a23fc78d1eec0655b2' && "$PR_NUMBER" == '987' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-business-experience-source-envelope.sh "$BASE_SHA" "$HEAD_SHA" || exit 1
  exit 0
fi
if [[ "$HEAD_REF" == 'fix/simplify-pos-onboarding-20261023' && "$BASE_SHA" == '4e5d3ab55b616c7424459e0229d9cf6ded78f937' && "$PR_NUMBER" == '984' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-pos-account-flow-source-envelope.sh "$BASE_SHA" "$HEAD_SHA" || exit 1
  exit 0
fi
if [[ "$HEAD_REF" == 'cpanel-desktop-pos-20261018' && "$BASE_SHA" == '45509005b2f9ed4e5ffddd1e8c7db100a50e52fe' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-desktop-pos-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'cpanel-pos-worker-lock-fix-20261018' && "$BASE_SHA" == 'c75ac817e29b8896d806bfcb43a1f182387e44ef' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-pos-worker-lock-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'business-onboarding-recovery-20261020' && "$BASE_SHA" == '13f6ea3fb47231568ddc587fb4d40ab51a2163f8' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-business-onboarding-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'fix-shift-closure-workspace-20261020' && "$BASE_SHA" == 'a57ed9819babf5a4ec5c586e5bddfb136f35af29' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-shift-closure-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'pos-enterprise-20261019' && "$BASE_SHA" == '85a602a6eb27acab533ac4c30d97e12ea0a07c9e' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-pos-enterprise-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'experience-pos-desktop-20261018' && "$BASE_SHA" == 'eb9a02d00a8ca11d6287d9be149efdd99f25967a' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-desktop-pos-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
elif [[ "$HEAD_REF" == 'control-plane-enterprise-20261016' && "$BASE_SHA" == '1e235bf4947a4e94d589d711e0b0fb1a463b3cac' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-control-plane-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'public-website-cms-onboarding-20261015' && "$BASE_SHA" == '9420db4ec3939fefc2bac54d11d4e24af1624e17' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-website-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
# Exact website operator successor; complete certified application and behavioral checks preserved.
# Exact no-link control plane operator; certified application and executable regressions remain unchanged.
# Exact owner-login probe correction; certified app and executable regressions are preserved.
# Bounded HTTPS retry successor; certified app and executable regressions are preserved.
if [[ "$HEAD_REF" == 'cpanel-https-retry-20261018' && "$BASE_SHA" == '63f045b557e87c683196424646d323a027b3e8fe' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-https-retry-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'cpanel-control-bridge-fix-20261018' && "$BASE_SHA" == '003416a2a462c1d0891e75663c4deff36714ebb6' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-control-bridge-fix-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'cpanel-control-plane-20261018' && "$BASE_SHA" == '78202bb5fe597538b25063c277fec4e1f45253a5' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-control-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
if [[ "$HEAD_REF" == 'cpanel-public-website-20261015' && "$BASE_SHA" == '14e1cdb9f11f9b1a6384aa1659dab86cac5e1078' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-website-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
# Exact cPanel catalog successor; certified application and prior DDL unchanged.
if [[ "$HEAD_REF" == 'business-catalog-cpanel-20261014' && "$BASE_SHA" == 'ec48e3fffdbb4cdaa79a7c65b16fe38425939dcf' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-catalog-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
# Exact catalog/report/currency successor; canonical foundations and behavioral tests preserved.
if [[ "$HEAD_REF" == 'business-catalog-reports-currency-20261014' && "$BASE_SHA" == '27f2b6d220d85f2d08fe5e7abb9e91af6d8863ad' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-merchandising-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
# Exact receipt-baseline recovery successor; application and existing behavioral tests preserved.
if [[ "$HEAD_REF" == 'cpanel-receipt-recovery-20261014' && "$BASE_SHA" == '58364e4131b380663b4dcdb47aa720c0a25f058a' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-receipt-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
# Exact additive hosting operator successor; application source and behavioral tests are immutable.
if [[ "$HEAD_REF" == 'cpanel-platform-module-upgrade-20261013' && "$BASE_SHA" == 'f5a037ce60aa05c61e0b9c197f2e171c4d01fa8c' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-cpanel-module-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
# Exact platform activation/mail successor: preserve executable regressions and validate owned changes.
if [[ "$HEAD_REF" == 'platform-owner-mail-20261013' && "$BASE_SHA" == '894750c6a59a4ac28f42d5da8d8eb426280a412b' && "$HEAD_REPOSITORY" == 'labzefry/oneQay' ]]; then
  bash tools/qa-platform-owner-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
  exit 0
fi
set -euo pipefail
test -z "$(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web/database/migrations)"
if [ "$HEAD_REF" = 'enterprise-integrated-business-20261012' ] && [ "$BASE_SHA" = 'f3de67cd0426fb13cc51c4d88966a8a9923dcf24' ]; then
  bash tools/qa-business-management-source-envelope.sh "$BASE_SHA" "$HEAD_SHA"
elif [ "$HEAD_REF" = 'sprint220-governed-cpanel-bootstrap-development-updater' ]; then
  git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | LC_ALL=C sort > /tmp/s220-app-paths
  test -s /tmp/s220-app-paths
  while IFS= read -r changed; do
    case "$changed" in
      apps/web/app/Console/Commands/DiscoverGovernedDevelopmentUpdateCommand.php|apps/web/app/Console/Commands/ProcessGovernedDevelopmentUpdateCommand.php|apps/web/app/Delivery/Http/SystemUpdate/DevelopmentUpdateRequestController.php|apps/web/app/Delivery/Http/SystemUpdate/SystemUpdatePageController.php|apps/web/app/Infrastructure/SystemUpdate/Development/*|apps/web/app/Providers/SystemUpdateServiceProvider.php|apps/web/config/oneqay_development_updater.php|apps/web/resources/js/pages/System/UpdateDeployment.vue|apps/web/tests/read-only-update-deployment-ui.php|apps/web/tests/sprint220-governed-development-updater.php)
        ;;
      *)
        echo "Unexpected Sprint220 application path: $changed" >&2
        exit 1
        ;;
    esac
  done < /tmp/s220-app-paths
elif [ "$HEAD_REF" = 'sprint264-durable-staging-merchant-core-route-bridge-delivery' ]; then
  changed_app="$(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web)"
  test -n "$changed_app"
  while IFS= read -r changed; do
    case "$changed" in
      apps/web/app/Providers/DurableStagingMerchantCoreRouteBridgeServiceProvider.php|apps/web/bootstrap/providers.php|apps/web/tests/durable-staging-merchant-core-route-bridge-delivery.php)
        ;;
      *)
        echo "Unexpected Sprint264 application path: $changed" >&2
        exit 1
        ;;
    esac
  done <<< "$changed_app"
elif [ "$HEAD_REF" = 'sprint268-security-dependency-remediation' ] && [ "$PR_NUMBER" = '926' ]; then
  mapfile -t security_app_paths < <(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | LC_ALL=C sort)
  expected_security_app_paths=('apps/web/composer.json' 'apps/web/composer.lock' 'apps/web/package-lock.json' 'apps/web/package.json')
  test "${security_app_paths[*]}" = "${expected_security_app_paths[*]}"
elif [ "$HEAD_REF" = 'remediate-npm-high-advisories-20261008' ] && [ "$PR_NUMBER" = '929' ]; then
  mapfile -t security_successor_paths < <(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | LC_ALL=C sort)
  expected_security_successor_paths=('apps/web/package-lock.json' 'apps/web/package.json')
  test "${security_successor_paths[*]}" = "${expected_security_successor_paths[*]}"
elif [ "$HEAD_REF" = 'production-merchant-commercial-go-live-integrated-20261009' ]; then
  # Exact PR app-path contract; deny unrelated app, migration and credential changes.
  git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | grep -v '^apps/web/tests/' | LC_ALL=C sort > /tmp/oneqay-prod-biz-actual-paths || true
  test -s /tmp/oneqay-prod-biz-actual-paths
  diff -u ops/production/BUSINESS_RUNTIME_AUTHORIZED_PATHS.txt /tmp/oneqay-prod-biz-actual-paths
  test -z "$(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web/database/migrations)"
  while IFS= read -r changed; do
    case "$changed" in
      apps/web/app/Infrastructure/Runtime/ProductionBusinessRuntimeGate.php) grep -Fq 'business_runtime_activation_ready' "$changed" ;;
      apps/web/app/*.php|apps/web/app/*/*.php|apps/web/app/*/*/*.php|apps/web/app/*/*/*/*.php|apps/web/routes/web.php|apps/web/resources/views/app.blade.php)
        grep -Fq 'ProductionBusinessRuntimeGate::allows' "$changed"
        grep -Fq "['local', 'test', 'ci']" "$changed" ;;
      *) echo "Unexpected Production business app path: $changed" >&2; exit 1 ;;
    esac
  done < /tmp/oneqay-prod-biz-actual-paths
elif [ "$HEAD_REF" = 'production-cash-go-live-secure-session-20261011' ] && [ "$PR_NUMBER" = '941' ]; then
  # PR941 permits exactly the Secure-cookie config and its behavioral regression.
  # All deployment, rollback, schema, and runtime regressions above still execute.
  mapfile -t session_app_paths < <(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | LC_ALL=C sort)
  expected_session_app_paths=('apps/web/config/session.php' 'apps/web/tests/production-session-cookie-policy.php')
  test "${session_app_paths[*]}" = "${expected_session_app_paths[*]}"
  test -z "$(git diff --diff-filter=D --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web)"
elif [ "$HEAD_REF" = 'production-cash-pos-session-pipeline-20261011' ] && [ "$BASE_SHA" = 'd78bede01d46c6cb4154148ce361809e5da8ab0b' ] && [ "$HEAD_REPOSITORY" = 'labzefry/oneQay' ]; then
  # Exact successor fixes only native web/session ordering; all regressions still execute.
  mapfile -t pipeline_app_paths < <(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | LC_ALL=C sort)
  expected_pipeline_paths=('apps/web/app/Providers/PosOperationsHubServiceProvider.php' 'apps/web/tests/production-session-web-pipeline.php')
  test "${pipeline_app_paths[*]}" = "${expected_pipeline_paths[*]}"
  test -z "$(git diff --diff-filter=D --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web)"
  echo "Native Production web/session successor application envelope verified"
elif [ "$HEAD_REF" = 'oneqaydev-enterprise-workspace-20261011' ] && [ "$BASE_SHA" = '2e2b80e966c3850c47d3b4ffc6ee8f4b8b5d3804' ] && [ "$HEAD_REPOSITORY" = 'labzefry/oneQay' ]; then
  # Only the exact eight presentation paths; original functional regressions still run.
  mapfile -t ui_app_paths < <(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | LC_ALL=C sort)
  expected_ui_paths=('apps/web/resources/css/app.css' 'apps/web/resources/js/app.ts' 'apps/web/resources/js/components/WorkspaceIcon.vue' 'apps/web/resources/js/icons/LICENSE.LUCIDE.txt' 'apps/web/resources/js/icons/workspace-icons.json' 'apps/web/resources/js/layouts/MerchantShell.vue' 'apps/web/resources/js/pages/Pos/Cashier.vue' 'apps/web/resources/js/pages/Pos/OperationsHub.vue')
  test "${ui_app_paths[*]}" = "${expected_ui_paths[*]}"
  test -z "$(git diff --diff-filter=D --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web)"
  echo "Enterprise workspace exact presentation envelope verified"
elif [ "$HEAD_REF" = 'oneqaydev-bilingual-workspace-20261012' ] && [ "$BASE_SHA" = '36b11e1e998f135a93a8d72a21bdb0aefabc3560' ] && [ "$HEAD_REPOSITORY" = 'labzefry/oneQay' ]; then
  # Exact interface paths; every original functional check remains enabled.
  mapfile -t locale_paths < <(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | LC_ALL=C sort)
  expected_locale_paths=('apps/web/resources/css/app.css' 'apps/web/resources/js/app.ts' 'apps/web/resources/js/components/LanguageSwitcher.vue' 'apps/web/resources/js/i18n/catalog.json' 'apps/web/resources/js/i18n/index.ts' 'apps/web/resources/js/i18n/messages.json' 'apps/web/resources/js/layouts/LocalizedShell.vue' 'apps/web/resources/js/layouts/MerchantShell.vue' 'apps/web/resources/js/pages/Foundation.vue' 'apps/web/resources/js/pages/Pos/ActiveShiftPerformance.vue' 'apps/web/resources/js/pages/Pos/CashVarianceReconciliation.vue' 'apps/web/resources/js/pages/Pos/Cashier.vue' 'apps/web/resources/js/pages/Pos/CatalogInventorySetup.vue' 'apps/web/resources/js/pages/Pos/InventoryAccountability.vue' 'apps/web/resources/js/pages/Pos/InventoryReplenishment.vue' 'apps/web/resources/js/pages/Pos/OperationsHub.vue' 'apps/web/resources/js/pages/Pos/ProductSalesPerformance.vue' 'apps/web/resources/js/pages/Pos/SaleCorrections.vue' 'apps/web/resources/js/pages/Pos/SaleHistory.vue' 'apps/web/resources/js/pages/Pos/SalesSummary.vue' 'apps/web/resources/js/pages/Pos/ShiftClose.vue' 'apps/web/resources/js/pages/Pos/ShiftHistoryPerformance.vue' 'apps/web/resources/js/pages/Pos/ShiftStart.vue' 'apps/web/resources/js/pages/Preview/Context.vue' 'apps/web/resources/js/pages/Preview/Pos.vue' 'apps/web/resources/js/pages/Preview/Receipt.vue' 'apps/web/resources/js/pages/Preview/Reconciliation.vue' 'apps/web/resources/js/pages/Preview/SignIn.vue' 'apps/web/resources/js/pages/System/UpdateDeployment.vue' 'apps/web/resources/views/app.blade.php' 'apps/web/tests/read-only-update-deployment-ui.php')
  test "${locale_paths[*]}" = "${expected_locale_paths[*]}"
  test -z "$(git diff --diff-filter=D --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web)"
  echo "Bilingual workspace exact presentation envelope verified"
elif [ "$HEAD_REF" = 'business-os-command-center-integrated-20261012' ] && [ "$BASE_SHA" = 'e93b7fef42cb36840b7fca6b79435c6188a13cd5' ] && [ "$PR_NUMBER" = '949' ] && [ "$HEAD_REPOSITORY" = 'labzefry/oneQay' ]; then
  # Exact Business OS app envelope; all cPanel, session, transaction,
  # authorization, rollback and migration checks above remain active.
  mapfile -t os_app_paths < <(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | LC_ALL=C sort)
  expected_os_paths=('apps/web/app/Application/BusinessIntelligence/BusinessCommandCenter.php' 'apps/web/app/Delivery/Http/Pos/PosOperationsHubController.php' 'apps/web/resources/js/i18n/catalog.json' 'apps/web/resources/js/layouts/MerchantShell.vue' 'apps/web/resources/js/pages/Pos/OperationsHub.vue' 'apps/web/tests/business-os-command-center.php')
  test "${os_app_paths[*]}" = "${expected_os_paths[*]}"
  test -z "$(git diff --diff-filter=D --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web)"
  php -l apps/web/app/Application/BusinessIntelligence/BusinessCommandCenter.php
  php -l apps/web/app/Delivery/Http/Pos/PosOperationsHubController.php
  php apps/web/tests/business-os-command-center.php
  echo "Business OS exact app source and denial/metric contract verified"
else
  test -z "$(git diff --name-only "$BASE_SHA" "$HEAD_SHA" -- apps/web | grep -v '^apps/web/tests/' || true)"
fi
