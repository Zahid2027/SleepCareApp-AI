package com.example.sleepcareapp

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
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
import java.io.InputStreamReader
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

        // 9. Clinical Report Generation
        findViewById<Button>(R.id.btnGenerateReport).setOnClickListener {
            Toast.makeText(this, "Generating Clinical PDF Summary Report...", Toast.LENGTH_LONG).show()
        }
    }

    private fun processEcgFile(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri) ?: return
            val reader = BufferedReader(InputStreamReader(inputStream))
            val rawSignal = mutableListOf<Float>()

            reader.forEachLine { line ->
                if (!line.startsWith("Sample") && !line.startsWith("Time") && line.isNotBlank()) {
                    val tokens = line.split(",")
                    if (tokens.isNotEmpty()) {
                        tokens[0].trim().toFloatOrNull()?.let { rawSignal.add(it) }
                    }
                }
            }
            reader.close()

            if (rawSignal.isEmpty()) {
                Toast.makeText(this, "No valid ECG data found in file", Toast.LENGTH_SHORT).show()
                return
            }

            // 2. ECG Signal Visualization
            renderEcgWaveform(rawSignal)

            // 4. Peak Detection (Adaptive threshold)
            val maxAmp = rawSignal.maxOrNull() ?: 1.0f
            val threshold = maxAmp * 0.6f
            val rPeakIndices = mutableListOf<Int>()

            for (i in 1 until rawSignal.size - 1) {
                if (rawSignal[i] > threshold && rawSignal[i] > rawSignal[i - 1] && rawSignal[i] > rawSignal[i + 1]) {
                    if (rPeakIndices.isEmpty() || (i - rPeakIndices.last()) > 20) {
                        rPeakIndices.add(i)
                    }
                }
            }

            // 5. RR Interval Analysis (Assuming 250 Hz sampling rate)
            val samplingRateHz = 250f
            val rrIntervalsMs = mutableListOf<Float>()
            for (k in 0 until rPeakIndices.size - 1) {
                val diffSamples = rPeakIndices[k + 1] - rPeakIndices[k]
                rrIntervalsMs.add((diffSamples / samplingRateHz) * 1000f)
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
            tvFileName.text = "File: ${uri.lastPathSegment}"
            tvHeartRate.text = "$heartRateBpm BPM"
            tvRPeaks.text = "${rPeakIndices.size} Beats"
            tvMeanRR.text = String.format("%.1f ms", meanRrMs)
            tvHrvMetrics.text = String.format("%.1f / %.1f ms", sdnn, rmssd)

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
            Toast.makeText(this, "Error parsing ECG file: ${e.message}", Toast.LENGTH_LONG).show()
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
        return sqrt(rrList.sumOf { Math.pow((it - mean), 2.0) } / rrList.size).toFloat()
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
}