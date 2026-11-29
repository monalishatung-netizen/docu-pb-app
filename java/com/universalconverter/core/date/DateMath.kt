package com.universalconverter.core.date
import java.time.LocalDate
import java.time.Period
data class DateSpan(val years:Int,val months:Int,val days:Int)
object DateMath {
    fun between(start: LocalDate, end: LocalDate): DateSpan {
        require(!end.isBefore(start)) { "End date must not precede start date" }
        val p = Period.between(start,end)
        return DateSpan(p.years,p.months,p.days)
    }
}
