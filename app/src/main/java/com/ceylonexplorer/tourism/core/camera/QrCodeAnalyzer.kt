package com.ceylonexplorer.tourism.core.camera

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.ceylonexplorer.tourism.core.common.Constants
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

class QrCodeAnalyzer(
    private val onDestinationQrScanned: (destinationId: String) -> Unit,
    private val onError: (String) -> Unit = {}
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()
    private var isScanningEnabled = true

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null && isScanningEnabled) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        if (barcode.valueType == Barcode.TYPE_URL || barcode.valueType == Barcode.TYPE_TEXT) {
                            val rawValue = barcode.rawValue ?: continue
                            if (rawValue.startsWith(Constants.QR_DEEP_LINK_SCHEME)) {
                                val destinationId = rawValue.removePrefix(Constants.QR_DEEP_LINK_SCHEME).trim()
                                if (destinationId.isNotEmpty()) {
                                    isScanningEnabled = false
                                    onDestinationQrScanned(destinationId)
                                    break
                                }
                            }
                        }
                    }
                }
                .addOnFailureListener { e ->
                    onError(e.localizedMessage ?: "Scanning failed")
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    fun resumeScanning() {
        isScanningEnabled = true
    }
}
