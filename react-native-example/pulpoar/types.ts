export interface ProductUpdate {
  id: string;
  name?: string;
  available?: boolean;
  price?: number;
  vtoAvailable?: boolean;
}

export interface Events {
  onReady: (payload: { ready: true }) => void;
  onError: (payload: any) => void;
  onPathChange: (payload: { path: string; referer: string }) => void;
  onAddToCart: (payload: any) => void; // Payload for AddToCart can be complex, using 'any' for now
  onGoToProduct: (payload: any) => void; // Payload can be complex, using 'any' for now
  onTryOn: (payload: any) => void; // Payload can be complex, using 'any' for now
  onGdprApprove: (payload: any) => void;
  onTakePhoto: (payload: any) => void;
}

export type EventKeys = keyof Events;

export interface Actions {
  changeLanguage: (lang: string) => void;
  updateProducts: (products: ProductUpdate[]) => void;
  reset: () => void;
}

export type ActionKeys = keyof Actions;

export type PulpoARProps = Partial<Events> & {
  actionsRef: React.RefObject<Actions>;
  // The following props are now obsolete for LipFinder as the URL is direct,
  // but we keep them for potential future use or to avoid breaking changes.
  plugin?: string;
  slug?: string;
};
