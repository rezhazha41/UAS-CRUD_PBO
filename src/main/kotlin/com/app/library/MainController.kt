import javafx.animation.FadeTransition
import javafx.animation.ScaleTransition
import javafx.application.Platform
import javafx.beans.property.SimpleStringProperty
import javafx.collections.FXCollections
import javafx.collections.ObservableList
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.input.KeyCode
import javafx.stage.Stage
import javafx.util.Duration
import java.text.NumberFormat
import javafx.scene.layout.HBox
import java.util.*

class MainController {

    @FXML
    private lateinit var txtSearch: TextField
    @FXML
    private lateinit var tblItems: TableView<Item>
    @FXML
    private lateinit var colId: TableColumn<Item, String>
    @FXML
    private lateinit var colTitle: TableColumn<Item, String>
    @FXML
    private lateinit var colAuthor: TableColumn<Item, String>
    @FXML
    private lateinit var colCategory: TableColumn<Item, String>
    @FXML
    private lateinit var colISBN: TableColumn<Item, String>
    @FXML
    private lateinit var colQuantity: TableColumn<Item, String>
    @FXML
    private lateinit var colLocation: TableColumn<Item, String>
    @FXML
    private lateinit var colStatus: TableColumn<Item, String>
    @FXML
    private lateinit var colPrice: TableColumn<Item, String>
    @FXML
    private lateinit var colActions: TableColumn<Item, String>

    @FXML
    private lateinit var cmbCategory: ComboBox<String>
    @FXML
    private lateinit var cmbStatus: ComboBox<String>

    @FXML
    private lateinit var lblTotalItems: Label
    @FXML
    private lateinit var lblTotalQty: Label
    @FXML
    private lateinit var lblTotalValue: Label

    @FXML
    private lateinit var lblDetailTitle: Label
    @FXML
    private lateinit var lblDetailAuthor: Label
    @FXML
    private lateinit var lblDetailQty: Label
    @FXML
    private lateinit var lblDetailLocation: Label

    @FXML
    private lateinit var btnAddItem: Button

    private lateinit var repository: ItemRepository
    private var itemList: ObservableList<Item> = FXCollections.observableArrayList()
    private var selectedItem: Item? = null

    @FXML
    fun initialize() {
        repository = ItemRepository()

        colId.setCellFactory { _ ->
            object : TableCell<Item, String>() {
                override fun updateItem(item: String?, empty: Boolean) {
                    super.updateItem(item, empty)
                    if (empty) {
                        text = null
                    } else {
                        text = (index + 1).toString()
                    }
                }
            }
        }
        colTitle.setCellValueFactory { SimpleStringProperty(it.value.title) }
        colAuthor.setCellValueFactory { SimpleStringProperty(it.value.author) }
        colCategory.setCellValueFactory { SimpleStringProperty(it.value.categoryName) }
        colISBN.setCellValueFactory { SimpleStringProperty(it.value.isbn) }
        colQuantity.setCellValueFactory { SimpleStringProperty(it.value.quantity.toString()) }
        colLocation.setCellValueFactory { SimpleStringProperty(it.value.location) }
        colStatus.setCellValueFactory { SimpleStringProperty(it.value.status) }
        colPrice.setCellValueFactory { SimpleStringProperty(String.format("Rp %.0f", it.value.price)) }

        colActions.setCellFactory {
            object : TableCell<Item, String>() {
                private val btnEdit = Button("Ubah").apply {
                    styleClass.add("table-action-btn")
                    onAction = javafx.event.EventHandler { handleEditItem() }
                }
                private val btnDelete = Button("Hapus").apply {
                    styleClass.add("table-delete-btn")
                    onAction = javafx.event.EventHandler { handleDeleteItem() }
                }

                override fun updateItem(item: String?, empty: Boolean) {
                    super.updateItem(item, empty)
                    if (empty) {
                        graphic = null
                    } else {
                        val hbox = HBox(4.0, btnEdit, btnDelete)
                        hbox.styleClass.add("table-action-box")
                        graphic = hbox
                    }
                }
            }
        }

        cmbStatus.items = FXCollections.observableArrayList(
            "Semua", "Tersedia", "Dipinjam", "Perbaikan", "Rusak"
        )
        cmbStatus.selectionModel.selectFirst()

        loadItems()
        loadCategories()

        tblItems.selectionModel.selectedItemProperty().addListener { _, _, newValue ->
            if (newValue != null) {
                selectedItem = newValue
                updateDetailPanel(newValue)
                animateDetailPanel()
            }
        }

        txtSearch.setOnKeyPressed {
            if (it.code == KeyCode.ENTER) {
                handleSearch()
            }
        }
    }

