# PulpoAR LipFinder Android Integration

This is a demo showcasing PulpoAR's LipFinder technology with WebView integration for Android applications. This example demonstrates the recommended approach for integrating LipFinder in mobile apps with **real-time event logging**.

## 💡 Integration Strategy & Best Practices

- **Modal/Overlay is Recommended**: LipFinder is a self-contained, full-screen mobile experience. For the best user experience on a parent mobile app, it's recommended to present it within a **modal**, **bottom sheet**, or a similar overlay that can be opened and closed. This demo uses a `BottomSheetDialogFragment` for this purpose.
- **Designed for a Full-Screen Mobile Viewport**: The LipFinder app is fully responsive, but it is designed and optimized for a standard mobile phone viewport.
    - **On Phones**: It should always be presented in a full-screen container. It will adapt automatically to fill the space correctly.
    - **On Larger Screens (e.g., Tablets)**: While the content is responsive, the optimal user experience is achieved by presenting it in a phone-sized modal, simulating a typical mobile viewport (the web version, for example, targets a `375x623px` container on desktop). Stretching the experience to fill a large tablet screen is not the intended use case.
- **Use `reset()` Action**: When using a persistent container like a bottom sheet, use the `reset()` action to programmatically reset the LipFinder experience to its initial state when the sheet is closed. This ensures a fresh start for the user every time they open it.

## 📱 App Structure

The app features a modern, user-friendly design:
- **Welcome Screen**: Displays a beautiful landing page with a "Open Lip Finder" button
- **Event Log**: Real-time event logging system showing all events and actions
- **Clear Log**: Button to clear the event log
- **Bottom Sheet**: When the button is clicked, the Lip Finder WebView opens as a full-screen bottom sheet with:
  - Header with title and close button
  - Full WebView integration
  - Camera permissions handling
  - Smooth animations and transitions

## 🎯 Features

- ✅ 8 LipFinder events (matching HTML/JS example)
- ✅ 3 Actions (changeLanguage, updateProducts, reset)
- ✅ Real-time event logging UI
- ✅ Android WebView detection and support
- ✅ Pretty-printed JSON payloads
- ✅ Auto-scrolling event list
- ✅ Material Design components

## 📋 Permissions Setup

### 1. Setup Permissions in AndroidManifest.xml

```xml
<uses-feature android:name="android.hardware.camera" />
<uses-feature android:name="android.hardware.camera.autofocus" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.CAMERA" />

<application
    ...
    android:usesCleartextTraffic="true">
</application>
```

### 2. Configure Runtime Camera Permissions

The app handles runtime camera permissions automatically. When the WebView requests camera access via `navigator.mediaDevices.getUserMedia()`, the app will:

1. Check if camera permission is already granted
2. If not granted, show the Android permission dialog to the user
3. Grant or deny the WebView request based on the user's choice

**Important**: Make sure your MainActivity forwards permission results to the bottom sheet:

```kotlin
override fun onRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String>,
    grantResults: IntArray
) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    // Forward permission results to the bottom sheet
    pulpoARBottomSheet?.onRequestPermissionsResult(requestCode, permissions, grantResults)
}
```

## 🌐 Platform-Specific URLs

For the `webView.loadUrl()` method, use the appropriate URL for your application.

- **For Mobile Applications:**
  ```kotlin
  webView.loadUrl("https://lip-finder.pulpoar.com/beymen-app")
  ```
- **For Web Applications:**
  ```kotlin
  webView.loadUrl("https://lip-finder.pulpoar.com/beymen-web")
  ```

## 🎪 SDK Events

The following events are supported (matching the HTML/JS example):

### Event List

```kotlin
enum class Events {
    onReady,        // SDK is ready to use
    onError,        // An error occurred
    onPathChange,   // User navigated to a different page
    onAddToCart,    // User added a product to cart
    onGoToProduct,  // User clicked to view product details
    onTryOn,        // User tried on a product
    onGdprApprove,  // User approved GDPR
    onTakePhoto,    // User took a photo
}
```

### Event Implementation

```kotlin
@JavascriptInterface
fun onReady(payload: String) {
    Log.d("PulpoAR", "✅ onReady: $payload")
    MainActivity.instance?.logEvent("onReady", payload)
}

@JavascriptInterface
fun onPathChange(payload: String) {
    Log.d("PulpoAR", "🔄 onPathChange: $payload")
    MainActivity.instance?.logEvent("onPathChange", payload)
}

@JavascriptInterface
fun onAddToCart(payload: String) {
    Log.d("PulpoAR", "🛒 onAddToCart: $payload")
    MainActivity.instance?.logEvent("onAddToCart", payload)
}

// ... other events
```

