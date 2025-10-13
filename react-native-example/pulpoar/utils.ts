import { EventKeys } from "./types";

const makeSdkEvent = (event: EventKeys) => `
  pulpoar['${event}']((payload) => {
    window.ReactNativeWebView.postMessage(JSON.stringify({
      name: '${event}',
      payload
    }));
  });
`;

export const getInitialSdkScript = (eventKeys: EventKeys[]): string => {
  const sdkEvents = eventKeys.map(makeSdkEvent).join("");

  return `
    const script = document.createElement('script');
    script.src = 'https://cdn.jsdelivr.net/npm/@pulpoar/plugin-sdk@latest/dist/index.iife.js';
    script.onload = function() {
      ${sdkEvents}
    };
    document.head.appendChild(script);
    true;
  `;
};

export function isEventType(key: string): key is EventKeys {
  const eventKeys: Record<EventKeys, null> = {
    onReady: null,
    onError: null,
    onPathChange: null,
    onAddToCart: null,
    onGoToProduct: null,
    onTryOn: null,
    onGdprApprove: null,
    onTakePhoto: null,
  };
  return key in eventKeys;
}
