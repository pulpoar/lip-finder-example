# PulpoAR LipFinder Demo

This is a demo showcasing PulpoAR's virtual try-on technology with iframe integration. The iframe URL will be replaced with the LipFinder demo once it's available, for now it uses the VTO demo because they have the same integration method and similar events. The only change required for LipFinder integration will be replacing the iframe `src` URL.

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
- **Landing Page Demo** (`landing-page.html`): Mobile-sized iframe modal with VTO integration

## Features

### Landing Page Demo
- **Toggle functionality**: Open and close the modal with X button and "Open Landing Page" button
- **Event logging**: Captures and displays SDK events
- **Virtual try-on**: Full makeup VTO experience through Pulpo's plugin interface

## Technical Details

- **Static HTML/CSS/JS**: No build process required
- **Iframe integration**: Uses Pulpo's plugin URL
- **Event handling**: Implements Pulpo's plugin SDK for event capture
- **Cross-origin support**: Configured for proper iframe communication

# PulpoAR Plugin Integration Guide

This demo uses PulpoAR's iframe plugin integration approach for easy implementation.

## Quick Start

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
      src="https://plugin.pulpoar.com/vto/makeup"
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
- **URL**: Uses `https://plugin.pulpoar.com/vto/makeup` for makeup VTO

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
| `onError`          | Error                                                                                             | Callback function triggered when an error occurs.                   |
| `onReady`          | undefined	                                                                                     | Callback function triggered when the PulpoAR plugin is ready.       |
| `onPathChange`     | { path: string, referer: string }                                                                | Callback function triggered when the page/path changes within the plugin. |
| `onAddToCart`      | Product                                                                                               | Callback function triggered when the Add to Cart button is clicked. |
| `onGoToProduct`    | Product                                                                                               | Callback function triggered when navigating to a product page.      |
| `onTryOn`          | Product                                                                                               | Callback function triggered when the Try On button for a product is clicked.             |
| `onGdprApprove`    | undefined                                                                               | Callback function triggered when the GDPR checkbox is selected and consent given.      |
| `onTakePhotoAgain` | undefined                                                                                         | Callback function triggered when the Take Again button is clicked.  |
| `onUsePhoto`       | undefined                                                                                         | Callback function triggered when the Use Photo button is clicked.   |

### Actions

Actions allow you to control and manipulate the plugin's behavior programmatically. While events inform you about what's happening in the plugin, actions let you send commands to control the app.

```js
// Update product availability status and pricing. Only include products that need updates
pulpoar.updateProducts([
    { id: 123, available: true, price: 29.99 },
    { id: 456, available: false },
    { id: 789, available: true, price: 15.50 }
]);
```

| Action            | Parameters                                                                                        | Description                                                         |
|-------------------|---------------------------------------------------------------------------------------------------|---------------------------------------------------------------------|
| `updateProducts`  | Array of `{ id: number, available: boolean, price?: number }`                                    | Updates the availability status and pricing of specific products. Only include products that need updates. |
