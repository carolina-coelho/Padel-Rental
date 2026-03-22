package pt.isel.ls.data.dataMem

import pt.isel.ls.webApi.model.Club

interface IClubData {
    fun getClub(clubId: Int): Club?

    fun getAllClubs(
        skip: Int,
        limit: Int,
    ): MutableList<Club>

    fun auxiliaryGetAllClubs(): MutableList<Club>

    fun newClub(club: Club)

    fun getClubsByName(
        name: String,
        skip: Int,
        limit: Int,
    ): MutableList<Club>
}
