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

        initViews()
        setupRadioButtons()
        setupClicks()
    }

    private fun initViews() {
        radioMaintenance = findViewById(R.id.radioMaintenance)
        radioServiceSummary = findViewById(R.id.radioServiceSummary)
        radioExpense = findViewById(R.id.radioExpense)
        radioOverview = findViewById(R.id.radioOverview)
        selectVehicle = findViewById(R.id.spinnerVehicles)
        startDate = findViewById(R.id.startDate)
        endDate = findViewById(R.id.endDate)
        btnGeneratePdf = findViewById(R.id.btnGeneratePdf)
    }

    private fun setupRadioButtons() {
        val radios = listOf(radioMaintenance, radioServiceSummary, radioExpense, radioOverview)

        for (radio in radios) {
            radio.setOnClickListener {
                selectedReportType = when (radio.id) {
                    R.id.radioMaintenance -> "Maintenance Report"
                    R.id.radioServiceSummary -> "Service Summary Report"
                    R.id.radioExpense -> "Expense Report"
                    R.id.radioOverview -> "Vehicle Overview Report"
                    else -> null
                }
            }
        }
    }

    private fun setupClicks() {
        selectVehicle.setOnClickListener {
            // Replace this with your actual vehicle selector
            selectedVehicle = "Toyota Corolla 2020"
            selectVehicle.text = selectedVehicle
        }

        startDate.setOnClickListener {
            pickDate { date ->
                startDateValue = date
                startDate.text = date
            }
        }

        endDate.setOnClickListener {
            pickDate { date ->
                endDateValue = date
                endDate.text = date
            }
        }

        btnGeneratePdf.setOnClickListener {
            if (selectedVehicle == null || selectedReportType == null || startDateValue == null || endDateValue == null) {
                Toast.makeText(this, "Please select all fields", Toast.LENGTH_SHORT).show()
            } else {
                generatePdfReport()
            }
        }
    }

    private fun pickDate(onDateSelected: (String) -> Unit) {
        val c = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->
                val dateStr = "${month + 1}/$day/$year"
                onDateSelected(dateStr)
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun generatePdfReport() {

        val pdfDocument = PdfDocument()

        // A4 = 595 × 842 pixels
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas

        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 18f
            isAntiAlias = true
        }

        var y = 60f

        canvas.drawText("AutoCare+ Vehicle Report", 50f, y, paint)
        y += 40f

        paint.textSize = 16f
        canvas.drawText("Report Type: $selectedReportType", 50f, y, paint)
        y += 30f

        canvas.drawText("Vehicle: $selectedVehicle", 50f, y, paint)
        y += 30f

        canvas.drawText("Date Range: $startDateValue - $endDateValue", 50f, y, paint)
        y += 40f

        paint.textSize = 16f
        canvas.drawText("Report Data:", 50f, y, paint)
        y += 25f

        paint.textSize = 14f

        // Dummy data — replace with real DB values
        for (i in 1..10) {
            canvas.drawText("• Sample Data $i", 70f, y, paint)
            y += 20f
        }

        pdfDocument.finishPage(page)

        val file = File(getExternalFilesDir(null), "Report_${System.currentTimeMillis()}.pdf")

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(this, "PDF Saved:\n${file.absolutePath}", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "PDF Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }

        pdfDocument.close()
    }
}
