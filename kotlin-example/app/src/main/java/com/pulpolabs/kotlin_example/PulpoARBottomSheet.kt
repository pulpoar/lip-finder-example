package com.pulpolabs.kotlin_example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.pulpolabs.kotlin_example.data.Events

class PulpoARBottomSheet : BottomSheetDialogFragment() {
    private var uploadMessage: ValueCallback<Array<Uri>>? = null
    private lateinit var webView: WebView
    private lateinit var actions: Actions
    private val FILE_CHOOSER_RESULT_CODE = 1
    private val CAMERA_PERMISSION_REQUEST_CODE = 2
    private lateinit var sdk: SDKInterface
    private var pendingPermissionRequest: PermissionRequest? = null
    private val handler = Handler(Looper.getMainLooper())
    
    companion object {
        const val TAG = "PulpoARBottomSheet"
        const val TEST_DELAY = 2000L // 2 seconds delay (matching HTML/JS example)
        
        // Fake test products (matching HTML/JS example)
        val FAKE_PRODUCT_UPDATES = listOf(
            ProductUpdate(
                id = "5c0408e2-bb22-483e-86c6-aec6882f903d",
                name = "Test Product - Out of Stock",
                available = false
            ),
            ProductUpdate(
                id = "9dfcf99a-511f-4409-9bdc-1f1c4fe774f1",
                name = "Test Product - No Virtual Try-On",
                vtoAvailable = false
            )
        )
        
        fun newInstance(): PulpoARBottomSheet {
            return PulpoARBottomSheet()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Full screen bottom sheet style
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.bottom_sheet_pulpoar, container, false)
        
        webView = view.findViewById(R.id.webView)
        val closeButton = view.findViewById<ImageButton>(R.id.closeButton)
        
        closeButton.setOnClickListener {
            dismiss()
        }
        
        initializeWebView()
        actions = Actions(webView)
        
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Make the bottom sheet full screen
        val bottomSheet = dialog?.findViewById<View>(
            com.google.android.material.R.id.design_bottom_sheet
        )
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.peekHeight = 0
            behavior.isDraggable = false
            
            // Set the bottom sheet to full height
            it.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        }
    }

    private fun initializeWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            mediaPlaybackRequiresUserGesture = false
            domStorageEnabled = true
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                Log.d("PulpoAR", "Permission requested: ${request.resources.joinToString()}")

                val permissions = request.resources
                val cameraPermissionNeeded = permissions.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)

                if (cameraPermissionNeeded) {
                    if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {
                        Log.d("PulpoAR", "Camera permission already granted, granting WebView request")
                        request.grant(request.resources)
                    } else {
                        Log.d("PulpoAR", "Requesting camera permission from user")
                        pendingPermissionRequest = request
                        ActivityCompat.requestPermissions(
                            requireActivity(),
                            arrayOf(Manifest.permission.CAMERA),
                            CAMERA_PERMISSION_REQUEST_CODE
                        )
                    }
                } else {
                    Log.d("PulpoAR", "Non-camera permission, granting directly")
                    request.grant(request.resources)
                }
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                uploadMessage = filePathCallback

                val pickIntent = Intent(Intent.ACTION_GET_CONTENT)
                pickIntent.type = "image/*"
                pickIntent.addCategory(Intent.CATEGORY_OPENABLE)

                val chooserIntent = Intent(Intent.ACTION_CHOOSER)
                chooserIntent.putExtra(Intent.EXTRA_INTENT, pickIntent)
                chooserIntent.putExtra(Intent.EXTRA_TITLE, "Select Source")

                startActivityForResult(chooserIntent, FILE_CHOOSER_RESULT_CODE)
                return true
            }
        }
        
        webView.addJavascriptInterface(SDKInterface(), "AndroidInterface")
        sdk = SDKInterface()
        
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                
                Log.i(TAG, "✅ Page loaded: $url")

                // Subscribe to all LipFinder events (matching HTML/JS example)
                webView.evaluateJavascript(
                    sdk.getInitialSDKScript(
                        listOf(
                            Events.onReady,
                            Events.onError,
                            Events.onPathChange,
                            Events.onAddToCart,
                            Events.onGoToProduct,
                            Events.onTryOn,
                            Events.onGdprApprove,
                            Events.onTakePhoto,
                        )
                    )
                ) { data -> 
                    Log.i(TAG, "📡 SDK script injected: $data")
                    
                    // Run auto-tests after SDK is ready (matching HTML/JS example)
                    handler.postDelayed({ runAutoTests() }, 500)
                }
            }
        }
        
         webView.loadUrl("http://192.168.43.200:5173/")
    }

    /**
     * Run automatic tests after SDK is ready (matching HTML/JS example)
     */
    private fun runAutoTests() {
        Log.d(TAG, "🧪 Running auto-tests...")
        
        // Test 2: Product availability updates (after 2 seconds)
        handler.postDelayed({ testProductUpdates() }, TEST_DELAY)
    }
    
    /**
     * Test product availability actions
     */
    private fun testProductUpdates() {
        Log.d(TAG, "🧪 Testing updateProducts action with ${FAKE_PRODUCT_UPDATES.size} products...")
        if (::actions.isInitialized) {
            actions.updateProducts(FAKE_PRODUCT_UPDATES)
        }
    }

    /**
     * Change the display language
     * @param lang: Language code (e.g., "en", "tr")
     */
    fun changeLanguage(lang: String) {
        if (::actions.isInitialized) {
            actions.changeLanguage(lang)
        }
    }

    /**
     * Update product properties (availability, price, VTO)
     * @param products: List of products to update
     */
    fun updateProducts(products: List<ProductUpdate>) {
        if (::actions.isInitialized) {
            actions.updateProducts(products)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            pendingPermissionRequest?.let { request ->
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d("PulpoAR", "Camera permission granted by user, granting WebView request")
                    request.grant(request.resources)
                } else {
                    Log.d("PulpoAR", "Camera permission denied by user, denying WebView request")
                    request.deny()
                }
            }
            pendingPermissionRequest = null
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_CHOOSER_RESULT_CODE && resultCode == Activity.RESULT_OK) {
            val results = data?.data?.let { arrayOf(it) }
            uploadMessage?.onReceiveValue(results)
            uploadMessage = null
        } else {
            uploadMessage?.onReceiveValue(null)
            uploadMessage = null
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        // Clean up handler callbacks
        handler.removeCallbacksAndMessages(null)
    }
}