### Event Payloads

**onReady:**
```json
{
  "ready": true
}
```

**onPathChange:**
```json
{
  "referer": "onboarding-1",
  "path": "onboarding-2"
}
```

**onAddToCart:**
```json
{
  "productId": "abc-123",
  "variantId": "def-456",
  "productName": "Product Name",
  "brand": "Brand Name",
  "image": "https://...",
  "webUrl": "https://..."
}
```

**onTryOn:**
```json
{
  "productId": "abc-123",
  "variantId": "def-456",
  "productName": "Product Name",
  "brand": "Brand Name"
}
```

## 🎬 Actions

Actions allow you to control and manipulate the plugin's behavior programmatically.

### Action List

| Action | Parameters | Description |
| :--- | :--- | :--- |
| `changeLanguage` | Language code `string` (e.g., "en", "tr") | Changes the UI language of the experience dynamically. |
| `updateProducts` | `List<ProductUpdate>` | Updates product properties: availability, pricing, and VTO. |
| `reset` | `undefined` | Resets the LipFinder experience to its initial state. Ideal for modals. |


### changeLanguage

Changes the display language of the experience dynamically.

```kotlin
fun changeLanguage(lang: String) {
    val message = JSONObject().apply {
        put("name", "changeLanguage")
        put("payload", lang)
        put("source", "@pulpoar/plugin-sdk")
    }
    
    val jsCode = "window.postMessage(${message}, '*');"
    webView.evaluateJavascript(jsCode, null)
}
```

**Usage:**
```kotlin
pulpoARBottomSheet?.changeLanguage("en")
```

### updateProducts

Updates product properties: availability status, pricing, and VTO availability.

```kotlin
data class ProductUpdate(
    val id: String,
    val name: String? = null,
    val available: Boolean? = null,
    val price: Double? = null,
    val vtoAvailable: Boolean? = null
)

fun updateProducts(products: List<ProductUpdate>) {
    val productsArray = ProductUpdate.toJsonArray(products)
    val message = JSONObject().apply {
        put("name", "updateProducts")
        put("payload", productsArray)
        put("source", "@pulpoar/plugin-sdk")
    }
    
    val jsCode = "window.postMessage(${message}, '*');"
    webView.evaluateJavascript(jsCode, null)
}
```

**Usage:**
```kotlin
pulpoARBottomSheet?.updateProducts(listOf(
    ProductUpdate(id = "abc-123", available = false),
    ProductUpdate(id = "def-456", price = 29.99, vtoAvailable = false)
))
```

### reset

Resets the LipFinder experience to its initial state. This is highly recommended to call when you close the modal or bottom sheet to ensure the user gets a fresh experience the next time they open it.

```kotlin
fun reset() {
    val message = JSONObject().apply {
        put("name", "reset")
        put("source", "@pulpoar/plugin-sdk")
    }
    
    val jsCode = "window.postMessage(${message}, '*');"
    webView.evaluateJavascript(jsCode, null)
}
```

**Usage:**
```kotlin
// Call this when the close button on the bottom sheet is clicked
pulpoARBottomSheet?.reset()
```

## 🎨 Event Logging UI

The app includes a beautiful event logging system that displays events in real-time:

### MainActivity Event Logging

```kotlin
fun logEvent(eventName: String, payload: String) {
    runOnUiThread {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        
        // Format JSON payload for better readability
        val formattedPayload = try {
            val jsonObject = org.json.JSONObject(payload)
            jsonObject.toString(2) // Pretty print with 2 spaces
        } catch (e: Exception) {
            payload
        }
        
        val event = EventLogItem(timestamp, eventName, formattedPayload)
        eventLogAdapter.addEvent(event)
        recyclerView.smoothScrollToPosition(0)
    }
}
```

### Event Card Layout

Each event is displayed in a Material Card with:
- **Timestamp** (HH:mm:ss format)
- **Event Name** (bold, blue color)
- **Payload** (formatted JSON, monospace font)

## 🚀 WebView Setup

### Localization (Language Support)

You can set the language of the LipFinder experience in two ways:

1.  **URL Parameter (on initialization)**: Append the `?lang` query parameter to the `src` URL. This is the simplest way to set the language when the WebView is first loaded.
    ```kotlin
    // Example of setting the initial language to Turkish on load
    webView.loadUrl("https://lip-finder.pulpoar.com/beymen-app?lang=tr")
    ```

