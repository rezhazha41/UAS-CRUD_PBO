import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.stage.Stage

class DialogItemController {

    @FXML private lateinit var txtTitle: TextField
    @FXML private lateinit var txtAuthor: TextField
    @FXML private lateinit var cmbCategory: ComboBox<String>
    @FXML private lateinit var txtISBN: TextField
    @FXML private lateinit var spnQuantity: Spinner<Int>
    @FXML private lateinit var txtLocation: TextField
    @FXML private lateinit var cmbStatus: ComboBox<String>
    @FXML private lateinit var dpPurchaseDate: DatePicker
    @FXML private lateinit var txtPrice: TextField
    @FXML private lateinit var btnSave: Button
    @FXML private lateinit var btnCancel: Button

    private var currentItem: Item? = null
    private var onSaveListener: ((Item) -> Unit)? = null
    private lateinit var repository: ItemRepository

    @FXML
    fun initialize() {
        repository = ItemRepository()

        spnQuantity.valueFactory = SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 0)

        cmbStatus.items = javafx.collections.FXCollections.observableArrayList(
            "Tersedia", "Dipinjam", "Perbaikan", "Rusak"
        )
        cmbStatus.selectionModel.selectFirst()

        val categories = repository.getCategories()
        cmbCategory.items = javafx.collections.FXCollections.observableArrayList(
            categories.map { it.name }
        )
        if (cmbCategory.items.isNotEmpty()) {
            cmbCategory.selectionModel.selectFirst()
        }

        btnSave.setOnAction { handleSave() }
        btnCancel.setOnAction { handleCancel() }
    }

    fun loadItem(item: Item) {
        currentItem = item
        txtTitle.text = item.title
        txtAuthor.text = item.author
        cmbCategory.value = item.categoryName
        txtISBN.text = item.isbn
        spnQuantity.valueFactory.value = item.quantity
        txtLocation.text = item.location
        cmbStatus.value = item.status
        item.purchaseDate?.let { dpPurchaseDate.value = it }
        txtPrice.text = item.price.toString()
    }

    fun setOnSaveListener(listener: (Item) -> Unit) {
        onSaveListener = listener
    }

    private fun handleSave() {
        if (txtTitle.text.isBlank()) {
            showAlert("Validasi", "Judul tidak boleh kosong", Alert.AlertType.WARNING)
            return
        }

        val categoryId = repository.getCategories().find { it.name == cmbCategory.value }?.id ?: 1

        val item = Item(
            id = currentItem?.id ?: 0,
            title = txtTitle.text,
            author = txtAuthor.text,
            categoryId = categoryId,
            categoryName = cmbCategory.value,
            isbn = txtISBN.text,
            quantity = spnQuantity.value,
            location = txtLocation.text,
            status = cmbStatus.value,
            purchaseDate = dpPurchaseDate.value,
            price = txtPrice.text.toDoubleOrNull() ?: 0.0
        )

        onSaveListener?.invoke(item)
    }

    private fun handleCancel() {
        val stage = btnCancel.scene.window as Stage
        stage.close()
    }

    private fun showAlert(title: String, message: String, type: Alert.AlertType) {
        Alert(type).apply {
            this.title = title
            this.contentText = message
            showAndWait()
        }
    }
}
