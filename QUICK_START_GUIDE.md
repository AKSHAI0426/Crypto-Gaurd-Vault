# CryptGuard Vault - Quick Start Guide

## 🚀 Getting Started in 3 Minutes

Your complete, professional frontend is ready to use!

### Step 1: Access the Application
Open your browser and navigate to:
```
http://localhost:8080
```

### Step 2: Create Your Account
1. Click **"Get Started"** or **"Register"** on the landing page
2. Fill in your details:
   - Full Name
   - Email Address
   - Master Password (must meet all requirements)
   - Confirm Password
3. Watch the password strength meter
4. Click **"Create Account"**
5. You'll be redirected to the login page

### Step 3: Log In
1. Enter your email and password
2. Click **"Sign In"**
3. You'll be taken to your dashboard

### Step 4: Add Your First Password
1. From the dashboard, click **"Add Password"** or navigate to **Vault**
2. Click the **"Add Password"** button
3. Fill in the details:
   - Title (e.g., "Gmail Account")
   - Website URL (optional)
   - Username/Email
   - Password
   - Category (optional)
   - Notes (optional)
4. Click **"Save Password"**
5. Your password is encrypted and saved securely!

---

## 🎯 Key Features at a Glance

### Landing Page
- **Hero Section:** See what CryptGuard Vault offers
- **Features:** 6 key security features
- **How It Works:** 3-step guide
- **CTA Buttons:** Quick access to register/login

### Dashboard
- **Statistics:**
  - Total saved passwords
  - Number of categories
  - Security score
  - Last activity
- **Quick Actions:**
  - Add Password
  - Search Vault
  - Category shortcuts
- **Recent Passwords:** Last 5 passwords at a glance

### Password Vault
- **View All:** Grid of all your passwords
- **Search:** Real-time search
- **Filter:** By category (Email, Social, Banking, Work, Shopping, Other)
- **Add:** Create new password entries
- **View:** Click any entry to see details
- **Edit:** Update existing passwords
- **Delete:** Remove passwords (with confirmation)
- **Copy:** One-click copy for username and password

---

## 🔐 Security Features

### Client-Side Encryption
- Your passwords are encrypted on your device BEFORE being sent to the server
- Uses AES-256-GCM encryption (bank-level security)
- Master password never leaves your device
- Each password has a unique encryption key (IV)

