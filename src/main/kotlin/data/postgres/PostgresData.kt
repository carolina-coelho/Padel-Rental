package pt.isel.ls.data.postgres

import AlreadyExistsException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import pt.isel.ls.data.dataMem.IClubData
import pt.isel.ls.data.dataMem.ICourtsData
import pt.isel.ls.data.dataMem.IRentalData
import pt.isel.ls.data.dataMem.IUserData
import pt.isel.ls.webApi.model.Club
import pt.isel.ls.webApi.model.Court
import pt.isel.ls.webApi.model.Rental
import pt.isel.ls.webApi.model.User
import java.sql.Connection
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Timestamp
import java.sql.Types
import java.util.UUID

class PostgresData : IUserData, IClubData, ICourtsData, IRentalData {
    private val connection = ConnectionDB()

    private fun <T> dbOperation(fn: (con: Connection) -> T): T {
        val con = connection.getCon() // pedir uma ligação à base de dados
        con.autoCommit = false // desativa o autocommit
        try {
            val result = fn(con)
            con.commit()
            return result
        } catch (ex: SQLException) {
            con.rollback()
            throw ex
        } finally {
            con.autoCommit = true
            con.close()
        }
    }

    override fun getUser(userId: Int): User? =
        // feito
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM users WHERE uid = ?", userId)
            return@dbOperation if (rs.next()) {
                User(
                    rs.getInt("uid"),
                    rs.getString("token"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                )
            } else {
                null
            }
        }

    override fun newUser(user: User,  password: String) {  //nova versão
        dbOperation {
            val rsCheck = executeQuery(it, "SELECT COUNT(*) FROM users WHERE email = ?", user.email)
            rsCheck.next()
            if (rsCheck.getInt(1) > 0) {
                throw AlreadyExistsException("User already exists")
            }


            val token = UUID.randomUUID().toString()
            val rs = executeQuery(
                it,
                "INSERT INTO users (token, name, email, password) VALUES (?, ?, ?, ?) RETURNING uid",
                token,
                user.name,
                user.email,
                password
            )
            rs.next()

        }
    }

    override fun getAllUsers(): MutableList<User> =
        // nova versão
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM users")
            val userList = mutableListOf<User>()
            while (rs.next()) {
                userList.add(
                    User(
                        rs.getInt("uid"),
                        rs.getString("token"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                    ),
                )
            }
            return@dbOperation userList
        }

    override fun authenticateUser(email: String, password: String): User? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM users WHERE email = ? AND password = ?", email, password)
            return@dbOperation if (rs.next()) {
                User(
                    rs.getInt("uid"),
                    rs.getString("token"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password")
                )
            } else {
                null
            }
        }

    override fun validateToken(token: String?): User? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM users WHERE token = ?", token!!)
            return@dbOperation if (rs.next()) {
                User(
                    rs.getInt("uid"),
                    rs.getString("token"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("password"),
                )
            } else {
                null
            }
        }

