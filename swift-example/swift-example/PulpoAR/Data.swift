import Foundation

public struct PulpoARProps {
    public let events: Events

    public init(events: Events) {
        self.events = events
    }
}

/// A struct used to send product update information to the LipFinder SDK.
/// This corresponds to the `updateProducts` action.
public struct ProductUpdate: Codable {
    public let id: String
    public var name: String?
    public var available: Bool?
    public var price: Double?
    public var vtoAvailable: Bool?

    public init(id: String, name: String? = nil, available: Bool? = nil, price: Double? = nil, vtoAvailable: Bool? = nil) {
        self.id = id
        self.name = name
        self.available = available
        self.price = price
        self.vtoAvailable = vtoAvailable
    }
}

/// A struct that defines the available actions that can be sent to the LipFinder SDK.
public struct Actions {
    private let webView: PulpoARView

    init(webView: PulpoARView) {
        self.webView = webView
    }
    
    /// Changes the UI language of the experience dynamically.
    /// - Parameter lang: The language code (e.g., "en", "tr").
    public func changeLanguage(lang: String) {
        webView.sendMessage(name: "changeLanguage", payload: lang)
    }

    /// Updates product properties like availability, price, etc.
    /// - Parameter products: An array of `ProductUpdate` objects.
    public func updateProducts(products: [ProductUpdate]) {
        webView.sendMessage(name: "updateProducts", payload: products)
    }

    /// Resets the LipFinder experience to its initial state.
    public func reset() {
        webView.sendMessage(name: "reset", payload: nil as String?)
    }
}