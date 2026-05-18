import kotlinx.serialization.Serializable
import pt.isel.ls.webApi.model.Club

@Serializable
data class ClubRequest(val name : String)

@Serializable
data class ClubResponse(val name: String, val owner: Int, val cid: Int) // para os gets

@Serializable
data class NewClubResponse(val cid: Int) // para os posts

fun toClubResponse(club: Club) =
    ClubResponse(
        club.name,
        club.owner,
        club.cid,
    )

fun toClubsResponse(clubs: List<Club>): List<ClubResponse> {
    return clubs.map { toClubResponse(it) }
}

fun toNewClubResponse(cid: Int) =
    NewClubResponse(
        cid,
    )
