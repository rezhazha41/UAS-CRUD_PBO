package com.app.library

import Item
import ItemRepository
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.stage.Stage
import javafx.util.StringConverter
import java.time.LocalDate

class BorrowingDialogController {

    @FXML private lateinit var cmbBooks: ComboBox<Item>
    @FXML private lateinit var txtBorrowerName: TextField
    @FXML private lateinit var txtContact: TextField
    @FXML private lateinit var dpBorrowDate: DatePicker
    @FXML private lateinit var dpDueDate: DatePicker
    @FXML private lateinit var txtNotes: TextArea
    @FXML private lateinit var btnSave: Button
    @FXML private lateinit var btnCancel: Button

    private val itemRepository = ItemRepository()
    private val borrowingRepository = BorrowingRepository()
    private var onSaveListener: (() -> Unit)? = null

    @FXML
    fun initialize() {
        setupBookCombo()
        setupButtons()
        
        // Defaults
        dpBorrowDate.value = LocalDate.now()
        dpDueDate.value = LocalDate.now().plusWeeks(1) // Default 1 week loan
    }

    private fun setupBookCombo() {
        // Only load available books (quantity > 0)
        Thread {
            try {
                // We need a method in ItemRepository to get available items, or filter getAllItems
                // For now, let's filter client-side
                val allItems = itemRepository.getAllItems()
                val availableItems = allItems.filter { it.quantity > 0 && it.status != "Rusak" && it.status != "Perbaikan" }
                
                javafx.application.Platform.runLater {
                    cmbBooks.items = FXCollections.observableArrayList(availableItems)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()

        // Display Item Title in ComboBox
        cmbBooks.converter = object : StringConverter<Item>() {
            override fun toString(item: Item?): String {
                return item?.let { "${it.title} (Sisa: ${it.quantity})" } ?: ""
            }

            override fun fromString(string: String?): Item? {
                return cmbBooks.items.find { it.title == string }
            }
        }
    }

    private fun setupButtons() {
        btnCancel.setOnAction {
            (btnCancel.scene.window as Stage).close()
        }

        btnSave.setOnAction {
            handleSave()
        }
    }

    private fun handleSave() {
        if (validateInput()) {
            val selectedItem = cmbBooks.value
            val borrowing = Borrowing(
                itemId = selectedItem.id,
                borrowerName = txtBorrowerName.text,
                borrowerContact = txtContact.text,
                borrowDate = dpBorrowDate.value,
                dueDate = dpDueDate.value,
                status = "Dipinjam",
                notes = txtNotes.text
            )

            Thread {
                val success = borrowingRepository.borrowBook(borrowing)
                javafx.application.Platform.runLater {
                    if (success) {
                        onSaveListener?.invoke()
                        (btnSave.scene.window as Stage).close()
                    } else {
                        val alert = Alert(Alert.AlertType.ERROR)
                        alert.title = "Error"
                        alert.headerText = "Gagal Menyimpan"
                        alert.contentText = "Terjadi kesalahan saat menyimpan data peminjaman."
                        alert.showAndWait()
                    }
                }
            }.start()
        }
    }

    private fun validateInput(): Boolean {
        var errorMessage = ""

        if (cmbBooks.value == null) errorMessage += "Pilih buku terlebih dahulu!\n"
        if (txtBorrowerName.text.isEmpty()) errorMessage += "Nama peminjam harus diisi!\n"
        if (dpBorrowDate.value == null) errorMessage += "Tanggal pinjam harus diisi!\n"
        if (dpDueDate.value == null) errorMessage += "Tanggal kembali harus diisi!\n"

        if (errorMessage.isNotEmpty()) {
            val alert = Alert(Alert.AlertType.WARNING)
            alert.title = "Peringatan"
            alert.headerText = "Data Tidak Lengkap"
            alert.contentText = errorMessage
            alert.showAndWait()
            return false
        }
        return true
    }

    fun setOnSaveListener(listener: () -> Unit) {
        this.onSaveListener = listener
    }
}
