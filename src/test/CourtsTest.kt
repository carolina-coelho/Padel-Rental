package pt.isel.ls

import CourtsService
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.webApi.model.Court
import kotlin.test.Test

class CourtsTest {
    private val courtsData = PadelDataMem() as ICourtsData
    private val clubsData = PadelDataMem() as IClubData
    private val usersData = PadelDataMem() as IUserData
    private val courtsService = CourtsService(courtsData, clubsData, usersData)

    @Test
    fun getCourtSuccess() {
        val court = courtsService.getCourt(1)

        assertEquals(court, Court("A24", 1, 1))
    }

    @Test
    fun getTheCourtsInAGivenClubSuccess() {
        val courts = courtsService.getTheCourtsInAGivenClub(1, 0, 5)
        assertTrue(courts.isNotEmpty())
        assertEquals(Court("A24", 1, 1), courts.first())
    }

    @Test
    fun newCourtSuccess() {
        val crid = courtsService.newCourt("A36", 1, "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        assertEquals(8, crid)
    }
}
