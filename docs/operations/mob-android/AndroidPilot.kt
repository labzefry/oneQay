package oneqay.pilot

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp


import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.sp
import java.util.Locale

private val ink = Color(0xFF101D36)
private val teal = Color(0xFF204BC3)
private val mist = Color(0xFFF3F6FB)
private val muted = Color(0xFF4C6079)
private val edge = Color(0xFFDDE4EF)
private val pale = Color(0xFFE8EEFF)
private val mint = Color(0xFF5CFFD0)
private val white = Color.White
private val gap = Arrangement.spacedBy(12.dp)
private val rounded = RoundedCornerShape(18.dp)
private val small = RoundedCornerShape(12.dp)
private val mid = Alignment.CenterVertically
private val bold = FontWeight.Bold
private val semi = FontWeight.SemiBold
private val hue = Brush.linearGradient(listOf(Color(0xFF0A1D41), Color(0xFF173D83)))
private val symbols = mapOf(
    "store" to "M3 10L5 4H19L21 10Q19 15 15 10Q12 15 9 10Q5 15 3 10ZM5 13V21H19V13M10 21V16H14V21",
    "user" to "M16 7C16 12.4 8 12.4 8 7C8 1.6 16 1.6 16 7ZM4 21V19C4 12 20 12 20 19V21",
    "office" to "M3 3V21H21M8 16V12M13 16V6M18 16V9",
    "pos" to "M3 4H10V11H3ZM14 4H21V11H14ZM3 15H10V21H3ZM14 15H21V21H14Z",
    "lock" to "M12 2L21 6V11Q21 18 12 22Q3 18 3 11V6ZM8 12L11 15L16 9",
    "next" to "M9 5L16 12L9 19",
    "down" to "M6 9L12 15L18 9",
    "cart" to "M4 8H20L21 21H3ZM8 10V7C8 1 16 1 16 7V10",
    "search" to "M17 10C17 19.3 3 19.3 3 10C3 0.7 17 0.7 17 10ZM15 15L21 21",
    "scan" to "M3 8V4H7M17 4H21V8M21 16V20H17M7 20H3V16M7 9V15M10 9V15M14 9V15M17 9V15",
    "plus" to "M5 12H19M12 5V19", "minus" to "M5 12H19",
    "exit" to "M10 4H4V20H10M9 12H21M16 7L21 12L16 17",
    "calendar" to "M4 5H20V21H4ZM4 10H20M8 3V7M16 3V7",
    "up" to "M3 17L9 11L13 15L21 6M14 6H21V13"
)

