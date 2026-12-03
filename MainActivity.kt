package com.smkpamor.exam

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar

    private val examUrl = "https://sas.tkjpamor.my.id"
    private val allowedHost = "sas.tkjpamor.my.id"
    private val customUserAgentSuffix = " ExamPamorSafeBrowser/1.0"

    private var pelanggaranCount = 0
    private var sedangMeninggalkanAplikasi = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webViewExam)
        progressBar = findViewById(R.id.progressBar)

        sembunyikanSystemBars()
        blokirTombolBack()
        setupWebView()

        webView.loadUrl(examUrl)
        cobaMulaiLockTask()
    }

    private fun cobaMulaiLockTask() {
        try {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (am.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
                    startLockTask()
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun sembunyikanSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )
        }
    }

    private fun blokirTombolBack() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                Toast.makeText(
                    this@MainActivity,
                    "Tombol kembali dinonaktifkan selama ujian.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            setSupportMultipleWindows(false)
            javaScriptCanOpenWindowsAutomatically = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            userAgentString = (userAgentString ?: "") + customUserAgentSuffix
        }

        webView.isLongClickable = false
        webView.setOnLongClickListener { true }
        webView.setOnCreateContextMenuListener { _, _, _ -> }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress in 1..99) {
                    progressBar.visibility = View.VISIBLE
                    progressBar.progress = newProgress
                } else {
                    progressBar.visibility = View.GONE
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val targetUrl = request?.url ?: return true
                val host = targetUrl.host?.lowercase() ?: ""
                val scheme = targetUrl.scheme?.lowercase() ?: ""

                val isAllowed = (scheme == "https" || scheme == "http") &&
                    (host == allowedHost || host.endsWith(".$allowedHost"))

                if (!isAllowed) {
                    Toast.makeText(
                        this@MainActivity,
                        "Akses ke situs/aplikasi luar diblokir!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return true
                }
                return false
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressBar.visibility = View.GONE
                view?.evaluateJavascript(
                    """
                    (function() {
                        document.addEventListener('contextmenu', function(e) { e.preventDefault(); }, true);
                        document.addEventListener('selectstart', function(e) { e.preventDefault(); }, true);
                    })();
                    """.trimIndent(),
                    null
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        sedangMeninggalkanAplikasi = true
    }

    override fun onResume() {
        super.onResume()
        sembunyikanSystemBars()
        if (sedangMeninggalkanAplikasi) {
            sedangMeninggalkanAplikasi = false
            pelanggaranCount += 1
            tampilkanPeringatanPelanggaran()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            sembunyikanSystemBars()
        }
    }

    private fun tampilkanPeringatanPelanggaran() {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle("Peringatan Ujian")
            .setMessage(
                "Anda terdeteksi meninggalkan halaman ujian!\n" +
                    "Jumlah pelanggaran terdeteksi: $pelanggaranCount kali.\n\n" +
                    "Tetap berada di aplikasi ujian hingga selesai."
            )
            .setCancelable(false)
            .setPositiveButton("Kembali ke Ujian") { dialog, _ ->
                dialog.dismiss()
                sembunyikanSystemBars()
                cobaMulaiLockTask()
            }
            .show()
    }

    override fun onDestroy() {
        webView.stopLoading()
        webView.destroy()
        super.onDestroy()
    }
}
