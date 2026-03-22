package pt.isel.ls.data.postgres

import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
import java.sql.DriverManager

class ConnectionDB { // classe responsável pela conexão á BD
    companion object {
        // tenta obter a URL da BD através da variável de ambiente
        private val dbUrl = System.getenv("JDBC_DATABASE_URL")
            ?: "jdbc:postgresql://dpg-d146lgu3jp1c73db7prg-a.frankfurt-postgres.render.com:5432/db_ls_2425_2_41n_g_6?user=db_ls_2425_2_41n_g_6_user&password=671ekaElBkRbvdhT9I6B0sU68gSTPcqR"

        private val dataSource by lazy {
            // O lazy faz com que a variável seja inicializada apenas na primeira vez que for utilizada
            PGSimpleDataSource().apply {
                // criação e configuração de uma fonte de dados PGSimpleDataSource, para conectar ao PostgresSQL
                setURL(dbUrl)
            }
        }
    }

    // Usa a variável dbUrl corretamente para abrir a conexão
    fun getCon(): Connection = DriverManager.getConnection(dbUrl)
    // Se preferires usar dataSource:
    // fun getCon(): Connection = dataSource.connection
}