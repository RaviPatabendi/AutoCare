package com.example.autocare

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.itextpdf.text.Document
import com.itextpdf.text.Paragraph
import com.itextpdf.text.pdf.PdfWriter

class ReportPreviewActivity : AppCompatActivity() {

    private lateinit var tvReportType: TextView
    private lateinit var tvVehicleNumber: TextView
    private lateinit var tvDetails: TextView
    private lateinit var btnDownload: MaterialButton
    private lateinit var backBtn: ImageView

    private var selectedVehicle: Vehicles? = null

    @RequiresApi(Build.VERSION_CODES.Q)
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_preview)

        // Initialize UI
        tvReportType = findViewById(R.id.tvReportType)
        tvVehicleNumber = findViewById(R.id.tvVehicleNumber)
        tvDetails = findViewById(R.id.tvDetails)
        btnDownload = findViewById(R.id.btnDownload)
        backBtn = findViewById(R.id.backBtn)

        backBtn.setOnClickListener { finish() }

        // Get intent data
        val reportType = intent.getStringExtra("reportType") ?: ""
        val reportData = intent.getStringArrayListExtra("reportData") ?: arrayListOf()
        val startDate = intent.getStringExtra("startDate") ?: ""
        val endDate = intent.getStringExtra("endDate") ?: ""
        val detailsHeader = intent.getStringExtra("details") ?: "Report Details"

        // Get vehicle object from intent
        selectedVehicle = intent.getSerializableExtra("vehicleObj") as? Vehicles

        if (selectedVehicle != null) {
            tvVehicleNumber.text = selectedVehicle!!.licensePlate
        } else {
            tvVehicleNumber.text = "Unknown Vehicle"
        }

        tvReportType.text = reportType

        // Build details text
        tvDetails.text = buildString {
            append("$detailsHeader\n")
            append("Start Date: $startDate\nEnd Date: $endDate\n\n")
            reportData.forEach { append("• $it\n") }
        }

        // PDF generation
        btnDownload.setOnClickListener {
            if (selectedVehicle == null) {
                Toast.makeText(this, "Vehicle not found!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            generatePdfScopedStorage(
                reportType,
                selectedVehicle!!,
                tvDetails.text.toString(),
                startDate,
                endDate
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun generatePdfScopedStorage(
        reportType: String,
        vehicle: Vehicles,
        details: String,
        startDate: String,
        endDate: String
    ) {
        try {
            val timestamp = System.currentTimeMillis()
            val fileName = "${vehicle.licensePlate}${reportType}$timestamp.pdf"

            val resolver = contentResolver
            val contentValues = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri: Uri? =
                resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                resolver.openOutputStream(it)?.use { outputStream ->
                    val document = Document()
                    PdfWriter.getInstance(document, outputStream)
                    document.open()

                    document.add(Paragraph("Report Type: $reportType"))
                    document.add(Paragraph("Vehicle: ${vehicle.make} ${vehicle.model}"))
                    document.add(Paragraph("License Plate: ${vehicle.licensePlate}"))
                    document.add(Paragraph("Year: ${vehicle.year}"))
                    document.add(Paragraph("Color: ${vehicle.color}"))
                    document.add(Paragraph("Mileage: ${vehicle.mileage}"))
                    document.add(Paragraph("Start Date: $startDate"))
                    document.add(Paragraph("End Date: $endDate"))
                    document.add(Paragraph("\nDetails:\n$details"))

                    document.close()
                }

                Toast.makeText(this, "PDF saved to Downloads: $fileName", Toast.LENGTH_LONG).show()

                // Open PDF
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    flags = Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_GRANT_READ_URI_PERMISSION
                }

                startActivity(intent)
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error generating PDF", Toast.LENGTH_SHORT).show()
        }
    }
}