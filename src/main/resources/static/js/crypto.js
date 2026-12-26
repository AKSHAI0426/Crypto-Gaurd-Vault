// Client-Side Encryption using Web Crypto API
class CryptoManager {
    constructor() {
        this.cryptoParams = null;
        this.masterKey = null;
    }

    async initialize() {
        // Fetch crypto parameters from backend
        this.cryptoParams = await authAPI.getCryptoParams();
        return this.cryptoParams;
    }

    // Derive master key from user's password using PBKDF2
    async deriveMasterKey(password, salt) {
        const enc = new TextEncoder();
        const passwordKey = await window.crypto.subtle.importKey(
            'raw',
            enc.encode(password),
            'PBKDF2',
            false,
            ['deriveBits', 'deriveKey']
        );

        const saltBuffer = typeof salt === 'string' ? this.base64ToArrayBuffer(salt) : salt;

        const key = await window.crypto.subtle.deriveKey(
            {
                name: 'PBKDF2',
                salt: saltBuffer,
                iterations: this.cryptoParams.kdfIterations,
                hash: 'SHA-256'
            },
            passwordKey,
            { name: 'AES-GCM', length: 256 },
            false,
            ['encrypt', 'decrypt']
        );

        return key;
    }

    // Generate random salt
    generateSalt() {
        const salt = window.crypto.getRandomValues(new Uint8Array(this.cryptoParams.saltLengthBytes));
        return salt;
    }

    // Generate random IV (Initialization Vector)
    generateIV() {
        const iv = window.crypto.getRandomValues(new Uint8Array(this.cryptoParams.ivLengthBytes));
        return iv;
    }

    // Encrypt password using AES-256-GCM
    async encryptPassword(plainPassword, masterKey) {
        const enc = new TextEncoder();
        const iv = this.generateIV();

        const ciphertext = await window.crypto.subtle.encrypt(
            {
                name: 'AES-GCM',
                iv: iv,
                tagLength: this.cryptoParams.tagLengthBits
            },
            masterKey,
            enc.encode(plainPassword)
        );

        return {
            encryptedPassword: this.arrayBufferToBase64(ciphertext),
            encryptionIv: this.arrayBufferToBase64(iv)
        };
    }

    // Decrypt password using AES-256-GCM
    async decryptPassword(encryptedPassword, encryptionIv, masterKey) {
        const ciphertext = this.base64ToArrayBuffer(encryptedPassword);
        const iv = this.base64ToArrayBuffer(encryptionIv);

        try {
            const decrypted = await window.crypto.subtle.decrypt(
                {
                    name: 'AES-GCM',
                    iv: iv,
                    tagLength: this.cryptoParams.tagLengthBits
                },
                masterKey,
                ciphertext
            );

            const dec = new TextDecoder();
            return dec.decode(decrypted);
        } catch (error) {
            console.error('Decryption failed:', error);
            throw new Error('Failed to decrypt password. Invalid master key or corrupted data.');
        }
    }

    // Set master key for session
    setMasterKey(key, password) {
        this.masterKey = key;
        // Store password hash as a flag (never the actual password)
        sessionStorage.setItem('masterKeySet', 'true');
    }

    // Get master key from session
    getMasterKey() {
        return this.masterKey;
    }

    // Check if master key is set
    hasMasterKey() {
        return this.masterKey !== null && sessionStorage.getItem('masterKeySet') === 'true';
    }

    // Clear master key from memory
    clearMasterKey() {
        this.masterKey = null;
        sessionStorage.removeItem('masterKeySet');
    }

    // Utility: ArrayBuffer to Base64
    arrayBufferToBase64(buffer) {
        const bytes = new Uint8Array(buffer);
        let binary = '';
        for (let i = 0; i < bytes.byteLength; i++) {
            binary += String.fromCharCode(bytes[i]);
        }
        return window.btoa(binary);
    }

    // Utility: Base64 to ArrayBuffer
    base64ToArrayBuffer(base64) {
        const binary = window.atob(base64);
        const bytes = new Uint8Array(binary.length);
        for (let i = 0; i < binary.length; i++) {
            bytes[i] = binary.charCodeAt(i);
        }
        return bytes.buffer;
    }

    // Generate a random strong password
    generateStrongPassword(length = 16) {
        const charset = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}|;:,.<>?';
        const array = new Uint8Array(length);
        window.crypto.getRandomValues(array);
        
        let password = '';
        for (let i = 0; i < length; i++) {
            password += charset[array[i] % charset.length];
        }
        return password;
    }
}

// Initialize crypto manager
const cryptoManager = new CryptoManager();

// Master Key Dialog
class MasterKeyDialog {
    static async prompt(message = 'Enter your master password to decrypt vault entries') {
        return new Promise((resolve) => {
            const modalHtml = `
                <div id="masterKeyModal" class="modal show">
                    <div class="modal-content" style="max-width: 400px;">
                        <div class="modal-header">
                            <h3 class="modal-title">Master Password Required</h3>
                        </div>
                        <div class="modal-body">
                            <p style="color: var(--text-secondary); margin-bottom: 20px;">${message}</p>
                            <div class="form-group">
                                <label class="form-label">Master Password</label>
                                <div class="password-input-wrapper">
                                    <input type="password" id="masterPasswordInput" class="form-control" 
                                           placeholder="Enter your master password" autocomplete="current-password">
                                    <button type="button" class="password-toggle" onclick="togglePasswordVisibility('masterPasswordInput', this)">
                                        👁️
                                    </button>
                                </div>
                            </div>
                            <div id="masterKeyError" class="alert alert-error" style="margin-top: 12px;"></div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" onclick="MasterKeyDialog.cancel()">Cancel</button>
                            <button type="button" class="btn btn-primary" onclick="MasterKeyDialog.submit()">Unlock</button>
                        </div>
                    </div>
                </div>
            `;

            document.body.insertAdjacentHTML('beforeend', modalHtml);
            
            // Store resolve function
            window.masterKeyResolve = resolve;
            
            // Focus input
            document.getElementById('masterPasswordInput').focus();
            
            // Handle Enter key
            document.getElementById('masterPasswordInput').addEventListener('keypress', (e) => {
                if (e.key === 'Enter') {
                    MasterKeyDialog.submit();
                }
            });
        });
    }