@Composable
private fun Symbol(name: String, tint: Color = teal, side: Int = 21) {
    val path = remember(name) { PathParser().parsePathString(symbols.getValue(name)).toPath() }
    Canvas(Modifier.size(side.dp)) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            drawPath(path, tint, style = Stroke(1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun Badge(name: String, bg: Color = pale, tint: Color = teal) {
    Box(Modifier.size(40.dp).background(bg, small), contentAlignment = Alignment.Center) { Symbol(name, tint) }
}

@Composable
private fun Copy(value: String, size: Int = 13, color: Color = muted,
    weight: FontWeight = FontWeight.Normal, modifier: Modifier = Modifier) {
    Text(value, modifier, color, fontSize = size.sp, lineHeight = (size + 5).sp, fontWeight = weight,
        letterSpacing = if (size >= 22) (-0.65).sp else 0.sp)
}

@Composable
private fun Brand(light: Boolean = false) {
    Row(verticalAlignment = mid, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Canvas(Modifier.size(31.dp)) {
            val r = size.width
            val c = if (light) white else teal
            drawCircle(c, r * .34f, Offset(r * .46f, r * .46f), style = Stroke(r * .19f))
            drawLine(if (light) mint else Color(0xFF008578), Offset(r * .56f, r * .56f),
                Offset(r * .9f, r * .9f), r * .18f, StrokeCap.Round)
        }
        Copy("oneQay", 23, if (light) white else ink, bold)
    }
}

@Composable
private fun Tag(label: String, bg: Color = pale, fg: Color = teal) {
    Copy(label, 11, fg, bold, Modifier.background(bg, RoundedCornerShape(8.dp)).padding(8.dp, 4.dp))
}

@Composable
private fun Heading(title: String) = Copy(title, 23, ink, bold, Modifier.semantics { heading() })

@Composable
private fun Action(label: String, onTap: () -> Unit) {
    Button(onClick = onTap, shape = small, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
        Copy(label, 15, white, semi)
    }
}

@Composable
private fun Choice(icon: String, title: String, hint: String, action: () -> Unit) {
    Surface(onClick = action, shape = rounded, color = white, border = BorderStroke(1.dp, edge)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = mid, horizontalArrangement = gap) {
            Badge(icon)
            Column(Modifier.weight(1f)) {
                Copy(title, 16, ink, bold)
                Copy(hint, 12)
            }
            Symbol("next", muted, 17)
        }
    }
}

// Public, credential-free diagnostics only. No business authorization is inferred.
// MOB-ANDROID. Standalone first-party client, never shares cookies or scopes with the pilot.
// Calls are serialized on an IO worker. A failed request invalidates the entire local session.
internal class MobileSession : java.io.Closeable {
    enum class Stage { Closed, Ready, Challenge, Enrollment, Authenticated }
    class Context(val scope: List<String>, val spaces: Set<String>)
    private val cookies = java.net.CookieManager(null, java.net.CookiePolicy.ACCEPT_ORIGINAL_SERVER)
    private var stage = Stage.Closed
    private var current: Context? = null

    companion object {
        private const val HOST = "https://oneqaydev.n07.my.id"
        private const val ACCEPT = "application/vnd.oneqay.mobile.v1+json"
        fun factor(status: Int, body: org.json.JSONObject): Stage {
            if (status == 200 && body.getString("status") == "ok") return Stage.Authenticated
            require(status == 202 && body.getString("status") == "mfa_required")
            return when (body.getString("code")) {
                "MFA_CHALLENGE_REQUIRED" -> Stage.Challenge
                "MFA_ENROLLMENT_REQUIRED" -> Stage.Enrollment
                else -> error("Unknown authentication state")
            }
        }
        private fun scopeIds(body: org.json.JSONObject): List<String> {
            require(body.get("version") == 1)
            val scope = body.getJSONObject("scope")
            return listOf("identity_id", "tenant_id", "organization_id", "outlet_id", "device_id").map { key ->
                (scope.get(key) as String).also { require(it.isNotBlank() && it.length <= 256) }
            }
        }

        fun sales(body: org.json.JSONObject, expected: Context, end: java.time.LocalDate, period: Int): List<SalesGroup> {
            require("office" in expected.spaces && scopeIds(body) == expected.scope)
            require(period == 7 || period == 30)
            val start = end.minusDays(period - 1L)
            val report = body.getJSONObject("report")
            require(report.get("from") == start.toString() && report.get("to") == end.toString())
            fun org.json.JSONObject.count() = (get("transactions") as Int).also { require(it >= 0) }
            fun org.json.JSONObject.amount(key: String): Long {
                val raw = get(key + "_atomic") as String
                require(raw.length in 1..19 && raw.all { it in '0'..'9' })
                return raw.toLong()
            }
            val groups = report.getJSONArray("currencies")
            val seen = mutableSetOf<Pair<String, Int>>()
            val result = List(groups.length()) { index ->
                val row = groups.getJSONObject(index)
                val currency = row.get("currency") as String
                val scale = row.get("scale") as Int
                require(currency.matches(Regex("[A-Z]{3}")) && scale in 0..18 && seen.add(currency to scale))
                val days = row.getJSONArray("days")
                require(days.length() in 1..period)
                val dates = mutableSetOf<java.time.LocalDate>()
                val points = List(days.length()) { i ->
                    val d = days.getJSONObject(i)
                    val date = java.time.LocalDate.parse(d.get("date") as String)
                    require(date in start..end && dates.add(date))
                    SalesPoint(date, d.amount("active"), d.amount("gross"), d.count()).also {
                        require(it.active <= it.gross && it.transactions > 0)
                    }
                }
                SalesGroup(currency, scale, row.amount("gross"), row.amount("active"), row.amount("refunded"), row.count(), points).also { g ->
                    require(points.fold(0L) { sum, d -> Math.addExact(sum, d.gross) } == g.gross)
                    require(points.fold(0L) { sum, d -> Math.addExact(sum, d.active) } == g.active)
                    require(points.sumOf { it.transactions.toLong() } == g.transactions.toLong())
                }
            }
            require(result.sumOf { it.transactions.toLong() } == report.count().toLong())
            return result
        }

        fun context(body: org.json.JSONObject): Context {
            val ids = scopeIds(body)
            val work = body.getJSONObject("workspaces")
            val spaces = work.keys().asSequence().toSet()
            require(spaces.isNotEmpty())
            for (name in spaces) {
                val expected = when (name) {
                    "office" -> "sales_summary"
                    "operasional" -> "cashier"
                    else -> error("Unsupported workspace")
                }
                val tasks = work.getJSONArray(name)
                require(tasks.length() == 1 && tasks.get(0) == expected)
            }
            return Context(ids, spaces)
        }
    }

    @Synchronized override fun close() {
        current = null
        stage = Stage.Closed
        cookies.cookieStore.removeAll()
    }

    private fun request(path: String, payload: org.json.JSONObject? = null): Pair<Int, org.json.JSONObject> {
        // No ambient cookie handler, redirect, automatic POST replay or disk response cache.
        check(java.net.CookieHandler.getDefault() == null)
        val uri = java.net.URI(HOST + path)
        val conn = uri.toURL().openConnection() as javax.net.ssl.HttpsURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 5000
            conn.readTimeout = 8000
            conn.useCaches = false
            conn.setRequestProperty("Accept", ACCEPT)
            conn.setRequestProperty("Cache-Control", "no-store")
            val jar = cookies.cookieStore.get(uri).filterNot { it.hasExpired() }
            require(jar.all { it.secure })
            if (jar.isNotEmpty()) conn.setRequestProperty("Cookie", jar.joinToString("; ") { it.name + "=" + it.value })
            if (payload != null) {
                val csrf = jar.single { it.name == "XSRF-TOKEN" }
                conn.setRequestProperty("X-XSRF-TOKEN", java.net.URLDecoder.decode(csrf.value, "UTF-8"))
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.requestMethod = "POST"
                conn.doOutput = true
                val bytes = payload.toString().toByteArray(Charsets.UTF_8)
                try {
                    conn.setFixedLengthStreamingMode(bytes.size)
                    conn.outputStream.use { it.write(bytes) }
                } finally { bytes.fill(0) }
            }
            val code = conn.responseCode
            require(code == 200 || code == 202 || code == 204)
            if (code == 204) return code to org.json.JSONObject()
            require(conn.contentType?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT) == "application/json")
            val limit = if (path.startsWith("/pos/business/reports/sales-trend?")) 262144 else 16384
            require(conn.contentLengthLong <= limit)
            val buffer = ByteArray(limit + 1)
            var count = 0
            conn.inputStream.use { input ->
                while (count <= limit) {
                    val n = input.read(buffer, count, buffer.size - count)
                    if (n < 0) break
                    count += n
                }
            }
            require(count in 1..limit)
            val json = org.json.JSONObject(String(buffer, 0, count, Charsets.UTF_8))
            cookies.put(uri, conn.headerFields)
            return code to json
        } finally { conn.disconnect() }
    }

    private inline fun <T> guarded(block: () -> T): T = try { block() } catch (failure: Exception) {
        close()
        throw java.io.IOException("Sesi bisnis tidak dapat diverifikasi.")
    }

    @Synchronized fun start() = guarded {
        check(stage == Stage.Closed)
        val (status, body) = request("/business-login")
        require(status == 200 && body.get("version") == 1 && body.get("status") == "ready")
        val jar = cookies.cookieStore.cookies
        require(jar.all { it.secure } && jar.any { it.name == "XSRF-TOKEN" } && jar.any { it.isHttpOnly })
        stage = Stage.Ready
    }

    @Synchronized fun login(email: String, password: CharArray, business: String? = null): Stage = try {
        guarded {
            check(stage == Stage.Ready)
            val form = org.json.JSONObject().put("email", email.trim()).put("password", String(password))
            if (!business.isNullOrBlank()) form.put("business_id", business)
            val (code, body) = request("/business-login", form)
            stage = factor(code, body)
            stage
        }
    } finally { password.fill('\u0000') }

    @Synchronized fun challenge(code: CharArray) = try {
        guarded {
            check(stage == Stage.Challenge)
            val (status, body) = request("/auth/mfa/totp/challenge", org.json.JSONObject().put("code", String(code)))
            require(factor(status, body) == Stage.Authenticated)
            stage = Stage.Authenticated
        }
    } finally { code.fill('\u0000') }

    @Synchronized fun refresh(): Context = guarded {
        check(stage == Stage.Authenticated)
        val (code, body) = request("/pos")
        require(code == 200)
        val next = context(body)
        current?.let { require(it.scope == next.scope && it.spaces == next.spaces) }
        current = next
        next
    }

    @Synchronized fun salesTrend(period: Int): List<SalesGroup> = guarded {
        require(period == 7 || period == 30)
        val scope = refresh()
        require("office" in scope.spaces)
        val end = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta"))
        val start = end.minusDays(period - 1L)
        val (code, body) = request("/pos/business/reports/sales-trend?from=$start&to=$end")
        require(code == 200)
        sales(body, scope, end, period)
    }

    @Synchronized fun logout() = try {
        guarded {
            if (stage != Stage.Closed) require(request("/auth/logout", org.json.JSONObject()).first == 204)
        }
    } finally { close() }
}

internal object DevService {
    private const val ORIGIN = "https://oneqaydev.n07.my.id"
    enum class Check(val path: String, val expected: String) {
        Live("/health/live", "ok"), Ready("/health/ready", "ready")
    }

