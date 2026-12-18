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

private val ink = Color(0xFF102B36)
private val teal = Color(0xFF006451)
private val mist = Color(0xFFF1F6F5)
private val gap = Arrangement.spacedBy(12.dp)
private val rounded = RoundedCornerShape(16.dp)

@Composable
private fun Action(label: String, onTap: () -> Unit) {
    Button(onClick = onTap, shape = rounded,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(label) }
}

@Composable
private fun Heading(title: String) {
    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold)
}

// Debug fixture only. No network, deep links, real sessions or payment entry points.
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
    MaterialTheme(colorScheme = lightColorScheme(primary = teal, onPrimary = Color.White,
        surface = Color.White, onSurface = ink, onSurfaceVariant = ink, outline = teal)) {
        Surface(color = mist, contentColor = ink) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(16.dp), gap) {
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Heading("oneQay")
                        Text("SIMULASI · Data uji", color = teal, fontWeight = FontWeight.Bold)
                    }
                    if (model.account != null) TextButton(onClick = { update(model.logout()) }) {
                        Text("Keluar")
                    }
                }
                val s = model.scope
                val current = model.space
                if (security && model.account != null && !model.challenge) {
                    AccountSecurity(model, { security = false }) { next ->
                        update(next)
                        note = "Pengaturan 2FA diperbarui. Silakan masuk kembali."
                    }
                } else key(model.account, s, current) {
                    BackHandler(enabled = model.account != null) {
                        update(if (s == null) model.logout() else model.chooseOutlet())
                    }
                    if (s == null || current == null) {
                        Column(Modifier.verticalScroll(rememberScrollState()), gap) {
                            when {
                                model.account == null -> {
                                    Heading("Masuk sebagai")
                                    Demo.entries.forEach { user ->
                                        Action(user.label) {
                                            val next = model.login(user)
                                            if (next.account == null) note = "Akses ditolak. Tidak ada izin."
                                            else update(next)
                                        }
                                    }
                                }
                                model.challenge -> {
                                    var code by remember { mutableStateOf("") }
                                    Heading("Verifikasi dua langkah")
                                    OutlinedTextField(code, { code = it }, singleLine = true,
                                        label = { Text("Kode simulasi 123456") })
                                    Action("Verifikasi") {
                                        val next = model.verify(code)
                                        if (next.challenge) note = "Kode salah" else update(next)
                                    }
                                }
                                s == null -> {
                                    OutlinedButton(onClick = { security = true }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Keamanan akun · 2FA " + if (model.account?.let { it in model.enrolled } == true) "aktif" else "nonaktif")
                                    }
                                    Heading("Bisnis dan outlet")
                                    model.contexts.forEach { ctx ->
                                        Action(ctx.tenant + " · " + ctx.outlet) { update(model.select(ctx)) }
                                    }
                                }
                                else -> {
                                    Heading("Pilih ruang kerja")
                                    s.rights.forEach { space -> Action(space.name) { update(model.open(space)) } }
                                }
                            }
                            if (note.isNotEmpty()) Text(note, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                        }
                    } else {
                        Row {
                            TextButton(onClick = { update(model.chooseOutlet()) }, modifier = Modifier.weight(1f)) {
                                Text(s.tenant + " · " + s.outlet + " ▾")
                            }
                            s.rights.filter { it != current }.forEach { target ->
                                TextButton(onClick = { update(model.open(target)) }) { Text(target.name) }
                            }
                        }
                        when (current) {
                            Space.Office -> Office(s)
                            Space.Operasional -> Register(model, s, ::update, photo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountSecurity(model: Pilot, close: () -> Unit, changed: (Pilot) -> Unit) {
    val user = model.account ?: return
    val enabled = user in model.enrolled
    var confirming by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }
    BackHandler { close() }
    Column(Modifier.verticalScroll(rememberScrollState()), gap) {
        Heading("Keamanan akun")
        Text(user.label + " · Berlaku untuk semua ruang kerja akun ini")
        Surface(shape = rounded, color = Color.White, contentColor = ink) {
            Column(Modifier.fillMaxWidth().padding(18.dp), gap) {
                Text("Verifikasi dua langkah (2FA)", fontWeight = FontWeight.Bold)
                Text(if (enabled) "Aktif" else "Nonaktif · Opsional", color = teal)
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
                Text("Gunakan kode uji 123456. Setelah perubahan, silakan masuk kembali.")
                OutlinedTextField(code, { code = it.filter { ch -> ch in '0'..'9' }.take(6); failed = false },
                    Modifier.fillMaxWidth(), singleLine = true, isError = failed,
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
private fun Office(s: Scope) {
    var week by remember { mutableStateOf(false) }
    val days = when (s.outlet) {
        "Menteng" -> listOf(185000L, 142000, 161000, 214000, 132000, 170000, 91000)
        "Kemang" -> listOf(420000L, 298000, 320000, 315000, 394000, 350000, 283000)
        else -> listOf(120000L, 110000, 130000, 95000, 104000, 158000, 121000)
    }.take(if (week) 7 else 1)
    Column(Modifier.verticalScroll(rememberScrollState()), gap) {
        Heading("Penjualan")
        Text("18 Des 2026 · 16.30 WIB · Belum tersinkron")
        Surface(shape = rounded, color = ink, contentColor = Color.White) {
            Column(Modifier.fillMaxWidth().padding(20.dp), gap) {
                Text(if (week) "Penjualan aktif · 12–18 Des" else "Penjualan aktif · 18 Des")
                Heading(money(days.sum(), "IDR", 0))
            }
        }
        Action(if (week) "Lihat 18 Des" else "Lihat 7 hari") { week = !week }
        days.forEachIndexed { i, amount ->
            Text((18 - i).toString() + " Des   ·   " + money(amount, "IDR", 0))
            Box(Modifier.fillMaxWidth(amount.toFloat() / days.max()).height(6.dp).background(teal, rounded))
        }
    }
}

@Composable
private fun Register(state: Pilot, scope: Scope, update: (Pilot) -> Unit,
    photo: @Composable (Scope, Item) -> ImageBitmap?) {
    var query by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    fun add(next: Pilot) {
        error = next == state
        if (!error) update(next)
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp && LocalDensity.current.fontScale <= 1.3f
        BackHandler(enabled = detail || query.isNotEmpty()) {
            if (detail) detail = false else query = ""
            error = false
        }
        Row(Modifier.fillMaxSize(), gap) {
            if (wide || !detail) Column(Modifier.weight(1f), gap) {
                OutlinedTextField(query, { query = it; error = false }, Modifier.fillMaxWidth(),
                    label = { Text("Cari produk atau pindai kode") }, singleLine = true,
                    isError = error, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        add(state.scan(query))
                        if (!error) query = ""
                    }))
                if (error) Text("Periksa kode atau stok produk.")
                val products = state.search(query)
                LazyVerticalGrid(GridCells.Adaptive(148.dp), Modifier.weight(1f),
                    horizontalArrangement = gap, verticalArrangement = gap) {
                    if (products.isEmpty()) item { Text("Produk tidak ditemukan") }
                    items(products, key = { it.id }) { product ->
                        val left = product.stock - state.cart.getOrDefault(product.id, 0)
                        Surface(onClick = { add(state.change(product.id, 1)) },
                            enabled = left > 0, shape = rounded) {
                            Column(Modifier.padding(14.dp), gap) {
                                Surface(color = mist, contentColor = ink, shape = rounded) {
                                    val picture = photo(scope, product)
                                    if (picture != null) Image(picture, null,
                                        Modifier.fillMaxWidth().height(96.dp), contentScale = ContentScale.Crop)
                                    else Text(product.name.take(1), Modifier.fillMaxWidth().height(96.dp)
                                        .padding(12.dp).clearAndSetSemantics { },
                                        style = MaterialTheme.typography.headlineLarge)
                                }
                                Text(product.name, fontWeight = FontWeight.Bold)
                                Text(money(product.price, product.currency, product.scale), color = teal)
                                Text("#" + product.barcode + " · Sisa " + left)
                            }
                        }
                    }
                }
                if (!wide) Action("Keranjang (" + state.cart.values.sum() + ")  ·  " + state.total()) {
                    detail = true
                }
            }
            if (wide || detail) Column(if (wide) Modifier.width(320.dp) else Modifier.fillMaxWidth(), gap) {
                Heading("Keranjang")
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), gap) {
                    if (state.cart.isEmpty()) Text("Pilih produk untuk memulai.")
                    state.catalog.forEach { p ->
                        val n = state.cart[p.id] ?: 0
                        if (n > 0) {
                            Text(p.name + " × " + n, fontWeight = FontWeight.Bold)
                            Text(money(p.price * n, p.currency, p.scale))
                            Row {
                                TextButton(onClick = { update(state.change(p.id, -1)) },
                                    modifier = Modifier.weight(1f).semantics { contentDescription = "Kurangi " + p.name }) {
                                    Text("Kurangi")
                                }
                                TextButton(onClick = { update(state.change(p.id, 1)) }, enabled = n < p.stock,
                                    modifier = Modifier.weight(1f).semantics { contentDescription = "Tambah " + p.name }) {
                                    Text("Tambah")
                                }
                            }
                        }
                    }
                }
                Text("Total  " + state.total(), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    fontWeight = FontWeight.Bold)
                if (!wide) Action("Kembali ke katalog") { detail = false }
            }
        }
    }
}
