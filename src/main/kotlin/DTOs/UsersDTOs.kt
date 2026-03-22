import kotlinx.serialization.Serializable
import pt.isel.ls.webApi.model.User

@Serializable
data class UserRequest(val name: String, val email: String, val password: String)// Apenas os dados que vêm no b


@Serializable
data class UserResponse(val uid: Int, val name: String, val email: String, val token: String) //getUser

@Serializable
data class UserAuthentication ( val uid: Int, val token: String) //newUser



//função associada ao UserResponse
fun toUserResponse(uid:Int, name: String, email: String, token: String) = UserResponse(
    uid, name, email, token
)


//função associada ao UserAuthentication
fun toUserAuthentication( uid: Int, token: String) = UserAuthentication(
    uid, token
)