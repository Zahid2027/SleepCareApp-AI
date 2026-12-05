package com.example.sleepcareapp

import android.content.ContentValues
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.sqrt

class ScoreCardiacDataActivity : AppCompatActivity() {

    private lateinit var tvFileName: TextView
    private lateinit var tvHeartRate: TextView
    private lateinit var tvRPeaks: TextView
    private lateinit var tvMeanRR: TextView
    private lateinit var tvHrvMetrics: TextView
    private lateinit var tvAbnormality: TextView
    private lateinit var tvCardiacScore: TextView
    private lateinit var ecgChart: LineChart
    private lateinit var layoutResults: View

    private val selectFileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri -> processEcgFile(uri) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_score_cardiac_data)

        tvFileName = findViewById(R.id.tvFileName)
        tvHeartRate = findViewById(R.id.tvHeartRate)
        tvRPeaks = findViewById(R.id.tvRPeaks)
        tvMeanRR = findViewById(R.id.tvMeanRR)
        tvHrvMetrics = findViewById(R.id.tvHrvMetrics)
        tvAbnormality = findViewById(R.id.tvAbnormality)
        tvCardiacScore = findViewById(R.id.tvCardiacScore)
        ecgChart = findViewById(R.id.ecgChart)
        layoutResults = findViewById(R.id.layoutCardiacResults)

        // 1. Universal ECG Data Import
        findViewById<Button>(R.id.btnUploadCardiac).setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
                addCategory(Intent.CATEGORY_OPENABLE)
                val mimeTypes = arrayOf(
                    "text/csv",
                    "text/comma-separated-values",
                    "text/plain",
                    "application/csv",
                    "application/excel",
                    "application/octet-stream"
                )
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }
            selectFileLauncher.launch(Intent.createChooser(intent, "Select ECG Dataset File"))
        }

        // 9. Clinical Report Generation (Saves to Downloads & Opens PDF)
        findViewById<Button>(R.id.btnGenerateReport).setOnClickListener {
            if (layoutResults.visibility != View.VISIBLE) {
                Toast.makeText(this, "Please import and analyze an ECG file first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            exportCardiacPdfReport(
                fileNameInput = tvFileName.text.toString(),
                heartRateBpm = tvHeartRate.text.toString(),
                rPeaksCount = tvRPeaks.text.toString(),
                meanRrMs = tvMeanRR.text.toString(),
                hrvSummary = tvHrvMetrics.text.toString(),
                abnormalityText = tvAbnormality.text.toString(),
                riskScore = tvCardiacScore.text.toString()
            )
        }
    }

    private fun processEcgFile(uri: Uri) {
        try {
            val fileName = getDisplayName(uri)
            val isEdf = fileName.endsWith(".edf", ignoreCase = true)

            val rawSignal = mutableListOf<Float>()
            var detectedSamplingRateHz = 250f

            if (isEdf) {
                // Automatically parse binary .edf header + 16-bit samples into physical mV
                val edfResult = parseEdfToSignal(uri)
                if (edfResult == null || edfResult.samples.isEmpty()) {
                    Toast.makeText(
                        this,
                        "No ECG channel found in this EDF file. Please upload an ECG .csv or multi-modal .edf file.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
                rawSignal.addAll(edfResult.samples)
                detectedSamplingRateHz = edfResult.samplingRateHz
                Toast.makeText(
                    this,
                    "Converted EDF channel '${edfResult.channelLabel}' (${detectedSamplingRateHz.toInt()} Hz)",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // Standard .csv / .txt text parsing
                val inputStream = contentResolver.openInputStream(uri) ?: return
                val reader = BufferedReader(InputStreamReader(inputStream))
                var ecgColumnIndex = 0

                reader.forEachLine { line ->
                    val trimmed = line.trim()
                    if (trimmed.isBlank()) return@forEachLine

                    if (trimmed.startsWith("Sample", ignoreCase = true) ||
                        trimmed.startsWith("Time", ignoreCase = true) ||
                        trimmed.startsWith("timestamp", ignoreCase = true)
                    ) {
                        val headers = trimmed.split(",")
                        val foundIdx = headers.indexOfFirst {
                            it.contains("ecg", ignoreCase = true) || it.contains("mv", ignoreCase = true)
                        }
                        ecgColumnIndex = if (foundIdx >= 0) foundIdx else if (headers.size > 1) 1 else 0
                        return@forEachLine
                    }

                    val tokens = trimmed.split(Regex("[,\\s\\t]+")).filter { it.isNotBlank() }
                    val targetIndex = if (tokens.size > ecgColumnIndex) ecgColumnIndex else 0
                    tokens[targetIndex].trim().toFloatOrNull()?.let { rawSignal.add(it) }
                }
                reader.close()
            }

            if (rawSignal.isEmpty()) {
                Toast.makeText(this, "No valid signal data found in file", Toast.LENGTH_SHORT).show()
                return
            }

            // 2. ECG Signal Visualization
            renderEcgWaveform(rawSignal)

            // 4. Baseline Removal + Absolute QRS Peak Detection (Handles both + and - lead polarity)
            val meanBaseline = rawSignal.average().toFloat()
            val centeredSignal = rawSignal.map { it - meanBaseline }
            val absSignal = centeredSignal.map { kotlin.math.abs(it) }

            val sortedAbs = absSignal.sorted()
            val p99Amp = sortedAbs[(sortedAbs.size * 0.99).toInt().coerceAtMost(sortedAbs.lastIndex)]
            val threshold = p99Amp * 0.55f

            val rPeakIndices = mutableListOf<Int>()
            val minSamplesBetweenBeats = (detectedSamplingRateHz * 0.35f).toInt().coerceAtLeast(1)

            for (i in 1 until absSignal.size - 1) {
                if (absSignal[i] > threshold &&
                    absSignal[i] >= absSignal[i - 1] &&
                    absSignal[i] > absSignal[i + 1]
                ) {
                    if (rPeakIndices.isEmpty() || (i - rPeakIndices.last()) >= minSamplesBetweenBeats) {
                        rPeakIndices.add(i)
                    }
                }
            }

            // 5. RR Interval Analysis (Uses exact sampling rate from EDF or 250 Hz CSV)
            val rrIntervalsMs = mutableListOf<Float>()
            for (k in 0 until rPeakIndices.size - 1) {
                val diffSamples = rPeakIndices[k + 1] - rPeakIndices[k]
                rrIntervalsMs.add((diffSamples / detectedSamplingRateHz) * 1000f)
            }

            // 3. Heart Rate Calculation
            val meanRrMs = if (rrIntervalsMs.isNotEmpty()) rrIntervalsMs.average().toFloat() else 800f
            val heartRateBpm = (60000f / meanRrMs).toInt()

            // 6. HRV Metrics (SDNN & RMSSD)
            val sdnn = calculateSDNN(rrIntervalsMs)
            val rmssd = calculateRMSSD(rrIntervalsMs)

            // 7. Abnormality Screening
            val abnormalities = mutableListOf<String>()
            if (heartRateBpm < 60) abnormalities.add("Bradycardia (<60 BPM)")
            if (heartRateBpm > 100) abnormalities.add("Tachycardia (>100 BPM)")
            if (sdnn < 20 && sdnn > 0) abnormalities.add("Low HRV (Autonomic Stress)")

            // 8. Risk Scoring
            var riskScore = 100
            if (abnormalities.isNotEmpty()) riskScore -= (abnormalities.size * 20)

            // Update UI Outputs
            tvFileName.text = "File: $fileName"
            tvHeartRate.text = "$heartRateBpm BPM"
            tvRPeaks.text = "${rPeakIndices.size} Beats"
            tvMeanRR.text = String.format(Locale.US, "%.1f ms", meanRrMs)
            tvHrvMetrics.text = String.format(Locale.US, "%.1f / %.1f ms", sdnn, rmssd)

            if (abnormalities.isEmpty()) {
                tvAbnormality.text = "Normal Sinus Rhythm"
                tvAbnormality.setBackgroundColor(Color.parseColor("#DCFCE7"))
                tvAbnormality.setTextColor(Color.parseColor("#16A34A"))
            } else {
                tvAbnormality.text = abnormalities.joinToString(", ")
                tvAbnormality.setBackgroundColor(Color.parseColor("#FEE2E2"))
                tvAbnormality.setTextColor(Color.parseColor("#DC2626"))
            }

            tvCardiacScore.text = "Overall Health Score: $riskScore / 100"
            layoutResults.visibility = View.VISIBLE

        } catch (e: Exception) {
            Toast.makeText(this, "Error parsing signal file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private data class EdfSignalResult(
        val channelLabel: String,
        val samplingRateHz: Float,
        val samples: List<Float>
    )

    private fun getDisplayName(uri: Uri): String {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                return cursor.getString(nameIndex) ?: uri.lastPathSegment ?: "unknown"
            }
        }
        return uri.lastPathSegment ?: "unknown"
    }

    private fun parseEdfToSignal(uri: Uri): EdfSignalResult? {
        val inputStream = contentResolver.openInputStream(uri) ?: return null
        inputStream.use { stream ->
            // 1. Read only the 256-byte main header first
            val mainHeaderBytes = ByteArray(256)
            if (stream.read(mainHeaderBytes) < 256) return null

            val header = String(mainHeaderBytes, Charsets.US_ASCII)
            val headerBytesLen = header.substring(184, 192).trim().toIntOrNull() ?: return null
            val numRecords = header.substring(236, 244).trim().toIntOrNull() ?: return null
            val recordDurationSec = header.substring(244, 252).trim().toFloatOrNull() ?: 1f
            val numSignals = header.substring(252, 256).trim().toIntOrNull() ?: return null
            if (headerBytesLen <= 256 || numSignals <= 0) return null

            // 2. Read only the channel headers
            val signalHeaderLen = headerBytesLen - 256
            val signalHeaderBytes = ByteArray(signalHeaderLen)
            var totalRead = 0
            while (totalRead < signalHeaderLen) {
                val read = stream.read(signalHeaderBytes, totalRead, signalHeaderLen - totalRead)
                if (read <= 0) return null
                totalRead += read
            }

            fun readSignalFields(offsetFrom256: Int, fieldLen: Int): List<String> {
                val start = offsetFrom256 * numSignals
                return (0 until numSignals).map { s ->
                    String(signalHeaderBytes, start + s * fieldLen, fieldLen, Charsets.US_ASCII).trim()
                }
            }

            val labels = readSignalFields(0, 16)
            val physMins = readSignalFields(104, 8).map { it.toFloatOrNull() ?: -1f }
            val physMaxs = readSignalFields(112, 8).map { it.toFloatOrNull() ?: 1f }
            val digMins = readSignalFields(120, 8).map { it.toIntOrNull() ?: -32768 }
            val digMaxs = readSignalFields(128, 8).map { it.toIntOrNull() ?: 32767 }
            val samplesPerRecord = readSignalFields(216, 8).map { it.toIntOrNull() ?: 0 }

            val targetChannel = labels.indexOfFirst { it.contains("ECG", ignoreCase = true) }
            if (targetChannel < 0) return null

            val spr = samplesPerRecord[targetChannel]
            if (spr <= 0) return null
            val fs = spr / recordDurationSec

            val pMin = physMins[targetChannel]
            val pMax = physMaxs[targetChannel]
            val dMin = digMins[targetChannel]
            val dMax = digMaxs[targetChannel]
            val scale = if (dMax != dMin) (pMax - pMin) / (dMax - dMin) else 1f

            val totalSamplesPerRecord = samplesPerRecord.sum()
            val channelOffsetInRecord = samplesPerRecord.take(targetChannel).sum()
            val maxRecordsToRead = minOf(numRecords, 30)
            val extracted = ArrayList<Float>(maxRecordsToRead * spr)
            val recordBuffer = ByteArray(totalSamplesPerRecord * 2)

            // 3. Stream only the first 30 records (avoids OutOfMemoryError on 250MB files)
            for (rec in 0 until maxRecordsToRead) {
                var recBytesRead = 0
                while (recBytesRead < recordBuffer.size) {
                    val r = stream.read(recordBuffer, recBytesRead, recordBuffer.size - recBytesRead)
                    if (r <= 0) break
                    recBytesRead += r
                }
                if (recBytesRead < recordBuffer.size) break

                val chStartByte = channelOffsetInRecord * 2
                for (i in 0 until spr) {
                    val idx = chStartByte + i * 2
                    val low = recordBuffer[idx].toInt() and 0xFF
                    val high = recordBuffer[idx + 1].toInt()
                    val rawDigital = (high shl 8) or low
                    extracted.add(pMin + (rawDigital - dMin) * scale)
                }
            }

            return EdfSignalResult(labels[targetChannel], fs, extracted)
        }
    }

    private fun renderEcgWaveform(signal: List<Float>) {
        val entries = signal.take(500).mapIndexed { index, value -> Entry(index.toFloat(), value) }
        val dataSet = LineDataSet(entries, "ECG Lead II (mV)").apply {
            color = Color.BLUE
            setDrawCircles(false)
            lineWidth = 1.5f
        }
        ecgChart.data = LineData(dataSet)
        ecgChart.invalidate()
    }

    private fun calculateSDNN(rrList: List<Float>): Float {
        if (rrList.isEmpty()) return 0f
        val mean = rrList.average()
        return sqrt(rrList.sumOf { (it - mean).pow(2.0) } / rrList.size).toFloat()
    }

    private fun calculateRMSSD(rrList: List<Float>): Float {
        if (rrList.size < 2) return 0f
        var sumSquares = 0.0
        for (i in 0 until rrList.size - 1) {
            val diff = rrList[i + 1] - rrList[i]
            sumSquares += diff * diff
        }
        return sqrt(sumSquares / (rrList.size - 1)).toFloat()
    }

    private fun exportCardiacPdfReport(
        fileNameInput: String,
        heartRateBpm: String,
        rPeaksCount: String,
        meanRrMs: String,
        hrvSummary: String,
        abnormalityText: String,
        riskScore: String
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 20f
            isFakeBoldText = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.parseColor("#0284C7")
            textSize = 12f
            isFakeBoldText = true
        }
        val headerPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 14f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 12f
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1.5f
        }

        // Automatically pull saved patient profile, BMI/OSA risk, and telemetry status
        val profile = SessionManager.getPatientProfile(this)
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        canvas.drawText("SleepCare AI — Clinical Cardiac & HRV Report", 40f, 55f, titlePaint)
        canvas.drawText("Dongshin University • Dept. of Software Convergence", 40f, 75f, subtitlePaint)
        canvas.drawLine(40f, 90f, 555f, 90f, linePaint)

        var y = 115f
        canvas.drawText("Report Date: $timestamp   |   Patient ID: ${profile.patientId}", 40f, y, bodyPaint)
        y += 20f
        canvas.drawText("Source Dataset: $fileNameInput", 40f, y, bodyPaint)
        y += 24f
        canvas.drawLine(40f, y, 555f, y, linePaint)

        // Section 1: Patient & Clinical Intake Summary (Auto-populated from SessionManager)
        y += 26f
        canvas.drawText("1. Patient & Clinical Intake Summary", 40f, y, headerPaint)
        y += 24f
        canvas.drawText("• Patient Name: ${profile.patientName}   |   Age / Sex: ${profile.ageSex}", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Anthropometric BMI: ${profile.bmiSummary}", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• OSA Screening Tier: ${profile.osaRisk}", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Acquisition Protocol: ${profile.telemetrySource}", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Clinical Notes: ${profile.clinicalNotes}", 50f, y, bodyPaint)
        y += 26f
        canvas.drawLine(40f, y, 555f, y, linePaint)

        // Section 2: Biomedical Feature Analysis
        y += 26f
        canvas.drawText("2. Biomedical ECG & HRV Feature Analysis", 40f, y, headerPaint)
        y += 24f
        canvas.drawText("• Heart Rate (BPM): $heartRateBpm", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• R-Peaks Detected: $rPeaksCount", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Mean RR Interval: $meanRrMs", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• HRV (SDNN / RMSSD): $hrvSummary", 50f, y, bodyPaint)
        y += 26f
        canvas.drawLine(40f, y, 555f, y, linePaint)

        // Section 3: Cardiac Abnormality & Risk Assessment
        y += 26f
        canvas.drawText("3. Cardiac Abnormality & Risk Assessment", 40f, y, headerPaint)
        y += 24f
        canvas.drawText("• Abnormality Screening: $abnormalityText", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Composite Cardiac Score: $riskScore", 50f, y, bodyPaint)

        canvas.drawLine(40f, 775f, 555f, 775f, linePaint)
        canvas.drawText(
            "Generated on-device via SleepCare AI Edge-DSP Engine (Academic Screening Support)",
            40f,
            798f,
            bodyPaint
        )

        pdfDocument.finishPage(page)

        val outFileName = "SleepCare_Cardiac_Report_${System.currentTimeMillis()}.pdf"

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, outFileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: throw IllegalStateException("MediaStore failed to create Downloads entry")

                contentResolver.openOutputStream(uri)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                } ?: throw IllegalStateException("Failed to open output stream")

                pdfDocument.close()
                Toast.makeText(this, "Saved to Downloads/$outFileName", Toast.LENGTH_LONG).show()

                val openIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    startActivity(Intent.createChooser(openIntent, "Open Clinical PDF Report"))
                } catch (e: Exception) {
                    Toast.makeText(this, "PDF saved in Downloads folder.", Toast.LENGTH_SHORT).show()
                }
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val file = File(downloadsDir, outFileName)
                FileOutputStream(file).use { pdfDocument.writeTo(it) }
                pdfDocument.close()
                Toast.makeText(this, "Saved: ${file.absolutePath}", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            pdfDocument.close()
            Toast.makeText(this, "PDF Export Failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}