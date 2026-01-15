package com.app.library

import java.sql.Date
import java.sql.ResultSet
import java.time.LocalDate

class BorrowingRepository {

    fun borrowBook(borrowing: Borrowing): Boolean {
        val insertSql = """
            INSERT INTO borrowings (item_id, borrower_name, borrower_contact, borrow_date, due_date, status, notes)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """
        val updateItemSql = "UPDATE items SET quantity = quantity - 1 WHERE id = ?"
        val updateStatusSql = "UPDATE items SET status = 'Dipinjam' WHERE id = ? AND quantity = 0"

        DatabaseConnection.connect().use { conn ->
            conn.autoCommit = false
            try {
                // 1. Insert Borrowing Record
                conn.prepareStatement(insertSql).use { pstmt ->
                    pstmt.setInt(1, borrowing.itemId)
                    pstmt.setString(2, borrowing.borrowerName)
                    pstmt.setString(3, borrowing.borrowerContact)
                    pstmt.setDate(4, Date.valueOf(borrowing.borrowDate))
                    pstmt.setDate(5, Date.valueOf(borrowing.dueDate))
                    pstmt.setString(6, borrowing.status)
                    pstmt.setString(7, borrowing.notes)
                    pstmt.executeUpdate()
                }

                // 2. Decrease Item Quantity
                conn.prepareStatement(updateItemSql).use { pstmt ->
                    pstmt.setInt(1, borrowing.itemId)
                    pstmt.executeUpdate()
                }

                // 3. Update Item Status if Quantity is 0
                conn.prepareStatement(updateStatusSql).use { pstmt ->
                    pstmt.setInt(1, borrowing.itemId)
                    pstmt.executeUpdate()
                }

                conn.commit()
                return true
            } catch (e: Exception) {
                conn.rollback()
                e.printStackTrace()
                return false
            }
        }
    }

    fun returnBook(borrowingId: Int, itemId: Int): Boolean {
        val updateBorrowingSql = "UPDATE borrowings SET return_date = ?, status = 'Dikembalikan' WHERE id = ?"
        val updateItemSql = "UPDATE items SET quantity = quantity + 1, status = 'Tersedia' WHERE id = ?"

        DatabaseConnection.connect().use { conn ->
            conn.autoCommit = false
            try {
                // 1. Update Borrowing Record
                conn.prepareStatement(updateBorrowingSql).use { pstmt ->
                    pstmt.setDate(1, Date.valueOf(LocalDate.now()))
                    pstmt.setInt(2, borrowingId)
                    pstmt.executeUpdate()
                }

                // 2. Increase Item Quantity and Reset Status
                conn.prepareStatement(updateItemSql).use { pstmt ->
                    pstmt.setInt(1, itemId)
                    pstmt.executeUpdate()
                }

                conn.commit()
                return true
            } catch (e: Exception) {
                conn.rollback()
                e.printStackTrace()
                return false
            }
        }
    }

    fun getAllBorrowings(): List<Borrowing> {
        val borrowings = mutableListOf<Borrowing>()
        val sql = """
            SELECT b.*, i.title as item_title 
            FROM borrowings b 
            JOIN items i ON b.item_id = i.id 
            ORDER BY b.created_at DESC
        """

        try {
            DatabaseConnection.connect().use { conn ->
                conn.createStatement().use { stmt ->
                    val rs = stmt.executeQuery(sql)
                    while (rs.next()) {
                        borrowings.add(mapResultSetToBorrowing(rs))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return borrowings
    }

    fun getActiveBorrowings(): List<Borrowing> {
        val borrowings = mutableListOf<Borrowing>()
        val sql = """
            SELECT b.*, i.title as item_title 
            FROM borrowings b 
            JOIN items i ON b.item_id = i.id 
            WHERE b.status = 'Dipinjam'
            ORDER BY b.due_date ASC
        """

        try {
            DatabaseConnection.connect().use { conn ->
                conn.createStatement().use { stmt ->
                    val rs = stmt.executeQuery(sql)
                    while (rs.next()) {
                        borrowings.add(mapResultSetToBorrowing(rs))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return borrowings
    }

    fun getActiveBorrowingCount(): Int {
        val sql = "SELECT COUNT(*) FROM borrowings WHERE status = 'Dipinjam'"
        try {
            DatabaseConnection.connect().use { conn ->
                conn.createStatement().use { stmt ->
                    val rs = stmt.executeQuery(sql)
                    if (rs.next()) {
                        return rs.getInt(1)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 0
    }

    private fun mapResultSetToBorrowing(rs: ResultSet): Borrowing {
        return Borrowing(
            id = rs.getInt("id"),
            itemId = rs.getInt("item_id"),
            itemTitle = rs.getString("item_title"),
            borrowerName = rs.getString("borrower_name"),
            borrowerContact = rs.getString("borrower_contact"),
            borrowDate = rs.getDate("borrow_date").toLocalDate(),
            dueDate = rs.getDate("due_date").toLocalDate(),
            returnDate = rs.getDate("return_date")?.toLocalDate(),
            status = rs.getString("status"),
            notes = rs.getString("notes")
        )
    }
}
