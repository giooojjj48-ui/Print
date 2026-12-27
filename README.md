# PrintDirect — Android APK (Build from Phone via GitHub Actions)

## No Laptop Needed — Build APK on GitHub Actions
1. Unzip `PrintDirect_Android_Project.zip` on your phone.
2. Open https://github.com in Chrome (switch to **Desktop site** if needed), sign in, and click **New repository** (name it `PrintDirect`).
3. Upload all files from inside the `PrintDirect` folder (make sure `.github/workflows/build.yml` is included).
4. Click the **Actions** tab in your repository.
5. Wait ~3–5 minutes for **Build Android APK** to turn green (if it didn't auto-start, click **Build Android APK → Run workflow**).
6. Open the finished run and download **PrintDirect-debug-apk** at the bottom — unzip it to get `app-debug.apk` and install on your Android phone!

## Features
- Exact same minimal English NokoPrint-style template (`#00897B` top bar, top-right **Select Printer** button with full printer details, **Photo / Document / Text**, live preview, **Options**, and **PRINT**).
- Native Android USB Host auto-detection (`UsbManager` + `USB_DEVICE_ATTACHED` filter) for **Canon PIXMA G2012** and other USB printers.
- Wi-Fi IPP/mDNS printer discovery (`NsdManager`).
- Native `PrintManager` printing for PDF, images, and text + raw USB bulk-out helper for thermal printers.
