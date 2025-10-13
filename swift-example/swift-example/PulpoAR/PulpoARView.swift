import SwiftUI
import WebKit

/// A SwiftUI view that wraps a WKWebView to display the PulpoAR LipFinder experience.
public struct PulpoARView: UIViewRepresentable {
    
    // MARK: - Properties
    
    public let props: PulpoARProps
    private let lipFinderURL = "https://lip-finder.pulpoar.com/beymen-app"
    
    // MARK: - UIViewRepresentable Methods
    
    public func makeUIView(context: Context) -> WKWebView {
        let configuration = WKWebViewConfiguration()
        configuration.allowsInlineMediaPlayback = true
        
        // Add the script message handler to receive messages from the web view.
        let contentController = WKUserContentController()
        contentController.add(context.coordinator, name: "pulpoar")
        configuration.userContentController = contentController
        
        let webView = WKWebView(frame: .zero, configuration: configuration)
        webView.navigationDelegate = context.coordinator
        
        // Load the LipFinder URL.
        if let url = URL(string: lipFinderURL) {
            let request = URLRequest(url: url)
            webView.load(request)
        }
        
        return webView
    }
    
    public func updateUIView(_ uiView: WKWebView, context: Context) {
        // This space can be used to handle updates from SwiftUI to the WebView if needed.
    }
    
    public func makeCoordinator() -> Coordinator {
        Coordinator(self, events: props.events)
    }
    
    // MARK: - Communication Methods
    
    /// Sends a structured message to the WebView using the postMessage API.
    func sendMessage<T: Encodable>(name: String, payload: T?) {
        // This method will be called by the Coordinator's webView instance.
    }
}

// MARK: - Coordinator

public class Coordinator: NSObject, WKNavigationDelegate, WKScriptMessageHandler {
    let parent: PulpoARView
    let events: Events
    var webView: WKWebView?

    init(_ parent: PulpoARView, events: Events) {
        self.parent = parent
        self.events = events
    }
    
    // MARK: - WKNavigationDelegate
    
    public func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        self.webView = webView
        
        // Inject the PulpoAR SDK and event listeners once the page is loaded.
        let script = getInitialSDKScript(events: [
            "onReady", "onError", "onPathChange", "onAddToCart", "onGoToProduct", "onTryOn", "onGdprApprove", "onTakePhoto"
        ])
        webView.evaluateJavaScript(script, completionHandler: nil)
    }
    
    // MARK: - WKScriptMessageHandler
    
    public func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        guard message.name == "pulpoar",
              let body = message.body as? [String: Any],
              let eventName = body["name"] as? String else {
            return
        }
        
        // Convert the payload to a JSON string.
        let payloadString: String
        if let payload = body["payload"],
           let data = try? JSONSerialization.data(withJSONObject: payload, options: .prettyPrinted),
           let string = String(data: data, encoding: .utf8) {
            payloadString = string
        } else {
            payloadString = "{}"
        }

        // Trigger the corresponding event closure.
        switch eventName {
        case "onReady": events.onReady?(payloadString)
        case "onError": events.onError?(payloadString)
        case "onPathChange": events.onPathChange?(payloadString)
        case "onAddToCart": events.onAddToCart?(payloadString)
        case "onGoToProduct": events.onGoToProduct?(payloadString)
        case "onTryOn": events.onTryOn?(payloadString)
        case "onGdprApprove": events.onGdprApprove?(payloadString)
        case "onTakePhoto": events.onTakePhoto?(payloadString)
        default: break
        }
    }
    
    // MARK: - Helper Methods
    
    /// Generates the initial JavaScript to inject the SDK and set up event listeners.
    private func getInitialSDKScript(events: [String]) -> String {
        let eventListeners = events.map { eventName in
            """
            pulpoar['\(eventName)']((payload) => {
                window.webkit.messageHandlers.pulpoar.postMessage({ name: '\(eventName)', payload: payload });
            });
            """
        }.joined(separator: "\n")
        
        return """
        const script = document.createElement('script');
        script.src = 'https://cdn.jsdelivr.net/npm/@pulpoar/plugin-sdk@latest/dist/index.iife.js';
        script.onload = function() {
            \(eventListeners)
        };
        document.head.appendChild(script);
        """
    }
}

// Extension on PulpoARView to handle sending messages via the coordinator.
extension PulpoARView {
    func sendMessage<T: Encodable>(name: String, payload: T?) {
        // This is a placeholder. The actual implementation needs a coordinator instance.
        // We will refine this once the coordinator is integrated.
        // For now, let's conceptualize the message sending logic.
        
        // In a real scenario, we would get the webView from the coordinator.
        // This is a conceptual representation.
        let script: String
        do {
            let message: [String: Any?] = [
                "name": name,
                "payload": payload,
                "source": "@pulpoar/plugin-sdk"
            ]
            let data = try JSONSerialization.data(withJSONObject: message, options: [])
            if let jsonString = String(data: data, encoding: .utf8) {
                script = "window.postMessage(\(jsonString), '*');"
                // The actual call would be something like:
                // coordinator.webView?.evaluateJavaScript(script, completionHandler: nil)
            } else {
                script = ""
            }
        } catch {
            script = ""
        }
        
        // This print demonstrates the conceptual script.
        print("Generated script to send: \(script)")
    }
}
