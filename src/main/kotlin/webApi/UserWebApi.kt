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


class UserWebApi(private val userService: UserService) {

    val userRoutes = routes(
        "user/{id}" bind GET to ::getUser,
        "users" bind Method.POST to ::newUser,
        "user/authenticate/email/{email}/password/{password}" bind GET to ::authenticateUser
    )

    fun getUser(req: Request): Response {
        //ver se verificações e erros vao para o services ou não
        println("getUser")
        val userId = req.path("id")?.toInt()

        return try {
            val user = userService.getUser(userId)
            val userRes = Json.encodeToString<UserResponse>(toUserResponse(user.uid,user.name,user.email,user.token))

            Response(OK)
                .header("content-type", "application/json")
                .body(userRes)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

    fun newUser(req: Request): Response {
        println("newUser")
        //vamos obter o nome e o email atraves do body
        val userReq = Json.decodeFromString<UserRequest>(req.bodyString())
        println("userReq $userReq")
        return try {
            val newUser = userService.newUser(userReq.name,userReq.email, userReq.password)
            println("newUser $newUser")

            val userRes = Json.encodeToString<UserAuthentication>(toUserAuthentication(newUser[1].toInt(), newUser[0]))

            Response(OK)
                .header("Content-Type", "application/json")
                .body(userRes)
        }catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }

    }

    fun authenticateUser(req: Request): Response {
        val email = req.path("email").toString()
        val password = req.path("password").toString()
        return try {
            val user = userService.authenticateUser(email, password)
            val userRes = Json.encodeToString(UserAuthentication(user.uid, user.token))

            Response(OK)
                .header("Content-Type", "application/json")
                .body(userRes)
        } catch (e: ServiceException) {
            Response(Status.fromCode(e.status) ?: Status.INTERNAL_SERVER_ERROR)
                .header("content-type", "application/json")
                .body(Json.encodeToString(e.toErrorMessage()))
        }
    }

}