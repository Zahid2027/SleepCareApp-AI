package com.example.sleepcareapp

import android.app.Activity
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
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class EEGScoringActivity : AppCompatActivity() {

    private var selectedFileUri: Uri? = null
    private lateinit var tvFileStatus: TextView
    private lateinit var tvOutput: TextView

    private val selectFileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedFileUri = uri
                val fileName = getDisplayName(uri)
                tvFileStatus.text = "Selected: $fileName"
                tvFileStatus.setTextColor(Color.parseColor("#059669"))
                Toast.makeText(this, "EEG Recording Loaded", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_eeg_scoring) // Ensure this matches your XML filename

        val btnUpload = findViewById<Button>(R.id.btnUploadEeg)
        val btnAnalyze = findViewById<Button>(R.id.btnAnalyzeEeg)
        val btnExportPdf = findViewById<Button>(R.id.btnExportEegPdf)
        tvFileStatus = findViewById(R.id.tvEegFileStatus)
        tvOutput = findViewById(R.id.tvEegOutput)

        btnUpload.setOnClickListener {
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
            selectFileLauncher.launch(Intent.createChooser(intent, "Select EEG Dataset (.csv, .edf, .txt)"))
        }

        btnAnalyze.setOnClickListener {
            val uri = selectedFileUri
            if (uri == null) {
                Toast.makeText(this, "Please upload an EEG dataset file first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            analyzeEegSignal(uri)
        }

        btnExportPdf.setOnClickListener {
            val reportText = tvOutput.text.toString()
            val fileStatus = tvFileStatus.text.toString()

            if (selectedFileUri == null || reportText.contains("will appear here", ignoreCase = true)) {
                Toast.makeText(this, "Please upload and analyze an EEG file first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            exportEegPdfReport(fileStatus, reportText)
        }
    }

    private fun analyzeEegSignal(uri: Uri) {
        try {
            val fileName = getDisplayName(uri)
            val samples = mutableListOf<Float>()
            var fs = 250f

            if (fileName.endsWith(".edf", ignoreCase = true)) {
                val edf = parseEdfEegChannel(uri)
                if (edf == null || edf.first.isEmpty()) {
                    Toast.makeText(this, "No valid EEG channel found in EDF file.", Toast.LENGTH_LONG).show()
                    return
                }
                samples.addAll(edf.first)
                fs = edf.second
            } else {
                contentResolver.openInputStream(uri)?.use { stream ->
                    val reader = BufferedReader(InputStreamReader(stream))
                    var colIdx = 0
                    reader.forEachLine { line ->
                        val trimmed = line.trim()
                        if (trimmed.isBlank()) return@forEachLine
                        if (trimmed.startsWith("Sample", true) || trimmed.startsWith("Time", true)) {
                            val headers = trimmed.split(",")
                            val eegIdx = headers.indexOfFirst {
                                it.contains("eeg", true) || it.contains("c3", true) || it.contains("fpz", true)
                            }
                            colIdx = if (eegIdx >= 0) eegIdx else if (headers.size > 1) 1 else 0
                            return@forEachLine
                        }
                        val tokens = trimmed.split(Regex("[,\\s\\t]+")).filter { it.isNotBlank() }
                        val target = if (tokens.size > colIdx) colIdx else 0
                        tokens[target].toFloatOrNull()?.let { samples.add(it) }
                    }
                }
            }

            if (samples.size < 64) {
                Toast.makeText(this, "Insufficient EEG samples for spectral decomposition.", Toast.LENGTH_SHORT).show()
                return
            }

            // Remove DC baseline and compute spectral band power via Goertzel/DFT over a 512-sample epoch
            val epoch = samples.take(512)
            val mean = epoch.average().toFloat()
            val centered = epoch.map { it - mean }

            val deltaPower = computeBandPower(centered, fs, 0.5f, 4.0f)
            val thetaPower = computeBandPower(centered, fs, 4.0f, 8.0f)
            val alphaPower = computeBandPower(centered, fs, 8.0f, 13.0f)
            val betaPower = computeBandPower(centered, fs, 13.0f, 30.0f)

            val totalPower = (deltaPower + thetaPower + alphaPower + betaPower).coerceAtLeast(0.0001f)
            val deltaPct = (deltaPower / totalPower) * 100f
            val thetaPct = (thetaPower / totalPower) * 100f
            val alphaPct = (alphaPower / totalPower) * 100f
            val betaPct = (betaPower / totalPower) * 100f

            val sleepStage = when {
                deltaPct >= 45f -> "Stage N3 (Slow-Wave Deep Sleep)"
                betaPct >= 35f -> "Stage W (Active Wakefulness)"
                alphaPct >= 35f -> "Relaxed Wakefulness (Eyes Closed)"
                thetaPct >= 35f -> "Stage N1 / N2 (Light Sleep)"
                else -> "REM Sleep (Mixed-Frequency Desynchronized)"
            }

            val profile = SessionManager.getPatientProfile(this)

            tvOutput.text = String.format(
                Locale.US,
                """
                === EEG SPECTRAL & SLEEP STAGE REPORT ===
                • Patient: %s (%s)
                • Sampling Rate: %.0f Hz (Epoch: %d samples)
                • Delta Band (0.5–4 Hz): %.1f%%
                • Theta Band (4–8 Hz): %.1f%%
                • Alpha Band (8–13 Hz): %.1f%%
                • Beta Band (13–30 Hz): %.1f%%
                • Classified Dominant Stage: %s

                Clinical Interpretation: Neural spectral distribution evaluated via on-device DFT band-power decomposition.
                """.trimIndent(),
                profile.patientName,
                profile.patientId,
                fs,
                epoch.size,
                deltaPct,
                thetaPct,
                alphaPct,
                betaPct,
                sleepStage
            )
        } catch (e: Exception) {
            Toast.makeText(this, "Error analyzing EEG signal: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun computeBandPower(signal: List<Float>, fs: Float, fLow: Float, fHigh: Float): Float {
        val n = signal.size
        var powerSum = 0.0
        var freq = fLow
        while (freq <= fHigh) {
            var real = 0.0
            var imag = 0.0
            val omega = 2.0 * PI * freq / fs
            for (i in 0 until n) {
                real += signal[i] * cos(omega * i)
                imag -= signal[i] * sin(omega * i)
            }
            powerSum += sqrt(real * real + imag * imag) / n
            freq += 0.5f
        }
        return powerSum.toFloat()
    }

    private fun parseEdfEegChannel(uri: Uri): Pair<List<Float>, Float>? {
        val inputStream = contentResolver.openInputStream(uri) ?: return null
        inputStream.use { stream ->
            val mainHeaderBytes = ByteArray(256)
            if (stream.read(mainHeaderBytes) < 256) return null

            val header = String(mainHeaderBytes, Charsets.US_ASCII)
            val headerBytesLen = header.substring(184, 192).trim().toIntOrNull() ?: return null
            val numRecords = header.substring(236, 244).trim().toIntOrNull() ?: return null
            val recordDurationSec = header.substring(244, 252).trim().toFloatOrNull() ?: 1f
            val numSignals = header.substring(252, 256).trim().toIntOrNull() ?: return null
            if (headerBytesLen <= 256 || numSignals <= 0) return null

            val signalHeaderLen = headerBytesLen - 256
            val signalHeaderBytes = ByteArray(signalHeaderLen)
            var totalRead = 0
            while (totalRead < signalHeaderLen) {
                val r = stream.read(signalHeaderBytes, totalRead, signalHeaderLen - totalRead)
                if (r <= 0) return null
                totalRead += r
            }

            fun readFields(offset: Int, len: Int): List<String> {
                val start = offset * numSignals
                return (0 until numSignals).map { s ->
                    String(signalHeaderBytes, start + s * len, len, Charsets.US_ASCII).trim()
                }
            }

            val labels = readFields(0, 16)
            val physMins = readFields(104, 8).map { it.toFloatOrNull() ?: -100f }
            val physMaxs = readFields(112, 8).map { it.toFloatOrNull() ?: 100f }
            val digMins = readFields(120, 8).map { it.toIntOrNull() ?: -32768 }
            val digMaxs = readFields(128, 8).map { it.toIntOrNull() ?: 32767 }
            val samplesPerRecord = readFields(216, 8).map { it.toIntOrNull() ?: 0 }

            val targetCh = labels.indexOfFirst {
                it.contains("EEG", true) || it.contains("Fpz", true) || it.contains("C3", true)
            }.let { if (it >= 0) it else 0 }

            val spr = samplesPerRecord[targetCh]
            if (spr <= 0) return null
            val fs = spr / recordDurationSec

            val scale = if (digMaxs[targetCh] != digMins[targetCh]) {
                (physMaxs[targetCh] - physMins[targetCh]) / (digMaxs[targetCh] - digMins[targetCh])
            } else 1f

            val totalSamplesPerRecord = samplesPerRecord.sum()
            val channelOffset = samplesPerRecord.take(targetCh).sum()
            val maxRecords = minOf(numRecords, 10)
            val extracted = ArrayList<Float>(maxRecords * spr)
            val recordBuffer = ByteArray(totalSamplesPerRecord * 2)

            for (rec in 0 until maxRecords) {
                var readBytes = 0
                while (readBytes < recordBuffer.size) {
                    val r = stream.read(recordBuffer, readBytes, recordBuffer.size - readBytes)
                    if (r <= 0) break
                    readBytes += r
                }
                if (readBytes < recordBuffer.size) break

                val startByte = channelOffset * 2
                for (i in 0 until spr) {
                    val idx = startByte + i * 2
                    val low = recordBuffer[idx].toInt() and 0xFF
                    val high = recordBuffer[idx + 1].toInt()
                    val raw = (high shl 8) or low
                    extracted.add(physMins[targetCh] + (raw - digMins[targetCh]) * scale)
                }
            }
            return Pair(extracted, fs)
        }
    }

    private fun getDisplayName(uri: Uri): String {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                return cursor.getString(idx) ?: "eeg_recording.csv"
            }
        }
        return uri.lastPathSegment ?: "eeg_recording.csv"
    }

    private fun exportEegPdfReport(fileStatus: String, eegReportText: String) {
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
            color = Color.parseColor("#7C3AED")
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

        val profile = SessionManager.getPatientProfile(this)
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        canvas.drawText("SleepCare AI — Neuro-EEG Spectral & Sleep Stage Report", 40f, 55f, titlePaint)
        canvas.drawText("Dongshin University • Dept. of Software Convergence", 40f, 75f, subtitlePaint)
        canvas.drawLine(40f, 90f, 555f, 90f, linePaint)

        var y = 115f
        canvas.drawText("Report Date: $timestamp   |   Patient ID: ${profile.patientId}", 40f, y, bodyPaint)
        y += 20f
        canvas.drawText("Source Dataset: $fileStatus", 40f, y, bodyPaint)
        y += 24f
        canvas.drawLine(40f, y, 555f, y, linePaint)

        // Section 1: Patient & Clinical Intake Summary
        y += 26f
        canvas.drawText("1. Patient & Clinical Intake Summary", 40f, y, headerPaint)
        y += 24f
        canvas.drawText("• Patient Name: ${profile.patientName}   |   Age / Sex: ${profile.ageSex}", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Anthropometric BMI: ${profile.bmiSummary}", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Pre-Test OSA Risk Tier: ${profile.osaRisk}", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Acquisition Protocol: ${profile.telemetrySource}", 50f, y, bodyPaint)
        y += 22f
        canvas.drawText("• Clinical Notes: ${profile.clinicalNotes}", 50f, y, bodyPaint)
        y += 26f
        canvas.drawLine(40f, y, 555f, y, linePaint)

        // Section 2: EEG Spectral Band Decomposition & Staging
        y += 26f
        canvas.drawText("2. Quantitative EEG Spectral Power & Sleep Staging", 40f, y, headerPaint)
        y += 24f
        for (line in eegReportText.split("\n")) {
            val trimmed = line.trim()
            if (trimmed.isNotBlank() && !trimmed.startsWith("===")) {
                canvas.drawText(trimmed, 50f, y, bodyPaint)
                y += 22f
            }
        }

        canvas.drawLine(40f, 775f, 555f, 775f, linePaint)
        canvas.drawText(
            "Generated on-device via SleepCare AI Edge-DSP Engine (Academic Screening Support)",
            40f,
            798f,
            bodyPaint
        )

        pdfDocument.finishPage(page)
        val outFileName = "SleepCare_EEG_Report_${System.currentTimeMillis()}.pdf"

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, outFileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: throw IllegalStateException("MediaStore failed to create Downloads entry")

                contentResolver.openOutputStream(uri)?.use { pdfDocument.writeTo(it) }
                pdfDocument.close()
                Toast.makeText(this, "Saved to Downloads/$outFileName", Toast.LENGTH_LONG).show()

                val openIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    startActivity(Intent.createChooser(openIntent, "Open EEG PDF Report"))
                } catch (_: Exception) {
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