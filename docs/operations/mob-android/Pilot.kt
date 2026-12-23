package oneqay.pilot

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

internal enum class Space { Office, Operasional }
internal enum class Demo(val label: String, val rights: Set<Space>) {
    Owner("Pemilik", Space.entries.toSet()),
    Analyst("Manajer", setOf(Space.Office)),
    Cashier("Kasir", setOf(Space.Operasional)),
    Empty("Tanpa izin", emptySet())
}

internal data class Scope(
    val account: Demo, val tenant: String, val outlet: String,
    val shift: String, val rights: Set<Space>
)

internal data class Item(
    val id: String, val name: String, val barcode: String,
    val price: Long, val currency: String, val scale: Int, val stock: Int
)

internal fun money(value: Long, currency: String, scale: Int): String {
    require(scale in 0..18)
    val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    format.maximumFractionDigits = scale
    format.minimumFractionDigits = scale
    return currency + " " + format.format(BigDecimal.valueOf(value, scale))
}

internal data class Pilot(
    val account: Demo? = null,
    val challenge: Boolean = false,
    val scope: Scope? = null,
    val space: Space? = null,
    val carts: Map<Scope, Map<String, Int>> = emptyMap(),
    val pending: Boolean = false,
    val enrolled: Set<Demo> = emptySet()
) {
    val contexts get() = if (account == null || challenge || account.rights.isEmpty())
        emptyList() else listOf("Aruna" to "Menteng", "Aruna" to "Kemang", "Sora" to "Senayan")
            .map { (t, o) -> Scope(account, t, o, "Pagi", account.rights) }

    fun login(user: Demo) = if (account == null && !pending && user.rights.isNotEmpty())
        Pilot(user, user in enrolled, enrolled = enrolled) else this

    fun verify(code: String) = if (challenge && code == "123456") copy(challenge = false) else this

    fun select(s: Scope) = if (!pending && s in contexts)
        copy(scope = s, space = s.rights.singleOrNull()) else this

    fun open(next: Space) = if (!pending && scope != null && scope in contexts && next in scope.rights)
        copy(space = next) else this

    fun chooseOutlet() = if (pending) this else copy(scope = null, space = null)
    fun revoke() = Pilot(pending = pending, enrolled = enrolled)
    fun logout() = if (pending) this else revoke()

    // Synthetic server response only. Never verify a real factor locally.
    fun confirmFactor(enable: Boolean, code: String): Pilot {
        val user = account ?: return this
        if (pending || challenge || contexts.isEmpty() || carts.values.any { it.isNotEmpty() }) return this
        if (code != "123456" || enable == (user in enrolled)) return this
        return Pilot(enrolled = if (enable) enrolled + user else enrolled - user)
    }

    val catalog: List<Item> get() = if (space == Space.Operasional) scopedItems() else emptyList()

    val officeProducts: List<Item> get() = if (space == Space.Office && account == Demo.Owner)
        scopedItems() else emptyList()

    private fun scopedItems(): List<Item> {
        if (scope == null || scope !in contexts || space == null || space !in scope.rights) return emptyList()
        val sora = scope.tenant == "Sora"
        return listOf(
            Item("1", if (sora) "Teh melati" else "Kopi susu", "101",
                if (sora) 12000 else 18500, "IDR", 0, 6),
            Item("2", "Roti pandan", "102", 24000, "IDR", 0, 4),
            Item("3", "Cokelat dingin", "103", 27000, "IDR", 0, 5),
            Item("4", "Croissant", "104", 21000, "IDR", 0, 2)
        )
    }

    fun search(q: String) = catalog.filter {
        it.name.contains(q.trim(), true) || it.barcode.startsWith(q.trim())
    }

    val cart get() = if (catalog.isEmpty()) emptyMap() else carts[scope].orEmpty()

    fun change(id: String, step: Int): Pilot {
        val s = scope ?: return this
        val item = catalog.singleOrNull { it.id == id } ?: return this
        if (pending || step !in listOf(-1, 1)) return this
        val qty = cart.getOrDefault(id, 0) + step
        if (qty !in 0..item.stock) return this
        val next = if (qty == 0) cart - id else cart + (id to qty)
        return copy(carts = carts + (s to next))
    }

    fun scan(code: String) = catalog.singleOrNull { it.barcode == code.trim() }
        ?.let { change(it.id, 1) } ?: this

    fun total(): String {
        val unit = catalog.firstOrNull() ?: return "—"
        val sum = catalog.fold(0L) { acc, p ->
            require(p.currency == unit.currency && p.scale == unit.scale)
            Math.addExact(acc, Math.multiplyExact(p.price, cart.getOrDefault(p.id, 0).toLong()))
        }
        return money(sum, unit.currency, unit.scale)
    }
}

