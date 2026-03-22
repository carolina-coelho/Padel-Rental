package pt.isel.ls.webApi.model

import InvalidParameterException
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Rental(
    val id: Int,
    val user: Int,
    val cid: Int,
    val crid: Int,
    var date: LocalDateTime,
    var duration: Int,
) {
    init {
        if (duration !in 1..5) {
            throw InvalidParameterException("duration not Valid")
        } else if (date <= Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())) {
            throw InvalidParameterException("Date must be in the future")
        }
    }
}
