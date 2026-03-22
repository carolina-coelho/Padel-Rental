package pt.isel.ls.webApi.model

import MissingParameterException
import kotlinx.serialization.Serializable

@Serializable
data class Court(val name: String, val cid: Int, val crid: Int) {
    init {
        if (name.trim().isEmpty()) throw MissingParameterException("Name and club identifier are required")
    }
}