    internal fun accepts(check: Check, code: Int, type: String?, body: String): Boolean {
        if (code != 200 || type?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT) != "application/json" || body.length > 8192) return false
        return try {
            android.util.JsonReader(body.reader()).use { reader ->
                val keys = mutableSetOf<String>()
                var status = false
                var service = false
                reader.beginObject()
                while (reader.hasNext()) {
                    val name = reader.nextName()
                    if (!keys.add(name)) return false
                    when (name) {
                        "status" -> status = reader.nextString() == check.expected
                        "service" -> service = reader.nextString() == "oneqay-web"
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
                status && service && reader.peek() == android.util.JsonToken.END_DOCUMENT
            }
        } catch (_: Exception) { false }
    }

    private fun probe(check: Check): Boolean {
        val connection = java.net.URL(ORIGIN + check.path).openConnection() as javax.net.ssl.HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 3500
            connection.readTimeout = 3500
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json")
            val code = connection.responseCode
            if (code != 200 || connection.contentLengthLong > 8192) return false
            val bytes = ByteArray(8193)
            var used = 0
            connection.inputStream.use { input ->
                while (used < bytes.size) {
                    val n = input.read(bytes, used, bytes.size - used)
                    if (n < 0) break
                    used += n
                }
            }
            return used <= 8192 && accepts(check, code, connection.contentType, String(bytes, 0, used, Charsets.UTF_8))
        } finally { connection.disconnect() }
    }

    suspend fun available(): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try { probe(Check.Live) && probe(Check.Ready) }
        catch (_: java.io.IOException) { false }
        catch (_: SecurityException) { false }
    }
}

@Composable
private fun DevAccess(demo: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var check by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(check) {
        if (check > 0) {
            message = when {
                !DevService.available() -> "Layanan belum dapat diverifikasi. Periksa jaringan Anda."
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try { MobileSession().use { it.start() }; true } catch (_: java.io.IOException) { false }
                } -> "Layanan sesi mobile merespons. Anda belum masuk."
                else -> "Web tersedia. Sesi mobile belum dapat diverifikasi."
            }
            loading = false
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 760.dp
        val artwork: @Composable (Modifier) -> Unit = { panel ->
            Box(panel.clip(rounded).background(hue)) {
                Canvas(Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    repeat(7) { i -> drawCircle(Color(0x303CA9FF), (44 + i * 18).dp.toPx(), Offset(w, h)) }
                    repeat(5) { i ->
                        val bar = listOf(15, 32, 24, 46, 68)[i].dp.toPx()
                        drawRoundRect(if (i == 4) mint else Color(0xFF7AA7FF),
                            Offset(w - (102 - i * 17).dp.toPx(), h - bar - 17.dp.toPx()),
                            Size(9.dp.toPx(), bar), androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
                    }
                }
                Column(Modifier.padding(22.dp)) {
                    Brand(true)
                    Spacer(Modifier.height(if (wide) 76.dp else 24.dp))
                    Copy("Ruang bisnis", 28, white, bold)
                    Copy("Kelola toko dan pantau penjualan sesuai hak akses Anda.", 14, Color(0xFFDBE7FF), semi,
                        Modifier.padding(top = 6.dp, end = 88.dp))
                    Spacer(Modifier.height(28.dp))
                }
            }
        }
        val controls: @Composable (Modifier) -> Unit = { panel ->
            Column(panel, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Tag("ANDROID  ·  DATA UJI")
                Copy("Selamat datang", 24, ink, bold)
                Copy("Jelajahi Office dan Operasional dengan profil uji. Akun bisnis belum terhubung.", 14)
                Button(onClick = demo, shape = small, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                    Copy("Buka simulasi", 16, white, bold)
                }
                if (message.isNotEmpty()) Copy(message, 13, ink, semi, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                HorizontalDivider(color = edge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(enabled = !loading, onClick = { message = ""; loading = true; check++ }, modifier = Modifier.weight(1f)) {
                        Text(if (loading) "Memeriksa…" else "Cek koneksi")
                    }
                }
            }
        }
        if (wide) Row(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
            horizontalArrangement = Arrangement.spacedBy(36.dp), verticalAlignment = mid) {
            artwork(Modifier.weight(1f).heightIn(min = 420.dp))
            controls(Modifier.weight(1f))
        } else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            artwork(Modifier.widthIn(max = 500.dp).fillMaxWidth())
            controls(Modifier.widthIn(max = 500.dp).fillMaxWidth())
        }
    }
}

@Composable
private fun Welcome(pick: (Demo) -> Unit, note: String) {
    var demo by remember { mutableStateOf(false) }
    if (!demo) {
        DevAccess { demo = true }
        return
    }
    BackHandler { demo = false }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().background(hue)) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                repeat(10) { i ->
                    drawCircle(Color(0x333CA9FF), h * (.21f + i * .081f), Offset(w * .97f, h * .94f), style = Stroke(1.2.dp.toPx()))
                }
                repeat(4) { i ->
                    val a = h * (.15f + .125f * i)
                    drawRoundRect(if (i == 3) mint else Color(0xFF628FF6), Offset(w - (86 - 19*i).dp.toPx(), h - a),
                        Size(12.dp.toPx(), a + 16f), androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()))
                }
            }
            Column(Modifier.fillMaxWidth().widthIn(max = 540.dp).padding(22.dp)) {
                Row(verticalAlignment = mid) { Brand(true); Spacer(Modifier.weight(1f)); Tag("SIMULASI", Color(0xFF24467A), white) }
                Spacer(Modifier.height(32.dp))
                Copy("Selamat datang", 26, white, bold)
                Copy("Pilih profil untuk menjelajahi\nruang kerja oneQay.", 14, Color(0xFFDBE7FF))
            }
        }
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(18.dp), Arrangement.spacedBy(10.dp)) {
            Copy("Masuk sebagai", 19, ink, bold)
            if (note.isNotEmpty()) Copy(note, 13, teal, semi, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Choice("store", Demo.Owner.label, "Office dan Operasional") { pick(Demo.Owner) }
            Choice("office", Demo.Analyst.label, "Penjualan dan laporan") { pick(Demo.Analyst) }
            Choice("cart", Demo.Cashier.label, "Katalog dan keranjang") { pick(Demo.Cashier) }
            TextButton(onClick = { pick(Demo.Empty) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Copy("Tanpa izin", 13, muted, semi)
            }
            TextButton(onClick = { demo = false }) { Text("Kembali ke awal") }
            HorizontalDivider(color = edge)
            Row(Modifier.padding(top = 6.dp), verticalAlignment = mid, horizontalArrangement = gap) {
                Symbol("lock", muted, 18); Copy("Profil uji · Tidak terhubung ke data toko", 12)
            }
        }
    }
}

