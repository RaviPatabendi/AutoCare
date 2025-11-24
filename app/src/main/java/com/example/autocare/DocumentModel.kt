data class DocumentModel(
    val id: String = "",        // Firestore doc id
    val title: String = "",
    val fileUrl: String = "",
    val uploadedDate: Long = 0L
)
