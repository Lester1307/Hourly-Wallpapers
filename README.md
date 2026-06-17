# 🌌 Hourly Wallpapers (Chroma)

Hourly Wallpapers is a beautifully crafted, premium dark-themed wallpaper application. Elegant Full HD wallpapers arrive every single hour via a simulated live curator feed, keeping your phone or tablet's background fresh, modern, and aesthetically pleasing.

With dynamic image adjustment tools, customized collections, a simulated hour-by-hour timeline, and offline download support, it represents a complete, professional Android experience written in modern **Kotlin** and **Jetpack Compose** with Material Design 3.

---

## 📱 Features & Highlights

- ⏱ **Hour-by-Hour Live Feed**: A simulated premium feed that unlocks new HD wallpapers based on an 8-hour ticking clock.
- 🎨 **Deep Premium Dark Theme**: Handcrafted visual interface leveraging smooth gradient backgrounds, thin glowing borders, and modern typography.
- 🛠 **Adaptive Canvas Adjustments**: Live rotate, offset panning, size scaling, and fine-grain brightness sliders allow you to tailor wallpapers to fit your specific screen proportions.
- 📂 **Custom Wallpapers Collections**: Create personal folders, name them (e.g., "Nordic Minimal", "Retro Tech"), and easily add or remove curated wallpapers to your collections.
- 💾 **Instant Setup & Offline Saves**: Apply wallpapers directly to your Home screen, Lockscreen, or both, or save the high-resolution image to your device storage.
- 🌍 **Fully Offline-First Persistence**: Leverages a robust Room-based SQLite local database, keeping all your collections, favorites, and settings perfectly persistent.

---

## 📥 How to Push this Project to GitHub (Hassle-Free Mobile Guide)

Because you are using **Google AI Studio**, you don't need a computer or code-injection tools to create your GitHub repository. Follow these simple steps directly on your phone or tablet:

1. **Connect to GitHub**:
   - Tap the **Settings/Project Menu** in the sidebar of Google AI Studio.
   - Look for the **"Push to GitHub"** or **"Export"** option.
   - Grant permission to link Google AI Studio to your GitHub Account (if you don't have one, you can sign up for free in 1 minute on [github.com](https://github.com)).

2. **Select or Create a Github Repository**:
   - Choose **"Create a new repository"**.
   - Name it something nice, like `Hourly-Wallpapers` or `Chroma-Wallpapers` and set it to **Public**.
   - Click **"Push"** or **"Export"** to upload all the code.

3. **Get Your Automatic Installer APK**:
   - Once pushed, go to your new repository on GitHub.
   - We have already set up a **GitHub Action** workflow for you!
   - To trigger your first automatic APK compilation:
     1. Scroll to the **Releases** section on your repository homepage.
     2. Tap **"Create a new release"**.
     3. Choose a tag name starting with a `v` (like `v1.0.0`), write a title, and click **Publish Release**.
     4. Tap the **Actions** tab at the top. You will see a workflow running called `Build and Release Android APK`.
     5. After 2–3 minutes, go back to your **Releases** page. You will see `Hourly-Wallpapers-v1.0-debug.apk` ready to download!
     
---

## 📲 How to Install the APK on Your Mobile Phone or Tablet

Since Android blocks apps downloaded outside of the official Google Play Store by default, follow these quick steps to install the APK directly on your device:

1. **Download the APK**: 
   - Visit your GitHub Repository's **Releases** page using your mobile browser.
   - Tap on **`Hourly-Wallpapers-v1.0-debug.apk`** to download.

2. **Allow Installation from Unknown Sources**:
   - Once the download is finished, open the file.
   - If a prompt says *"For your security, your phone is not allowed to install unknown apps from this source"*, tap **Settings**.
   - Toggle the switch named **"Allow from this source"** or **"Install Unknown Apps"** for your mobile browser or file manager.

3. **Install and Run**:
   - Return to the installer prompt and tap **Install**.
   - Launch your premium wallpaper app from the home screen!

---

## 🛠 Tech Stack

- **Framework**: Jetpack Compose (Modern Declarative Android UI)
- **Design Principles**: Material Design 3 (M3) with Custom Neomorphic Accents
- **Language**: 100% Kotlin
- **Local Database**: Room Engine (SQLite persistence for Favorites and Collections)
- **Image Loader**: Coil (Fast, automatic caching and loading of HD image URLs)
- **CI/CD Pipeline**: GitHub Actions (Kotlin Compiler Zulu JDK 17)
