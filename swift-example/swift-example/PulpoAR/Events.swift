import Foundation

/// A struct that holds closures for all supported LipFinder SDK events.
/// The payload for each event is a raw `String` containing the JSON data from the WebView.
public struct Events {
    public var onReady: ((String) -> Void)?
    public var onError: ((String) -> Void)?
    public var onPathChange: ((String) -> Void)?
    public var onAddToCart: ((String) -> Void)?
    public var onGoToProduct: ((String) -> Void)?
    public var onTryOn: ((String) -> Void)?
    public var onGdprApprove: ((String) -> Void)?
    public var onTakePhoto: ((String) -> Void)?

    public init(
        onReady: ((String) -> Void)? = nil,
        onError: ((String) -> Void)? = nil,
        onPathChange: ((String) -> Void)? = nil,
        onAddToCart: ((String) -> Void)? = nil,
        onGoToProduct: ((String) -> Void)? = nil,
        onTryOn: ((String) -> Void)? = nil,
        onGdprApprove: ((String) -> Void)? = nil,
        onTakePhoto: ((String) -> Void)? = nil
    ) {
        self.onReady = onReady
        self.onError = onError
        self.onPathChange = onPathChange
        self.onAddToCart = onAddToCart
        self.onGoToProduct = onGoToProduct
        self.onTryOn = onTryOn
        self.onGdprApprove = onGdprApprove
        self.onTakePhoto = onTakePhoto
    }
}
