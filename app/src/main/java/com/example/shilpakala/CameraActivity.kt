package com.example.shilpakala

import android.content.ContentValues
import android.graphics.*
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.shilpakala.R   // ✅ IMPORTANT FIX

class CameraActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CameraScreen()
        }
    }
}

@Composable
fun CameraScreen() {

    val context = LocalContext.current
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    var productName by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }
    var woodType by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->

                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({

                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val capture = ImageCapture.Builder().build()
                    imageCapture = capture

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            context as ComponentActivity,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            capture
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )

        // INPUT PANEL
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .background(
                    ComposeColor.Black.copy(alpha = 0.7f),
                    RoundedCornerShape(12.dp)
                )
                .padding(12.dp)
        ) {

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Product Name", color = ComposeColor.White) },
                textStyle = TextStyle(color = ComposeColor.White)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = productPrice,
                onValueChange = { productPrice = it },
                label = { Text("Price", color = ComposeColor.White) },
                textStyle = TextStyle(color = ComposeColor.White)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = woodType,
                onValueChange = { woodType = it },
                label = { Text("Wood Type", color = ComposeColor.White) },
                textStyle = TextStyle(color = ComposeColor.White)
            )
        }

        // CAPTURE BUTTON
        Button(
            onClick = {

                val capture = imageCapture ?: return@Button

                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "photo_${System.currentTimeMillis()}.jpg")
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/ShilpaKala")
                }

                val outputOptions = ImageCapture.OutputFileOptions.Builder(
                    context.contentResolver,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                ).build()

                capture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {

                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {

                            val uri = output.savedUri ?: return

                            try {
                                val inputStream = context.contentResolver.openInputStream(uri)
                                val bitmap = BitmapFactory.decodeStream(inputStream) ?: return

                                val mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
                                val canvas = Canvas(mutableBitmap)

                                // LOGO
                                val logo = BitmapFactory.decodeResource(
                                    context.resources,
                                    R.drawable.logo
                                )

                                val maxWidth = 450
                                val ratio = logo.height.toFloat() / logo.width
                                val newHeight = (maxWidth * ratio).toInt()

                                val scaledLogo = Bitmap.createScaledBitmap(
                                    logo,
                                    maxWidth,
                                    newHeight,
                                    true
                                )

                                canvas.drawBitmap(
                                    scaledLogo,
                                    mutableBitmap.width - scaledLogo.width - 30f,
                                    30f,
                                    null
                                )

                                // BACKGROUND PANEL
                                val bgPaint = Paint().apply {
                                    color = Color.BLACK
                                    alpha = 170
                                }

                                val panelHeight = 380f

                                canvas.drawRect(
                                    0f,
                                    mutableBitmap.height - panelHeight,
                                    mutableBitmap.width.toFloat(),
                                    mutableBitmap.height.toFloat(),
                                    bgPaint
                                )

                                val titlePaint = Paint().apply {
                                    color = Color.WHITE
                                    textSize = 85f
                                    isFakeBoldText = true
                                    isAntiAlias = true
                                }

                                val subPaint = Paint().apply {
                                    color = Color.LTGRAY
                                    textSize = 65f
                                    isAntiAlias = true
                                }

                                canvas.drawText(
                                    productName.ifEmpty { "Product" },
                                    50f,
                                    mutableBitmap.height - 220f,
                                    titlePaint
                                )

                                canvas.drawText(
                                    "₹ ${productPrice.ifEmpty { "0" }}",
                                    50f,
                                    mutableBitmap.height - 120f,
                                    titlePaint
                                )

                                canvas.drawText(
                                    woodType.ifEmpty { "Wood Type" },
                                    50f,
                                    mutableBitmap.height - 40f,
                                    subPaint
                                )

                                context.contentResolver.openOutputStream(uri)?.use {
                                    mutableBitmap.compress(
                                        Bitmap.CompressFormat.JPEG,
                                        100,
                                        it
                                    )
                                }

                                Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()

                            } catch (e: Exception) {
                                e.printStackTrace()
                                Toast.makeText(context, "Error processing image", Toast.LENGTH_SHORT).show()
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            exception.printStackTrace()
                            Toast.makeText(context, "Capture failed", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Text("Capture")
        }
    }
}