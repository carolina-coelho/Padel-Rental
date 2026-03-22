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

class CourtsWebApi(private val courtsService: CourtsService) {
    val courtsRoutes =
        routes(
            "courts/court/{crid}" bind GET to ::getCourt,
            "courts" bind Method.POST to ::newCourt,
            "courts/club/{cid}" bind GET to ::getTheCourtsInAGivenClub,
        )

    fun getCourt(req: Request): Response {
        println("getCourts")

        val crid = req.path("crid")?.toInt()

        return try {
            val court = courtsService.getCourt(crid)

            val response = Json.encodeToString<CourtResponse>(toCourtResponse(court))

            Response(OK)
                .header("content-type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun newCourt(req: Request): Response {
        println("newCourt")
        val token = req.header("Authorization")?.removePrefix("Bearer ")?.trim()
        println("Token: $token")
        val courtReq = Json.decodeFromString<CourtRequest>(req.bodyString())
        println(" tou so a ver courtReq $courtReq")
        return try {
            val newCourtCrid = courtsService.newCourt(courtReq.name, courtReq.cid, token)

            val response = Json.encodeToString<NewCourtResponse>(toNewCourtResponse(newCourtCrid))

            Response(OK)
                .header("Content-Type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun getTheCourtsInAGivenClub(req: Request): Response {
        println("getTheCourtsInAGivenClub")
        val cid = req.path("cid")?.toInt()
        return try {
            val limit = req.query("limit")?.toInt() ?: 5
            val skip = req.query("skip")?.toInt() ?: 0

            val courtsOfTheClub = courtsService.getTheCourtsInAGivenClub(cid, skip, limit)

            val response = Json.encodeToString<List<CourtResponse>>(toCourtsResponse(courtsOfTheClub))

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
