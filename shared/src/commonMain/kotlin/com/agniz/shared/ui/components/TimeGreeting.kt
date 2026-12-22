package com.agniz.shared.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.agniz.shared.generated.resources.Res
import com.agniz.shared.generated.resources.greeting_afternoon
import com.agniz.shared.generated.resources.greeting_evening
import com.agniz.shared.generated.resources.greeting_morning
import com.agniz.shared.generated.resources.greeting_night
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

enum class DayGreetingPeriod {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT,
}

fun greetingPeriodForHour(hour: Int): DayGreetingPeriod =
    when (hour.coerceIn(0, 23)) {
        in 5..11 -> DayGreetingPeriod.MORNING
        in 12..16 -> DayGreetingPeriod.AFTERNOON
        in 17..20 -> DayGreetingPeriod.EVENING
        else -> DayGreetingPeriod.NIGHT
    }

fun DayGreetingPeriod.stringResourceKey(): StringResource =
    when (this) {
        DayGreetingPeriod.MORNING -> Res.string.greeting_morning
        DayGreetingPeriod.AFTERNOON -> Res.string.greeting_afternoon
        DayGreetingPeriod.EVENING -> Res.string.greeting_evening
        DayGreetingPeriod.NIGHT -> Res.string.greeting_night
    }

fun currentGreetingPeriod(
    nowMs: Long? = null,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): DayGreetingPeriod {
    val instant =
        if (nowMs != null) {
            kotlin.time.Instant.fromEpochMilliseconds(nowMs)
        } else {
            Clock.System.now()
        }
    return greetingPeriodForHour(instant.toLocalDateTime(timeZone).hour)
}

@Composable
fun rememberTimeGreeting(): String {
    val period by produceState(initialValue = currentGreetingPeriod()) {
        while (true) {
            value = currentGreetingPeriod()
            delay(60_000L)
        }
    }
    return stringResource(period.stringResourceKey())
}
