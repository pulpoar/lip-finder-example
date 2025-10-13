import React, { useImperativeHandle, useMemo, useRef, useState } from "react";
import { ActivityIndicator, StyleSheet, View } from "react-native";
import { WebView } from "react-native-webview";
import { getInitialSdkScript, isEventType } from "./utils";
import type { PulpoARProps, EventKeys, Events } from "./types";
import { actions } from "./sdk";

const LIP_FINDER_URL = "https://plugin.pulpoar.com/vto/makeup";

export function PulpoAR({ actionsRef, ...rest }: PulpoARProps) {
  const pluginRef = useRef<WebView>(null);
  const [iframeLoaded, setIframeLoaded] = useState(false);

  useImperativeHandle(actionsRef, () => {
    const exposedActions = {} as any;
    for (const actionName of Object.keys(actions) as (keyof typeof actions)[]) {
      exposedActions[actionName] = (param: any) => {
        const actionScript = actions[actionName](param);
        pluginRef.current?.injectJavaScript(actionScript);
        return actionScript;
      };
    }
    return exposedActions;
  }, []);

  const events: Partial<Events> = useMemo(
    () =>
      Object.entries(rest).reduce((acc, [key, value]) => {
        if (isEventType(key)) {
          return { ...acc, [key]: value };
        }
        return acc;
      }, {}),
    [rest]
  );

  return (
    <View style={styles.root}>
      {!iframeLoaded && (
        <View style={styles.indicatorStyle}>
          <ActivityIndicator size="large" color="#0000ff" />
        </View>
      )}
      <WebView
        ref={pluginRef}
        originWhitelist={["*"]}
        allowsInlineMediaPlayback
        mediaPlaybackRequiresUserAction={false} // Important for auto-playing video
        source={{
          uri: LIP_FINDER_URL,
        }}
        injectedJavaScript={getInitialSdkScript(Object.keys(events) as EventKeys[])}
        onMessage={(event) => {
          try {
            const parsed = JSON.parse(event.nativeEvent.data) as {
              name: EventKeys;
              payload: never;
            };
            const eventName = parsed.name;
            if (isEventType(eventName) && events[eventName]) {
              events[eventName]?.(parsed.payload);
            }
          } catch (e) {
            console.error("Error parsing message from WebView:", e);
          }
        }}
        containerStyle={styles.containerStyle}
        onLoadEnd={() => setIframeLoaded(true)}
        // For camera permissions on Android, ensure you have the required
        // permissions in your AndroidManifest.xml
      />
    </View>
  );
}

const styles = StyleSheet.create({
  root: {
    flex: 1,
    position: "relative",
    backgroundColor: "#fff", // To avoid flashes of other content
  },
  indicatorStyle: {
    ...StyleSheet.absoluteFillObject,
    justifyContent: "center",
    alignItems: "center",
    zIndex: 1,
  },
  containerStyle: {
    flex: 1,
  },
});
