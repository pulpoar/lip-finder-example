# PulpoAR LipFinder - Integration Examples

This repository contains reference applications demonstrating how to integrate PulpoAR's **LipFinder** (Lipstick Try-On Module) product into various platforms. LipFinder is a web application that can be easily embedded into your existing application via an `iframe` (for web) or a `WebView` (for mobile).

This guide is designed to help you understand the project structure and find the right starting point for your platform.

## Core Concept: Communication Architecture

All integrations use a common and modern communication architecture:

1.  **WebView/iframe:** The LipFinder module runs as an isolated web component within your application.
2.  **`postMessage` API:** All communication between your application (Native or Web) and LipFinder occurs through the `postMessage` API, a secure and standard web technology.
3.  **Events & Actions:**
    *   **Actions:** These are commands sent from your application to LipFinder (e.g., `change language`, `update product information`).
    *   **Events:** These are notifications originating from user interactions within LipFinder that are sent to your application (e.g., `product added to cart`, `photo taken`).

## Which Example Should I Follow? (Roadmap)

In this repository, you will find working and well-documented reference applications for different technologies. Start with the one that fits your needs:

- **`html-js/`**
  *   **Platform:** Plain HTML and JavaScript (For websites).
  *   **Who it's for:** This is the most basic and straightforward starting point for developers integrating into websites or web-based projects.

- **`kotlin-example/`**
  *   **Platform:** Native Android (Kotlin).
  *   **Who it's for:** For mobile developers integrating into native Android applications.

- **`swift-example/`**
  *   **Platform:** Native iOS (Swift & SwiftUI).
  *   **Who it's for:** For mobile developers integrating into native iOS (iPhone/iPad) applications.

- **`react-native-example/`**
  *   **Platform:** React Native (Cross-platform mobile).
  *   **Who it's for:** For React Native developers building for both iOS and Android from a single codebase.

## How to Get Started

1.  **Choose Your Platform:** Find the appropriate example folder for your technology from the roadmap above.
2.  **Read the Folder's `README.md`:** **Inside each example folder**, there is a dedicated `README.md` file that contains platform-specific setup steps, requirements, permission settings, and detailed code examples. **This is your most important guide.**

## General Integration Principles (Best Practices)

Here are some fundamental user experience (UX) principles that apply to all platforms:

- **Modal/Sheet Structure:** The best way to present LipFinder is within a modal window (a "sheet") that slides up from the bottom, so it doesn't interrupt your application's flow.
- **Full-Screen Experience:** For the best visual experience, it is recommended that LipFinder occupies the full screen on mobile devices.
- **The `reset()` Action:** When the user closes the LipFinder modal, you must call the `reset()` action to ensure they get a clean start the next time they open it.