    private fun loadItems() {
        Thread {
            try {
                val items = repository.getAllItems()
                Platform.runLater {
                    itemList = FXCollections.observableArrayList(items)
                    tblItems.items = itemList
                    updateStatistics()
                    animateTableView()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                showAlert("Kesalahan", "Gagal memuat item: ${e.message}", Alert.AlertType.ERROR)
            }
        }.start()
    }

    private fun loadCategories() {
        Thread {
            try {
                val categories = repository.getCategories()
                val categoryNames = mutableListOf("Semua")
                categoryNames.addAll(categories.map { it.name })
                Platform.runLater {
                    cmbCategory.items = FXCollections.observableArrayList(categoryNames)
                    cmbCategory.selectionModel.selectFirst()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    @FXML
    fun handleSearch() {
        val query = txtSearch.text.trim()
        if (query.isEmpty()) {
            loadItems()
        } else {
            Thread {
                try {
                    val items = repository.searchItems(query)
                    Platform.runLater {
                        itemList = FXCollections.observableArrayList(items)
                        tblItems.items = itemList
                        updateStatistics()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.start()
        }
    }

    @FXML
    fun handleFilterCategory() {
        loadItems()
    }

    @FXML
    fun handleFilterStatus() {
        loadItems()
    }

    @FXML
    fun handleRefresh() {
        txtSearch.clear()
        cmbCategory.selectionModel.selectFirst()
        cmbStatus.selectionModel.selectFirst()
        loadItems()
        showAlert("Info", "Data berhasil diperbarui", Alert.AlertType.INFORMATION)
    }

    @FXML
    fun handleAddItem() {
        val stage = Stage()
        val loader = FXMLLoader(javaClass.getResource("com/app/library/dialog-item.fxml"))
        val scene = Scene(loader.load())
        scene.stylesheets.add(javaClass.getResource("com/app/library/styles.css").toExternalForm())

        val controller = loader.getController<DialogItemController>()
        controller.setOnSaveListener { newItem ->
            Thread {
                if (repository.addItem(newItem)) {
                    Platform.runLater {
                        showAlert("Berhasil", "Item berhasil ditambahkan", Alert.AlertType.INFORMATION)
                        loadItems()
                        stage.close()
                    }
                } else {
                    showAlert("Kesalahan", "Gagal menambahkan item", Alert.AlertType.ERROR)
                }
            }.start()
        }

        stage.title = "Tambah Item Baru"
        stage.scene = scene
        stage.show()
    }

    @FXML
    fun handleEditItem() {
        val item = selectedItem ?: run {
            showAlert("Peringatan", "Pilih item untuk diubah", Alert.AlertType.WARNING)
            return
        }

        val stage = Stage()
        val loader = FXMLLoader(javaClass.getResource("com/app/library/dialog-item.fxml"))
        val scene = Scene(loader.load())
        scene.stylesheets.add(javaClass.getResource("com/app/library/styles.css").toExternalForm())

        val controller = loader.getController<DialogItemController>()
        controller.loadItem(item)
        controller.setOnSaveListener { updatedItem ->
            Thread {
                if (repository.updateItem(updatedItem)) {
                    Platform.runLater {
                        showAlert("Berhasil", "Item berhasil diperbarui", Alert.AlertType.INFORMATION)
                        loadItems()
                        stage.close()
                    }
                } else {
                    showAlert("Kesalahan", "Gagal memperbarui item", Alert.AlertType.ERROR)
                }
            }.start()
        }

        stage.title = "Ubah Item"
        stage.scene = scene
        stage.show()
    }

    @FXML
    fun handleDeleteItem() {
        val item = selectedItem ?: run {
            showAlert("Peringatan", "Pilih item untuk dihapus", Alert.AlertType.WARNING)
            return
        }

        val alert = Alert(Alert.AlertType.CONFIRMATION)
        alert.title = "Konfirmasi Hapus"
        alert.headerText = "Hapus Item?"
        alert.contentText = "Apakah anda yakin ingin menghapus \"${item.title}\"?"
        alert.showAndWait().ifPresent { result ->
            if (result == ButtonType.OK) {
                Thread {
                    if (repository.deleteItem(item.id)) {
                        Platform.runLater {
                            showAlert("Berhasil", "Item berhasil dihapus", Alert.AlertType.INFORMATION)
                            loadItems()
                        }
                    } else {
                        showAlert("Kesalahan", "Gagal menghapus item", Alert.AlertType.ERROR)
                    }
                }.start()
            }
        }
    }

    private fun updateDetailPanel(item: Item) {
        lblDetailTitle.text = item.title
        lblDetailAuthor.text = item.author
        lblDetailQty.text = "${item.quantity} eksemplar"
        lblDetailLocation.text = item.location
    }

    private fun updateStatistics() {
        val totalItems = itemList.size
        val totalQty = itemList.sumOf { it.quantity }
        val totalValue = itemList.sumOf { it.quantity * it.price }

        lblTotalItems.text = totalItems.toString()
        lblTotalQty.text = totalQty.toString()

        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        lblTotalValue.text = formatter.format(totalValue)
    }

    private fun animateDetailPanel() {
        val fadeTransition = FadeTransition(Duration.millis(500.0)).apply {
            setFromValue(0.7)
            setToValue(1.0)
        }
        fadeTransition.play()
    }

    private fun animateTableView() {
        val scaleTransition = ScaleTransition(Duration.millis(400.0)).apply {
            node = tblItems
            setFromX(0.95)
            setFromY(0.95)
            setToX(1.0)
            setToY(1.0)
        }
        scaleTransition.play()
    }

    @FXML
    fun handleLogout() {
        try {
            val alert = Alert(Alert.AlertType.CONFIRMATION)
            alert.title = "Konfirmasi Keluar"
            alert.headerText = "Keluar Aplikasi"
            alert.contentText = "Apakah anda yakin ingin keluar kembali ke halaman login?"
            
            val result = alert.showAndWait()
            if (result.isPresent && result.get() == ButtonType.OK) {
                val stage = txtSearch.scene.window as Stage
                
                val fxmlLoader = FXMLLoader(javaClass.getResource("com/app/library/login-view.fxml"))
                val root: javafx.scene.Parent = fxmlLoader.load()
                val scene = Scene(root, 820.0, 480.0)
                
                val cssUrl = javaClass.getResource("com/app/library/styles.css")
                if (cssUrl != null) {
                    scene.stylesheets.add(cssUrl.toExternalForm())
                }
                
                stage.scene = scene
                stage.title = "Sistem Perpustakaan - Masuk"
                stage.centerOnScreen()
                stage.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            showAlert("Kesalahan", "Gagal melakukan logout: ${e.message}", Alert.AlertType.ERROR)
        }
    }

    private fun showAlert(title: String, message: String, type: Alert.AlertType) {
        Platform.runLater {  // <-- TAMBAH INI
            Alert(type).apply {
                this.title = title
                this.contentText = message
                showAndWait()
            }
        }
    }
}
