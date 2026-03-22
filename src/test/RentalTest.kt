package pt.isel.ls.utils

import RentalService
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.Assert.assertNotEquals
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IRentalData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.webApi.model.Rental
import kotlin.test.Test

class RentalTest {
    private val clubData = PadelDataMem() as IClubData
    private val courtsData = PadelDataMem() as ICourtsData
    private val usersData = PadelDataMem() as IUserData
    private val rentalData = PadelDataMem() as IRentalData
    private val rentalServices = RentalService(rentalData, usersData, clubData, courtsData)

    @Test
    fun getRentalSuccess() {
        val rental = rentalServices.getRental(2)
        println("rental $rental")
        assertEquals(
            rental,
            Rental(2, 1, 1, 1, LocalDateTime(2027, 3, 12, 14, 0), 2),
        )
    }

    @Test
    fun getAvailableHoursSuccess() {
        val listResult = (0..23).toList()
        val listHours = rentalServices.getAvailableHours(1, 1, LocalDate(2026, 3, 12))

        assertEquals(listHours, listResult)
    }

    @Test
    fun getRentalsByDateSucess() {
        val listRentals = rentalServices.getRentalsByDate(1, 1, LocalDate(2026, 4, 1), 0, 5)
        val forcedList =
            listOf(
                Rental(6, 1, 1, 1, LocalDateTime(2026, 4, 1, 17, 0), 2),
            )

        assertEquals(listRentals, forcedList)
    }

    @Test
    fun getListOfRentalsByUserWithSkipAndLimitSuccess() {
        val fullList = rentalServices.getListOfRentalsByUser(1, 0, 10)
        assertEquals(6, fullList.size)

        val firstRental = rentalServices.getListOfRentalsByUser(1, 0, 1)
        assertEquals(1, firstRental.size)
        assertEquals(fullList[0], firstRental[0])

        val secondRental = rentalServices.getListOfRentalsByUser(1, 1, 1)
        assertEquals(1, secondRental.size)
        assertEquals(fullList[1], secondRental[0])
    }

    @Test
    fun getRentalsByDateWithSkipAndLimitSuccess() {
        val listRentals = rentalServices.getRentalsByDate(1, 1, LocalDate(2027, 4, 12), 0, 10)

        assertEquals(1, listRentals.size) // ← Corrigir para 1, não 2!

        val firstRental = rentalServices.getRentalsByDate(1, 1, LocalDate(2027, 4, 12), 0, 1)

        assertEquals(listRentals[0], firstRental[0])
    }

    @Test
    fun getRentalsByDateWithSkipBeyondSizeReturnsEmpty() {
        val result = rentalServices.getRentalsByDate(1, 1, LocalDate(2027, 4, 12), 1, 5)
        assertTrue(result.isEmpty())
    }

    @Test
    fun newRentalSuccess() {
        val rental =
            rentalServices.newRental(
                1,
                1,
                LocalDateTime(2029, 3, 27, 2, 16, 20),
                2,
                "51454620-c5f7-4a03-9661-b8c3a3af5afc",
            )

        assertEquals(8, rental)
    }

    @Test
    fun updateRentalSucessWithDateAndDuration() {
        val rentalYear = rentalServices.getRental(2).date.year

        val rentalDuration = rentalServices.getRental(2).duration

        val date = LocalDateTime(2031, 12, 5, 12, 12, 12)

        rentalServices.updateRental(2, date, 4, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

        val rentalAfterUpdate = rentalServices.getRental(2)

        assertNotEquals(rentalYear, rentalAfterUpdate.date.year)
        assertNotEquals(rentalDuration, rentalAfterUpdate.duration)
    }

    @Test
    fun updateRentalSucessWithOnlyDate() {
        val rentalYear = rentalServices.getRental(2).date.year

        val rentalDuration = rentalServices.getRental(2).duration

        val date = LocalDateTime(2035, 12, 5, 12, 12, 12)

        rentalServices.updateRental(2, date, null, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

        val rentalAfterUpdate = rentalServices.getRental(2)

        assertNotEquals(rentalYear, rentalAfterUpdate.date.year)
        assertEquals(rentalDuration, rentalAfterUpdate.duration)
    }

    @Test
    fun updateRentalSucessWithOnlyDuration() {
        val rentalYear = rentalServices.getRental(1).date.year

        val rentalDuration = rentalServices.getRental(1).duration

        rentalServices.updateRental(1, null, 5, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

        val rentalAfterUpdate = rentalServices.getRental(1)

        assertEquals(rentalYear, rentalAfterUpdate.date.year)
        assertNotEquals(rentalDuration, rentalAfterUpdate.duration)
    }

    @Test
    fun updateRentalSucessWithoutDurationAndDate() {
        val rentalYear = rentalServices.getRental(1).date.year

        val rentalDuration = rentalServices.getRental(1).duration

        rentalServices.updateRental(1, null, null, "51454620-c5f7-4a03-9661-b8c3a3af5afc")

        val rentalAfterUpdate = rentalServices.getRental(1)

        assertEquals(rentalYear, rentalAfterUpdate.date.year)
        assertEquals(rentalDuration, rentalAfterUpdate.duration)
    }
}
