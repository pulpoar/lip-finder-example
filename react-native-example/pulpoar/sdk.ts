import { ActionKeys, Actions } from "./types";

/**
 * Creates a JavaScript string that sends a postMessage to the WebView.
 * This is the modern and secure way to communicate with the iframe/WebView content.
 * @param name The name of the action to be dispatched.
 * @returns A function that takes a payload and returns a JS script string.
 */
const createAction =
  (name: ActionKeys) =>
  (payload?: any): string => {
    const message = {
      name,
      payload,
      source: "@pulpoar/plugin-sdk",
    };
    return `window.postMessage(${JSON.stringify(message)}, '*');`;
  };

/**
 * A record of all available action functions.
 * Each function, when called, returns a JavaScript string
 * that can be injected into the WebView to perform an action.
 */
export const actions: { [key in ActionKeys]: (payload?: any) => string } = {
  changeLanguage: createAction("changeLanguage"),
  updateProducts: createAction("updateProducts"),
  reset: createAction("reset"),
};