// Debug fixture only. No native business session, incoming deep link or payment entry point.
@Composable
internal fun AndroidPilot(photo: @Composable (Scope, Item) -> ImageBitmap? = { _, _ -> null }) {
    // Synthetic profile flags only. Production must obtain challenge state from the server.
    var flags by rememberSaveable { mutableStateOf(arrayOf<String>()) }
    var model by remember { mutableStateOf(Pilot(enrolled = Demo.entries.filter { it.name in flags }.toSet())) }
    var security by remember { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(intArrayOf()) }
    var note by remember { mutableStateOf("") }
    fun update(next: Pilot) {
        note = ""
        security = false
        flags = next.enrolled.map { it.name }.toTypedArray()
        model = when {
            next.account == null -> {
                saved = intArrayOf()
                next
            }
            next.challenge -> next
            model.contexts.isEmpty() -> next.restoreCounts(saved.toList())
            else -> next
        }
        if (model.contexts.isNotEmpty()) saved = model.counts().toIntArray()
    }
    MaterialTheme(colorScheme = lightColorScheme(primary = teal, onPrimary = white, surface = white,
        onSurface = ink, onSurfaceVariant = muted, outline = muted, background = mist)) {
        Surface(color = mist, contentColor = ink) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
                val s = model.scope
                val current = model.space
                val user = model.account
                if (user == null) {
                    Welcome({ profile ->
                        val next = model.login(profile)
                        if (next.account == null) note = "Akses ditolak. Tidak ada izin." else update(next)
                    }, note)
                    return@Column
                }
                Row(Modifier.fillMaxWidth().background(white).padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = mid, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (s == null) Brand() else {
                        Row(Modifier.weight(1f).clip(small).clickable { update(model.chooseOutlet()) }.heightIn(min = 48.dp),
                            verticalAlignment = mid, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Badge("store", ink, white)
                            Column(Modifier.weight(1f, fill = false)) {
                                Copy(s.tenant + "  /  oneQay", 11, muted, semi)
                                Copy(s.outlet, 16, ink, bold)
                            }
                            Symbol("down", ink, 15)
                        }
                    }
                    if (s == null) Spacer(Modifier.weight(1f))
                    Tag("UJI")
                    TextButton(onClick = { update(model.logout()) }, contentPadding = PaddingValues(5.dp)) {
                        Symbol("exit", muted, 17); Spacer(Modifier.width(5.dp)); Copy("Keluar", 13, muted, semi)
                    }
                }
                HorizontalDivider(color = edge)
                BackHandler { update(if (s == null) model.logout() else model.chooseOutlet()) }
                if (security && !model.challenge) {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.TopCenter) {
                        Box(Modifier.widthIn(max = 520.dp)) {
                            AccountSecurity(model, { security = false }) { next ->
                                update(next)
                                note = "Pengaturan 2FA diperbarui. Silakan masuk kembali."
                            }
                        }
                    }
                } else key(user, s, current) {
                    if (s == null || current == null) {
                        Column(Modifier.align(Alignment.CenterHorizontally).widthIn(max = 520.dp).fillMaxWidth()
                            .verticalScroll(rememberScrollState()).padding(20.dp), gap) {
                            when {
                                model.challenge -> {
                                    var code by remember { mutableStateOf("") }
                                    Badge("lock")
                                    Heading("Verifikasi dua langkah")
                                    OutlinedTextField(code, { code = it }, Modifier.fillMaxWidth(),
                                        singleLine = true, label = { Text("Kode simulasi 123456") })
                                    Action("Verifikasi") {
                                        val next = model.verify(code)
                                        if (next.challenge) note = "Kode salah" else update(next)
                                    }
                                }
                                s == null -> {
                                    Heading("Bisnis dan outlet")
                                    Copy("Pilih lokasi kerja untuk sesi ini.")
                                    model.contexts.forEach { ctx ->
                                        Choice("store", ctx.tenant + " · " + ctx.outlet, user.label + " · Shift " + ctx.shift) { update(model.select(ctx)) }
                                    }
                                    TextButton(onClick = { security = true }) {
                                        Symbol("lock"); Spacer(Modifier.width(8.dp))
                                        Text("Keamanan akun · 2FA " + if (user in model.enrolled) "aktif" else "nonaktif")
                                    }
                                }
                                else -> {
                                    Heading("Pilih ruang kerja")
                                    Copy("Beralih ruang kapan saja lewat navigasi bawah.")
                                    s.rights.forEach { space ->
                                        val office = space == Space.Office
                                        Choice(if (office) "office" else "pos", space.name,
                                            if (office) "Analisis penjualan" else "Katalog dan keranjang") { update(model.open(space)) }
                                    }
                                }
                            }
                            if (note.isNotEmpty()) Copy(note, 13, teal, semi)
                        }
                    } else {
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            when (current) {
                                Space.Office -> Office(model, s, photo)
                                Space.Operasional -> Register(model, s, ::update, photo)
                            }
                        }
                        HorizontalDivider(color = edge)
                        Row(Modifier.fillMaxWidth().background(white).padding(horizontal = 8.dp, vertical = 4.dp)) {
                            s.rights.forEach { target ->
                                Nav(target.name, if (target == Space.Office) "office" else "pos", current == target) { update(model.open(target)) }
                            }
                            Nav("Akun", "user", false) { security = true }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.Nav(label: String, icon: String, active: Boolean, click: () -> Unit) {
    val tint = if (active) teal else muted
    Column(Modifier.weight(1f).clip(small).clickable(onClick = click).semantics { selected = active }
        .heightIn(min = 52.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.background(if (active) pale else white, CircleShape).padding(16.dp, 3.dp)) { Symbol(icon, tint, 19) }
        Copy(label, 12, tint, if (active) bold else semi)
    }
}

@Composable
private fun AccountSecurity(model: Pilot, close: () -> Unit, changed: (Pilot) -> Unit) {
    val user = model.account ?: return
    val enabled = user in model.enrolled
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var confirming by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }
    BackHandler { close() }
    Column(Modifier.verticalScroll(rememberScrollState()), gap) {
        Badge("lock", ink, white)
        Heading("Keamanan akun")
        if (!confirming) Text(user.label + " · Berlaku untuk semua ruang kerja akun ini")
        if (!confirming) Surface(shape = rounded, color = Color.White, contentColor = ink) {
            Column(Modifier.fillMaxWidth().padding(18.dp), gap) {
                Copy("Verifikasi dua langkah (2FA)", 17, ink, bold)
                Tag(if (enabled) "Aktif" else "Nonaktif · Opsional")
                Text(if (enabled) "Kode autentikator diminta saat masuk."
                    else "Masuk tanpa OTP. Aktifkan untuk menambahkan verifikasi saat masuk.")
                Text("Simulasi Google Authenticator atau aplikasi TOTP lain. Belum terhubung ke akun nyata.")
            }
        }
        when {
            model.pending || model.carts.values.any { it.isNotEmpty() } ->
                Text("Selesaikan pembayaran dan kosongkan keranjang di semua outlet sebelum mengubah 2FA.")
            !confirming -> Action(if (enabled) "Nonaktifkan 2FA" else "Aktifkan 2FA") { confirming = true }
            else -> {
                Text(user.label + " · Simulasi 2FA · Kode uji 123456. Masuk kembali setelah konfirmasi.")
                OutlinedTextField(code, { code = it.filter { ch -> ch in '0'..'9' }.take(6); failed = false },
                    Modifier.fillMaxWidth(), singleLine = true, isError = failed,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    label = { Text("Kode uji 6 digit") })
                if (failed) Text("Kode salah. Pengaturan belum berubah.",
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                Action(if (enabled) "Konfirmasi penonaktifan" else "Konfirmasi aktivasi") {
                    val next = model.confirmFactor(!enabled, code)
                    if (next == model) failed = true else changed(next)
                }
            }
        }
        OutlinedButton(onClick = close, modifier = Modifier.fillMaxWidth()) { Text("Kembali") }
    }
}

@Composable
private fun Office(state: Pilot, s: Scope, photo: @Composable (Scope, Item) -> ImageBitmap?) {
    var page by remember(s) { mutableStateOf("Ringkasan bisnis") }
    var period by remember(s) { mutableIntStateOf(7) }
    var currency by remember(s) { mutableIntStateOf(0) }
    var day by remember(s) { mutableIntStateOf(-1) }
    val groups = remember(s, period, state.account, state.space, state.challenge) { state.officeTrend(period) }
    val group = groups.getOrNull(currency)
    if (group == null) {
        Copy("Belum ada penjualan pada periode ini.")
        return
    }
    val series = group.series(fixtureEnd, period)
    fun value(n: Long) = money(n, group.currency, group.scale)
    val home = page == "Ringkasan bisnis"
    BackHandler(enabled = !home) { page = "Ringkasan bisnis" }
    val scroll = key(page) { rememberScrollState() }
    Column(Modifier.fillMaxSize()) {
        if (!home) TextButton(onClick = { page = "Ringkasan bisnis" }) { Text("Kembali ke ringkasan") }
        if (page == "Analisis produk") {
            WeeklyAnalysis(s)
            return@Column
        }
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp), gap) content@{
            Heading(page)
            Copy(s.tenant + " · " + s.outlet + " · Data uji · 16.30 WIB", 12)
            if (page == "Produk" || page == "Menu book" || page == "Katalog dan stok awal") {
                var search by remember(page) { mutableStateOf("") }
                var available by remember(page) { mutableStateOf(false) }
                OutlinedTextField(value = search, onValueChange = { search = it }, singleLine = true,
                    label = { Text("Cari produk atau barcode") }, modifier = Modifier.fillMaxWidth())
                FilterChip(selected = available, onClick = { available = !available }, label = { Text("Stok tersedia") })
                val found = state.officeProducts.filter { (it.name.contains(search.trim(), true) || it.barcode.contains(search.trim())) && (!available || it.stock > 0) }
                Copy(found.size.toString() + " produk · Hanya baca")
                found.forEach { product ->
                    Surface(shape = rounded, color = white, border = BorderStroke(1.dp, edge)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = gap, verticalAlignment = mid) {
                            ProductVisual(product, photo(s, product), Modifier.size(if (page == "Menu book") 92.dp else 56.dp).clip(small))
                            Column(Modifier.weight(1f)) {
                                Copy(product.name, 16, ink, bold)
                                Copy(money(product.price, product.currency, product.scale), 14, teal, semi)
                                if (page != "Menu book") Copy("Barcode " + product.barcode + " · Stok " + product.stock)
                            }
                        }
                    }
                }
                return@content
            }
            Copy("Tren penjualan", 19, ink, bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(7, 30).forEach { length ->
                    FilterChip(selected = period == length, onClick = { period = length; currency = 0; day = -1 },
                        label = { Text(length.toString() + " hari") })
                }
            }
            if (groups.size > 1) Row(horizontalArrangement = gap) {
                groups.forEachIndexed { i, g -> FilterChip(selected = currency == i,
                    onClick = { currency = i; day = -1 }, label = { Text(g.currency) }) }
            }
            Copy(series.first().date.toString() + " — " + fixtureEnd + " · WIB")
            Surface(shape = rounded, color = white, border = BorderStroke(1.dp, edge)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), Arrangement.spacedBy(8.dp)) {
                    Copy("Penjualan aktif", 13, teal, semi)
                    Copy(value(group.active), 25, ink, bold)
                    val peak = series.maxOf { it.active }.coerceAtLeast(1L)
                    val blue = Color(0xFF0874BA)
                    val stride = period / 7
                    Row(Modifier.fillMaxWidth().height(152.dp), verticalAlignment = mid) {
                        Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                            for (tick in 4 downTo 0) Copy(value(peak / 4 * tick + peak % 4 * tick / 4).substringAfter(' '), 10, muted)
                        }
                        Canvas(Modifier.weight(1f).fillMaxHeight().padding(9.dp)
                            .semantics { contentDescription = "Penjualan aktif per hari, " + value(group.active) + ". Rincian tersedia di bawah." }
                            .pointerInput(period, currency) { detectTapGestures { p ->
                                day = (p.x * (period - 1) / size.width + .5f).toInt().coerceIn(0, period - 1)
                            } }) {
                            val points = series.mapIndexed { i, row -> Offset(size.width * i / (period - 1), size.height * (1f - row.active.toFloat() / peak)) }
                            val line = Path().apply { moveTo(0f, points.first().y); points.drop(1).forEach { lineTo(it.x, it.y) } }
                            drawPath(Path().apply { addPath(line); lineTo(size.width, size.height); lineTo(0f, size.height); close() }, Color(0xFFE5F4FF))
                            repeat(5) { i -> val y = size.height * i / 4; drawLine(edge, Offset(0f, y), Offset(size.width, y), 1.dp.toPx()) }
                            drawPath(line, blue, style = Stroke(2.dp.toPx()))
                            points.forEachIndexed { i, pt -> drawCircle(if (day == i) ink else blue, if (day == i) 5.dp.toPx() else 2.5.dp.toPx(), pt) }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(start = 38.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        series.indices.step(stride).forEach { i -> Copy(series[i].date.dayOfMonth.toString(), 11, muted, semi) }
                    }
                    if (day >= 0) Copy(series[day].date.toString() + " · " + value(series[day].active), 14, teal, bold,
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    HorizontalDivider(color = edge)
                    listOf("Penjualan sebelum koreksi" to value(group.gross), "Kas dikembalikan" to value(group.refunded),
                        "Transaksi" to group.transactions.toString()).forEach { (label, total) ->
                        Row { Copy(label, 13, muted, semi, Modifier.weight(1f)); Copy(total, 14, ink, bold) }
                    }
                }
            }
            if (home) {
                Copy("Kinerja & riwayat", 18, ink, bold)
                Choice("office", "Ringkasan penjualan", "Rincian harian · " + group.currency) { page = "Ringkasan penjualan" }
                Choice("up", "Analisis produk", "7 hari · IDR · Jumlah terjual") { page = "Analisis produk" }
                if (state.officeProducts.isNotEmpty()) {
                    Copy("Persiapan", 18, ink, bold)
                    Choice("store", "Produk", "Harga, foto dan barcode") { page = "Produk" }
                    Choice("store", "Menu book", "Daftar menu dan harga") { page = "Menu book" }
                    Choice("store", "Katalog dan stok awal", "Periksa stok per produk") { page = "Katalog dan stok awal" }
                }
            } else {
                Copy("Rincian harian", 18, ink, bold)
                series.indices.reversed().forEach { i ->
                    val row = series[i]
                    Surface(onClick = { day = if (day == i) -1 else i }, shape = small, color = if (day == i) pale else white) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Copy(row.date.toString() + " · " + row.transactions + " transaksi")
                            Copy(value(row.active), 16, ink, bold)
                            if (day == i) Copy("Sebelum koreksi · " + value(row.gross))
                        }
                    }
                }
            }
            Copy("Data sintetis · Belum tersinkron", 12)
        }
    }
}