2.  **`changeLanguage` Action (dynamically)**: Use the `changeLanguage` action (described in the Actions section) to switch the language of the experience at any time after it has loaded. This is useful for allowing users to change the language from a settings menu within your app.
    ```kotlin
    // Example of changing the language to English dynamically
    pulpoARBottomSheet?.changeLanguage("en")
    ```

Supported language codes include `en` (English) and `tr` (Turkish).


### Initialize WebView with AndroidInterface

```kotlin
private fun initializeWebView() {
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        allowFileAccess = true
        allowContentAccess = true
        mediaPlaybackRequiresUserGesture = false
    }

    // Inject AndroidInterface - lip-finder will detect it automatically
    webView.addJavascriptInterface(SDKInterface(), "AndroidInterface")
    sdk = SDKInterface()
    
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            
            // Subscribe to all LipFinder events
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
            ) { data -> Log.i(TAG, "📡 SDK script injected: $data") }
        }
    }
    
    webView.loadUrl("https://lip-finder.pulpoar.com/beymen-app")
}
```

## 🌐 LipFinder SDK Android WebView Support

The LipFinder app automatically detects Android WebView and uses `AndroidInterface` instead of postMessage:

**emitter.ts (LipFinder)**
```typescript
function isAndroidWebView(): boolean {
  const hasAndroidInterface = typeof window.AndroidInterface !== "undefined";
  if (hasAndroidInterface) {
    console.log("🤖 [LipFinder SDK] Android WebView detected!");
  }
  return hasAndroidInterface;
}

export function postMessageToParent(message: SDKMessage): void {
  // 🤖 Android WebView: Use AndroidInterface
  if (isAndroidWebView()) {
    const androidInterface = window.AndroidInterface;
    const { name, payload } = message;
    const payloadStr = JSON.stringify(payload || {});
    
    if (typeof androidInterface[name] === "function") {
      androidInterface[name](payloadStr);
      console.log(`✅ Event sent to Android: ${name}`, payload);
    }
    return;
  }
  
  // 🌐 Browser iframe: Use postMessage
  if (window.self !== window.parent) {
    window.parent.postMessage(message, "*");
  }
}
```

## 📦 Dependencies

Add these dependencies to your `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.fragment:fragment-ktx:1.6.2")
}
```

## 🧪 Testing

### Local Development

1. Start the LipFinder dev server:
```bash
cd lip-finder
npm run dev
```

2. Update the URL in `PulpoARBottomSheet.kt`:
```kotlin
// For Android Emulator
webView.loadUrl("http://10.0.2.2:5173?lang=tr")

// For Real Device (use your computer's IP)
webView.loadUrl("http://192.168.1.X:5173?lang=tr")
```

3. Run the Android app and check Logcat:
```
Filter: tag:PulpoAR OR tag:EVENT_TEST
```

### Chrome DevTools Debugging

1. Enable WebView debugging (already enabled in code):
```kotlin
WebView.setWebContentsDebuggingEnabled(true)
```

2. Open Chrome: `chrome://inspect`
3. Find your WebView and click "inspect"
4. Check Console for:
   - `🤖 [LipFinder SDK] Android WebView detected!`
   - `✅ Event sent to Android: onReady`

## 📱 UI Screenshots

```
┌────────────────────────────────────┐
│  🎨 Lip Finder Demo                │
│  Event'leri gerçek zamanlı izleyin │
│                                    │
│  [  Lip Finder'ı Aç  ]            │
└────────────────────────────────────┘

┌────────────────────────────────────┐
│  [  Clear Log  ]                   │
└────────────────────────────────────┘

┌────────────────────────────────────┐
│  Event Log                         │
│                                    │
│  22:21:43 - onReady:              │
│  {                                 │
│    "ready": true                   │
│  }                                 │
│                                    │
│  22:21:45 - onPathChange:         │
│  {                                 │
│    "referer": "onboarding-1",     │
│    "path": "onboarding-2"          │
│  }                                 │
└────────────────────────────────────┘
```

## 🔗 Related Files

- `MainActivity.kt` - Main activity with event logging UI
- `PulpoARBottomSheet.kt` - Bottom sheet with WebView
- `SDKInterface.kt` - JavaScript interface for events
- `Actions.kt` - Actions to control LipFinder
- `Events.kt` - Event enum
- `EventLogAdapter.kt` - RecyclerView adapter for event log
- `EventLogItem.kt` - Event data class
- `ProductUpdate.kt` - Product update data class

## 📚 Resources

- [PulpoAR Plugin SDK](https://github.com/pulpoar/plugin-sdk)
- [HTML/JS Example](../lip-finder-example/html-js/)
- [LipFinder App](../lip-finder/)

## 🤝 Support

For questions or issues, please contact PulpoAR support.
