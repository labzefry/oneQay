#!/usr/bin/env bash
# MOB-ANDROID. Isolated debug fixture, not a release project.
set -euo pipefail
: "${ANDROID_HOME:?Set ANDROID_HOME to an SDK with platform 35 and build-tools 35.0.0}"
src=$(cd "$(dirname "$0")" && pwd)
host=$(mktemp -d)
echo "Temporary Android pilot: $host"
if [[ -n "${GITHUB_ENV:-}" ]]; then echo "PILOT_DIR=$host" >> "$GITHUB_ENV"; fi
cd "$host"
mkdir -p src/main/java/oneqay/pilot src/test/java/oneqay/pilot src/androidTest/java/oneqay/pilot
if grep -En 'CustomTabsIntent|ACTION_VIEW|WebView|startActivity|androidx\.browser' "$src/AndroidPilot.kt"; then
    echo 'External web navigation is not part of the Android pilot.' >&2
    exit 1
fi
cp "$src/Pilot.kt" "$src/AndroidPilot.kt" src/main/java/oneqay/pilot/
cp "$src/PilotTest.kt" src/test/java/oneqay/pilot/
cat > settings.gradle <<'EOF'
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = 'oneqay-pilot'
EOF
cat > gradle.properties <<'EOF'
android.useAndroidX=true
org.gradle.jvmargs=-Xmx3072m -Dfile.encoding=UTF-8
org.gradle.workers.max=2
kotlin.compiler.execution.strategy=in-process
EOF
cat > build.gradle <<'EOF'
plugins {
    id 'com.android.application' version '8.9.2'
    id 'org.jetbrains.kotlin.android' version '2.1.20'
    id 'org.jetbrains.kotlin.plugin.compose' version '2.1.20'
}
android {
    namespace 'oneqay.pilot'
    compileSdk 35
    defaultConfig {
        applicationId 'id.oneqay.mobile.dev'
        minSdk 26
        targetSdk 35
        versionCode 1
        versionName '0.1-debug'
        testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'
    }
    buildFeatures { compose true }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }
androidComponents { beforeVariants(selector().withBuildType('release')) { it.enable = false } }
dependencies {
    implementation platform('androidx.compose:compose-bom:2025.04.01')
    implementation 'androidx.activity:activity-compose:1.10.1'
    implementation 'androidx.compose.material3:material3'
    implementation 'androidx.compose.foundation:foundation'
    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation platform('androidx.compose:compose-bom:2025.04.01')
    androidTestImplementation 'androidx.compose.ui:ui-test-junit4'
    androidTestImplementation 'androidx.test:runner:1.6.2'
    androidTestImplementation 'androidx.test.ext:junit:1.2.1'
}
EOF
cat > src/main/AndroidManifest.xml <<'EOF'
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <application android:label="oneQay Uji" android:allowBackup="false"
        android:theme="@android:style/Theme.Material.Light.NoActionBar" android:usesCleartextTraffic="false">
        <activity android:name=".PilotActivity" android:exported="true" android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
EOF
cat > src/main/java/oneqay/pilot/PilotActivity.kt <<'EOF'
package oneqay.pilot

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class PilotActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        setContent { AndroidPilot() }
    }
}
EOF
cat > src/test/java/oneqay/pilot/RegressionTest.kt <<'EOF'
package oneqay.pilot

