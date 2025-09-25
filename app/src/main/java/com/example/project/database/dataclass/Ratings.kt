package com.example.project.database.dataclass

data class Ratings(
    val rating_id: String = "",
    val seller_id: Long = 0,  // Diubah dari String ke Long
    val buyer_id: Long = 0,    // Diubah dari String ke Long
    val item_id: String = "",
    val transaction_id: String = "",
    val rating: Double = 0.0,
    val review: String = "",
    val date: String = ""
) {
    // Helper properties untuk kompatibilitas jika diperlukan
    val sellerIdString: String get() = seller_id.toString()
    val buyerIdString: String get() = buyer_id.toString()
}