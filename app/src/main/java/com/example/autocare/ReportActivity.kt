package com.example.autocare

import android.app.DatePickerDialog
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar


class ReportActivity : AppCompatActivity() {

    private lateinit var radioMaintenance: RadioButton
    private lateinit var radioServiceSummary: RadioButton
    private lateinit var radioExpense: RadioButton
    private lateinit var radioOverview: RadioButton
    private lateinit var selectVehicle: TextView
    private lateinit var startDate: TextView
    private lateinit var endDate: TextView
    private lateinit var btnGeneratePdf: Button

    private var selectedVehicle: String? = null
    private var selectedReportType: String? = null
    private var startDateValue: String? = null
    private var endDateValue: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.generate_report)

        // Initialize views
        radioMaintenance = findViewById(R.id.radioMaintenance)
        radioServiceSummary = findViewById(R.id.radioServiceSummary)
        radioExpense = findViewById(R.id.radioExpense)
        radioOverview = findViewById(R.id.radioOverview)
        selectVehicle = findViewById(R.id.spinnerVehicles)
        startDate = findViewById(R.id.startDate)
        endDate = findViewById(R.id.endDate)
        btnGeneratePdf = findViewById(R.id.btnGeneratePdf)

        // RadioButton selection
        val radioGroup = listOf(radioMaintenance, radioServiceSummary, radioExpense, radioOverview)
        for (radio in radioGroup) {
            radio.setOnClickListener {
                selectedReportType = when (it.id) {
                    R.id.radioMaintenance -> "Maintenance Report"
                    R.id.radioServiceSummary -> "Service Summary"
                    R.id.radioExpense -> "Expense Report"
                    R.id.radioOverview -> "Vehicle Overview"
                    else -> null
                }
            }
        }

        // Vehicle selection (replace with your dialog / vehicle list)
        selectVehicle.setOnClickListener {
            // Example: Just select a static vehicle
            selectedVehicle = "Toyota Corolla 2020"
            selectVehicle.text = selectedVehicle
        }

        // Start and End date pickers
        startDate.setOnClickListener { pickDate { date ->
            startDateValue = date
            startDate.text = date
        } }
        endDate.setOnClickListener { pickDate { date ->
            endDateValue = date
            endDate.text = date
        } }

        // Generate PDF
        btnGeneratePdf.setOnClickListener {
            if (selectedVehicle == null || selectedReportType == null || startDateValue == null || endDateValue == null) {
                Toast.makeText(this, "Please select all fields", Toast.LENGTH_SHORT).show()
            } else {
                generatePdfReport()
            }
        }
    }

    // Date picker helper
    private fun pickDate(onDateSelected: (String) -> Unit) {
        val c = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val dateStr = "${month+1}/$dayOfMonth/$year"
                onDateSelected(dateStr)
            },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // Generate PDF logic
    private fun generatePdfReport() {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint()
        paint.color = Color.BLACK
        paint.textSize = 16f

        var y = 50f
        canvas.drawText("Report Type: $selectedReportType", 50f, y, paint)
        y += 30f
        canvas.drawText("Vehicle: $selectedVehicle", 50f, y, paint)
        y += 30f
        canvas.drawText("Date Range: $startDateValue - $endDateValue", 50f, y, paint)
        y += 40f
        canvas.drawText("Report Data:", 50f, y, paint)
        y += 30f

        // Example: Add dummy data
        for (i in 1..10) {
            canvas.drawText("Data Item $i", 70f, y, paint)
            y += 20f
        }

        pdfDocument.finishPage(page)

        val file = File(getExternalFilesDir(null), "Report_${System.currentTimeMillis()}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(this, "PDF generated: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error generating PDF", Toast.LENGTH_SHORT).show()
        }
        pdfDocument.close()
    }
}