class RegressionTest {
    @org.junit.Test fun pilotChecks() { main() }
}
EOF
cat > src/androidTest/java/oneqay/pilot/FlowTest.kt <<'EOF'
package oneqay.pilot

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class FlowTest {
    @get:Rule val app = createAndroidComposeRule<PilotActivity>()
    private fun tap(text: String) = app.onNodeWithText(text).performClick()

    // Only synthetic profiles. Never capture external browser content. Render its content without changing FLAG_SECURE.
    private fun record(name: String) {
        val layout = androidx.test.platform.app.InstrumentationRegistry.getArguments().getString("layout")
        if (layout != "phone" && !(layout == "tablet" && name == "kasir")) return
        app.waitForIdle()
        val activity = app.activity
        val image = app.runOnIdle {
            val view = activity.findViewById<android.view.View>(android.R.id.content)
            val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(bitmap))
            bitmap
        }
        activity.openFileOutput("$layout-$name.png", android.content.Context.MODE_PRIVATE).use {
            check(image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it))
        }
        val preview = android.graphics.Bitmap.createScaledBitmap(image, image.width / 2, image.height / 2, true)
        activity.openFileOutput("$layout-$name-preview.png", android.content.Context.MODE_PRIVATE).use {
            check(preview.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it))
        }
        preview.recycle()
        image.recycle()
    }

    @Test fun defaultLoginAndCart() {
        val access = org.json.JSONObject("""{"version":1,"scope":{"identity_id":"a","tenant_id":"b","organization_id":"c","outlet_id":"d","device_id":"e"},"workspaces":{"office":["sales_summary"],"operasional":["cashier"]}}""")
        check(MobileSession.context(access).spaces == setOf("office", "operasional"))
        val work = access.getJSONObject("workspaces")
        work.remove("office")
        check(MobileSession.context(access).spaces == setOf("operasional"))
        work.remove("operasional")
        check(runCatching { MobileSession.context(access) }.isFailure)
        work.put("office", org.json.JSONArray().put("cashier"))
        check(runCatching { MobileSession.context(access) }.isFailure)
        work.put("office", org.json.JSONArray().put("sales_summary"))
        check(MobileSession.context(access).spaces == setOf("office"))
        val expectedScope = MobileSession.context(access)
        val response = org.json.JSONObject("""{"version":1,"report":{"from":"2026-12-12","to":"2026-12-18","transactions":1,"currencies":[{"currency":"USD","scale":2,"gross_atomic":"1350","active_atomic":"1200","refunded_atomic":"150","transactions":1,"days":[{"date":"2026-12-18","gross_atomic":"1350","active_atomic":"1200","transactions":1}]}]}}""")
        response.put("scope", org.json.JSONObject(access.getJSONObject("scope").toString()))
        val reportEnd = java.time.LocalDate.of(2026, 12, 18)
        fun readSales() = MobileSession.sales(response, expectedScope, reportEnd, 7)
        val verified = readSales().single()
        check(verified.active == 1200L && verified.scale == 2 && verified.refunded == 150L)
        check(verified.series(reportEnd, 7).first().active == 0L)
        check(runCatching { MobileSession.sales(response, expectedScope, reportEnd, 30) }.isFailure)
        check(runCatching { MobileSession.sales(response, MobileSession.Context(expectedScope.scope, setOf("operasional")), reportEnd, 7) }.isFailure)
        val returnedScope = response.getJSONObject("scope")
        for (field in listOf("identity_id", "tenant_id", "organization_id", "outlet_id", "device_id")) {
            val savedValue = returnedScope.getString(field)
            returnedScope.put(field, "different")
            check(runCatching { readSales() }.isFailure)
            returnedScope.put(field, savedValue)
        }
        val payloadReport = response.getJSONObject("report")
        val group = payloadReport.getJSONArray("currencies").getJSONObject(0)
        for (invalid in listOf("1351", "13.50", "9223372036854775808")) {
            group.put("gross_atomic", invalid)
            check(runCatching { readSales() }.isFailure)
        }
        group.put("gross_atomic", "1350")
        val rows = group.getJSONArray("days")
        rows.put(rows.getJSONObject(0))
        check(runCatching { readSales() }.isFailure)
        payloadReport.put("currencies", org.json.JSONArray()).put("transactions", 0)
        check(readSales().isEmpty())
        access.getJSONObject("scope").remove("outlet_id")
        check(runCatching { MobileSession.context(access) }.isFailure)
        val factor = org.json.JSONObject().put("status", "mfa_required").put("code", "MFA_CHALLENGE_REQUIRED")
        check(MobileSession.factor(202, factor) == MobileSession.Stage.Challenge)
        check(MobileSession.factor(202, factor.put("code", "MFA_ENROLLMENT_REQUIRED")) == MobileSession.Stage.Enrollment)
        check(runCatching { MobileSession.factor(200, factor) }.isFailure)
        check(MobileSession.factor(200, org.json.JSONObject().put("status", "ok")) == MobileSession.Stage.Authenticated)
        MobileSession().use { session ->
            val input = charArrayOf('x')
            check(runCatching { session.login("", input) }.isFailure && input.single() == '\u0000')
            check(runCatching { session.refresh() }.isFailure)
            session.logout()
        }
        val live = DevService.Check.Live
        val ready = DevService.Check.Ready
        val json = "application/json; charset=utf-8"
        val payload = """{"status":"ok","service":"oneqay-web","correlation_id":"example"}"""
        check(DevService.accepts(live, 200, json, payload))
        check(DevService.accepts(ready, 200, json, payload.replace("ok", "ready")))
        check(!DevService.accepts(ready, 200, json, payload))
        check(!DevService.accepts(live, 302, json, payload))
        check(!DevService.accepts(live, 429, json, payload))
        check(!DevService.accepts(live, 200, "text/html", payload))
        check(!DevService.accepts(live, 200, json, payload.replace("oneqay-web", "other")))
        check(!DevService.accepts(live, 200, json, payload.dropLast(1)))
        check(!DevService.accepts(live, 200, json, payload + " ".repeat(8193)))
        check(!DevService.accepts(live, 200, json, payload.dropLast(1) + """, "status":"ok"}"""))
        app.onNodeWithText("Masuk ke bisnis").assertDoesNotExist()
        app.onNodeWithText("Daftar bisnis").assertDoesNotExist()
        app.onNodeWithText("Pemilik").assertDoesNotExist()
        record("masuk")
        app.onNodeWithText("Buka simulasi").performScrollTo().performClick()
        tap("Pemilik")
        app.onNodeWithText("Verifikasi dua langkah").assertDoesNotExist()
        tap("Aruna · Menteng")
        tap("Operasional")
        val layout = androidx.test.platform.app.InstrumentationRegistry.getArguments().getString("layout")
        when (layout) {
            "tablet" -> app.onNodeWithText("Keranjang").assertIsDisplayed()
            "phone", "large" -> app.onNodeWithText("Keranjang").assertDoesNotExist()
        }
        app.onNodeWithText("Kopi susu").performClick()
        record("kasir")
        if (layout == "phone") {
            tap("Roti")
            app.onNodeWithText("Kopi susu").assertDoesNotExist()
            app.onNodeWithText("Roti pandan").assertExists()
            tap("Semua")
        }
        if (layout == "phone") {
            app.onNodeWithText("Keranjang (", substring = true).performClick()
            record("keranjang")
            tap("Kembali ke katalog")
        }
        app.onNodeWithText("Office").performClick()
        app.onNodeWithText("Ringkasan bisnis").assertIsDisplayed()
        app.onNodeWithText("Tren penjualan").assertExists()
        app.onNodeWithText("IDR 1.095.000").assertExists()
        app.onNodeWithText("30 hari").performScrollTo().performClick()
        app.onNodeWithText("2026-11-19 — 2026-12-18 · WIB").assertExists()
        app.onNodeWithText("7 hari").performClick()
        app.onNodeWithText("Produk").performScrollTo().performClick()
        app.onNodeWithText("Kopi susu").assertExists()
        tap("Kembali ke ringkasan")
        app.onNodeWithText("Ringkasan penjualan").performScrollTo().performClick()
        app.onNodeWithText("2026-12-15 · 5 transaksi").performScrollTo().performClick()
        app.onNodeWithText("Sebelum koreksi · IDR 238.000").assertExists()
        tap("Kembali ke ringkasan")
        record("ringkasan")
        app.onNodeWithText("Analisis produk").performScrollTo().performClick()
        app.onNodeWithText("Penjualan").assertIsDisplayed()
        if (layout == "phone") {
            tap("Lihat 7 hari")
            app.onNodeWithText("Rp1.095.000").assertIsDisplayed()
            app.onNodeWithText("24").assertExists()
            record("office")
            app.onNodeWithContentDescription("Grafik batang").performClick()
            app.onNodeWithText("15").performClick()
            app.onNodeWithText("15 Des 2026  ·  IDR").assertExists()
            app.onNode(hasText("Rp214.000") and SemanticsMatcher.expectValue(
                androidx.compose.ui.semantics.SemanticsProperties.LiveRegion,
                androidx.compose.ui.semantics.LiveRegionMode.Polite
            )).assertIsDisplayed()
            app.onNodeWithText("9").assertExists()
            app.onNodeWithContentDescription("Grafik garis").performClick()
        }
        tap("Operasional")
        app.onAllNodesWithText("IDR 18.500", substring = true).fetchSemanticsNodes().let { check(it.size >= 2) }
        app.activityRule.scenario.recreate()
        app.waitForIdle()
        app.onNodeWithText("Kopi susu").assertDoesNotExist()
        app.onNodeWithText("Buka simulasi").performScrollTo().performClick()
        tap("Pemilik")
        tap("Aruna · Menteng")
        tap("Operasional")
        app.onAllNodesWithText("IDR 18.500", substring = true).fetchSemanticsNodes().let { check(it.size >= 2) }
        tap("Keluar")
        app.onNodeWithText("Kopi susu").assertDoesNotExist()
    }

    @Test fun deniedAndOptionalFactor() {
        app.onNodeWithText("Buka simulasi").performScrollTo().performClick()
        app.onNodeWithText("Tanpa izin").performScrollTo().performClick()
        app.onNodeWithText("Akses ditolak. Tidak ada izin.").assertExists()
        tap("Kasir")
        tap("Keamanan akun · 2FA nonaktif")
        record("keamanan")
        tap("Aktifkan 2FA")
        app.onNode(hasSetTextAction()).performTextInput("123456")
        app.onNode(hasSetTextAction()).performImeAction()
        app.waitForIdle()
        app.onNodeWithText("Konfirmasi aktivasi").performScrollTo().assertIsDisplayed().performClick()
        app.waitUntil(timeoutMillis = 5000) { app.onAllNodesWithText("Buka simulasi").fetchSemanticsNodes().size == 1 }
        app.onNodeWithText("Buka simulasi").performScrollTo().performClick()
        tap("Kasir")
        app.onNodeWithText("Verifikasi dua langkah").assertIsDisplayed()
        app.onNodeWithText("Aruna · Menteng").assertDoesNotExist()
    }
}
EOF
curl --fail --silent --show-error --location --retry 2 --proto '=https' https://services.gradle.org/distributions/gradle-8.11.1-bin.zip -o gradle.zip
echo 'f397b287023acdba1e9f6fc5ea72d22dd63669d59ed4a289a29b1a76eee151c6  gradle.zip' | sha256sum -c -
unzip -q gradle.zip
./gradle-8.11.1/bin/gradle --no-daemon wrapper --gradle-version 8.11.1 --gradle-distribution-sha256-sum f397b287023acdba1e9f6fc5ea72d22dd63669d59ed4a289a29b1a76eee151c6
./gradlew --no-daemon --continue testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug
sha256sum build/outputs/apk/debug/*.apk
if [[ "${1:-}" == '--connected' ]]; then ./gradlew --no-daemon connectedDebugAndroidTest; fi
