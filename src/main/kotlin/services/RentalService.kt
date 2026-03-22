import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IRentalData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.Rental

class RentalService(
    private val rentalData: IRentalData,
    private val userData: IUserData,
    private val clubData: IClubData,
    private val courtsData: ICourtsData,
) {
    fun deleteRental(
        rentalId: Int,
        token: String?,
    ): Int {
        val rental = rentalData.deleteRental(rentalId) ?: throw NotFoundException("Rental Not Found")

        val user = userData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        userData.getUser(user.uid) ?: throw InvalidParameterException("User not Valid")

        return rental
    }

    fun isInvalidDate(dateTime: LocalDateTime): Boolean {
        return try {
            // Tenta construir uma LocalDate válida com ano, mês, dia extraídos do LocalDateTime
            kotlinx.datetime.LocalDate(dateTime.year, dateTime.monthNumber, dateTime.dayOfMonth)
            false // Data válida
        } catch (e: Exception) {
            true // Data inválida, como 30 de fevereiro
        }
    }

    fun updateRental(
        rentalId: Int,
        date: LocalDateTime?,
        duration: Int?,
        token: String?,
    ): Rental {
        val user = userData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        userData.getUser(user.uid) ?: throw InvalidParameterException("User not Valid")

        if (duration != null && (duration < 1 || duration > 5)) throw InvalidParameterException("Invalid Duration")

        // Encontra o índice do aluguel com o rentalId na lista

        val rentals = rentalData.getAllRentals()
        println("entrou")
        val indice = rentals.indexOfFirst { it.id == rentalId }
        println("indice $indice")

        // Se o aluguer foi encontrado
        if (indice != -1) {
            if (user.uid != rentals[indice].user) throw InvalidParameterException("You are not the owner of that rental")

            val rental = rentals[indice]

            val dateUpdate = date ?: rentals[indice].date

            if (isInvalidDate(dateUpdate)) throw InvalidParameterException("Invalid date")

            val durationUpdate = duration ?: rentals[indice].duration

            println("dateUpdate $dateUpdate")
            println("durationUpdate $durationUpdate")

            val finalDate =
                LocalDateTime(
                    dateUpdate.year,
                    dateUpdate.monthNumber,
                    dateUpdate.dayOfMonth,
                    dateUpdate.hour + durationUpdate,
                    dateUpdate.minute,
                )

            if (rentals.find {
                    it.id != rentalId && ( // verifica se n é o proprio que se esta a dar update

                        (
                            it.cid == rental.cid && it.crid == rental.crid &&
                                it.date <= dateUpdate && dateUpdate <=
                                LocalDateTime(
                                    it.date.year,
                                    it.date.monthNumber,
                                    it.date.dayOfMonth,
                                    it.date.hour + it.duration,
                                    it.date.minute,
                                )
                        ) || // verifica se a nova rental começa dentro do periodo de uma rental it existente
                            (
                                it.cid == rental.cid && it.crid == rental.crid &&
                                    it.date >= dateUpdate && it.date <= finalDate
                            ) ||
                            // verifica se uma nova rental começa fora de um periodo de qq rental existente mas com o new duration acaba por entrar dentro do periodo de uma já existente
                            (
                                it.cid == rental.cid && it.crid == rental.crid &&
                                    it.date >= dateUpdate && finalDate >=
                                    LocalDateTime(
                                        it.date.year,
                                        it.date.monthNumber,
                                        it.date.dayOfMonth,
                                        it.date.hour + it.duration,
                                        it.date.minute,
                                    )
                            )
                    ) // verificar se uma nova rental excede totalmente uma qq rental existente, começa antes e acaba depois
                } != null
            ) {
                throw AlreadyExistsException("Court Already reserved")
            }

            val rentalUpdated = Rental(rental.id, rental.user, rental.cid, rental.crid, dateUpdate, durationUpdate)

            rentalData.updateRental(rentalUpdated, indice)

            return rentalUpdated
        }
        throw NotFoundException("Rental Not Found")
    }

    fun getRental(rentalId: Int): Rental {
        val rental = rentalData.getRental(rentalId) ?: throw NotFoundException("Rental Not Found")
        return rental
    }

    fun newRental(
        cid: Int,
        crid: Int,
        date: LocalDateTime,
        duration: Int,
        token: String?,
    ): Int {
        // validações

        val user = userData.validateToken(token) ?: throw TokenNotValidException("Token Not Valid")

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        val allRentals = rentalData.getAllRentals()

        val finalDate = LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, date.hour + duration, date.minute)

        if (isInvalidDate(finalDate)) throw InvalidParameterException("Invalid date")

        // apenas verifica se já existe alguma rental para um dado campo de um certo clube áquela hora, sem interessar o user
        // e a duration
        if (allRentals.find {
                (
                    it.cid == cid && it.crid == crid &&
                        it.date <= date && date <=
                        LocalDateTime(
                            it.date.year,
                            it.date.monthNumber,
                            it.date.dayOfMonth,
                            it.date.hour + it.duration,
                            it.date.minute,
                        )
                ) ||
                    (
                        it.cid == cid && it.crid == crid &&
                            it.date >= date && it.date <= finalDate
                    ) ||
                    (
                        it.cid == cid && it.crid == crid &&
                            it.date >= date && finalDate >=
                            LocalDateTime(
                                it.date.year,
                                it.date.monthNumber,
                                it.date.dayOfMonth,
                                it.date.hour + it.duration,
                                it.date.minute,
                            )
                    )
            } != null
        ) {
            throw AlreadyExistsException("Court Already reserved")
        }

        println("allRentalsallRentalsallRentals $allRentals")

        val newid = allRentals.last().id + 1

        val rental = Rental(newid, user.uid, cid, crid, date, duration)

        rentalData.newRental(rental)
        return newid
    }

    fun getListOfRentalsByUser(
        userId: Int,
        skip: Int,
        limit: Int,
    ): List<Rental> {
        userData.getUser(userId) ?: throw InvalidParameterException("User not Valid")

        return rentalData.getListOfRentalsByUser(userId, skip, limit)
    }

    fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: LocalDate,
    ): List<Int> {
        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalData.getAvailableHours(cid, crid, date)
    }

    fun getRentalsByDate(
        cid: Int,
        crid: Int,
        date: LocalDate?,
        skip: Int,
        limit: Int,
    ): List<Rental> { // perguntar ao professor a questão do uri

        courtsData.getInfoOfACourt(crid) ?: throw InvalidParameterException("Court not Valid")

        clubData.getClub(cid) ?: throw InvalidParameterException("Club not Valid")

        return rentalData.getRentalsByDate(cid, crid, date, skip, limit)
    }
}
