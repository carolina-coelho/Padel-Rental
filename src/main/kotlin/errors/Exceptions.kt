/**
 * Inicialmente criamos apenas uma data class ErrorMessage com o intuito de no services
 * retornar sempre um objeto que teria um Status Code associado a uma mensagem de erro.
 * No entanto com esta solução não era possível mandar exceções, logo adotamos esta implementação
 * com uma sealed class em que nesta vai ter várias sub classes que se adaptam aos problemas que
 * iremos ter ao longo do trabalho.
 * */

import kotlinx.serialization.Serializable
import org.http4k.core.Status

@Serializable
data class ErrorMessage(val status: Int, val name: String, val message: String)

@Serializable
sealed class ServiceException(val status: Int, val name: String, override val message: String) : Exception(message) {
    fun toErrorMessage() = ErrorMessage(status, name, message)
}

class NotFoundException(message: String) : ServiceException(Status.NOT_FOUND.code, "Not Found", message)

class InvalidParameterException(message: String) : ServiceException(Status.BAD_REQUEST.code, "Invalid parameter", message)

class MissingParameterException(message: String) : ServiceException(Status.BAD_REQUEST.code, "Missing parameter", message)

class AlreadyExistsException(message: String) : ServiceException(Status.BAD_REQUEST.code, "Already exists", message)

class TokenNotValidException(message: String) : ServiceException(Status.UNAUTHORIZED.code, "Invalid Token", message)

class UnauthorizedException(message: String) : ServiceException(Status.UNAUTHORIZED.code, "Invalid Token", message)

class InternalServerErrorException(message: String) : ServiceException(Status.INTERNAL_SERVER_ERROR.code, "Internal Server Error", message)
