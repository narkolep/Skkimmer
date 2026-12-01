package com.narkolep.skkimmer.keyboard.skk_lisp

import java.time.DateTimeException
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

/**
 * 基本関数
 */
internal fun registerBasic(def: Registrar) {
    def("concat") { a, _ -> LStr(a.joinToString("") { it.str() }) }   // 1個ならそのまま返る

    def("car") { a, _ ->
        a.checkSize(1..1)
        when (val x = a[0]) {
            is LList -> x.items[0]
            LNil -> LNil
            else -> bad("car: リストが必要です")
        }
    }

    def("-") { a, _ ->
        when {
            a.isEmpty() -> LInt(0)
            a.all { it is LInt } -> {
                val n = a.map { (it as LInt).v }
                LInt(if (n.size == 1) Math.negateExact(n[0])
                else n.drop(1).fold(n[0]) { x, y -> Math.subtractExact(x, y) })
            }
            else -> {
                val d = a.map { when (it) { is LInt -> it.v.toDouble(); is LFloat -> it.v; else -> bad("数値が必要です") } }
                LFloat(if (d.size == 1) -d[0] else d.drop(1).fold(d[0]) { x, y -> x - y })
            }
        }
    }

    def("make-string") { a, _ ->
        a.checkSize(2..2)
        val n = a[0].int(); val ch = a[1].int()
        if (n !in 0L..MAX_STRING_LEN || ch !in 0L..0x10FFFFL) bad("make-string: 範囲外です")
        val sb = StringBuilder()
        repeat(n.toInt()) { sb.appendCodePoint(ch.toInt()) }
        LStr(sb.toString())
    }

    def("string-to-char") { a, _ ->
        a.checkSize(1..1)
        val s = a[0].str()
        LInt(if (s.isEmpty()) 0 else s.codePointAt(0).toLong())
    }

    def("symbol-value") { a, ctx ->
        a.checkSize(1..1)
        val s = a[0] as? LSym ?: bad("symbol-value: シンボルが必要です")
        Globals.get(s.name, ctx) ?: bad("void-variable: ${s.name}")
    }

    def("substring") { a, _ ->
        a.checkSize(2..3)
        val s = a[0].str()
        val len = s.codePointCount(0, s.length)
        var from = a[1].int().toInt()
        var to = if (a.arg(2) is LNil) len else a[2].int().toInt()
        if (from < 0) from += len
        if (to < 0) to += len
        if (from !in 0..len || to !in from..len) bad("substring: 範囲外です")
        val b = s.offsetByCodePoints(0, from)
        LStr(s.substring(b, s.offsetByCodePoints(b, to - from)))
    }


    def("string-to-number") { a, _ ->
        a.checkSize(1..1)
        val m = NUM_PREFIX.find(a[0].str())?.value?.trim()
        when {
            m == null -> LInt(0) // 数字でなければ 0
            '.' in m -> LFloat(m.toDouble())
            else -> LInt(m.toLongOrNull() ?: bad("整数が大きすぎます"))
        }
    }

    def("pwd") { _, _ -> LStr("/") }

    def("window-width") { _, _ -> LInt(80) }

    def("current-time-string") { a, ctx ->
        a.checkSize(0..0)
        val t = ZonedDateTime.now(ctx.clock)
        // 例: "Fri Nov 13 12:00:00 2026"  日は空白埋め(Emacs と同じ)
        LStr("%s %s %2d %02d:%02d:%02d %d".format(
            CTS_DOW[t.dayOfWeek.value - 1], CTS_MON[t.monthValue - 1],
            t.dayOfMonth, t.hour, t.minute, t.second, t.year))
    }

    def("current-time") { a, ctx ->
        a.checkSize(0..0)
        val now = ctx.clock.instant()
        val sec = now.epochSecond
        LList(listOf(
            // HIGH
            LInt(sec shr 16),
            // LOW
            LInt(sec and 0xFFFF),
            // USEC
            LInt((now.nano / 1000).toLong()),
            // PSEC
            LInt((now.nano % 1000) * 1000L),
        ))
    }

    def("format-time-string") { a, ctx ->
        a.checkSize(1..3)
        val fmt = a[0].str()
        val instant = timeValue(a.arg(1), ctx)
        val zone = zoneOf(a.arg(2), ctx)
        LStr(TimeFormat.format(fmt, instant.atZone(zone), ctx.timeNames))
    }
}

private const val MAX_STRING_LEN = 10_000L
private val NUM_PREFIX = Regex("^[ \\t]*[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)")


/** 第2引数(TIME): nil=現在 / 整数=秒 / 小数=秒 / (HIGH LOW USEC PSEC) */
private fun timeValue(v: LispValue, ctx: EvalContext): Instant = when (v) {
    is LNil -> ctx.clock.instant()
    is LInt -> Instant.ofEpochSecond(v.v)
    is LFloat -> {
        if (v.v.isNaN() || v.v.isInfinite()) bad("時刻が不正です")
        val sec = Math.floor(v.v)
        Instant.ofEpochSecond(sec.toLong(), ((v.v - sec) * 1e9).toLong())
    }
    is LList -> {
        val n = v.items.map { (it as? LInt)?.v ?: bad("時刻リストの要素は整数です") }
        if (n.size !in 2..4) bad("時刻リストの形式が不正です")
        Instant.ofEpochSecond(
            n[0] * 65536 + n[1],
            n.getOrElse(2) { 0L } * 1000 + n.getOrElse(3) { 0L } / 1000,
        )
    }
    else -> bad("時刻として解釈できません")
}

/** 第3引数(ZONE): nil=ローカル / t=UTC / 整数=UTCからの秒 / 文字列=ゾーン名 */
private fun zoneOf(v: LispValue, ctx: EvalContext): ZoneId = when (v) {
    is LNil -> ctx.clock.zone
    is LSym -> when (v.name) {
        "t" -> ZoneOffset.UTC
        "wall" -> ctx.clock.zone
        else -> bad("未対応のゾーン指定: ${v.name}")
    }
    is LInt -> {
        if (v.v !in -64800L..64800L) bad("ゾーンのオフセットが範囲外です")
        ZoneOffset.ofTotalSeconds(v.v.toInt())
    }
    is LStr -> when (v.v) {
        "UTC", "UTC0", "GMT" -> ZoneOffset.UTC
        else -> try { ZoneId.of(v.v) } catch (e: DateTimeException) { bad("未対応のゾーン: ${v.v}") }
    }
    else -> bad("ゾーンとして解釈できません")
}