@Composable
private fun WeeklyAnalysis(s: Scope) {
    val days = fixtureWeek(s)
    var focus by remember { mutableIntStateOf(6) }
    var bars by remember { mutableStateOf(false) }
    val period = if (focus < 0) "12–18 Des 2026" else (12 + focus).toString() + " Des 2026"
    val amount = if (focus < 0) days.sum() else days[focus]
    val previous = if (focus > 0) days[focus - 1] else 0L
    val id = Locale.forLanguageTag("id-ID")
    fun rupiah(n: Long) = "Rp" + String.format(id, "%,d", n)
    val maxY = ((days.max() + 49999L) / 50000L) * 50000L
    val top = days.indexOf(days.max())
    val timeLabel = if (focus < 0) "7 hari" else (12 + focus).toString() + " Des"
    val names = if (s.tenant == "Sora") listOf("Teh melati", "Roti pandan", "Cokelat dingin", "Croissant")
        else listOf("Kopi susu", "Roti pandan", "Cokelat dingin", "Croissant")
    // Synthetic quantities by day. Never derive product totals from a client-side POS cart.
    val units = when (s.outlet) {
        "Menteng" -> listOf("2020", "4211", "6001", "2241", "4103", "2130", "4203")
        "Kemang" -> listOf("8303", "8412", "8442", "6440", "4442", "6322", "8431")
        else -> listOf("2003", "3220", "3011", "4001", "2112", "2111", "0311")
    }
    val counts = names.indices.map { i -> units.filterIndexed { j, _ -> focus < 0 || focus == j }.sumOf { it[i].digitToInt() } }
    val colors = listOf(teal, Color(0xFF007E78), Color(0xFFC3570A), Color(0xFF8050BE))
    val order = names.indices.sortedByDescending { counts[it] }
    val trend = if (previous == 0L) "" else String.format(id, "%+.1f%%", 100.0 * (amount - previous) / previous)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), gap) {
        Row(verticalAlignment = mid) {
            Column(Modifier.weight(1f)) {
                Heading("Penjualan")
                Copy("Data uji · 16.30 WIB", 12)
            }
            Surface(onClick = { focus = if (focus < 0) 6 else -1 }, color = white, shape = small, border = BorderStroke(1.dp, edge)) {
                Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp), verticalAlignment = mid,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Symbol("calendar", teal, 16)
                    Copy(if (focus < 0) "Lihat 18 Des" else "Lihat 7 hari", 13, teal, semi)
                }
            }
        }
        Column(Modifier.fillMaxWidth().clip(rounded).background(hue).padding(16.dp)) {
            Row(verticalAlignment = mid) {
                Column(Modifier.weight(1f)) {
                    Copy(period + "  ·  IDR", 12, Color(0xFFD5E3FF), semi)
                    Copy(rupiah(amount), 27, white, bold, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
                Row(Modifier.background(Color(0xFF102950), small).padding(3.dp)) {
                    listOf(false, true).forEach { isBar ->
                        val active = bars == isBar
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(9.dp)).background(if (active) white else Color.Transparent)
                            .clickable { bars = isBar }.semantics {
                                selected = active
                                contentDescription = if (isBar) "Grafik batang" else "Grafik garis"
                            }, contentAlignment = Alignment.Center) {
                            Symbol(if (isBar) "office" else "up", if (active) teal else white, 19)
                        }
                    }
                }
            }
            Copy(when {
                focus < 0 -> "Rata-rata " + rupiah(amount / 7) + " / hari"
                focus == 0 -> "Awal periode laporan"
                else -> trend + " dari hari sebelumnya"
            }, 12, mint, semi)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().height(112.dp), verticalAlignment = mid) {
                Column(Modifier.fillMaxHeight().width(40.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    listOf(maxY, maxY / 2, 0L).forEach { n -> Copy(if (n == 0L) "0" else (n / 1000).toString() + "rb", 10, Color(0xFFD5E3FF)) }
                }
                val points = days.map { it.toFloat() / maxY }
                Canvas(Modifier.weight(1f).fillMaxHeight().padding(vertical = 7.dp)
                    .pointerInput(days) { detectTapGestures { at -> focus = (at.x * 7 / size.width).toInt().coerceIn(0, 6) } }
                    .semantics { contentDescription = "Penjualan 12 sampai 18 Desember. Pilih tanggal untuk rincian." }) {
                    val dx = size.width / 7
                    val h = size.height
                    repeat(3) { i -> drawLine(Color(0x556C96C5), Offset(0f, h*i/2), Offset(size.width, h*i/2), 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 7f))) }
                    val pts = points.mapIndexed { i, y -> Offset((i + .5f) * dx, h * (1f - y)) }
                    if (bars) {
                        pts.forEachIndexed { i, pt ->
                            drawRoundRect(if (i == focus || focus < 0) mint else Color(0xFF83ADFA), Offset(pt.x - dx*.27f, pt.y),
                                Size(dx*.54f, h - pt.y), androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
                        }
                    } else {
                        val line = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            pts.zipWithNext().forEach { (from, to) ->
                                val x = (from.x + to.x) / 2
                                cubicTo(x, from.y, x, to.y, to.x, to.y)
                            }
                        }
                        val fill = Path().apply { addPath(line); lineTo(pts.last().x, h); lineTo(pts.first().x, h); close() }
                        drawPath(fill, Brush.verticalGradient(listOf(Color(0x665CFFD0), Color(0x005CFFD0))))
                        drawPath(line, mint, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                        pts.forEachIndexed { i, p ->
                            val active = i == if (focus < 0) top else focus
                            if (active) {
                                drawLine(mint.copy(alpha = .6f), p, Offset(p.x, h), 1.dp.toPx())
                                drawCircle(mint.copy(alpha = .24f), 9.dp.toPx(), p)
                            }
                            drawCircle(white, if (active) 5.dp.toPx() else 3.dp.toPx(), p)
                            drawCircle(ink, if (active) 2.6.dp.toPx() else 1.6.dp.toPx(), p)
                        }
                    }
                }
            }
            Row(Modifier.padding(start = 40.dp)) {
                days.forEachIndexed { i, n ->
                    Box(Modifier.weight(1f).heightIn(min = 36.dp).clip(small).clickable { focus = i }.semantics {
                        selected = i == focus
                        contentDescription = (12 + i).toString() + " Desember, " + rupiah(n)
                    }, contentAlignment = Alignment.Center) {
                        Copy((12 + i).toString(), 12, if (focus == i) mint else white, semi)
                    }
                }
            }
            HorizontalDivider(color = Color(0xFF43608C))
            Row(Modifier.padding(top = 10.dp), verticalAlignment = mid) {
                Symbol("up", mint, 17); Spacer(Modifier.width(6.dp))
                Copy("Puncak · " + (12 + top) + " Des", 12, white, semi, Modifier.weight(1f))
                Copy(rupiah(days.max()), 13, white, bold)
            }
        }
        Surface(shape = rounded, color = white, border = BorderStroke(1.dp, edge)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), gap) {
                Row(verticalAlignment = mid) {
                    Copy("Produk terjual", 17, ink, bold, Modifier.weight(1f))
                    Tag(timeLabel)
                }
                Row(verticalAlignment = mid, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(Modifier.size(95.dp), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize().padding(7.dp)) {
                            var angle = -90f
                            order.forEach { i ->
                                val sweep = counts[i] * 360f / counts.sum()
                                if (sweep > 0f) drawArc(colors[i], angle, sweep - 3f, false, style = Stroke(12.dp.toPx()))
                                angle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Copy(counts.sum().toString(), 21, ink, bold); Copy("item", 11)
                        }
                    }
                    Column(Modifier.weight(1f), Arrangement.spacedBy(7.dp)) {
                        order.forEach { i ->
                            Row(verticalAlignment = mid, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                Box(Modifier.size(8.dp).background(colors[i], CircleShape))
                                Copy(names[i], 12, muted, semi, Modifier.weight(1f))
                                Copy(counts[i].toString(), 13, ink, bold)
                            }
                        }
                    }
                }
            }
        }
        Copy("Rincian harian", 18, ink, bold)
        days.indices.reversed().forEach { i ->
            Row(Modifier.fillMaxWidth().clip(small).background(if (focus == i) pale else white)
                .clickable { focus = i }.padding(14.dp), verticalAlignment = mid) {
                Copy((12 + i).toString() + " Des", 14, ink, semi, Modifier.weight(1f))
                Copy(rupiah(days[i]), 14, ink, bold)
            }
        }
        Copy("Simulasi outlet " + s.outlet + " · Belum tersinkron", 12)
    }
}

