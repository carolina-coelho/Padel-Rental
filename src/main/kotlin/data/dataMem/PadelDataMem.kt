package pt.isel.ls.data.dataMem

import InvalidParameterException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import pt.isel.ls.webApi.model.Club
import pt.isel.ls.webApi.model.Court
import pt.isel.ls.webApi.model.Rental
import pt.isel.ls.webApi.model.User

val users =
    mutableListOf(
        User(1, "51454620-c5f7-4a03-9661-b8c3a3af5afc", "Carolina", "carolcoelho@gmail.com", "oioi1234"),
        User(2, "282b0bdb-7e1a-469e-a024-c8ef4cdc3a1f", "Renata", "renatacastanheira@gmail.com", "renata12345"),
        User(3, "5e0f835d-da06-4440-91b9-04a9fd0b40fe", "Diogo", "diogoleitao@gmail.com", "diogofeioso"),
    )

val clubs =
    mutableListOf<Club>(
        Club(1, "Macaquinhos", 1),
        Club(2, "ClubeDosBenfiquistas", 2),
        Club(3, "PADDEL_IS_THE_BEST", 3),
        Club(4, "Padel_test", 1),
        Club(5, "Palerma", 1),
        Club(6, "Parvo", 1),
        Club(7, "Pivô", 1),
        Club(8, "Paraquedas", 1),
    )

var courts =
    mutableListOf(
        Court("A24", 1, 1),
        Court("A90", 1, 2),
        Court("ahhh", 2, 3),
        Court("bhhhh", 1, 4),
        Court("A24ahah", 1, 5),
        Court("A9hahaha0", 1, 6),
        Court("lindinhos", 1, 7),
    )

val rentals =
    mutableListOf(
        Rental(1, 1, 1, 1, LocalDateTime(2027, 4, 12, 14, 0), 2),
        Rental(2, 1, 1, 1, LocalDateTime(2027, 3, 12, 14, 0), 2),
        Rental(3, 1, 1, 1, LocalDateTime(2027, 2, 12, 14, 0), 2),
        Rental(4, 1, 1, 1, LocalDateTime(2027, 1, 12, 14, 0), 2),
        Rental(5, 2, 1, 1, LocalDateTime(2026, 1, 13, 14, 0), 2),
        Rental(6, 1, 1, 1, LocalDateTime(2026, 4, 1, 17, 0), 2),
        Rental(7, 1, 1, 1, LocalDateTime(2026, 5, 1, 17, 0), 2),
    )

class PadelDataMem : IUserData, IClubData, ICourtsData, IRentalData {
    override fun getUser(userId: Int): User? = users.find { it.uid == userId }

    override fun newUser(user:User, password: String){
        users.add(user)
    }
    override fun getAllUsers(): MutableList<User> = users // nova versão

    override fun authenticateUser(email: String, password: String): User? {
        val user = users.find { it.email == email }
        if (user == null || user.password != password) {
            return null
        }
        return user
    }

    override fun validateToken(token: String?): User? = users.find { it.token == token }

    override fun getClub(clubId: Int): Club? = clubs.find { it.cid == clubId } // se ñ houver é null

    override fun getAllClubs(
        skip: Int,
        limit: Int,
    ): MutableList<Club> {
        require(skip in 0 until clubs.size) { "Skip not valid" }
        require(limit > 0) { "Limit not valid" }

        val mList = mutableListOf(clubs[skip]) // cria já com o inicial

        for (i in 1 until limit) {
            if (skip + i >= clubs.size) {
                break
            }
            mList.add(clubs[skip + i])
        }
        return mList
    }

    override fun auxiliaryGetAllClubs(): MutableList<Club> = clubs

    override fun newClub(club: Club) {
        clubs.add(club)
    }

    override fun getClubsByName(
        name: String,
        skip: Int,
        limit: Int,
    ): MutableList<Club> {
        val clubsName = clubs.filter { it.name.uppercase().contains(name.uppercase()) }.toMutableList()

        if (skip < 0 || skip !in 0 until clubsName.size) throw InvalidParameterException("Skip not valid")
        if (limit <= 0) throw InvalidParameterException("Limit not valid")

        val mList = mutableListOf(clubsName[skip])

        for (i in 1 until limit) {
            if (skip + i >= clubsName.size) {
                break
            }
            mList.add(clubsName[skip + i])
        }

        return mList
    }

    override fun newCourt(court: Court) {
        courts.add(court)
    }

    override fun getAllCourts(): MutableList<Court> = courts

