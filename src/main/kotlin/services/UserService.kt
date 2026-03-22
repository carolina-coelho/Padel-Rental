import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.User
import java.util.UUID

class UserService(private val userData: IUserData) {
    fun getUser(userId: Int?): User {
        if (userId == null) throw MissingParameterException("Missing or invalid club ID")

        val user = userData.getUser(userId) ?: throw NotFoundException("User Not Found")

        return user
    }

    fun newUser(name: String, email: String, password: String): List<String> {
        println("services")
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            throw MissingParameterException("Missing or invalid user name or email")
        }
        println("0")
        val users = userData.getAllUsers()
        println("1")
        val searchEmail = users.filter { it.email == email }

        if (searchEmail.isNotEmpty()) throw AlreadyExistsException("User already exists.")
        println("2")
        val token = UUID.randomUUID().toString()
        val user = User(users.last().uid + 1,token, name,email, password)

        userData.newUser(user, password)

        val idAndToken = listOf(token, user.uid.toString())

        return idAndToken
    }

    fun authenticateUser(email: String, password: String): User {
        if (email.isBlank() || password.isBlank()) {
            throw MissingParameterException("Missing or invalid user name or password")
        }

        val userInfo = userData.authenticateUser(email, password) ?: throw NotFoundException("Email or Password incorrect")
        println("userInfo $userInfo")

        return userInfo

    }
}
