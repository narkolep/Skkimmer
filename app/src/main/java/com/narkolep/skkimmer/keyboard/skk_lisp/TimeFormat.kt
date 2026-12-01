package com.narkolep.skkimmer.keyboard.skk_lisp

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.IsoFields
import java.util.Locale
import kotlin.math.abs

internal object TimeFormat {
    private const val MAX_WIDTH = 64
    private val ZONE_ABBR = DateTimeFormatter.ofPattern("zzz", Locale.ENGLISH)

    private class Field(val text: String, val defWidth: Int = 0, val defPad: Char = ' ')
    private fun num(v: Long, width: Int, pad: Char) = Field(v.toString(), width, pad)
    private fun text(s: String) = Field(s)

    fun format(fmt: String, t: ZonedDateTime, names: TimeNames): String {
        val sb = StringBuilder()
        var i = 0
        while (i < fmt.length) {
            val c = fmt[i++]
            if (c != '%') { sb.append(c); continue }

            val flags = HashSet<Char>()
            while (i < fmt.length && fmt[i] in "-_0^") flags += fmt[i++]
            val ws = i
            while (i < fmt.length && fmt[i] in '0'..'9') i++
            val width: Int? = if (i > ws) {
                fmt.substring(ws, i).toIntOrNull()?.takeIf { it <= MAX_WIDTH } ?: bad("幅が大きすぎます")
            } else null
            var colons = 0
            while (i < fmt.length && fmt[i] == ':') { colons++; i++ }
            val conv = fmt.getOrNull(i++) ?: bad("書式が % で終わっています")

            if (conv == 'N') {
                // 幅は「小数部の桁数」を意味する
                val d = t.nano.toString().padStart(9, '0')
                sb.append(if (width == null) d else d.take(width).padEnd(width, '0'))
                continue
            }
            sb.append(render(field(conv, colons, t, names), flags, width))
        }
        return sb.toString()
    }

    private fun render(f: Field, flags: Set<Char>, width: Int?): String {
        var s = f.text
        if ('^' in flags) s = s.uppercase()
        val pad = when { '_' in flags -> ' '; '0' in flags -> '0'; else -> f.defPad }
        val w = when { '-' in flags -> 0; width != null -> width; else -> f.defWidth }
        return s.padStart(w, pad)
    }

    private fun field(conv: Char, colons: Int, t: ZonedDateTime, n: TimeNames): Field {
        if (colons > 0 && conv != 'z') bad("':' は %z にだけ使えます")
        val hour12 = (t.hour + 11) % 12 + 1
        val wday = t.dayOfWeek.value
        val yday0 = t.dayOfYear - 1
        val isoYear = t.get(IsoFields.WEEK_BASED_YEAR)

        return when (conv) {
            'Y' -> num(t.year.toLong(), 1, '0')
            'C' -> num(Math.floorDiv(t.year, 100).toLong(), 2, '0')
            'y' -> num(Math.floorMod(t.year, 100).toLong(), 2, '0')
            'm' -> num(t.monthValue.toLong(), 2, '0')
            'd' -> num(t.dayOfMonth.toLong(), 2, '0')
            'e' -> num(t.dayOfMonth.toLong(), 2, ' ')
            'H' -> num(t.hour.toLong(), 2, '0')
            'k' -> num(t.hour.toLong(), 2, ' ')
            'I' -> num(hour12.toLong(), 2, '0')
            'l' -> num(hour12.toLong(), 2, ' ')
            'M' -> num(t.minute.toLong(), 2, '0')
            'S' -> num(t.second.toLong(), 2, '0')
            'j' -> num(t.dayOfYear.toLong(), 3, '0')
            'u' -> num(wday.toLong(), 1, '0')
            'w' -> num((wday % 7).toLong(), 1, '0')
            's' -> num(t.toEpochSecond(), 1, '0')
            'U' -> num(((yday0 + 7 - wday % 7) / 7).toLong(), 2, '0') // 日曜始まり
            'W' -> num(((yday0 + 7 - (wday + 6) % 7) / 7).toLong(), 2, '0') // 月曜始まり
            'V' -> num(t.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR).toLong(), 2, '0')
            'G' -> num(isoYear.toLong(), 1, '0')
            'g' -> num(Math.floorMod(isoYear, 100).toLong(), 2, '0')

            'p' -> text(n.amPm[if (t.hour < 12) 0 else 1])
            'P' -> text(n.amPm[if (t.hour < 12) 0 else 1].lowercase())
            'a' -> text(n.dowShort[wday - 1])
            'A' -> text(n.dowLong[wday - 1])
            'b', 'h' -> text(n.monShort[t.monthValue - 1])
            'B' -> text(n.monLong[t.monthValue - 1])
            'Z' -> text(t.format(ZONE_ABBR))
            'z' -> text(offsetText(t, colons))

            'n' -> text("\n")
            't' -> text("\t")
            '%' -> text("%")

            'c' -> text(format(n.dateTimeFormat, t, n))
            'x' -> text(format(n.dateFormat, t, n))
            'X' -> text(format(n.timeFormat, t, n))
            'r' -> text(format(n.timeFormatAmPm, t, n))
            'D' -> text(format("%m/%d/%y", t, n))
            'F' -> text(format("%Y-%m-%d", t, n))
            'T' -> text(format("%H:%M:%S", t, n))
            'R' -> text(format("%H:%M", t, n))

            else -> bad("未対応の変換指定: %$conv")
        }
    }

    /** +0900 / +09:00 / +09:00:00 */
    private fun offsetText(t: ZonedDateTime, colons: Int): String {
        val total = t.offset.totalSeconds
        val a = abs(total)
        fun two(x: Int) = x.toString().padStart(2, '0')
        val sign = if (total < 0) "-" else "+"
        val hh = two(a / 3600); val mm = two(a % 3600 / 60); val ss = two(a % 60)
        return when (colons) {
            0 -> "$sign$hh$mm"
            1 -> "$sign$hh:$mm"
            2 -> "$sign$hh:$mm:$ss"
            else -> bad("':' が多すぎます")
        }
    }
}