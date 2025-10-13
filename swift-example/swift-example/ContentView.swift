//
//  ContentView.swift
//  swift-example
//
//

import SwiftUI

// A simple struct to hold event log information.
struct EventLog: Identifiable {
    let id = UUID()
    let name: String
    let payload: String
    let timestamp: String
    
    init(name: String, payload: String) {
        self.name = name
        let formatter = DateFormatter()
        formatter.dateFormat = "HH:mm:ss.SSS"
        self.timestamp = formatter.string(from: Date())
        self.payload = payload
    }
}

struct ContentView: View {
    
    // MARK: - State Properties
    
    @State private var isSheetPresented = false
    @State private var eventLogs = [EventLog]()
    
    // Actions instance to be initialized later.
    private var actions: Actions?
    
    // The PulpoARView instance.
    private var pulpoARView: PulpoARView
    
    // MARK: - Initializer
    
    init() {
        // Initialize events and the PulpoARView.
        let events = Events(
            onReady: { payload in handleEvent("onReady", payload: payload) },
            onError: { payload in handleEvent("onError", payload: payload) },
            onPathChange: { payload in handleEvent("onPathChange", payload: payload) },
            onAddToCart: { payload in handleEvent("onAddToCart", payload: payload) },
            onGoToProduct: { payload in handleEvent("onGoToProduct", payload: payload) },
            onTryOn: { payload in handleEvent("onTryOn", payload: payload) },
            onGdprApprove: { payload in handleEvent("onGdprApprove", payload: payload) },
            onTakePhoto: { payload in handleEvent("onTakePhoto", payload: payload) }
        )
        
        let props = PulpoARProps(events: events)
        self.pulpoARView = PulpoARView(props: props)
        self.actions = Actions(webView: self.pulpoARView)
    }
    
    // MARK: - Body
    
    var body: some View {
        NavigationView {
            VStack(spacing: 0) {
                // Header
                Text("Event Log")
                    .font(.headline)
                    .padding()
                
                Divider()
                
                // Event List
                List(eventLogs) { log in
                    VStack(alignment: .leading) {
                        HStack {
                            Text(log.name).bold()
                            Spacer()
                            Text(log.timestamp).font(.caption).foregroundColor(.gray)
                        }
                        // To see the full payload, you can uncomment the line below
                        // Text(log.payload).font(.caption2).foregroundColor(.secondary)
                    }
                }
                .listStyle(PlainListStyle())
                
                Divider()
                
                // Footer Buttons
                HStack {
                    Button("Open Lip Finder") {
                        isSheetPresented = true
                    }
                    .padding()
                    
                    Spacer()
                    
                    Button("Clear Log") {
                        eventLogs.removeAll()
                    }
                    .padding()
                }
                .background(Color(.systemGray6))
            }
            .navigationTitle("Welcome")
            .navigationBarTitleDisplayMode(.inline)
        }
        .sheet(isPresented: $isSheetPresented, onDismiss: {
            // Reset the lip finder state when the sheet is dismissed.
            actions?.reset()
            logAction("reset")
        }) {
            // Present the PulpoARView in a sheet.
            VStack {
                // Custom header for the sheet
                HStack {
                    Text("Lip Finder")
                        .font(.headline)
                    Spacer()
                    Button(action: { isSheetPresented = false }) {
                        Image(systemName: "xmark.circle.fill")
                            .foregroundColor(.gray)
                            .font(.title2)
                    }
                }
                .padding()
                
                pulpoARView
            }
        }
    }
    
    // MARK: - Helper Methods
    
    private func handleEvent(_ name: String, payload: String) {
        // Run on the main thread to update the UI.
        DispatchQueue.main.async {
            let log = EventLog(name: name, payload: payload)
            self.eventLogs.insert(log, at: 0)
            
            // Run automatic tests after the onReady event.
            if name == "onReady" {
                runAutoTests()
            }
        }
    }
    
    private func runAutoTests() {
        let fakeProducts = [
            ProductUpdate(id: "1", available: false, price: 99.99),
            ProductUpdate(id: "some-other-id", vtoAvailable: true)
        ]
        
        // Use a slight delay to ensure the web app is fully interactive.
        DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) {
            actions?.updateProducts(products: fakeProducts)
            logAction("updateProducts", payload: "Sent 2 product updates")
        }
    }
    
    private func logAction(_ name: String, payload: String = "") {
        DispatchQueue.main.async {
            let log = EventLog(name: "ACTION: \(name)", payload: payload)
            self.eventLogs.insert(log, at: 0)
        }
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
