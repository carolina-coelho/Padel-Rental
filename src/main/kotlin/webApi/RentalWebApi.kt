import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import org.http4k.core.Method
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.path
import org.http4k.routing.routes
import java.time.format.DateTimeParseException

annotation class JsonFormat(val pattern: String)

class RentalWebApi(private val rentalService: RentalService) {
    val rentalRoutes =
        routes(
            "rental/{id}" bind GET to ::getRental,
            "rental/{id}" bind Method.DELETE to ::deleteRental,
            "rental/{id}" bind Method.POST to ::updateRental,
            "rental" bind Method.POST to ::newRental,
            "rental/user/{userId}" bind GET to ::getListOfRentalsByUser,
            "rental/club/{cid}/court/{crid}" bind GET to ::getRentalsByDate,
            "rental/club/{cid}/court/{crid}/date/{date}" bind GET to ::getAvailableHours,
        )

    fun updateRental(req: Request): Response {
        println("updateRentalllllllllllllllllllllllllllllllllllll")

        val token = req.header("Authorization")?.removePrefix("Bearer ")?.trim()

        val rentalId =
            req.path("id")?.toIntOrNull()
                ?: return Response(BAD_REQUEST).body("Missing or invalid rental ID")

        val dateString = req.query("date")

        val date =
            if (!dateString.isNullOrBlank()) {
                try {
                    // Usar LocalDate.parse diretamente com o padrão esperado "yyyy-MM-dd"
                    LocalDateTime.parse(dateString)
                } catch (e: DateTimeParseException) {
                    return Response(BAD_REQUEST).body("Invalid date format. Expected yyyy-MM-dd")
                }
            } else {
                null
            }

        val duration = req.query("duration")?.toIntOrNull()

        return try {
            val rental = rentalService.updateRental(rentalId, date, duration, token)

            val response = Json.encodeToString<RentalResponse>(toRentalResponse(rental))
            Response(OK)
                .header("content-type", "application/json") // mudar texto
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun deleteRental(req: Request): Response {
        println("deleteRental")

        val token = req.header("Authorization")?.removePrefix("Bearer ")?.trim()

        println("Token: $token")

        val rentalId =
            req.path("id")?.toIntOrNull()
                ?: return Response(BAD_REQUEST).body("Missing or invalid rental ID")

        return try {
            val rental = rentalService.deleteRental(rentalId, token)

            val response = rental.toString()
            Response(OK)
                .header("content-type", "application/json") // mudar texto
                .body("Rental with Id: $response was deleted")
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun getRental(req: Request): Response {
        println("getRental")

        val rentalId =
            req.path("id")?.toIntOrNull()
                ?: return Response(BAD_REQUEST).body("Missing or invalid rental ID")

        return try {
            val rental = rentalService.getRental(rentalId)

            val response = Json.encodeToString<RentalResponse>(toRentalResponse(rental))

            Response(OK)
                .header("content-type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun newRental(req: Request): Response {
        println("newRental")
        val token = req.header("Authorization")?.removePrefix("Bearer ")?.trim()
        println("Token: $token")

        return try {
            val rentalReq = Json.decodeFromString<NewRentalRequest>(req.bodyString())

            println(rentalReq)
            val newRent = rentalService.newRental(rentalReq.cid, rentalReq.crid, rentalReq.date, rentalReq.duration, token)

            val response = Json.encodeToString<NewRentalResponse>(toNewRentalResponse(newRent))

            Response(OK)
                .header("Content-Type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        } catch (e: Exception) {
            Response(Status.fromCode(Status.BAD_REQUEST.code) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString("Invalid date format: ${e.message}"))
        }
    }

    fun getListOfRentalsByUser(req: Request): Response {
        val userId = req.path("userId")?.toIntOrNull() ?: return Response(BAD_REQUEST).body("Missing or invalid rental ID")

        val limit = req.query("limit")?.toInt() ?: 3
        val skip = req.query("skip")?.toInt() ?: 0

        return try {
            val listOfRents = rentalService.getListOfRentalsByUser(userId, skip, limit)

            val response = Json.encodeToString<List<RentalResponse>>(toRentalsResponse(listOfRents))

            println("ListOfRents $listOfRents")
            Response(OK)
                .header("Content-Type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun getRentalsByDate(req: Request): Response { // perguntar ao professor a questão do uri

        val cid = req.path("cid")?.toIntOrNull() ?: return Response(BAD_REQUEST).body("Missing or invalid club ID")

        val crid = req.path("crid")?.toIntOrNull() ?: return Response(BAD_REQUEST).body("Missing or invalid court ID")

        val dateString = req.query("date")

        val date =
            if (!dateString.isNullOrBlank()) {
                try {
                    // Usar LocalDate.parse diretamente com o padrão esperado "yyyy-MM-dd"
                    LocalDate.parse(dateString)
                } catch (e: DateTimeParseException) {
                    return Response(BAD_REQUEST).body("Invalid date format. Expected yyyy-MM-dd")
                }
            } else {
                null
            }

        val limit = req.query("limit")?.toInt() ?: 3
        val skip = req.query("skip")?.toInt() ?: 0

        return try {
            val rentalsByDate = rentalService.getRentalsByDate(cid, crid, date, skip, limit)

            val response = Json.encodeToString<List<RentalResponse>>(toRentalsResponse(rentalsByDate))

            Response(OK)
                .header("Content-Type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun getAvailableHours(req: Request): Response {
        val cid = req.path("cid")?.toIntOrNull() ?: return Response(BAD_REQUEST).body("Missing or invalid club ID")

        val crid = req.path("crid")?.toIntOrNull() ?: return Response(BAD_REQUEST).body("Missing or invalid court ID")

        val dateString = req.path("date")

        val date =
            if (!dateString.isNullOrBlank()) {
                try {
                    // Usar LocalDate.parse diretamente com o padrão esperado "yyyy-MM-dd"
                    LocalDate.parse(dateString)
                } catch (e: DateTimeParseException) {
                    return Response(BAD_REQUEST).body("Invalid date format. Expected yyyy-MM-dd")
                }
            } else {
                return Response(BAD_REQUEST).body("Invalid date format. Expected yyyy-MM-dd")
            }

        return try {
            val availableHours = rentalService.getAvailableHours(cid, crid, date)

            val response = Json.encodeToString<List<AvailableHourResponse>>(toAvailableHoursResponse(availableHours))

            Response(OK)
                .header("Content-Type", "application/json")
                .body(response)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }
}
