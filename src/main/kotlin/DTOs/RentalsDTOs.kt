import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import pt.isel.ls.webApi.model.Rental

@Serializable
data class NewRentalRequest(
    val cid: Int,
    val crid: Int,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    val date: LocalDateTime,
    val duration: Int,
) {
    init {
        date
    }
}

@Serializable
data class RentalResponse(
    val id: Int,
    val user: Int,
    val cid: Int,
    val crid: Int,
    val date: LocalDateTime,
    val duration: Int,
) // para os gets

@Serializable
data class NewRentalResponse(val rentalId: Int)

@Serializable
data class AvailableHourResponse(val hour: Int)

fun toRentalResponse(rental: Rental) =
    RentalResponse(
        rental.id,
        rental.user,
        rental.cid,
        rental.crid,
        rental.date,
        rental.duration,
    )

fun toNewRentalResponse(rentalId: Int) =
    NewRentalResponse(
        rentalId,
    )

fun toRentalsResponse(rentals: List<Rental>): List<RentalResponse> {
    return rentals.map { toRentalResponse(it) }
}

fun toAvailableHourResponse(availableHour: Int) =
    AvailableHourResponse(
        availableHour,
    )

fun toAvailableHoursResponse(availableHours: List<Int>): List<AvailableHourResponse> {
    return availableHours.map { toAvailableHourResponse(it) }
}
