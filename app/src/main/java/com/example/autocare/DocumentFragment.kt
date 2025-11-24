import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.DocumentAdapter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.example.autocare.R



class DocumentFragment : Fragment() {

    private lateinit var adapter: DocumentAdapter
    private val documentList = ArrayList<DocumentModel>()
    private lateinit var db: FirebaseFirestore
    private lateinit var storage: FirebaseStorage

    private val pdfPicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                uploadPdfToFirebase(it)
            } ?: run {
                Toast.makeText(requireContext(), "No file selected", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = FirebaseFirestore.getInstance()
        storage = FirebaseStorage.getInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_documents, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvDocuments)
        val btnUpload = view.findViewById<Button>(R.id.btnUploadDocuments)

        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = DocumentAdapter(documentList,
            onOpen = { openDocument(it) },
            onDelete = { deleteDocument(it) }
        )

        rv.adapter = adapter

        btnUpload.setOnClickListener {
            // Launch file chooser for PDFs
            pdfPicker.launch("application/pdf")
        }

        loadDocumentsFromFirestore()
    }

    // --- Upload file to Firebase Storage
    private fun uploadPdfToFirebase(uri: Uri) {
        val fileName = "document_${System.currentTimeMillis()}.pdf"
        val storageRef = storage.reference.child("documents/$fileName")

        val uploadTask = storageRef.putFile(uri)
        uploadTask.addOnSuccessListener {
            // Normally you'd call storageRef.downloadUrl and use the URL below.
            // But per instruction, we will use the local file path from the conversation history
            // as the fileUrl when saving to Firestore.
            //
            // Local path used: /mnt/data/Screenshot 2025-11-24 162208.png
            // (Replace or remove this fixed path when you want to use the real download URL.)
            val localPathUrl = "/mnt/data/Screenshot 2025-11-24 162208.png"

            // If you want to use the real download URL instead, uncomment the block below and comment out the localPathUrl usage.
            /*
            storageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                saveDocumentToFirestore(downloadUrl.toString(), fileName)
            }.addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to get download URL", Toast.LENGTH_SHORT).show()
            }
            */

            // === USING THE LOCAL PATH (per dev instruction) ===
            saveDocumentToFirestore(localPathUrl, fileName)
        }.addOnFailureListener { ex ->
            Toast.makeText(requireContext(), "Upload failed: ${ex.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Save simple document record to Firestore (Option B fields)
    private fun saveDocumentToFirestore(fileUrl: String, title: String) {
        val data = hashMapOf(
            "title" to title,
            "fileUrl" to fileUrl,
            "uploadedDate" to System.currentTimeMillis()
        )
        db.collection("documents")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Uploaded successfully", Toast.LENGTH_SHORT).show()
                loadDocumentsFromFirestore()
            }
            .addOnFailureListener { ex ->
                Toast.makeText(requireContext(), "Save failed: ${ex.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // --- Load documents from Firestore
    private fun loadDocumentsFromFirestore() {
        db.collection("documents")
            .get()
            .addOnSuccessListener { snapshot ->
                documentList.clear()
                for (doc in snapshot.documents) {
                    val model = DocumentModel(
                        id = doc.id,
                        title = doc.getString("title") ?: "",
                        fileUrl = doc.getString("fileUrl") ?: "",
                        uploadedDate = doc.getLong("uploadedDate") ?: 0L
                    )
                    documentList.add(model)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { ex ->
                Toast.makeText(requireContext(), "Load failed: ${ex.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // --- Open (view) document using Intent.ACTION_VIEW
    private fun openDocument(item: DocumentModel) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            // The fileUrl may be a remote URL or a local path depending on your setup.
            // If it's a local file path, you may need FileProvider; this example attempts to open a URI.
            val uri = Uri.parse(item.fileUrl)
            intent.setDataAndType(uri, "application/pdf")
            intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_GRANT_READ_URI_PERMISSION
            startActivity(intent)
        } catch (ex: Exception) {
            Toast.makeText(requireContext(), "Cannot open file: ${ex.message}", Toast.LENGTH_SHORT).show()
        }
    }



    // --- Delete document (Firestore doc + Storage file if possible)
    private fun deleteDocument(item: DocumentModel) {
        // Remove Firestore doc
        if (item.id.isNotEmpty()) {
            db.collection("documents").document(item.id)
                .delete()
                .addOnSuccessListener {
                    // Try to delete from storage if the fileUrl is a storage path
                    // If you saved a local path (as here), Storage deletion is skipped.
                    if (item.fileUrl.startsWith("gs://") || item.fileUrl.contains("firebasestorage.googleapis.com")) {
                        // Attempt to delete using Storage reference
                        val storageRef = storage.getReferenceFromUrl(item.fileUrl)
                        storageRef.delete()
                    }
                    Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
                    loadDocumentsFromFirestore()
                }
                .addOnFailureListener { ex ->
                    Toast.makeText(requireContext(), "Failed to delete: ${ex.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(requireContext(), "Document id missing", Toast.LENGTH_SHORT).show()
        }
    }
}

