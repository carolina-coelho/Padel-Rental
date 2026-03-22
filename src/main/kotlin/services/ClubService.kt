import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.Club

class ClubService(private val clubData: IClubData, private val usersData: IUserData) {
    fun getClub(clubId: Int?): Club {
        if (clubId == null) throw MissingParameterException("Missing or invalid club ID")
        val club = clubData.getClub(clubId)
        if (club == null) throw NotFoundException("Club Not Found")
        return club
    }

    fun getClubs(
        skip: Int,
        limit: Int,
    ): List<Club> {
        val clubs = clubData.getAllClubs(skip, limit)

        if (clubs.isEmpty()) throw NotFoundException("There are no clubs in memory")
        return clubs
    }

    fun newClub(
        name: String,
        token: String?,
    ): Int {
        println("entrou no newClub")

        val owner = usersData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        usersData.getUser(owner.uid) ?: throw InvalidParameterException("Invalid user")

        val allClubs = clubData.auxiliaryGetAllClubs()

        val newCid = allClubs.last().cid + 1

        val club = Club(newCid, name, owner.uid)

        val searchClubs = allClubs.filter { it.name == club.name }
        if (searchClubs.isNotEmpty()) throw AlreadyExistsException("Club already exists")

        clubData.newClub(club)

        return newCid
    }

    fun getClubsByName(
        name: String,
        skip: Int,
        limit: Int,
    ): MutableList<Club> {
        val clubsName = clubData.getClubsByName(name, skip, limit)

        if (clubsName.isEmpty()) throw NotFoundException("There are no clubs with such name in memory")

        return clubsName
    }
}
