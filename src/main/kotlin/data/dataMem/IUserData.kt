package pt.isel.ls.data.dataMem

import pt.isel.ls.webApi.model.User

interface IUserData {
    fun getUser(userId: Int): User?

    fun newUser(
        user: User,
        password: String,
    )

    fun validateToken(token: String?): User?

    fun getAllUsers(): MutableList<User>

    fun authenticateUser(
        name: String,
        password: String,
    ): User?
}
