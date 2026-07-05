# Farhan Files — Android File Manager App

Ye ek chota, fully-working file manager app hai (AmazeFileManager se inspire, lekin
poora naya/simple code) — naam **Farhan Files**, apna logo, splash screen, aur AdMob
ads ke sath.

## Features
- Internal storage browse karo (folders/files list)
- File pe tap karke open karo (default app se)
- Rename aur Delete (⋮ button se)
- Naya folder banao
- Splash screen (Farhan Files logo ke sath)
- AdMob banner ad (neeche screen pe)

---

## Run kaise karein (IMPORTANT — exact steps follow karo)

### Cheez jo chahiye
- **Android Studio** (latest stable version) — https://developer.android.com/studio
- Internet connection (Gradle dependencies download karne ke liye — pehli baar zyada time lagega)

### Steps

1. Is zip file ko **extract** karo apne computer pe.
2. Android Studio kholo → **File → Open** → extract ki hui `FarhanFiles` folder select karo.
3. Android Studio khud automatically:
   - Gradle wrapper (`gradlew`) generate/verify karega
   - Saari dependencies download karega (AndroidX, Material, AdMob, etc.)
   - Ye pehli baar 2-5 minute le sakta hai — neeche "Sync" progress bar dikhega.
4. Sync complete hone ke baad, top pe **app ▶️ Run** button dabao (ya `Shift+F10`).
5. Emulator ya apna phone (USB debugging ke sath) select karo → Run.

> ⚠️ Agar "Gradle sync failed" aaye: Android Studio ke andar **File → Sync Project with Gradle Files** dabao. Zyadatar cases me ye khud fix ho jata hai kyunki Android Studio missing SDK/Gradle components khud download kar leta hai.

### Pehli baar app kholte waqt
- App tumse **"All Files Access"** permission mangega (Android 11+ ke liye zaroori hai
  files dekhne ke liye). "Grant permission" dabao → Settings me toggle ON karo → back aao.
- Permission dene ke baad file list dikhne lag jayegi.

---

## AdMob — Real ads ke liye (IMPORTANT)

Abhi is project me **Google ke TEST ad IDs** lagi hain (taake app turant chal jaye
bina kisi setup ke). Real paise kamane ke liye:

1. https://admob.google.com pe account banao
2. Apni app register karo → **App ID** aur **Banner Ad Unit ID** milegi
3. `app/src/main/AndroidManifest.xml` me ye line change karo:
   ```xml
   <meta-data
       android:name="com.google.android.gms.ads.APPLICATION_ID"
       android:value="TUMHARI-APP-ID-YAHAN" />
   ```
4. `app/src/main/res/layout/activity_main.xml` me:
   ```xml
   ads:adUnitId="TUMHARI-BANNER-AD-UNIT-ID-YAHAN"
   ```

> ⚠️ Test ID ke sath app store pe publish mat karo — Google policy violate hoti hai
> aur account suspend ho sakta hai. Publish se pehle real IDs zaroor lagana.

---

## GitHub se free APK build kaise karein (bina Android Studio ke!)

Is project me `.github/workflows/build-apk.yml` file already included hai. Bas ye steps follow karo:

1. **GitHub pe naya repository banao** (github.com pe "New repository" — public ya private, dono chalega)
2. Ye poori `FarhanFiles` folder us repo me upload/push kar do:
   ```bash
   cd FarhanFiles
   git init
   git add .
   git commit -m "Farhan Files first version"
   git branch -M main
   git remote add origin https://github.com/TUMHARA-USERNAME/TUMHARA-REPO.git
   git push -u origin main
   ```
   (Ya GitHub website pe "Upload files" button se bhi drag-drop kar sakte ho)
3. Push hote hi GitHub apne aap **Actions** tab me build shuru kar dega
   (repo ke andar "Actions" tab pe click karke progress dekh sakte ho — 2-4 minute lagenge)
4. Build **green tick ✅** hone ke baad, us workflow run ke page ke neeche
   **"Artifacts"** section me `FarhanFiles-debug-apk` milega — click karke zip download karo
5. Zip ke andar `app-debug.apk` hogi — yahi apni APK hai, seedha phone pe install kar sakte ho

> Ye bilkul free hai, GitHub ke servers pe hota hai — tumhare phone/PC ki koi storage
> ya processing use nahi hoti.


```
FarhanFiles/
├── app/
│   ├── src/main/
│   │   ├── java/com/farhan/files/
│   │   │   ├── ui/SplashActivity.kt
│   │   │   ├── ui/MainActivity.kt
│   │   │   ├── adapter/FileAdapter.kt
│   │   │   └── model/FileItem.kt
│   │   ├── res/
│   │   │   ├── layout/ (activity_main, activity_splash, item_file)
│   │   │   ├── values/ (strings, colors, styles)
│   │   │   ├── drawable/ (logo, splash background)
│   │   │   ├── mipmap-*/ (launcher icons — already generated)
│   │   │   └── xml/file_paths.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## Aage kya edit kar sakte ho
- **Colors** → `res/values/colors.xml`
- **App name** → `res/values/strings.xml`
- **Logo** → `res/drawable/ic_farhan_logo.xml` aur `mipmap-*/ic_launcher.png`
- **Splash duration** → `SplashActivity.kt` me `1500` (milliseconds) change karo
- **Naye features** (search, zip support, cloud storage, etc.) — mujhe batao, add kar dunga

Koi bhi build error aaye ya kuch aur add/change karna ho to screenshot/error message
bhej dena, main fix kar dunga.