    static async submit() {
        const passwordInput = document.getElementById('masterPasswordInput');
        const errorDiv = document.getElementById('masterKeyError');
        const password = passwordInput.value.trim();

        if (!password) {
            errorDiv.textContent = 'Please enter your master password';
            errorDiv.classList.add('show');
            return;
        }

        try {
            // Get user's email (used as salt for key derivation)
            const user = AuthManager.getUser();
            const salt = new TextEncoder().encode(user.email);
            
            // Derive master key
            const masterKey = await cryptoManager.deriveMasterKey(password, salt);
            cryptoManager.setMasterKey(masterKey, password);

            // Close modal
            this.close();
            
            // Resolve promise
            if (window.masterKeyResolve) {
                window.masterKeyResolve(masterKey);
                window.masterKeyResolve = null;
            }
        } catch (error) {
            console.error('Master key derivation error:', error);
            errorDiv.textContent = 'Failed to derive master key. Please try again.';
            errorDiv.classList.add('show');
        }
    }

    static cancel() {
        this.close();
        if (window.masterKeyResolve) {
            window.masterKeyResolve(null);
            window.masterKeyResolve = null;
        }
    }

    static close() {
        const modal = document.getElementById('masterKeyModal');
        if (modal) {
            modal.remove();
        }
    }
}

// Helper function to get or prompt for master key
async function getMasterKey() {
    if (cryptoManager.hasMasterKey()) {
        return cryptoManager.getMasterKey();
    }
    
    const masterKey = await MasterKeyDialog.prompt();
    return masterKey;
}

// ============================================================================
// CryptoUtils - Simplified API for encryption/decryption
// ============================================================================
window.CryptoUtils = {
    /**
     * Initialize crypto manager (must be called before encryption/decryption)
     */
    async initialize() {
        try {
            await cryptoManager.initialize();
            return true;
        } catch (error) {
            console.error('Failed to initialize crypto manager:', error);
            return false;
        }
    },

    /**
     * Encrypt a password using the user's master password
     * @param {string} plainPassword - The password to encrypt
     * @param {string} masterPassword - The user's master password
     * @returns {Promise<{ciphertext: string, iv: string}>}
     */
    async encryptPassword(plainPassword, masterPassword) {
        try {
            // Initialize if not already done
            if (!cryptoManager.cryptoParams) {
                await cryptoManager.initialize();
            }

            // Get user email for salt
            const userProfile = JSON.parse(localStorage.getItem('userProfile') || '{}');
            if (!userProfile.email) {
                throw new Error('User profile not found. Please log in again.');
            }

            // Derive master key from password
            const enc = new TextEncoder();
            const salt = enc.encode(userProfile.email);
            const masterKey = await cryptoManager.deriveMasterKey(masterPassword, salt);

            // Encrypt the password
            const result = await cryptoManager.encryptPassword(plainPassword, masterKey);

            return {
                ciphertext: result.encryptedPassword,
                iv: result.encryptionIv
            };
        } catch (error) {
            console.error('Encryption error:', error);
            throw new Error('Failed to encrypt password: ' + error.message);
        }
    },

    /**
     * Decrypt a password using the user's master password
     * @param {string} encryptedPassword - The encrypted password (Base64)
     * @param {string} encryptionIv - The initialization vector (Base64)
     * @param {string} masterPassword - The user's master password
     * @returns {Promise<string>} The decrypted password
     */
    async decryptPassword(encryptedPassword, encryptionIv, masterPassword) {
        try {
            // Initialize if not already done
            if (!cryptoManager.cryptoParams) {
                await cryptoManager.initialize();
            }

            // Get user email for salt
            const userProfile = JSON.parse(localStorage.getItem('userProfile') || '{}');
            if (!userProfile.email) {
                throw new Error('User profile not found. Please log in again.');
            }

            // Derive master key from password
            const enc = new TextEncoder();
            const salt = enc.encode(userProfile.email);
            const masterKey = await cryptoManager.deriveMasterKey(masterPassword, salt);

            // Decrypt the password
            const decrypted = await cryptoManager.decryptPassword(
                encryptedPassword,
                encryptionIv,
                masterKey
            );

            return decrypted;
        } catch (error) {
            console.error('Decryption error:', error);
            throw new Error('Failed to decrypt password: ' + error.message);
        }
    },

    /**
     * Generate a strong random password
     * @param {number} length - Password length (default: 16)
     * @returns {string} A strong random password
     */
    generatePassword(length = 16) {
        return cryptoManager.generateStrongPassword(length);
    }
};

// Initialize crypto manager on page load
document.addEventListener('DOMContentLoaded', async () => {
    try {
        await window.CryptoUtils.initialize();
        console.log('CryptoUtils initialized successfully');
    } catch (error) {
        console.error('Failed to initialize CryptoUtils:', error);
    }
});
