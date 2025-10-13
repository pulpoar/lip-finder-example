/**
 * PulpoAR LipFinder Landing Page Controller
 * Manages modal interactions and SDK event handling
 */

// Constants
const LIPFINDER_URL = 'https://lip-finder.pulpoar.com/beymen-web';
const MAX_LOG_ENTRIES = 50;
const TEST_DELAY = 1000;

// Fake test products (array format - add more items if needed)
const FAKE_PRODUCT_UPDATES = [
    {
        id: '5c0408e2-bb22-483e-86c6-aec6882f903d',
        name: 'Test Product - Out of Stock',
        available: false
    },
    {
        id: '9dfcf99a-511f-4409-9bdc-1f1c4fe774f1',
        name: 'Test Product - No Virtual Try-On',
        vtoAvailable: false
    }
    // Add more product updates here...
];

class LipFinderModal {
    constructor() {
        // DOM Elements
        this.modal = document.getElementById('lipfinder-modal');
        this.openModalBtn = document.getElementById('open-modal-btn');
        this.closeModalBtn = document.getElementById('close-modal-btn');
        this.iframe = document.getElementById('lipfinder-iframe');
        this.eventLog = document.getElementById('event-log');
        
        // SDK Listener State
        this.sdkReadyListener = null;
        this.sdkTryOnListener = null;
        
        this.init();
    }
    
    /**
     * Initialize the controller
     */
    init() {
        this.setupEventListeners();
        this.setupGlobalSDKListeners();
    }
    
    /**
     * Setup page event listeners
     */
    setupEventListeners() {
        this.openModalBtn.addEventListener('click', () => this.openModal());
        this.closeModalBtn.addEventListener('click', () => this.closeModal());
        
        // Close modal when clicking outside
        this.modal.addEventListener('click', (e) => {
            if (e.target === this.modal) {
                this.closeModal();
            }
        });
    }
    
    /**
     * Setup global SDK listeners (persisted across modal opens)
     */
    setupGlobalSDKListeners() {
        // Error events
        pulpoar.onError((payload) => {
            console.log('onError:', payload);
            this.logEvent('onError', payload);
        });
        
        // Navigation events
        pulpoar.onPathChange((payload) => {
            console.log('onPathChange:', payload);
            this.logEvent('onPathChange', payload);
        });
        
        // E-commerce events
        pulpoar.onAddToCart((payload) => {
            console.log('onAddToCart:', payload);
            this.logEvent('onAddToCart', payload);
        });
        
        pulpoar.onGoToProduct((payload) => {
            console.log('onGoToProduct:', payload);
            this.logEvent('onGoToProduct', payload);
        });
        
        // GDPR events
        pulpoar.onGdprApprove((payload) => {
            console.log('onGdprApprove:', payload);
            this.logEvent('onGdprApprove', payload);
        });
        
        // Photo events
        pulpoar.onTakePhoto((payload) => {
            console.log('onTakePhoto:', payload);
            this.logEvent('onTakePhoto', payload);
        });
    }
    
    /**
     * Setup instance-specific SDK listeners (for current modal session)
     */
    setupInstanceSDKListeners() {
        // Ready event (fires once per iframe load)
        this.sdkReadyListener = pulpoar.onReady((payload) => {
            console.log('onReady:', payload);
            this.logEvent('onReady', payload);
            
            // Auto-test features
            this.runAutoTests();
            
            // Clean up listener after firing
            if (this.sdkReadyListener) {
                this.sdkReadyListener.unsubscribe();
                this.sdkReadyListener = null;
            }
        });
        
        // Try-on events
        this.sdkTryOnListener = pulpoar.onTryOn((payload) => {
            console.log('onTryOn:', payload);
            this.logEvent('onTryOn', payload);
        });
    }
    
    /**
     * Run automatic tests after SDK is ready
     */
    runAutoTests() {
        // Test 1: Language change (from URL parameter)
        this.testLanguageChange();
        
        // Test 2: Product availability and VTO availability
        setTimeout(() => {
            this.testAvailabilityActions();
        }, TEST_DELAY);
    }
    
    /**
     * Test language change action
     */
    testLanguageChange() {
        const urlParams = new URLSearchParams(window.location.search);
        const lang = urlParams.get('lang');
        
        if (lang) {
            console.log(`🧪 Found 'lang=${lang}' in URL, calling changeLanguage action...`);
            pulpoar.changeLanguage(lang);
            this.logEvent('ACTION: changeLanguage', { status: 'called', lang });
        }
    }
    
    /**
     * Test product availability actions
     */
    testAvailabilityActions() {
        console.log('🧪 Testing product updates...');
        
        // Test: Update products (availability, VTO, price)
        pulpoar.updateProducts(FAKE_PRODUCT_UPDATES);
        this.logEvent('ACTION: updateProducts', { 
            status: 'called',
            products: FAKE_PRODUCT_UPDATES
        });
    }
    
    /**
     * Open the modal and load the iframe
     */
    openModal() {
        // Load iframe
        this.iframe.src = LIPFINDER_URL;
        
        // Setup instance-specific listeners
        this.setupInstanceSDKListeners();
        
        // Show modal
        this.modal.classList.add('open');
        document.body.style.overflow = 'hidden';
    }
    
    /**
     * Close the modal and cleanup
     */
    closeModal() {
        // Hide modal
        this.modal.classList.remove('open');
        document.body.style.overflow = '';
        
        // Reset the LipFinder app state via SDK action
        // This is the recommended approach for modals where the iframe is not removed from the DOM
        if (this.iframe.contentWindow) {
            pulpoar.reset();
            this.logEvent('ACTION: reset', { status: 'called' });
        }

        // Optional: Unload the iframe to save resources. 
        // If you do this, the `reset()` action is not strictly necessary as
        // the app will re-mount and reset automatically on next open.
        // this.iframe.src = '';

        // Cleanup listeners
        this.cleanupInstanceListeners();
    }
    
    /**
     * Cleanup instance-specific listeners
     */
    cleanupInstanceListeners() {
        if (this.sdkReadyListener) {
            this.sdkReadyListener.unsubscribe();
            this.sdkReadyListener = null;
        }
        
        if (this.sdkTryOnListener) {
            this.sdkTryOnListener.unsubscribe();
            this.sdkTryOnListener = null;
            console.log('✅ onTryOn listener removed.');
        }
    }
    
    /**
     * Log an event to the UI
     * @param {string} eventName - Name of the event
     * @param {object} payload - Event payload
     */
    logEvent(eventName, payload) {
        const entry = document.createElement('div');
        entry.className = 'event-entry';
        
        const time = new Date().toLocaleTimeString();
        const formattedPayload = JSON.stringify(payload, null, 2);
        
        entry.textContent = `${time} - ${eventName}:\n${formattedPayload}`;
        
        // Insert at top
        this.eventLog.insertBefore(entry, this.eventLog.firstChild);
        
        // Limit log entries
        if (this.eventLog.children.length > MAX_LOG_ENTRIES) {
            this.eventLog.removeChild(this.eventLog.lastChild);
        }
    }
}

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
    new LipFinderModal();
});

