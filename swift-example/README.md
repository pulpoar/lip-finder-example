# PulpoAR LipFinder Swift (iOS) Integration Example

This project demonstrates how to integrate the PulpoAR LipFinder web application into a native Swift iOS application using `WKWebView`. It showcases a robust communication bridge based on the `postMessage` API for handling events and actions between the native code and the web content.

## Integration Strategy & Best Practices

To ensure a seamless user experience, we recommend the following integration patterns:

### 1. Modal / Sheet Presentation
The LipFinder experience is designed to be a focused, temporary part of your application's flow. Presenting it within a modal view (a "sheet" in SwiftUI terms) is the ideal approach. This keeps the user within the context of your app while they interact with the LipFinder.

### 2. Full-Screen Viewport
For the best visual experience on mobile devices, the WebView should occupy the full screen. On larger screens like iPads or in a desktop browser, it can be displayed within a modal of a specific size (e.g., `375px × 623px`).

### 3. State Management with `reset()`
When the user closes the LipFinder modal, it's crucial to reset its internal state. This ensures that the next time they open it, they start with a clean, fresh experience. You should call the `reset()` action in the `onDismiss` handler of your sheet.

## App Structure

The example app consists of three main components:
- **Welcome Screen**: The initial view that contains a button to open the LipFinder.
- **Event Log**: A real-time list on the welcome screen that displays all events and actions sent to and from the WebView. This is invaluable for debugging and understanding the communication flow.
- **Modal Sheet**: The view that presents the `PulpoARView` (our `WKWebView` wrapper) when the user decides to open the LipFinder.

## Running This Example

### Requirements
- A Mac with **Xcode** installed.
- **CocoaPods** for dependency management. If you don't have it, install it with:
  ```bash
  sudo gem install cocoapods
  ```

### Steps
1. **Clone the repository.**
2. **Navigate to the project directory** in your terminal:
   ```bash
   cd lip-finder-examples-mobil-v4/swift-example
   ```
3. **Install dependencies:**
   ```bash
   pod install
   ```
4. **Open the project in Xcode.** **Important:** Always open the `.xcworkspace` file, not the `.xcodeproj` file.
   ```bash
   open swift-example.xcworkspace
   ```
5. **Select a simulator or connect a physical device** and click the "Run" button in Xcode.

## Required Integration Steps

### Camera Permissions
The LipFinder requires camera access. You must provide a usage description in your app's `Info.plist` file.

1. Open `Info.plist` in your Xcode project.
2. Add a new key: `Privacy - Camera Usage Description`.
3. Set its value to a string explaining why your app needs camera access (e.g., "To provide a live virtual try-on experience").

```xml
<!-- In Info.plist -->
<key>NSCameraUsageDescription</key>
<string>To provide a live virtual try-on experience.</string>
```

## Platform-Specific URLs

Use the following URLs for the LipFinder application:

- **For Mobile Integrations (iOS/Android):** `https://lip-finder.pulpoar.com/beymen-app`
- **For Web Integrations (Desktop/Mobile Web):** `https://lip-finder.pulpoar.com/beymen`

## Usage Example (`ContentView.swift`)

Here is a simplified example of how to set up the `PulpoARView`, handle events, and trigger actions.

```swift
import SwiftUI

struct ContentView: View {
    @State private var isSheetPresented = false
    private var pulpoARView: PulpoARView
    private var actions: Actions?

    init() {
        // 1. Define event handlers
        let events = Events(
            onReady: { payload in print("LipFinder is Ready: \(payload)") },
            onAddToCart: { payload in print("Add to Cart: \(payload)") }
            // ... other events
        )
        
        // 2. Create the view with the events
        self.pulpoARView = PulpoARView(props: PulpoARProps(events: events))
        
        // 3. Initialize actions to communicate with the view
        self.actions = Actions(webView: self.pulpoARView)
    }

    var body: some View {
        Button("Open Lip Finder") {
            isSheetPresented = true
        }
        .sheet(isPresented: $isSheetPresented, onDismiss: {
            // 4. Reset the state when the sheet is dismissed
            actions?.reset()
        }) {
            // 5. Present the view in a sheet
            pulpoARView
        }
    }
}
```

## Localization (Language Support)
You can set the initial language of the LipFinder in two ways:

1.  **URL Parameter**: Append the `lang` query parameter to the URL. This is the simplest method for setting the language on load.
    - `.../beymen-app?lang=tr` (for Turkish)
    - `.../beymen-app?lang=en` (for English)

2.  **`changeLanguage` Action**: Call this action at any time after the `onReady` event has fired to change the language dynamically.

    ```swift
    // After onReady
    actions?.changeLanguage(lang: "en")
    ```

## SDK Events

Events are sent from the LipFinder WebView to your native Swift app. You can listen to them by providing closures in the `Events` struct. The payload for each event is a `String` containing a JSON object.

| Event           | Payload Structure (as JSON String)                               | Description                                             |
|-----------------|------------------------------------------------------------------|---------------------------------------------------------|
| `onReady`       | `"{ "ready": true }"`                                            | Fired when the LipFinder is loaded and ready to interact. |
| `onError`       | `"{ "error": "...", "code": "..." }"`                            | Fired on critical errors.                               |
| `onPathChange`  | `"{ "path": "/some-path", "referer": "/previous-path" }"`         | Fired when the internal route changes.                  |
| `onAddToCart`   | `"{ "product": { ... } }"`                                       | Fired when the user adds a product to the cart.         |
| `onGoToProduct` | `"{ "product": { ... } }"`                                       | Fired when the user clicks to view a product page.      |
| `onTryOn`       | `"{ "product": { ... } }"`                                       | Fired when the user virtually tries on a product.       |
| `onGdprApprove` | `"{ "approved": true }"`                                         | Fired when the user approves the GDPR consent.          |
| `onTakePhoto`   | `"{ "image": "data:image/jpeg;base64,..." }"`                    | Fired when the user takes a photo.                      |


## Actions

Actions are functions you can call from your native Swift app to control the LipFinder WebView. The `Actions` struct provides a convenient way to call these.

| Action             | Parameters                                       | Description                                                                 |
|--------------------|--------------------------------------------------|-----------------------------------------------------------------------------|
| `changeLanguage`   | `lang: String` (e.g., "en", "tr")                | Changes the language of the LipFinder UI dynamically.                       |
| `updateProducts`   | `products: [ProductUpdate]`                      | Updates properties of one or more products (e.g., availability, price).     |
| `reset`            | None                                             | Resets the LipFinder to its initial state. Essential for a clean UX.        |

### Example: Calling Actions

```swift
// In your view or view model
let fakeProducts = [
    ProductUpdate(id: "product-sku-123", available: false),
    ProductUpdate(id: "product-sku-456", price: 129.99, vtoAvailable: true)
]

// Call actions after onReady
actions?.updateProducts(products: fakeProducts)
actions?.changeLanguage(lang: "tr")
```

