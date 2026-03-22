package pt.isel.ls

import UserService
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.data.dataMem.PadelDataMem
import pt.isel.ls.data.dataMem.users
import kotlin.test.Test

class UserTest {
    private val usersData = PadelDataMem() as IUserData
    private val userService = UserService(usersData)

    @Test
    fun getUserSuccess() {
        val user = userService.getUser(1)
        assertEquals("Carolina", user.name)
        assertEquals("carolcoelho@gmail.com", user.email)
    }

    @Test
    fun newUserSuccess() {
        val result = userService.newUser("Joana", "joana.exemplo@gmail.com", "123456")
        assertEquals(2, result.size)
        assertTrue(result[0].isNotBlank()) // token
        assertEquals(users.last().uid.toString(), result[1]) // user id
    }
}
