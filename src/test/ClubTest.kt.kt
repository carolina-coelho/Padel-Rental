package pt.isel.ls
import ClubService
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.data.dataMem.clubs
import pt.isel.ls.webApi.model.Club
import kotlin.test.Test
import kotlin.test.assertEquals

class ClubTest {
    private val clubData = PadelDataMem() as IClubData
    private val usersData = PadelDataMem() as IUserData
    private val clubService = ClubService(clubData, usersData)

    @Test
    fun getClubSuccess() {
        val club = clubService.getClub(1)
        println("club $club")
        assertEquals(club, Club(1, "Macaquinhos", 1))
    }

    @Test
    fun getAllClubsSuccess() {
        val clubs = clubService.getClubs(0, 5)
        assert((clubs as List<*>).isNotEmpty())
    }

    @Test
    fun newClubSuccess() {
        val club = clubService.newClub("New Padel Club", "51454620-c5f7-4a03-9661-b8c3a3af5afc")
        assertEquals(clubs.last().cid, club)
    }
}