    override fun getInfoOfACourt(crid: Int): Court? = courts.find { it.crid == crid }

    override fun getTheCourtsInAGivenClub(
        cid: Int,
        skip: Int,
        limit: Int,
    ): List<Court> {
        if (skip < 0 || skip !in 0 until courts.size) throw InvalidParameterException("Skip not valid")
        if (limit <= 0) throw InvalidParameterException("Limit not valid")

        var list = emptyList<Court>() // cria já com o inicial

        for (i in 0 until courts.size) {
            if (list.size == skip + limit) break

            if (courts[i].cid == cid) list = list + courts[i]
        }
        if (list.size < skip) throw InvalidParameterException("Limit not valid")

        println("list $list")

        return list.drop(skip)
    }

    override fun deleteRental(rentalId: Int): Int? {
        val indice = rentals.indexOfFirst { it.id == rentalId } // se ñ houver é null

        if (indice != -1) {
            rentals.removeAt(indice)
            return indice
        }
        return null
    }

    override fun updateRental(
        rental: Rental,
        idx: Int,
    ) {
        rentals[idx].date = rental.date

        rentals[idx].duration = rental.duration

        println("rentals[indice] ${rentals[rental.id]}")
    }

    override fun getRental(rentalId: Int): Rental? = rentals.find { it.id == rentalId } // se ñ houver é null

    override fun newRental(rental: Rental) {
        rentals.add(rental)
    }

    override fun getAllRentals(): List<Rental> = rentals

    override fun getListOfRentalsByUser(
        userId: Int,
        skip: Int,
        limit: Int,
    ): List<Rental> {
        val rentalByUser = rentals.filter { it.user == userId }

        if (skip < 0 || skip !in 0 until rentalByUser.size) throw InvalidParameterException("Skip not valid")
        if (limit <= 0) throw InvalidParameterException("Limit not valid")

        val result = mutableListOf<Rental>()
        var count = 0

        for (rental in rentals) {
            if (rental.user == userId) {
                if (count >= skip && result.size < limit) {
                    result.add(rental)
                }
                count++
                if (result.size == limit) break
            }
        }

        if (count <= skip) return emptyList()

        return result
    }

    override fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: LocalDate,
    ): List<Int> {
        val rentalsFiltered =
            rentals.filter {
                it.cid == cid && it.crid == crid && it.date.dayOfMonth == date.dayOfMonth &&
                    it.date.monthNumber == date.monthNumber && it.date.year == date.year
            }
        val nonAvailableHours =
            rentalsFiltered.flatMap { rental ->
                (rental.date.hour until rental.date.hour + rental.duration).toList()
            }.toSet()
        val allHours = (0..23).toList()
        return allHours.filterNot { it in nonAvailableHours }
    }

    override fun getRentalsByDate(
        cid: Int,
        crid: Int,
        date: LocalDate?,
        skip: Int,
        limit: Int,
    ): List<Rental> {
        val rentalByDate =
            rentals.filter {
                it.date.year == date?.year && it.date.dayOfMonth == date?.dayOfMonth && it.date.monthNumber == date?.monthNumber
            }
        val rentalByCrid = rentals.filter { it.crid == crid }

        if (date == null) {
            if (skip < 0 || skip !in 0 until rentalByCrid.size) throw InvalidParameterException("Skip not valid")
            if (limit <= 0) throw InvalidParameterException("Limit not valid")
        } else {
            if (skip < 0 || skip !in 0..rentalByDate.size) throw InvalidParameterException("Skip not valid")
            if (limit <= 0) throw InvalidParameterException("Limit not valid")
        }

        if (date != null) {
            val result = mutableListOf<Rental>()
            var count = 0

            for (rental in rentals) {
                if (rental.cid == cid &&
                    rental.crid == crid &&
                    rental.date.dayOfMonth == date.dayOfMonth &&
                    rental.date.monthNumber == date.monthNumber &&
                    rental.date.year == date.year
                ) {
                    if (count >= skip && result.size < limit) {
                        result.add(rental)
                    }
                    count++
                    if (result.size == limit) break
                }
            }

            if (count <= skip) return emptyList()

            return result
        } else {
            val result = mutableListOf<Rental>()
            var count = 0

            for (rental in rentals) {
                if (rental.cid == cid && rental.crid == crid) {
                    if (count >= skip && result.size < limit) {
                        result.add(rental)
                    }
                    count++
                    if (result.size == limit) break
                }
            }

            if (count <= skip) return emptyList()

            return result
        }
    }
}
