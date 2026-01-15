import com.app.library.DatabaseConnection
import java.sql.Date

class ItemRepository {

    fun getAllItems(): List<Item> {
        val items = mutableListOf<Item>()
        val connection = DatabaseConnection.getConnection()
        val sql = """
            SELECT i.id, i.title, i.author, i.category_id, c.name as category_name,
                   i.isbn, i.quantity, i.location, i.status, i.purchase_date, i.price
            FROM items i
            JOIN categories c ON i.category_id = c.id
            ORDER BY i.title ASC
        """.trimIndent()

        connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery(sql).use { rs ->
                    while (rs.next()) {
                        items.add(
                            Item(
                                id = rs.getInt("id"),
                                title = rs.getString("title"),
                                author = rs.getString("author") ?: "",
                                categoryId = rs.getInt("category_id"),
                                categoryName = rs.getString("category_name"),
                                isbn = rs.getString("isbn") ?: "",
                                quantity = rs.getInt("quantity"),
                                location = rs.getString("location") ?: "",
                                status = rs.getString("status"),
                                purchaseDate = rs.getDate("purchase_date")?.toLocalDate(),
                                price = rs.getDouble("price")
                            )
                        )
                    }
                }
            }
        }
        return items
    }

    fun addItem(item: Item): Boolean {
        val connection = DatabaseConnection.getConnection()
        val sql = """
            INSERT INTO items (title, author, category_id, isbn, quantity, location, status, purchase_date, price)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """.trimIndent()

        return try {
            connection.use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setString(1, item.title)
                    pstmt.setString(2, item.author)
                    pstmt.setInt(3, item.categoryId)
                    pstmt.setString(4, item.isbn)
                    pstmt.setInt(5, item.quantity)
                    pstmt.setString(6, item.location)
                    pstmt.setString(7, item.status)
                    pstmt.setDate(8, item.purchaseDate?.let { Date.valueOf(it) })
                    pstmt.setDouble(9, item.price)
                    pstmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun updateItem(item: Item): Boolean {
        val connection = DatabaseConnection.getConnection()
        val sql = """
            UPDATE items 
            SET title = ?, author = ?, category_id = ?, isbn = ?, quantity = ?, 
                location = ?, status = ?, purchase_date = ?, price = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
        """.trimIndent()

        return try {
            connection.use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setString(1, item.title)
                    pstmt.setString(2, item.author)
                    pstmt.setInt(3, item.categoryId)
                    pstmt.setString(4, item.isbn)
                    pstmt.setInt(5, item.quantity)
                    pstmt.setString(6, item.location)
                    pstmt.setString(7, item.status)
                    pstmt.setDate(8, item.purchaseDate?.let { Date.valueOf(it) })
                    pstmt.setDouble(9, item.price)
                    pstmt.setInt(10, item.id)
                    pstmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun deleteItem(itemId: Int): Boolean {
        val connection = DatabaseConnection.getConnection()
        val sql = "DELETE FROM items WHERE id = ?"

        return try {
            connection.use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, itemId)
                    pstmt.executeUpdate() > 0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun searchItems(query: String): List<Item> {
        val items = mutableListOf<Item>()
        val connection = DatabaseConnection.getConnection()
        val sql = """
            SELECT i.id, i.title, i.author, i.category_id, c.name as category_name,
                   i.isbn, i.quantity, i.location, i.status, i.purchase_date, i.price
            FROM items i
            JOIN categories c ON i.category_id = c.id
            WHERE LOWER(i.title) LIKE ? OR LOWER(i.author) LIKE ? OR LOWER(i.isbn) LIKE ?
            ORDER BY i.title ASC
        """.trimIndent()

        connection.use { conn ->
            conn.prepareStatement(sql).use { pstmt ->
                val searchTerm = "%${query.lowercase()}%"
                pstmt.setString(1, searchTerm)
                pstmt.setString(2, searchTerm)
                pstmt.setString(3, searchTerm)
                pstmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        items.add(
                            Item(
                                id = rs.getInt("id"),
                                title = rs.getString("title"),
                                author = rs.getString("author") ?: "",
                                categoryId = rs.getInt("category_id"),
                                categoryName = rs.getString("category_name"),
                                isbn = rs.getString("isbn") ?: "",
                                quantity = rs.getInt("quantity"),
                                location = rs.getString("location") ?: "",
                                status = rs.getString("status"),
                                purchaseDate = rs.getDate("purchase_date")?.toLocalDate(),
                                price = rs.getDouble("price")
                            )
                        )
                    }
                }
            }
        }
        return items
    }

    fun getCategories(): List<Category> {
        val categories = mutableListOf<Category>()
        val connection = DatabaseConnection.getConnection()
        val sql = "SELECT id, name, description FROM categories ORDER BY name"

        connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery(sql).use { rs ->
                    while (rs.next()) {
                        categories.add(
                            Category(
                                id = rs.getInt("id"),
                                name = rs.getString("name"),
                                description = rs.getString("description") ?: ""
                            )
                        )
                    }
                }
            }
        }
        return categories
    }
}
