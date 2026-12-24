# My Android App 📱

A simple Android app that builds into an APK **for free** using GitHub Actions — no Android Studio needed!

## What the App Does

A simple "Tap Counter":
- Shows a welcome message
- Counts how many times you tap the button
- Has a Reset button

Great as a starter template — easy to modify and learn from.

---

## 🚀 How to Build the APK (3 Steps)

### Step 1: Create a GitHub Repository
1. Go to [github.com/new](https://github.com/new)
2. Repository name: `my-android-app` (or anything you like)
3. Choose **Public** ✅ (so builds are free)
4. Click **"Create repository"**

### Step 2: Upload These Files
Either:
- **Easy (web):** On the new repo page, click "uploading an existing file" → drag the entire `my-android-app` folder contents
- **Command line:**
  ```bash
  cd my-android-app
  git init
  git add .
  git commit -m "first commit"
  git branch -M main
  git remote add origin https://github.com/YOUR_USERNAME/my-android-app.git
  git push -u origin main
  ```

### Step 3: Get Your APK
1. Go to your repo → **"Actions"** tab
2. Wait for the build to finish (5-10 minutes) ☕
3. Click the green ✅ workflow run
4. Scroll to the bottom → **"Artifacts"** section
5. Click **`app-debug`** to download a ZIP file
6. Unzip it → you'll find **`app-debug.apk`**
7. Transfer the APK to your Android phone (USB / email / cloud)
8. Tap the APK file on your phone to install
9. If prompted, allow **"Install from unknown sources"**

🎉 **Done!** Your app is installed!

---

## 🛠️ How to Modify the App

| Want to change... | Edit this file |
|-------------------|----------------|
| Button text / labels | `app/src/main/res/values/strings.xml` |
| Colors / theme | `app/src/main/res/values/themes.xml` |
| App behavior | `app/src/main/java/com/example/myapp/MainActivity.kt` |
| App layout | `app/src/main/res/layout/activity_main.xml` |

After editing, push your changes to GitHub — a new APK builds automatically!

---

## 📁 Project Structure

```
my-android-app/
├── .github/workflows/build.yml    ← GitHub Actions build script
├── app/
│   ├── build.gradle.kts           ← App-level Gradle config
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/myapp/MainActivity.kt
│       └── res/
│           ├── layout/activity_main.xml
│           └── values/strings.xml, themes.xml, colors.xml
├── build.gradle.kts               ← Root Gradle config
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

## 💡 Tips

- **First build takes longer** (~10 min) because Gradle downloads everything. Subsequent builds are faster (~3-5 min).
- **Custom icon**: Add your icon files to `app/src/main/res/mipmap-*/` to replace the default Android icon.
- **Release APK**: To build a signed release APK, see Android's [signing guide](https://developer.android.com/studio/publish/app-signing).
- **Privacy**: Since this is a public repo, don't commit API keys or secrets. Use a private repo if you need that (you still get 2,000 free build minutes/month).