### Password Requirements
Your master password must have:
- ✅ At least 10 characters
- ✅ One uppercase letter (A-Z)
- ✅ One lowercase letter (a-z)
- ✅ One number (0-9)
- ✅ One special character (!@#$%^&*)

The registration page shows real-time password strength:
- 🔴 **Weak:** 2 or fewer requirements met
- 🟠 **Fair:** 3 requirements met
- 🔵 **Good:** 4 requirements met
- 🟢 **Strong:** All 5 requirements met

---

## 💡 Tips & Tricks

### Password Management
- Use descriptive titles for easy identification
- Add website URLs for quick access
- Use categories to organize passwords
- Add notes for security questions or additional info

### Search & Filter
- **Search:** Type anything - title, username, website
- **Category Filter:** Quickly find work, personal, or banking passwords
- **Sort:** Automatically sorted by last updated (newest first)

### Keyboard Shortcuts
- **Tab:** Navigate between form fields
- **Enter:** Submit forms
- **Esc:** Close modals (when implemented)

### Best Practices
1. **Use Unique Passwords:** Never reuse passwords across sites
2. **Strong Master Password:** This is the only password you need to remember
3. **Regular Updates:** Change passwords periodically
4. **Categories:** Organize for easy access
5. **Notes:** Store security questions and other important info

---

## 🎨 What's Included

### Pages
1. **Landing Page (index.html)** - Marketing page with features
2. **Registration (register.html)** - Create account with password strength meter
3. **Login (login.html)** - Secure authentication
4. **Dashboard (dashboard.html)** - Overview with stats and quick actions
5. **Vault (vault.html)** - Full password management

### Design
- **Dark Theme:** Professional cybersecurity aesthetic
- **Glassmorphism:** Frosted glass UI effects
- **Smooth Animations:** Transitions and hover effects
- **Responsive:** Works on desktop, tablet, and mobile
- **Modern Icons:** Clean SVG icons throughout

### Technology
- ✅ **100% Vanilla** - No React, Angular, Vue, or any framework
- ✅ **No Build Process** - Just HTML, CSS, and JavaScript
- ✅ **No Dependencies** - All code is native and self-contained
- ✅ **Fast Loading** - Minimal file sizes
- ✅ **SEO Friendly** - Semantic HTML5

---

## 🧭 Navigation Guide

### From Landing Page
- **Logo:** Always returns to landing page
- **Features:** Scroll to features section
- **Security:** Scroll to security info
- **How It Works:** See the 3-step process
- **Login Button:** Go to login page
- **Get Started:** Go to registration page

### From Dashboard
- **CryptGuard Vault Logo:** Return to dashboard
- **Dashboard Link:** Stay on dashboard
- **Vault Link:** Go to password vault
- **User Avatar:** Open dropdown menu
  - Profile (placeholder)
  - Logout

### From Vault
- **CryptGuard Vault Logo:** Return to dashboard
- **Dashboard Link:** Go to dashboard
- **Vault Link:** Stay on vault
- **Search Box:** Filter passwords
- **Category Filter:** Filter by category
- **Add Password:** Open creation modal

---

## 📊 Understanding the Dashboard

### Statistics
1. **Saved Passwords:** Total count of all your password entries
2. **Categories:** Number of different categories you're using
3. **Security Score:** Overall security rating (currently 100%)
4. **Last Activity:** When you last added/updated a password

### Quick Actions
- **Add Password:** Jump straight to vault with add modal
- **Search Vault:** Open vault page
- **Email Accounts:** Filter vault to show only Email category
- **Social Media:** Filter vault to show only Social category

### Recent Passwords
- Shows your last 5 updated passwords
- Displays: Title, Category, Website, Time ago
- Click any entry to view full details in vault

---

## 🔄 Common Workflows

### Adding a New Password
```
Dashboard → Add Password → Fill Form → Save
   OR
Vault → Add Password Button → Fill Form → Save
```

### Finding a Password
```
Vault → Search Box → Type keyword → Click entry → View Details
   OR
Vault → Category Filter → Select category → Browse → Click entry
```

### Editing a Password
```
Vault → Click entry → View modal → Edit button → Update form → Save
```

### Copying Credentials
```
Vault → Click entry → View modal → Click copy icon next to username/password
   OR
Vault → Hover over entry → Click copy icon (username only)
```

---

## 🎓 Video Tutorial (Coming Soon)

### Planned Video Series
1. **Getting Started** - Registration and first login
2. **Adding Passwords** - Complete walkthrough
3. **Organizing Your Vault** - Categories and search
4. **Security Best Practices** - Password management tips
5. **Advanced Features** - Notes, editing, and more

---

## ❓ Frequently Asked Questions

### Q: Where are my passwords stored?
**A:** Passwords are encrypted on your device and stored in a MySQL database on the server. Only you can decrypt them with your master password.

### Q: What if I forget my master password?
**A:** Unfortunately, due to our zero-knowledge architecture, we cannot recover your master password. You would need to create a new account.

### Q: Can I change my master password?
**A:** This feature is planned for a future update. Currently, master password is set during registration.

### Q: Is my data backed up?
**A:** Your data is stored in the database managed by your server. Regular database backups are recommended.

### Q: Can I export my passwords?
**A:** Export functionality is planned for a future release.

### Q: Does this work offline?
**A:** Currently, an internet connection is required. Offline mode is planned for future updates.

### Q: What browsers are supported?
**A:** All modern browsers (Chrome, Firefox, Safari, Edge) with Web Crypto API support.

### Q: Can I use this on mobile?
**A:** Yes! The interface is fully responsive and works on mobile devices through the browser.

### Q: Is this open source?
**A:** Check with your project owner regarding licensing.

---

## 🛠️ Troubleshooting

### "Cannot connect to server"
- Ensure Spring Boot is running: `mvn spring-boot:run`
- Check the application is accessible at http://localhost:8080
- Verify firewall settings

### "Invalid credentials" error
- Double-check email and password
- Passwords are case-sensitive
- Ensure you're using the correct account

### "Master password not found" when viewing passwords
- This means you logged in a previous session
- Log out and log back in to restore the master password
- Master password is stored in sessionStorage (cleared when tab closes)

### Passwords not loading
- Check your internet connection
- Verify you're logged in (check localStorage for accessToken)
- Try refreshing the page
- Check browser console for errors (F12)

### Password strength meter not working
- Ensure JavaScript is enabled
- Try a different browser
- Check browser console for errors

### Copy to clipboard not working
- Ensure site has clipboard permissions
- Try using HTTPS (required by some browsers)
- Use Ctrl+C manually as a workaround

---

## 🎯 Next Steps

### Immediate Actions
1. ✅ Register and log in
2. ✅ Add your first few passwords
3. ✅ Explore the dashboard
4. ✅ Try search and filter features
5. ✅ Organize with categories

### Advanced Usage
1. 📝 Add notes to important entries
2. 🏷️ Categorize all passwords
3. 🔄 Regularly update old passwords
4. 🔍 Use search to find passwords quickly
5. 📋 Copy credentials with one click

### Stay Secure
1. 🔐 Use a strong, unique master password
2. 🚫 Never share your master password
3. 💻 Log out from shared computers
4. 🔄 Change passwords periodically
5. 📱 Enable two-factor authentication (when available)

---

## 📞 Support & Feedback

### Need Help?
- Check the full documentation: `FRONTEND_DOCUMENTATION.md`
- Review the fix report: `REGISTRATION_FIX_REPORT.md`
- Check browser console for errors (F12)

### Found a Bug?
- Note the exact steps to reproduce
- Check browser console for error messages
- Document expected vs actual behavior

### Feature Requests?
- Describe the feature clearly
- Explain the use case
- Consider creating a GitHub issue

---

## 🎉 You're All Set!

Your CryptGuard Vault is ready to protect your passwords with military-grade encryption. Start securing your digital life today!

**Remember:** Your master password is the key to everything. Keep it safe and never share it with anyone.

---

**Happy Password Managing! 🔐**

**Version:** 1.0.0  
**Last Updated:** December 26, 2026  
**Application URL:** http://localhost:8080
