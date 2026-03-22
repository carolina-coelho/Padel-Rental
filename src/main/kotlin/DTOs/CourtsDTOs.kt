import kotlinx.serialization.Serializable
import pt.isel.ls.webApi.model.Court

@Serializable
data class CourtRequest(val name: String, val cid: Int) // Apenas os dados que vêm no b

@Serializable
data class CourtResponse(val crid: Int, val name: String, val cid: Int) // apenas para os gets

@Serializable
data class NewCourtResponse(val crid: Int) // apenas para os posts

fun toCourtResponse(court: Court) =
    CourtResponse(
        court.crid,
        court.name,
        court.cid,
    )

fun toNewCourtResponse(crid: Int) =
    NewCourtResponse(
        crid,
    )

fun toCourtsResponse(courts: List<Court>): List<CourtResponse> {
    return courts.map { toCourtResponse(it) }
}