    override fun getClub(clubId: Int): Club? =
        // feito
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM clubs WHERE cid = ?", clubId)
            return@dbOperation if (rs.next()) {
                Club(
                    rs.getInt("cid"),
                    rs.getString("name"),
                    rs.getInt("owner"),
                )
            } else {
                null
            }
        }

    override fun getAllClubs(
        skip: Int,
        limit: Int,
    ): MutableList<Club> =
        // feito
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM clubs OFFSET ? LIMIT ?", skip, limit)
            val list = mutableListOf<Club>()
            while (rs.next()) {
                list.add(
                    Club(
                        rs.getInt("cid"),
                        rs.getString("name"),
                        rs.getInt("owner"),
                    ),
                )
            }
            list
        }

    override fun auxiliaryGetAllClubs(): MutableList<Club> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM clubs")
            val clubsList = mutableListOf<Club>()
            while (rs.next()) {
                clubsList.add(
                    Club(
                        rs.getInt("cid"),
                        rs.getString("name"),
                        rs.getInt("owner"),
                    ),
                )
            }
            return@dbOperation clubsList
        }

    override fun newClub(club: Club) {
        dbOperation {
            val rs =
                executeQuery(
                    it,
                    "INSERT INTO clubs ( name, owner) VALUES ( ?, ?) RETURNING cid",
                    club.name,
                    club.owner,
                )
            rs.next()
        }
    }

    override fun getClubsByName(
        name: String,
        skip: Int,
        limit: Int,
    ): MutableList<Club> =
        dbOperation {
            val rs = executeQuery(it, "Select * from clubs where name ILIKE '%$name%' OFFSET ? LIMIT ?", skip, limit)
            val list = mutableListOf<Club>()
            while (rs.next()) {
                list.add(
                    Club(
                        rs.getInt("cid"),
                        rs.getString("name"),
                        rs.getInt("owner"),
                    ),
                )
            }
            list
        }

    override fun newCourt(court: Court) {
        dbOperation {
            val rs =
                executeQuery(
                    it,
                    "INSERT INTO courts ( name, cid) VALUES ( ?, ?) RETURNING crid",
                    court.name,
                    court.cid,
                )
            rs.next()
        }
    }

    override fun getAllCourts(): MutableList<Court> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM courts")
            val courtsList = mutableListOf<Court>()
            while (rs.next()) {
                courtsList.add(
                    Court(
                        rs.getString("name"),
                        rs.getInt("cid"),
                        rs.getInt("crid"),
                    ),
                )
            }
            return@dbOperation courtsList
        }

    override fun getInfoOfACourt(crid: Int): Court? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM courts WHERE crid = ?", crid)
            if (rs.next()) {
                Court(
                    rs.getString("name"),
                    rs.getInt("cid"),
                    rs.getInt("crid"),
                )
            } else {
                null
            }
        }

    override fun getTheCourtsInAGivenClub(
        cid: Int,
        skip: Int,
        limit: Int,
    ): List<Court> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM courts WHERE cid = ? OFFSET ? LIMIT ?", cid, skip, limit)
            val list = mutableListOf<Court>()
            while (rs.next()) {
                list.add(
                    Court(
                        rs.getString("name"),
                        rs.getInt("cid"),
                        rs.getInt("crid"),
                    ),
                )
            }
            list
        }

    override fun getRental(rentalId: Int): Rental? =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM rentals WHERE rid = ?", rentalId)
            if (rs.next()) {
                val rawDate = rs.getString("date").replace(" ", "T")
                val date = LocalDateTime.parse(rawDate)

                Rental(
                    rs.getInt("rid"),
                    rs.getInt("uid"),
                    rs.getInt("cid"),
                    rs.getInt("crid"),
                    date,
                    rs.getInt("duration"),
                )
            } else {
                null
            }
        }

    override fun deleteRental(rentalId: Int): Int? =
        dbOperation {
            // Realiza a operação de DELETE na tabela 'rentals' onde 'rid' é igual ao rentalId
            val rs = executeQuery(it, "DELETE FROM rentals WHERE rid = ? RETURNING rid", rentalId)

            // Verifica se a exclusão foi bem-sucedida
            return@dbOperation if (rs.next()) {
                // Retorna o ID do aluguel excluído (rid)
                rs.getInt("rid")
            } else {
                // Retorna null caso o aluguel não seja encontrado
                null
            }
        }

    override fun updateRental(
        rental: Rental,
        idx: Int,
    ) {
        dbOperation {
            val query = """
            UPDATE rentals 
            SET date = ?, duration = ? 
            WHERE rid = ?
        """

            val stm = it.prepareStatement(query)

            println(
                "rental.date.toString()rental.date.toString()rental.date.toString() ${rental.date.toString().replace("T", " ") + ":00"}",
            )

            val rentalDate = rental.date.toString().replace("T", " ") + ":00"

            val timestamp = Timestamp.valueOf(rentalDate)

            // Define os parâmetros para a query
            stm.setObject(1, timestamp, Types.TIMESTAMP)
            stm.setInt(2, rental.duration)
            stm.setInt(3, rental.id)

            val rowsAffected = stm.executeUpdate()

            if (rowsAffected > 0) {
                println("Rental updated: $rental")
            } else {
                println("No rental found with id ${rental.id}")
            }
        }
    }

    override fun getAllRentals(): List<Rental> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM rentals")
            val rentalsList = mutableListOf<Rental>()
            while (rs.next()) {
                val rawDate = rs.getString("date").replace(" ", "T")
                val date = LocalDateTime.parse(rawDate)
                rentalsList.add(
                    Rental(
                        rs.getInt("rid"),
                        rs.getInt("uid"),
                        rs.getInt("cid"),
                        rs.getInt("crid"),
                        date,
                        rs.getInt("duration"),
                    ),
                )
            }
            return@dbOperation rentalsList
        }

    override fun newRental(rental: Rental) {
        dbOperation {
            val query = """
            INSERT INTO rentals (uid, cid, crid, date, duration) 
            VALUES (?, ?, ?, ?, ?) 
            RETURNING rid
        """

            // Prepara a statement com a query
            val stm = it.prepareStatement(query)

            // Set dos parâmetros
            stm.setInt(1, rental.user) // Definir o primeiro parâmetro (uid)
            stm.setInt(2, rental.cid) // Definir o segundo parâmetro (cid)
            stm.setInt(3, rental.crid) // Definir o terceiro parâmetro (crid)
            stm.setObject(4, rental.date.toJavaLocalDateTime()) // Definir o quarto parâmetro (date)
            stm.setInt(5, rental.duration) // Definir o quinto parâmetro (duration)

            // Executar a query
            val rs = stm.executeQuery()

            // Verifica o retorno e faz o que for necessário
            if (rs.next()) {
                val rid = rs.getInt("rid")
                println("Rental ID: $rid")
            }
        }
    }

    override fun getListOfRentalsByUser(
        userId: Int,
        skip: Int,
        limit: Int,
    ): List<Rental> =
        dbOperation {
            val rs = executeQuery(it, "SELECT * FROM rentals WHERE uid = ? OFFSET ? LIMIT ?", userId, skip, limit)
            val list = mutableListOf<Rental>()

            while (rs.next()) {
                val rawDate = rs.getString("date").replace(" ", "T")
                val date = LocalDateTime.parse(rawDate)

                list.add(
                    Rental(
                        rs.getInt("rid"),
                        rs.getInt("uid"),
                        rs.getInt("crid"),
                        rs.getInt("cid"),
                        date,
                        rs.getInt("duration"),
                    ),
                )
            }
            list
        }

    override fun getAvailableHours(
        cid: Int,
        crid: Int,
        date: LocalDate,
    ): List<Int> =
        dbOperation {
            val rs =
                executeQuery(
                    it,
                    """
                    SELECT EXTRACT(HOUR FROM date) as hour, duration
                    FROM rentals
                    WHERE crid = ? AND DATE(date) = CAST(? AS DATE)
                    """.trimIndent(),
                    crid,
                    date.toString(),
                )

            val bookedHours = mutableListOf<Int>()
            while (rs.next()) {
                val hour = rs.getInt("hour")
                val duration = rs.getInt("duration")

                for (i in 0 until duration) {
                    bookedHours.add(hour + i)
                }
            }
            println("bookedHours $bookedHours")
            (0..23).filterNot { it in bookedHours }
        }

    override fun getRentalsByDate(
        cid: Int,
        crid: Int,
        date: LocalDate?,
        skip: Int,
        limit: Int,
    ): List<Rental> =
        dbOperation {
            val query =
                if (date != null) {
                    "SELECT * FROM rentals WHERE crid = ? AND DATE(date) = ? OFFSET ? LIMIT ?"
                } else {
                    "SELECT * FROM rentals WHERE crid = ? OFFSET ? LIMIT ?"
                }
            val rs =
                if (date != null) {
                    executeQuery(it, query, crid, date.toString(), skip, limit)
                } else {
                    executeQuery(it, query, crid, skip, limit)
                }

            val list = mutableListOf<Rental>()
            while (rs.next()) {
                val rawDate = rs.getString("date").replace(" ", "T")
                val date = LocalDateTime.parse(rawDate)

                list.add(
                    Rental(
                        rs.getInt("rid"),
                        rs.getInt("uid"),
                        0,
                        rs.getInt("cid"),
                        date,
                        rs.getInt("duration"),
                    ),
                )
            }
            list
        }

    private fun executeQuery(
        con: Connection,
        query: String,
        vararg params: Any,
    ): ResultSet {
        val stmt = con.prepareStatement(query)
        params.forEachIndexed { index, param ->
            when (param) {
                is Int -> stmt.setInt(index + 1, param)
                is String -> stmt.setString(index + 1, param)
            }
        }
        return stmt.executeQuery()
    }
}
