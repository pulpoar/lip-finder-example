# PulpoAR LipFinder React Native Integration

This is a demo showcasing PulpoAR's LipFinder technology with `react-native-webview` integration. This example demonstrates the recommended approach for integrating LipFinder in mobile apps with **real-time event logging**.

## 💡 Integration Strategy & Best Practices

- **Modal/Overlay is Recommended**: LipFinder is a self-contained, full-screen mobile experience. For the best user experience on a parent mobile app, it's recommended to present it within a **modal**, bottom sheet, or a similar overlay that can be opened and closed. This demo uses React Native's built-in `Modal` component.
- **Designed for a Full-Screen Mobile Viewport**: The LipFinder app is fully responsive, but it is designed and optimized for a standard mobile phone viewport.
    - **On Phones**: It should always be presented in a full-screen container.
    - **On Larger Screens (e.g., Tablets)**: The optimal user experience is achieved by presenting it in a phone-sized modal. Stretching the experience to fill a large tablet screen is not the intended use case.
- **Use `reset()` Action**: When using a persistent container like a modal, use the `reset()` action to programmatically reset the LipFinder experience to its initial state when the modal is closed. This ensures a fresh start for the user every time they open it.

## 📱 App Structure

The app features a modern, user-friendly design:
- **Welcome Screen**: A landing page with an "Open Lip Finder" button and a "Clear Log" button.
- **Event Log**: A real-time event logging system that displays all events and actions received from the LipFinder WebView.
- **Modal**: When the button is clicked, the Lip Finder WebView opens as a full-screen modal with a header containing a title and a close button.

## 🚀 Running This Example

### 1. Install Dependencies
```bash
npm install
```

### 2. Install iOS Pods (Mac users only)
If you are on a Mac and want to run the iOS app, you need to install the CocoaPods dependencies.
```bash
cd ios && pod install && cd ..
```

### 3. Run on a Device/Simulator

#### Android
(Requires an Android device connected via USB or a running Android Emulator)
```bash
npm run android
```

#### iOS (Mac Required)
(Requires a Mac with Xcode and CocoaPods installed)
```bash
npm run ios
```

## 📋 Required Integration Steps (Permissions)

For the camera to function correctly within the WebView, you must add the necessary permissions to your native project configuration.

### iOS (`Info.plist`)
In your `ios/[YourProjectName]/Info.plist` file, add the following:
```xml
<key>NSCameraUsageDescription</key>
<string>This app needs access to your camera to provide the virtual try-on experience.</string>
```

### Android (`AndroidManifest.xml`)
In `android/app/src/main/AndroidManifest.xml`, ensure the camera permission is present:
```xml
<uses-permission android:name="android.permission.CAMERA" />
```   
Also, for local development with HTTP URLs, ensure `usesCleartextTraffic` is enabled in the `<application>` tag:
```xml
<application
    ...
    android:usesCleartextTraffic="true">
</application>
```


## 🌐 Platform-Specific URLs

For the `WebView`'s `source` prop, use the appropriate URL for your application.

- **For Mobile Applications:**
  ```javascript
  const LIP_FINDER_URL = "https://lip-finder.pulpoar.com/beymen-app";
  ```
- **For Web Applications (if used in a web context):**
  ```javascript
  const LIP_FINDER_URL = "https://lip-finder.pulpoar.com/beymen-web";
  ```

## Usage Example (`App.tsx`)

This demo shows how to wrap the `<PulpoAR />` component in a Modal and handle its events and actions.

```tsx
import React, { useRef, useState } from 'react';
import { Button, Modal, SafeAreaView, View } from 'react-native';
import { PulpoAR } from './pulpoar';
import type { Actions, Events } from './pulpoar/types';

export default function App() {
  const actionsRef = useRef<Actions>(null);
  const [modalVisible, setModalVisible] = useState(false);

  const eventHandlers: Partial<Events> = {
    onReady: (payload) => console.log("onReady", payload),
    onPathChange: (payload) => console.log("onPathChange", payload),
    // ... other event handlers
  };

  return (
    <SafeAreaView>
      <Button title="Open Lip Finder" onPress={() => setModalVisible(true)} />
      <Modal visible={modalVisible} onRequestClose={() => setModalVisible(false)}>
        {/* Add a close button here */}
        <PulpoAR actionsRef={actionsRef} {...eventHandlers} />
      </Modal>
    </SafeAreaView>
  );
}
```

