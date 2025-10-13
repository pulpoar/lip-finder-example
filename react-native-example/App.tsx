import React, { useRef, useState } from "react";
import {
  SafeAreaView,
  StyleSheet,
  Text,
  View,
  Button,
  Modal,
  TouchableOpacity,
  FlatList,
  StatusBar,
} from "react-native";
import { PulpoAR } from "./pulpoar";
import type { Actions, Events, ProductUpdate } from "./pulpoar/types";

// Define a type for our event log items
interface EventLog {
  timestamp: string;
  name: keyof Events;
  payload: string;
}

// Fake test products (matching Kotlin example)
const FAKE_PRODUCT_UPDATES: ProductUpdate[] = [
  {
    id: "5c0408e2-bb22-483e-86c6-aec6882f903d",
    name: "Test Product - Out of Stock",
    available: false,
  },
  {
    id: "9dfcf99a-511f-4409-9bdc-1f1c4fe774f1",
    name: "Test Product - No Virtual Try-On",
    vtoAvailable: false,
  },
];
const TEST_DELAY = 2000; // 2 seconds

export default function App() {
  const actionsRef = useRef<Actions>(null);
  const [modalVisible, setModalVisible] = useState(false);
  const [eventLog, setEventLog] = useState<EventLog[]>([]);

  // Function to log events to our state
  const logEvent = (name: keyof Events, payload: any) => {
    const timestamp = new Date().toLocaleTimeString();
    const payloadString = JSON.stringify(payload, null, 2); // Pretty print JSON
    const newLog: EventLog = { timestamp, name, payload: payloadString };

    // Add new log to the top of the list
    setEventLog((prevLogs) => [newLog, ...prevLogs]);
  };

  const handleOpenModal = () => {
    setModalVisible(true);
  };

  const handleCloseModal = () => {
    // Reset the LipFinder state when closing the modal
    actionsRef.current?.reset();
    setModalVisible(false);
  };

  const runAutoTests = () => {
    console.log("🧪 Running auto-tests...");
    if (actionsRef.current) {
      logEvent("ACTION: updateProducts" as any, {
        status: "called",
        products: FAKE_PRODUCT_UPDATES,
      });
      actionsRef.current.updateProducts(FAKE_PRODUCT_UPDATES);
    }
  };

  // Define event handlers
  const eventHandlers: Events = {
    onReady: (payload) => {
      logEvent("onReady", payload);
      // Run auto-tests after a delay to simulate real-world usage
      setTimeout(runAutoTests, TEST_DELAY);
    },
    onError: (payload) => logEvent("onError", payload),
    onPathChange: (payload) => logEvent("onPathChange", payload),
    onAddToCart: (payload) => logEvent("onAddToCart", payload),
    onGoToProduct: (payload) => logEvent("onGoToProduct", payload),
    onTryOn: (payload) => logEvent("onTryOn", payload),
    onGdprApprove: (payload) => logEvent("onGdprApprove", payload),
    onTakePhoto: (payload) => logEvent("onTakePhoto", payload),
  };

  return (
    <SafeAreaView style={styles.safeArea}>
      <StatusBar barStyle="dark-content" />
      <View style={styles.header}>
        <Text style={styles.title}>Lip Finder Demo</Text>
        <Text style={styles.subtitle}>
          Monitor events in real-time
        </Text>
      </View>

      <View style={styles.container}>
        <Button title="Open Lip Finder" onPress={handleOpenModal} />
        <TouchableOpacity onPress={() => setEventLog([])} style={styles.clearButton}>
          <Text style={styles.clearButtonText}>Clear Log</Text>
        </TouchableOpacity>

        <FlatList
          data={eventLog}
          keyExtractor={(item, index) => `${item.timestamp}-${index}`}
          renderItem={({ item }) => (
            <View style={styles.logItem}>
              <Text style={styles.logTimestamp}>{item.timestamp}</Text>
              <Text style={styles.logName}>{item.name}</Text>
              <Text style={styles.logPayload}>{item.payload}</Text>
            </View>
          )}
          style={styles.logContainer}
        />
      </View>

      <Modal
        animationType="slide"
        transparent={false}
        visible={modalVisible}
        onRequestClose={handleCloseModal}
      >
        <View style={styles.modalContainer}>
          <SafeAreaView style={styles.modalHeader}>
            <View style={styles.modalHeaderContent}>
              <Text style={styles.modalTitle}>Lip Finder</Text>
              <TouchableOpacity onPress={handleCloseModal} style={styles.closeButtonContainer}>
                <Text style={styles.closeButtonText}>✕</Text>
              </TouchableOpacity>
            </View>
          </SafeAreaView>
          <PulpoAR actionsRef={actionsRef} {...eventHandlers} />
        </View>
      </Modal>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: "#F5F5F5",
  },
  header: {
    padding: 20,
    borderBottomWidth: 1,
    borderBottomColor: "#E0E0E0",
    backgroundColor: "#FFFFFF",
  },
  title: {
    fontSize: 24,
    fontWeight: "bold",
    textAlign: "center",
  },
  subtitle: {
    fontSize: 16,
    color: "#666",
    textAlign: "center",
    marginTop: 4,
  },
  container: {
    padding: 20,
    flex: 1,
  },
  clearButton: {
    marginTop: 10,
    padding: 10,
    backgroundColor: "#FF6347",
    borderRadius: 5,
    alignItems: "center",
  },
  clearButtonText: {
    color: "#FFFFFF",
    fontWeight: "bold",
  },
  logContainer: {
    flex: 1,
    marginTop: 20,
    backgroundColor: "#FFFFFF",
    borderRadius: 8,
  },
  logItem: {
    padding: 15,
    borderBottomWidth: 1,
    borderBottomColor: "#EEE",
  },
  logTimestamp: {
    fontSize: 12,
    color: "#999",
  },
  logName: {
    fontSize: 16,
    fontWeight: "bold",
    color: "#007AFF",
    marginTop: 4,
  },
  logPayload: {
    fontSize: 14,
    fontFamily: "monospace",
    color: "#333",
    marginTop: 8,
    backgroundColor: "#F0F0F0",
    padding: 10,
    borderRadius: 4,
  },
  modalContainer: {
    flex: 1,
  },
  modalHeader: {
    borderBottomWidth: 1,
    borderBottomColor: "#E0E0E0",
    backgroundColor: "#FFFFFF",
  },
  modalHeaderContent: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
    paddingHorizontal: 15,
    paddingVertical: 10,
  },
  modalTitle: {
    fontSize: 18,
    fontWeight: "bold",
  },
  closeButtonContainer: {
    padding: 5,
  },
  closeButtonText: {
    fontSize: 24,
    color: "#333",
    fontWeight: "300",
  },
});
