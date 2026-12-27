package com.example.bugsmirror

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.riskchecker.RiskChecker
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var riskChecker: RiskChecker

    // Risk Scanning UI
    private lateinit var btnScanDevice: Button
    private lateinit var progressBarScan: ProgressBar
    private lateinit var tvScore: TextView
    private lateinit var tvNoFindings: TextView
    private lateinit var rvFindings: RecyclerView
    private lateinit var findingAdapter: FindingAdapter

    // Permission Search UI
    private lateinit var etPermissionsInput: EditText
    private lateinit var btnSearchApps: Button
    private lateinit var progressBarSearch: ProgressBar
    private lateinit var tvUnknownLabels: TextView
    private lateinit var tvSearchMessage: TextView
    private lateinit var rvApps: RecyclerView
    private lateinit var appAdapter: AppInfoAdapter

    // Threading for background search
    private val searchExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Edge-to-edge window insets handling for targetSdk 36 (handles system bars & keyboard IME)
        val mainContainer = findViewById<View>(R.id.mainContainer)
        ViewCompat.setOnApplyWindowInsetsListener(mainContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize RiskChecker library
        riskChecker = RiskChecker(this)

        // Bind UI elements
        btnScanDevice = findViewById(R.id.btnScanDevice)
        progressBarScan = findViewById(R.id.progressBarScan)
        tvScore = findViewById(R.id.tvScore)
        tvNoFindings = findViewById(R.id.tvNoFindings)
        rvFindings = findViewById(R.id.rvFindings)

        etPermissionsInput = findViewById(R.id.etPermissionsInput)
        btnSearchApps = findViewById(R.id.btnSearchApps)
        progressBarSearch = findViewById(R.id.progressBarSearch)
        tvUnknownLabels = findViewById(R.id.tvUnknownLabels)
        tvSearchMessage = findViewById(R.id.tvSearchMessage)
        rvApps = findViewById(R.id.rvApps)

        // Setup RecyclerViews
        findingAdapter = FindingAdapter()
        rvFindings.layoutManager = LinearLayoutManager(this)
        rvFindings.adapter = findingAdapter

        appAdapter = AppInfoAdapter { appInfo ->
            val opened = riskChecker.openAppSettings(appInfo.packageName)
            if (!opened) {
                Toast.makeText(this, "Failed to open settings for ${appInfo.appName}", Toast.LENGTH_SHORT).show()
            }
        }
        rvApps.layoutManager = LinearLayoutManager(this)
        rvApps.adapter = appAdapter

        // Set click listeners
        btnScanDevice.setOnClickListener { performScan() }
        btnSearchApps.setOnClickListener { performSearch() }
    }

    private fun performScan() {
        btnScanDevice.isEnabled = false
        progressBarScan.visibility = View.VISIBLE
        tvScore.visibility = View.GONE
        tvNoFindings.visibility = View.GONE
        rvFindings.visibility = View.GONE

        riskChecker.scan { report ->
            btnScanDevice.isEnabled = true
            progressBarScan.visibility = View.GONE

            tvScore.text = "Device Risk Score: ${report.score}/100"
            tvScore.visibility = View.VISIBLE

            if (report.findings.isEmpty()) {
                tvNoFindings.visibility = View.VISIBLE
                rvFindings.visibility = View.GONE
            } else {
                tvNoFindings.visibility = View.GONE
                rvFindings.visibility = View.VISIBLE
                findingAdapter.submitList(report.findings)
            }
        }
    }

    private fun performSearch() {
        val rawInput = etPermissionsInput.text.toString()
        if (rawInput.isBlank()) {
            tvSearchMessage.text = "Please enter permission names to search (e.g. Camera, SMS)."
            tvSearchMessage.visibility = View.VISIBLE
            rvApps.visibility = View.GONE
            tvUnknownLabels.visibility = View.GONE
            return
        }

        val labels = rawInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        btnSearchApps.isEnabled = false
        progressBarSearch.visibility = View.VISIBLE
        tvSearchMessage.visibility = View.GONE
        tvUnknownLabels.visibility = View.GONE
        rvApps.visibility = View.GONE

        searchExecutor.execute {
            val result = riskChecker.getAppsByPermissions(labels)

            mainHandler.post {
                btnSearchApps.isEnabled = true
                progressBarSearch.visibility = View.GONE

                if (result.unknownLabels.isNotEmpty()) {
                    tvUnknownLabels.text = "Not recognised: " + result.unknownLabels.joinToString(", ")
                    tvUnknownLabels.visibility = View.VISIBLE
                } else {
                    tvUnknownLabels.visibility = View.GONE
                }

                if (result.apps.isEmpty()) {
                    tvSearchMessage.text = "No matching apps found for specified permissions."
                    tvSearchMessage.visibility = View.VISIBLE
                    rvApps.visibility = View.GONE
                } else {
                    tvSearchMessage.visibility = View.GONE
                    rvApps.visibility = View.VISIBLE
                    appAdapter.submitList(result.apps)
                }
            }
        }
    }
}
