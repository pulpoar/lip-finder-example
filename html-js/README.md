# PulpoAR LipFinder Demo

This is a demo showcasing PulpoAR's LipFinder technology with iframe integration.

## Running the Demo

### Simple Method
Just open `index.html` directly in your web browser by double-clicking the file or dragging it into your browser window.

### Alternative: Using a Web Server (Optional)
For development or testing purposes, you can also serve it via:

```bash
# Using Live Server extension in VS Code (recommended for development)
# Right-click on index.html → "Open with Live Server"

# Or using any HTTP server
python -m http.server 3000
npx http-server
```

## Demo Pages

- **Main Demo Selection** (`index.html`): Choose between different demo types
- **Landing Page Demo** (`landing-page.html`): Example implementation showing recommended iframe integration

## Features

### Landing Page Demo

This demo shows a **recommended approach** for integrating LipFinder:

**How the iframe app works:**
- The LipFinder app inside the iframe is fully responsive
- **Desktop (≥576px)**: Works best at **375px × 623px** (mobile viewport simulation)
- **Mobile (<576px)**: Adapts to full screen automatically

**Integration flexibility:**
- You can integrate it as **full screen** on any device
- Or wrap it in a **modal** (as shown in this demo) for a focused experience
- The app adapts to its container size - you choose how to present it

**Demo implementation:**
- Modal wrapper with open/close functionality
- Responsive modal: centered (375×623px) on desktop, full screen on mobile
- Real-time event logging (onReady, onError, onPathChange, onAddToCart)
- Camera permissions configured

## Technical Details

- **Static HTML/CSS/JS**: No build process required
- **Iframe integration**: Uses Pulpo's plugin URL with `allow="camera *;"`
- **Event handling**: Implements Pulpo's plugin SDK (`@pulpoar/plugin-sdk`)
- **Flexible layout**: The iframe content is responsive - container styling is up to you

# PulpoAR Plugin Integration Guide

This demo uses PulpoAR's iframe plugin integration approach for easy implementation.

## Quick Start


### Platform-Specific URLs

Different platforms use different iframe URLs. Use the appropriate URL for your application:

**For web applications:**
```html
<iframe src="https://lip-finder.pulpoar.com/beymen-web"></iframe>
```

**For mobile applications:**
```html
<iframe src="https://lip-finder.pulpoar.com/beymen-app"></iframe>
```

```


Add the following code to your HTML:

```html
<html>
  <head>
    <style>
      iframe {
        border: none;
        width: 375px;
        height: 623px;
      }
    </style>
  </head>
  <body>
    <iframe
      src="https://lip-finder.pulpoar.com/beymen-web"
      allow="camera *;"
    >
    </iframe>
    <script src="https://cdn.jsdelivr.net/npm/@pulpoar/plugin-sdk@latest/dist/index.iife.js"></script>
    <script>
      pulpoar.onReady((payload)=>{
        console.log(payload)
      })
    </script>
  </body>
</html>
```

## Plugin Integration Features

### iframe Setup
- **Permissions**: Camera access required with `allow="camera *;"`
- **URL**: Uses `https://lip-finder.pulpoar.com/beymen-web` for LipFinder

### Working With SDK
The SDK is a JavaScript library that allows you to communicate with PulpoAR plugins running in an iframe.

```js
import pulpoar from 'https://cdn.jsdelivr.net/npm/@pulpoar/plugin-sdk@latest';

pulpoar.onReady(() => {
    console.log('PulpoAR ready');
});

pulpoar.onAddToCart((payload) => {
    console.log(payload);
});

pulpoar.onPathChange((payload) => {
    console.log("Path changed:", payload);
});
```

### Component Events

| Event              | Payload                                                                                           | Description                                                         |
|--------------------|---------------------------------------------------------------------------------------------------|---------------------------------------------------------------------|
| `onReady`          | undefined	                                                                                     | Callback function triggered when the PulpoAR plugin is ready.       |
| `onError`          | Error                                                                                             | Callback function triggered when an error occurs.                   |
| `onPathChange`     | { path: string, referer: string }                                                                | Callback function triggered when the page/path changes within the plugin. |
| `onAddToCart`      | Product                                                                                               | Callback function triggered when the Add to Cart button is clicked. |
| `onGoToProduct`    | Product                                                                                               | Callback function triggered when navigating to a product page.      |
| `onTryOn`          | Product                                                                                               | Callback function triggered when the Try On button for a product is clicked. |
| `onGdprApprove`    | undefined                                                                               | Callback function triggered when the GDPR checkbox is selected and consent given.      |
| `onTakePhoto`      | undefined                                                                                         | Callback function triggered when a photo is taken.  |

### Actions

Actions allow you to control and manipulate the plugin's behavior programmatically. While events inform you about what's happening in the plugin, actions let you send commands to control the app.

```js
// Update product availability, pricing, and VTO availability. Only include products that need updates.
pulpoar.updateProducts([
    { id: 'abc-123', available: true, price: 29.99 },
    { id: 'def-456', available: false },
    { id: 'ghi-789', vtoAvailable: false },
]);

// Change the display language.
pulpoar.changeLanguage('tr');

// Reset the LipFinder experience to its initial state.
pulpoar.reset();
```

| Action                  | Parameters                                                              | Description                                                                                                |
| ----------------------- | ----------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `updateProducts`        | Array of `{ id: string, available?: boolean, price?: number, vtoAvailable?: boolean }`           | Updates product properties: availability status, pricing, and VTO availability. Only include products that need updates.   |
| `changeLanguage`        | Language code as a `string` (e.g., "en", "tr")                          | Changes the UI language of the experience dynamically.                                                     |
| `reset`                 | `undefined`                                                             | Resets the LipFinder experience to its initial state. Ideal for use with modals.           |

**Note on Using the `reset` Action**

The `reset()` action is particularly useful when the LipFinder experience is embedded in a container that persists in the DOM, such as a modal. To ensure a clean start for each user interaction, you can call `pulpoar.reset()` when the modal is opened or closed.

### Localization (Language Support)

You can set the initial language of the LipFinder experience in two ways:

1.  **URL Parameter (on initialization)**: Append the `?lang` query parameter to the iframe `src` URL. This is the simplest way to set the language when the iframe is first loaded.
    ```html
    <iframe src="https://lip-finder.pulpoar.com/beymen-web?lang=tr"></iframe>
    ```

2.  **`changeLanguage` Action (dynamically)**: Use the `changeLanguage` action to switch the language of the experience at any time after it has loaded and the `onReady` event has fired.
    ```js
    pulpoar.onReady(() => {
      pulpoar.changeLanguage('en');
    });
    ```

Supported language codes include `en` (English) and `tr` (Turkish).
