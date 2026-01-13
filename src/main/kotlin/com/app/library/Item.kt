import java.time.LocalDate

data class Item(
    val id: Int = 0,
    var title: String = "",
    var author: String = "",
    var categoryId: Int = 0,
    var categoryName: String = "",
    var isbn: String = "",
    var quantity: Int = 0,
    var location: String = "",
    var status: String = "Available",
    var purchaseDate: LocalDate? = null,
    var price: Double = 0.0
)

data class Category(
    val id: Int = 0,
    val name: String = "",
    val description: String = ""
)
