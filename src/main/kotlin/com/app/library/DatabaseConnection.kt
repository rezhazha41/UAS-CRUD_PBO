import java.sql.Connection
import java.sql.DriverManager

object DatabaseConnection {
    private const val URL = "jdbc:postgresql://localhost:5432/library_inventory"
    private const val USER = "postgres"
    private const val PASSWORD = "123"

    fun getConnection(): Connection {
        return DriverManager.getConnection(URL, USER, PASSWORD)
    }
}
