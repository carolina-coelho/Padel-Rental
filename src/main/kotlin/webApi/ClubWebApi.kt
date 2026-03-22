import kotlinx.serialization.json.Json
import org.http4k.core.Method
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes

class ClubWebApi(private val clubService: ClubService) {
    val clubRoutes =
        routes(
            "club/{id}" bind GET to ::getClub,
            "clubs" bind GET to::getClubs,
            "clubs/name/{name}" bind GET to::getClubsByName,
            "clubs" bind Method.POST to ::newClub,
        )

    fun getClub(req: Request): Response {
        // ver se verificações e erros vao para o services ou não
        println("getClub")
        val clubId = req.path("id")?.toInt()

        return try {
            val club = clubService.getClub(clubId)

            val response = Json.encodeToString<ClubResponse>(toClubResponse(club))

            // println("response $response")

            Response(OK)
                .header("content-type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun getClubs(req: Request): Response {
        println("getClubsWAPI")
        return try {
            val limit = req.query("limit")?.toInt() ?: 3
            val skip = req.query("skip")?.toInt() ?: 0

            val clubs = clubService.getClubs(skip, limit)

            val response = Json.encodeToString<List<ClubResponse>>(toClubsResponse(clubs))

            println("response $response")

            Response(OK)
                .header("content-type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun newClub(req: Request): Response {
        println("newClubWAPI")
        val token = req.header("Authorization")?.removePrefix("Bearer")?.trim()
        println("Token: $token")
        val clubName = Json.decodeFromString<ClubRequest>(req.bodyString())
        println("clubName: $clubName")
        return try {
            val cid = clubService.newClub(clubName.name, token)

            val response = Json.encodeToString<NewClubResponse>(toNewClubResponse(cid))
            Response(OK)
                .header("Content-Type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun getClubsByName(req: Request): Response {
        return try {
            val limit = req.query("limit")?.toInt() ?: 3
            val skip = req.query("skip")?.toInt() ?: 0

            val clubName = req.path("name").toString()

            val clubs = clubService.getClubsByName(clubName, skip, limit)

            val response = Json.encodeToString<List<ClubResponse>>(toClubsResponse(clubs))

            println("response $response")

            Response(OK)
                .header("content-type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }
}
