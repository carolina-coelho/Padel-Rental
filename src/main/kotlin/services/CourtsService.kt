import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.Court

class CourtsService(private val courtsData: ICourtsData, private val clubData: IClubData, private val userData: IUserData) {
    fun getCourt(crid: Int?): Court {
        if (crid == null) {
            throw MissingParameterException("Missing club identifier!")
        }
        val newCourt = courtsData.getInfoOfACourt(crid) ?: throw NotFoundException("Club Not Found")
        return newCourt
    }

    fun newCourt(
        name: String,
        cid: Int,
        token: String?,
    ): Int {
        val club = clubData.getClub(cid) ?: throw NotFoundException("Club Not Found")

        val userOfThatToken = userData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        if (userOfThatToken.uid != club.owner) throw UnauthorizedException("You are not the owner")

        val allCourts = courtsData.getAllCourts()

        val searchForEqualCrid = allCourts.filter { it.name == name && it.cid == cid }

        if (searchForEqualCrid.isNotEmpty()) throw AlreadyExistsException("Court already exists")

        val newCrid = allCourts.last().crid + 1

        val court = Court(name, cid, newCrid)

        courtsData.newCourt(court)
        return newCrid
    }

    fun getTheCourtsInAGivenClub(
        cid: Int?,
        skip: Int,
        limit: Int,
    ): List<Court> {
        println("courtServices")
        if (cid == null) throw MissingParameterException("Missing or invalid club identifier")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        val courts = courtsData.getTheCourtsInAGivenClub(cid, skip, limit)

        if (courts.isEmpty()) throw NotFoundException("There are no courts in the club you gave.")

        return courts
    }
}
