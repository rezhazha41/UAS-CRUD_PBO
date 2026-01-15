package com.app.library

import javafx.animation.FadeTransition
import javafx.beans.property.SimpleStringProperty
import javafx.collections.FXCollections
import javafx.collections.ObservableList
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.util.Duration
import java.time.LocalDate

class BorrowingViewController {

    @FXML private lateinit var cmbFilterStatus: ComboBox<String>
    @FXML private lateinit var tblBorrowings: TableView<Borrowing>
    @FXML private lateinit var colId: TableColumn<Borrowing, String>
    @FXML private lateinit var colBook: TableColumn<Borrowing, String>
    @FXML private lateinit var colBorrower: TableColumn<Borrowing, String>
    @FXML private lateinit var colBorrowDate: TableColumn<Borrowing, String>
    @FXML private lateinit var colDueDate: TableColumn<Borrowing, String>
    @FXML private lateinit var colStatus: TableColumn<Borrowing, String>
    @FXML private lateinit var colAction: TableColumn<Borrowing, String>

    private val repository = BorrowingRepository()
    private var borrowingList: ObservableList<Borrowing> = FXCollections.observableArrayList()

    @FXML
    fun initialize() {
        setupTable()
        setupFilters()
        loadBorrowings()
    }

    private fun setupTable() {
        colId.setCellFactory { _ ->
            object : TableCell<Borrowing, String>() {
                override fun updateItem(item: String?, empty: Boolean) {
                    super.updateItem(item, empty)
                    text = if (empty) null else (index + 1).toString()
                }
            }
        }
        colBook.setCellValueFactory { SimpleStringProperty(it.value.itemTitle) }
        colBorrower.setCellValueFactory { SimpleStringProperty(it.value.borrowerName) }
        colBorrowDate.setCellValueFactory { SimpleStringProperty(it.value.borrowDate.toString()) }
        colDueDate.setCellValueFactory { SimpleStringProperty(it.value.dueDate.toString()) }
        colStatus.setCellValueFactory { SimpleStringProperty(it.value.status) }

        // Custom Cell for Status Color
        colStatus.setCellFactory {
            object : TableCell<Borrowing, String>() {
                override fun updateItem(item: String?, empty: Boolean) {
                    super.updateItem(item, empty)
                    text = item
                    if (item == "Dipinjam") {
                        style = "-fx-text-fill: #eab308; -fx-font-weight: bold;" // Yellow
                    } else if (item == "Dikembalikan") {
                        style = "-fx-text-fill: #22c55e; -fx-font-weight: bold;" // Green
                    } else {
                        style = ""
                    }
                }
            }
        }

        // Action Button: Return Book
        colAction.setCellFactory {
            object : TableCell<Borrowing, String>() {
                val btnReturn = Button("Kembalikan").apply {
                    styleClass.add("table-action-btn")
                    style = "-fx-background-color: #22c55e;" // Green button
                    setOnAction {
                        val borrowing = tableView.items[index]
                        handleReturnBook(borrowing)
                    }
                }

                override fun updateItem(item: String?, empty: Boolean) {
                    super.updateItem(item, empty)
                    if (empty) {
                        graphic = null
                    } else {
                        val borrowing = tableView.items[index]
                        if (borrowing.status == "Dipinjam") {
                            graphic = btnReturn
                        } else {
                            graphic = null
                        }
                    }
                }
            }
        }
    }

    private fun setupFilters() {
        cmbFilterStatus.items.addAll("Semua", "Dipinjam", "Dikembalikan")
        cmbFilterStatus.selectionModel.selectFirst()
        cmbFilterStatus.setOnAction { filterBorrowings() }
    }

    private fun loadBorrowings() {
        Thread {
            val items = repository.getAllBorrowings()
            javafx.application.Platform.runLater {
                borrowingList = FXCollections.observableArrayList(items)
                filterBorrowings()
                animateTable()
            }
        }.start()
    }

    private fun filterBorrowings() {
        val statusFilter = cmbFilterStatus.value

        val filtered = borrowingList.filter {
            val statusMatch = statusFilter == "Semua" || it.status == statusFilter
            statusMatch
        }
        tblBorrowings.items = FXCollections.observableArrayList(filtered)
    }

    private fun handleReturnBook(borrowing: Borrowing) {
        val alert = Alert(Alert.AlertType.CONFIRMATION)
        alert.title = "Konfirmasi Pengembalian"
        alert.headerText = "Kembalikan Buku?"
        alert.contentText = "Apakah buku '${borrowing.itemTitle}' sudah dikembalikan oleh ${borrowing.borrowerName}?"

        val result = alert.showAndWait()
        if (result.isPresent && result.get() == ButtonType.OK) {
            Thread {
                val success = repository.returnBook(borrowing.id, borrowing.itemId)
                javafx.application.Platform.runLater {
                    if (success) {
                        loadBorrowings()
                        Alert(Alert.AlertType.INFORMATION, "Buku berhasil dikembalikan.").show()
                    } else {
                        Alert(Alert.AlertType.ERROR, "Gagal memproses pengembalian.").show()
                    }
                }
            }.start()
        }
    }

    @FXML
    fun handleRefresh() {
        loadBorrowings()
    }

    private fun animateTable() {
        val fade = FadeTransition(Duration.millis(500.0), tblBorrowings)
        fade.fromValue = 0.0
        fade.toValue = 1.0
        fade.play()
    }
}
