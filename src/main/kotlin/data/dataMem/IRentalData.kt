package pt.isel.ls.data.dataMem

import kotlinx.datetime.LocalDate
import pt.isel.ls.webApi.model.Rental

interface IRentalData {
    fun getRental(rentalId: Int): Rental?

    fun deleteRental(rentalId: Int): Int?

    fun updateRental(
        rental: Rental,
        idx: Int,
    )

    fun newRental(rental: Rental)

    fun getAllRentals(): List<Rental>

    fun getListOfRentalsByUser(
        userId: Int,
        skip: Int,
        limit: Int,
    ): List<Rental>

    fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: LocalDate,
    ): List<Int>

    fun getRentalsByDate(
        cid: Int,
        crid: Int,
        date: LocalDate?,
        skip: Int,
        limit: Int,
    ): List<Rental>
}
