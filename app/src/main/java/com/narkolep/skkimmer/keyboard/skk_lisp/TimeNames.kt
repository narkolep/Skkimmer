package com.narkolep.skkimmer.keyboard.skk_lisp

public class TimeNames(
    internal val amPm: List<String>,
    internal val dowShort: List<String>,     // 月曜始まり: 月〜日
    internal val dowLong: List<String>,
    internal val monShort: List<String>,
    internal val monLong: List<String>,
    internal val dateTimeFormat: String,     // %c
    internal val dateFormat: String,         // %x
    internal val timeFormat: String,         // %X
    internal val timeFormatAmPm: String,     // %r
) {
    public companion object {
        public val JAPANESE: TimeNames = TimeNames(
            amPm = listOf("午前", "午後"),
            dowShort = listOf("月", "火", "水", "木", "金", "土", "日"),
            dowLong = listOf("月曜日", "火曜日", "水曜日", "木曜日", "金曜日", "土曜日", "日曜日"),
            monShort = (1..12).map { "${it}月" },
            monLong = (1..12).map { "${it}月" },
            dateTimeFormat = "%Y年%m月%d日 %H時%M分%S秒",
            dateFormat = "%Y年%m月%d日",
            timeFormat = "%H時%M分%S秒",
            timeFormatAmPm = "%p%I時%M分%S秒",
        )
        public val ENGLISH: TimeNames = TimeNames(
            amPm = listOf("AM", "PM"),
            dowShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
            dowLong = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"),
            monShort = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"),
            monLong = listOf("January","February","March","April","May","June","July",
                "August","September","October","November","December"),
            dateTimeFormat = "%a %b %e %H:%M:%S %Y",
            dateFormat = "%m/%d/%y",
            timeFormat = "%H:%M:%S",
            timeFormatAmPm = "%I:%M:%S %p",
        )
    }
}