// Only synthetic cart counts. No login, challenge, lease or permissions persisted.
internal fun Pilot.counts(): List<Int> = listOf(account?.ordinal ?: -1) + contexts.flatMap { s ->
    (1..4).map { carts[s]?.get(it.toString()) ?: 0 }
}

internal fun Pilot.restoreCounts(values: List<Int>): Pilot {
    val user = account ?: return this
    if (pending || challenge || values.size != 1 + contexts.size * 4 || values.first() != user.ordinal) return this
    var restored = copy(carts = emptyMap())
    contexts.forEachIndexed { index, s ->
        val pos = restored.select(s).open(Space.Operasional)
        pos.catalog.forEachIndexed { i, item ->
            val n = values[1 + index * 4 + i]
            if (n !in 0..item.stock) return this
            if (n > 0) restored = restored.copy(carts = restored.carts +
                (s to (restored.carts[s].orEmpty() + (item.id to n))))
        }
    }
    return restored
}
// Snapshot fixture only. Production totals and permissions must come from the server.
internal fun fixtureWeek(s: Scope) = when (s.outlet) {
        "Menteng" -> listOf(91L, 170, 132, 214, 161, 142, 185)
        "Kemang" -> listOf(283L, 350, 394, 315, 320, 298, 420)
        else -> listOf(121L, 158, 104, 95, 130, 110, 120)
    }.map { it * 1000L }

internal data class SalesPoint(val date: java.time.LocalDate, val active: Long, val gross: Long, val transactions: Int)
internal data class SalesGroup(val currency: String, val scale: Int, val gross: Long, val active: Long,
    val refunded: Long, val transactions: Int, val rows: List<SalesPoint>) {
    fun series(end: java.time.LocalDate, length: Int): List<SalesPoint> {
        require(length == 7 || length == 30)
        val byDate = rows.associateBy { it.date }
        return List(length) { i ->
            val date = end.minusDays((length - 1 - i).toLong())
            byDate[date] ?: SalesPoint(date, 0, 0, 0)
        }
    }
}

internal val fixtureEnd = java.time.Instant.parse("2026-12-18T09:30:00Z")
    .atZone(java.time.ZoneId.of("Asia/Jakarta")).toLocalDate()

internal fun Pilot.officeTrend(length: Int): List<SalesGroup> {
    val s = scope ?: return emptyList()
    if (space != Space.Office || s !in contexts || Space.Office !in s.rights) return emptyList()
    require(length == 7 || length == 30)
    val week = fixtureWeek(s)
    val rows = week.mapIndexed { i, n ->
        SalesPoint(fixtureEnd.minusDays(6L - i), n, if (i == 3) n + 24000 else n, listOf(2, 4, 3, 5, 4, 3, 4)[i])
    } + if (length == 30) listOf(9L, 11L, 12L, 15L, 19L, 20L, 24L, 28L).mapIndexed { i, ago ->
        val n = week[i % 7]
        SalesPoint(fixtureEnd.minusDays(ago), n, n, 3)
    } else emptyList()
    val idr = SalesGroup("IDR", 0, rows.sumOf { it.gross }, rows.sumOf { it.active }, 24000,
        rows.sumOf { it.transactions }, rows)
    val usd = SalesGroup("USD", 2, 1350, 1350, 0, 1, listOf(SalesPoint(fixtureEnd, 1350, 1350, 1)))
    return if (s.outlet == "Kemang") listOf(idr, usd) else listOf(idr)
}
