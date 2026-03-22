package pt.isel.ls.webApi.model
import MissingParameterException
import kotlinx.serialization.Serializable

@Serializable
data class Club(val cid: Int, val name: String, val owner: Int) {
    init {
        if (name.trim().isEmpty()) throw MissingParameterException("Missing club name")
    }
}