// Original fixture illustrations. A scoped product bitmap always takes precedence.
@Composable
private fun ProductVisual(p: Item, image: ImageBitmap?, mod: Modifier) {
    if (image != null) {
        Image(image, null, mod, contentScale = ContentScale.Crop)
        return
    }
    val bg = when (p.id) {
        "1" -> if (p.name == "Teh melati") Color(0xFFD7E9DB) else Color(0xFFF4DFCA)
        "2" -> Color(0xFFD8EBDB)
        "3" -> Color(0xFFEADAD6)
        else -> Color(0xFFFFE9CB)
    }
    Canvas(mod.background(Brush.linearGradient(listOf(bg, bg.copy(alpha = .53f))))) {
        val u = minOf(size.height / 122f, size.width / 144f)
        val chocolate = p.id == "3"
        val tea = p.name == "Teh melati"
        fun path(d: String) = PathParser().parsePathString(d).toPath()
        val brown = Color(0xFF703518)
        val gold = Color(0xFFE99636)
        val cream = Color(0xFFFFE3A9)
        val shadow = Color(0x443D210E)
        translate((size.width - 160*u)/2, (size.height - 122*u)/2) {
            scale(u, pivot = Offset.Zero) {
                drawOval(Brush.radialGradient(listOf(shadow, Color.Transparent), Offset(88f, 100f), 50f), Offset(31f, 90f), Size(116f, 22f))
                if (p.id == "1" || p.id == "3") {
                    val cup = path("M48 32 Q80 45 112 32 L105 100 C103 111 57 111 55 100 Z")
                    val base = if (tea) Color(0xFFF5B12D) else if (chocolate) Color(0xFFB16640) else Color(0xFFFFE0B8)
                    val dark = if (tea) Color(0xFFAD5A13) else if (chocolate) Color(0xFF421C15) else Color(0xFF713411)
                    drawPath(cup, Brush.verticalGradient(listOf(dark, if (chocolate) brown else Color(0xFFC17C38), base, base), 32f, 104f))
                    clipPath(cup) {
                        if (!tea) repeat(6) { i ->
                            val a = 44 + i * 12
                            drawPath(path("M$a 35 q13 19 5 35 t9 24 q-10 -14 -5 -23 t-9 -36"), base.copy(alpha = .32f))
                        }
                        drawRect(Brush.horizontalGradient(listOf(shadow, white.copy(.38f), Color.Transparent, shadow, white.copy(.35f), shadow), 48f, 112f))
                        drawLine(white.copy(.64f), Offset(54f, 43f), Offset(60f, 94f), 2.6f, StrokeCap.Round)
                        drawLine(white.copy(.54f), Offset(106f, 42f), Offset(101f, 96f), 1.7f, StrokeCap.Round)
                    }
                    drawPath(cup, white.copy(.78f), style = Stroke(2f))
                    drawOval(cream, Offset(48f, 21f), Size(64f, 21f))
                    drawOval(dark, Offset(50f, 23f), Size(60f, 17f))
                    drawLine(Color(0xFF2E2929), Offset(93f, 32f), Offset(107f, 5f), 5f)
                    listOf(62f to 30f, 78f to 27f, 95f to 32f, 74f to 35f, 86f to 34f).forEachIndexed { i, xy ->
                        val o = Offset(xy.first, xy.second)
                        rotate((i-2)*17f, o) {
                            drawRoundRect(white.copy(.35f), o-Offset(6f,5f), Size(13f,10f), androidx.compose.ui.geometry.CornerRadius(3f))
                            drawLine(white.copy(.82f), o-Offset(4f,3f), o+Offset(3f,-3f), 1.4f)
                        }
                    }
                    drawOval(white.copy(.85f), Offset(47f, 20f), Size(66f, 22f), style = Stroke(1.5f))
                    if (!chocolate) {
                        listOf(Offset(120f,94f), Offset(134f,101f), Offset(118f,106f)).forEachIndexed { i, o ->
                            rotate(24f + 45f*i, o) {
                                drawOval(if (tea) Color(0xFF377358) else Color(0xFF502916), o-Offset(7f,4f), Size(14f,8f))
                                drawLine(gold, o-Offset(5f,0f), o+Offset(5f,0f), .9f)
                            }
                        }
                    } else {
                        rotate(-18f, Offset(124f,93f)) {
                            repeat(3) { i ->
                                val x = 106f + i*12
                                drawRect(Color(0xFF421F15), Offset(x,91f), Size(12f,15f))
                                drawRect(brown, Offset(x+1,91f), Size(10f,10f))
                                drawLine(gold, Offset(x+2,92f), Offset(x+10,92f), 1f)
                            }
                        }
                    }
                } else {
                    drawOval(shadow, Offset(13f, 41f), Size(138f, 72f))
                    drawOval(white, Offset(10f, 34f), Size(138f, 74f))
                    drawOval(Color(0xFFE4DBCB), Offset(20f, 39f), Size(118f, 62f), style = Stroke(1.2f))
                    if (p.id == "2") {
                        repeat(3) { i ->
                            translate(39f-16f*i, -9f+10f*i) {
                                val slice = path("M41 42 C27 14 67 10 73 27 Q108 20 97 50 L94 78 Q70 88 40 76 Z")
                                drawPath(slice, brown, style = Stroke(7f, join = StrokeJoin.Round))
                                drawPath(slice, gold, style = Stroke(5f))
                                drawPath(slice, Brush.linearGradient(listOf(Color(0xFFF5F3AC), Color(0xFF99C650), Color(0xFF71A941)), Offset(36f,19f), Offset(84f,82f)))
                                drawPath(path("M90 61 Q56 82 49 53 C42 21 95 28 84 54 Q76 68 61 55 Q55 43 72 45"), Color(0xFF538132), style = Stroke(4.2f, cap = StrokeCap.Round))
                                repeat(30) { j -> drawCircle(white.copy(.32f), .9f, Offset(45f+j*29%45, 34f+j*17%40)) }
                            }
                        }
                    } else {
                        val pastry = path("M21 90 Q9 46 48 37 Q82 10 115 36 Q153 55 137 92 Q124 73 100 75 Q83 98 57 75 Q32 72 21 90Z")
                        drawPath(pastry, Brush.verticalGradient(listOf(cream,gold,brown), 18f,94f))
                        repeat(7) { i ->
                            rotate((i-3)*22f, Offset(80f,91f)) {
                                val segment = path("M58 32 Q77 12 102 32 L88 74 Q80 85 72 74 Z")
                                drawPath(segment, Brush.horizontalGradient(listOf(brown,gold,cream,gold,brown), 58f,102f))
                                repeat(6) { j ->
                                    val y = 31 + j * 7
                                    drawPath(path("M" + (60+j*2) + " $y q" + (20-j*2) + " -10 " + (40-j*4) + " 0"), brown.copy(.46f), style = Stroke(1.3f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Register(state: Pilot, scope: Scope, update: (Pilot) -> Unit,
    photo: @Composable (Scope, Item) -> ImageBitmap?) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Semua") }
    var detail by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    fun add(next: Pilot) {
        error = next == state
        if (!error) update(next)
    }
    val count = state.cart.values.sum()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp && LocalDensity.current.fontScale <= 1.3f
        BackHandler(enabled = detail || query.isNotEmpty() || category != "Semua") {
            when {
                detail -> detail = false
                query.isNotEmpty() -> query = ""
                else -> category = "Semua"
            }
            error = false
        }
        Row(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp), gap) {
            if (wide || !detail) Column(Modifier.weight(1f), Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = mid) {
                    Heading("Katalog")
                    Spacer(Modifier.weight(1f))
                    Copy("Shift " + scope.shift, 12, muted, semi)
                }
                OutlinedTextField(query, { query = it; error = false; category = "Semua" },
                    Modifier.fillMaxWidth(), singleLine = true, shape = small,
                    placeholder = { Copy("Cari produk atau kode", 14) },
                    leadingIcon = { Symbol("search", muted) },
                    trailingIcon = { if (query.isEmpty()) Symbol("scan", muted) else TextButton(onClick = { query = ""; error = false }) { Text("Hapus") } },
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = white, focusedContainerColor = white),
                    isError = error, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        add(state.scan(query))
                        if (!error) query = ""
                    }))
                if (error) Copy("Periksa kode atau stok produk.", 13, Color(0xFF982B23))
                Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                    listOf("Semua", "Minuman", "Roti").forEach { option ->
                        val active = option == category
                        Surface(onClick = { category = option }, color = if (active) ink else white,
                            shape = CircleShape, border = BorderStroke(1.dp, if (active) ink else edge),
                            modifier = Modifier.semantics { selected = active }) {
                            Copy(option, 13, if (active) white else muted, semi, Modifier.padding(18.dp, 8.dp))
                        }
                    }
                }
                val products = state.search(query).filter { p ->
                    val kind = if (p.id == "1" || p.id == "3") "Minuman" else "Roti"
                    category == "Semua" || category == kind
                }
                LazyVerticalGrid(GridCells.Adaptive(if (wide) 180.dp else 144.dp), Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (products.isEmpty()) item { Copy("Produk tidak ditemukan") }
                    items(products, key = { it.id }) { product ->
                        val qty = state.cart.getOrDefault(product.id, 0)
                        val left = product.stock - qty
                        Surface(onClick = { add(state.change(product.id, 1)) },
                            enabled = left > 0, color = white, shape = rounded,
                            border = BorderStroke(if (qty > 0) 2.dp else 1.dp, if (qty > 0) teal else edge)) {
                            Column {
                                Box {
                                    ProductVisual(product, photo(scope, product), Modifier.fillMaxWidth().height(if (wide) 118.dp else 86.dp))
                                    if (qty > 0) Box(Modifier.padding(7.dp)) { Tag("× " + qty, teal, white) }
                                }
                                Column(Modifier.padding(10.dp)) {
                                    Copy(product.name, 15, ink, bold)
                                    Copy("#" + product.barcode + "  ·  Sisa " + left, 12)
                                    Spacer(Modifier.height(5.dp))
                                    Row(verticalAlignment = mid) {
                                        Copy(money(product.price, product.currency, product.scale), 14, teal, bold, Modifier.weight(1f))
                                        Box(Modifier.size(26.dp).background(pale, CircleShape), contentAlignment = Alignment.Center) { Symbol("plus", teal, 16) }
                                    }
                                }
                            }
                        }
                    }
                }
                if (!wide) Surface(onClick = { detail = true }, color = teal, shape = rounded) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 14.dp),
                        verticalAlignment = mid, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Symbol("cart", white, 20)
                        Copy("Keranjang (" + count + ")", 14, white, semi, Modifier.weight(1f))
                        Copy(state.total(), 15, white, bold)
                        Symbol("next", white, 15)
                    }
                }
            }
            if (wide || detail) {
                val pane = if (wide) Modifier.width(312.dp) else Modifier.fillMaxWidth()
                Column(pane.fillMaxHeight().background(white, rounded).padding(15.dp), gap) {
                    Row(verticalAlignment = mid) {
                        Heading("Keranjang"); Spacer(Modifier.weight(1f)); Tag("$count item")
                    }
                    HorizontalDivider(color = edge)
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), gap) {
                        if (state.cart.isEmpty()) {
                            Badge("cart"); Copy("Pilih produk untuk memulai.")
                        }
                        state.catalog.forEach { p ->
                            val n = state.cart[p.id] ?: 0
                            if (n > 0) {
                                Row(verticalAlignment = mid, horizontalArrangement = gap) {
                                    ProductVisual(p, photo(scope, p), Modifier.size(62.dp).clip(small))
                                    Column(Modifier.weight(1f)) {
                                        Copy(p.name, 16, ink, bold)
                                        Copy(money(p.price, p.currency, p.scale) + " / item", 12)
                                    }
                                }
                                Row(verticalAlignment = mid) {
                                    Row(Modifier.background(mist, small), verticalAlignment = mid) {
                                        IconButton(onClick = { update(state.change(p.id, -1)) }, modifier = Modifier.semantics { contentDescription = "Kurangi " + p.name }) {
                                            Symbol("minus")
                                        }
                                        Copy(n.toString(), 15, ink, bold)
                                        IconButton(onClick = { update(state.change(p.id, 1)) }, enabled = n < p.stock,
                                            modifier = Modifier.semantics { contentDescription = "Tambah " + p.name }) { Symbol("plus") }
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Copy(money(p.price * n, p.currency, p.scale), 15, ink, bold)
                                }
                                HorizontalDivider(color = edge)
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth().background(mist, small).padding(14.dp), Arrangement.spacedBy(6.dp)) {
                        Copy("Total keranjang", 13, muted, semi)
                        Copy(state.total(), 22, ink, bold, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                        Copy("Simulasi · Pembayaran belum tersedia", 12)
                    }
                    if (!wide) Action("Kembali ke katalog") { detail = false }
                }
            }
        }
    }
}
