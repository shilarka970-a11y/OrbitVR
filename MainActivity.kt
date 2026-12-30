
package com.shilarka.orbitvr

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.*
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private lateinit var preview: PreviewView
    private lateinit var overlay: GestureOverlay
    private lateinit var status: TextView
    private val executor = Executors.newSingleThreadExecutor()

    private val permission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera()
        else status.text = "Camera permission required"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)

        preview = PreviewView(this)
        preview.scaleType = PreviewView.ScaleType.FILL_CENTER
        root.addView(preview)

        overlay = GestureOverlay(this)
        root.addView(overlay)

        val panel = LinearLayout(this)
        panel.orientation = LinearLayout.VERTICAL
        panel.setPadding(24, 20, 24, 20)
        panel.setBackgroundColor(Color.argb(220, 20, 15, 40))

        val title = TextView(this)
        title.text = "✦ ORBIT VR"
        title.textSize = 25f
        title.setTextColor(Color.CYAN)
        panel.addView(title)

        status = TextView(this)
        status.text = "Initializing OrbitVR..."
        status.setTextColor(Color.WHITE)
        panel.addView(status)

        val draw = Button(this)
        draw.text = "Toggle Air Drawing"
        draw.setOnClickListener { overlay.drawing = !overlay.drawing }
        panel.addView(draw)

        val clear = Button(this)
        clear.text = "Clear Drawing"
        clear.setOnClickListener { overlay.clearDrawing() }
        panel.addView(clear)

        val browser = Button(this)
        browser.text = "Open Browser"
        browser.setOnClickListener {
            val intent = android.content.Intent(
                android.content.Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.google.com")
            )
            startActivity(intent)
        }
        panel.addView(browser)

        val params = FrameLayout.LayoutParams(
            300.dp(), FrameLayout.LayoutParams.WRAP_CONTENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.setMargins(20, 100, 20, 20)
        root.addView(panel, params)

        setContentView(root)

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) startCamera()
        else permission.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)

        future.addListener({
            val provider = future.get()

            val cameraPreview = Preview.Builder().build()
            cameraPreview.setSurfaceProvider(preview.surfaceProvider)

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(
                    ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                ).build()

            analysis.setAnalyzer(executor) { image ->
                // Hand tracking integration goes here.
                image.close()
            }

            provider.unbindAll()
            provider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_FRONT_CAMERA,
                cameraPreview,
                analysis
            )

            status.text = "Camera active"
        }, ContextCompat.getMainExecutor(this))
    }

    private fun Int.dp(): Int =
        (this * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
    }
}

class GestureOverlay(context: android.content.Context) : View(context) {

    var drawing = false
    private val paths = mutableListOf<Path>()
    private var currentPath: Path? = null

    private val paint = Paint().apply {
        color = Color.CYAN
        strokeWidth = 5f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paths.forEach { canvas.drawPath(it, paint) }
        currentPath?.let { canvas.drawPath(it, paint) }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                if (drawing) {
                    currentPath = Path().apply {
                        moveTo(event.x, event.y)
                    }
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                currentPath?.lineTo(event.x, event.y)
                invalidate()
                return true
            }

            MotionEvent.ACTION_UP -> {
                currentPath?.let { paths.add(it) }
                currentPath = null
                invalidate()
                return true
            }
        }
        return true
    }

    fun clearDrawing() {
        paths.clear()
        currentPath = null
        invalidate()
    }
}