## 🌐 Localization (Language Support)

You can set the language of the LipFinder experience in two ways:

1.  **URL Parameter (on initialization)**: Append the `?lang` query parameter to the `uri` in the `source` prop. This is the simplest way to set the language when the WebView is first loaded.
    ```tsx
    // In pulpoar.tsx
    const LIP_FINDER_URL = "https://lip-finder.pulpoar.com/beymen-app?lang=tr";
    
    <WebView
      source={{ uri: LIP_FINDER_URL }}
      // ...
    />
    ```

2.  **`changeLanguage` Action (dynamically)**: Use the `changeLanguage` action to switch the language at any time after the `onReady` event has fired.
    ```tsx
    // In App.tsx, inside a function or useEffect
    actionsRef.current?.changeLanguage("en");
    ```

Supported language codes include `en` (English) and `tr` (Turkish).

## 🎪 SDK Events

The following events are supported and can be passed as props to the `<PulpoAR />` component.

| Event         | Payload                             | Description                                  |
| :------------ | :---------------------------------- | :------------------------------------------- |
| `onReady`     | `{ ready: true }`                   | Fired when the LipFinder app is ready.       |
| `onError`     | `any`                               | Fired when an error occurs.                  |
| `onPathChange`| `{ path: string, referer: string }` | Fired when the internal page changes.        |
| `onAddToCart` | `Product`                           | Fired when the user adds a product to the cart. |
| `onGoToProduct`| `Product`                           | Fired when the user clicks to see product details. |
| `onTryOn`     | `Product`                           | Fired when the user tries on a product.      |
| `onGdprApprove`| `any`                               | Fired when the user approves GDPR.           |
| `onTakePhoto` | `any`                               | Fired when the user takes a photo.           |


## 🎬 Actions

Actions allow you to control the LipFinder experience programmatically. They are accessed via the `actionsRef` passed to the `<PulpoAR />` component.

| Action           | Parameters                                 | Description                                                      |
| :--------------- | :----------------------------------------- | :--------------------------------------------------------------- |
| `changeLanguage` | `lang: string` (e.g., "en", "tr")          | Changes the UI language of the experience dynamically.           |
| `updateProducts` | `products: ProductUpdate[]`                | Updates product properties like availability, price, etc.        |
| `reset`          | `undefined`                                | Resets the LipFinder experience to its initial state.            |


## 🧪 Testing on Windows with an Android Device

React Native allows you to test your Android app on a physical device without needing a Mac.

### 1. Initial Setup
Ensure you have Node.js and the Android SDK (via Android Studio) installed. Make sure "USB Debugging" is enabled on your phone.

### 2. Connect Your Device
Plug your phone into your computer via USB. Open a terminal and run `adb devices` to ensure your device is listed and authorized.

### 3. Run the App
The recommended way to avoid connection issues is to use two separate terminals:

**Terminal 1: Start Metro Server**
```bash
npx react-native start
```
*Keep this terminal running in the background.*

**Terminal 2: Build and Launch the App**
```bash
# This command forwards requests from your device to your computer's server
adb reverse tcp:8081 tcp:8081

# This command builds the app and installs it on your device
npm run android
```
The app will launch on your phone. Changes you make to the code will now instantly update on your device's screen.

### Debugging
- **View Logs**: The `console.log` statements from your app will appear in the **Metro Server terminal** (Terminal 1).
- **Reload**: If the app gets stuck, you can press **"r"** in the Metro terminal to reload it.
- **Dev Menu**: Shake your physical device to open the developer menu for more options.

