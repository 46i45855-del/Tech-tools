# Tech Tools

An Android app for visually impaired users, made by Satyam (Satyam Technical for VI Team).
It works with TalkBack and with the phone's own speech engine.

## What is in the app

- A welcome screen with the message "Developed by Satyam Technical for VI Team" and an OK button.
- Three tabs: Home, Tools, More.
- **Home**: a short privacy notice and a line about the app.
- **Tools**: Text Translator, Image Reader, Cash Reader, Talking Camera.
  - **Text Translator** translates into 39 languages and reads the result aloud. It uses the free Google translate web endpoint, so it needs internet.
  - **Image Reader** reads the text in a photo aloud. Choose a photo with the phone's own picker, paste your own free OCR.space key once, and the app reads the text in English or Hindi. It needs internet.
  - **Cash Reader** and **Talking Camera** are not built yet; pressing them speaks what they need.
- **More**: links to the YouTube channel, the WhatsApp channel and the WhatsApp group.

The app has no login, no ads, no payment and no analytics. It sends data only to the translation service and to OCR.space.

## Building the APK

The project builds without Gradle. `build.sh` runs the Android command line tools directly.

```bash
export ANDROID_HOME=/path/to/android-sdk     # needs platforms;android-34 and any build-tools
export KEYSTORE_PATH=/path/to/keystore.jks    # optional: without it you get an unsigned APK
export KEYSTORE_PASSWORD=...                  # the keystore password
export VERSION_NAME=1.1
./build.sh
```

The APK lands in `build/`.

## Building with GitHub Actions

Push a tag and the workflow builds a signed APK and attaches it to a release:

```bash
git tag v1.1
git push origin v1.1
```

The release page then has a permanent download link for that version.

### Signing secrets you must add by hand

The signing keystore is never stored in this repository. Add these repository secrets
(Settings, Secrets and variables, Actions):

| Secret | What it is |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | the keystore file, base64 encoded: `base64 -w0 keystore.jks` |
| `ANDROID_KEYSTORE_PASSWORD` | the keystore password |
| `ANDROID_KEY_PASSWORD` | the key password (often the same) |

Every APK for package `com.techtools` must be signed with the same keystore, or Android
will refuse to install the new version over the old one.

---

# टेक टूल्स

Satyam (Satyam Technical for VI Team) द्वारा बनाया गया, दृष्टिबाधित लोगों के लिए Android ऐप।
यह TalkBack और फ़ोन की अपनी आवाज़ के साथ चलता है।

## ऐप में क्या है

- स्वागत स्क्रीन, जिस पर "Developed by Satyam Technical for VI Team" और एक OK बटन है।
- तीन हिस्से: Home, Tools, More.
- **Home**: छोटी निजता सूचना और ऐप के बारे में एक लाइन।
- **Tools**: Text Translator, Image Reader, Cash Reader, Talking Camera.
  - **Text Translator** 39 भाषाओं में अनुवाद करता है और नतीजा बोलकर सुनाता है। इसके लिए इंटरनेट चाहिए।
  - **Image Reader** तस्वीर में लिखा पाठ पढ़कर सुनाता है। फ़ोन से तस्वीर चुनें, अपनी मुफ़्त OCR.space key डालें, और ऐप हिंदी या अंग्रेज़ी पाठ पढ़ देता है। इंटरनेट चाहिए।
  - **Cash Reader** और **Talking Camera** अभी नहीं बने; दबाने पर ऐप बोलकर बताता है कि इनमें क्या चाहिए।
- **More**: YouTube चैनल, WhatsApp चैनल और WhatsApp ग्रुप के लिंक।

ऐप में कोई लॉगिन नहीं, कोई विज्ञापन नहीं, कोई पैसा नहीं। डेटा सिर्फ़ अनुवाद सेवा और OCR.space तक जाता है।

## APK कैसे बनाएँ

Gradle की ज़रूरत नहीं। `build.sh` सीधे Android command line tools चलाता है।

```bash
export ANDROID_HOME=/path/to/android-sdk
export KEYSTORE_PATH=/path/to/keystore.jks
export KEYSTORE_PASSWORD=...
export VERSION_NAME=1.1
./build.sh
```

APK `build/` फ़ोल्डर में बन जाता है।

## GitHub Actions से बनाना

टैग भेजें, और workflow हस्ताक्षर किया हुआ APK बनाकर release में लगा देगा:

```bash
git tag v1.1
git push origin v1.1
```

उस version का पक्का download लिंक release पेज पर मिल जाएगा।

### हस्ताक्षर (signing) के secrets हाथ से जोड़ने पड़ेंगे

Keystore कभी इस repository में नहीं रखा जाता। Repository secrets में ये तीन जोड़ें:

| Secret | क्या है |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | keystore फ़ाइल, base64 में: `base64 -w0 keystore.jks` |
| `ANDROID_KEYSTORE_PASSWORD` | keystore का पासवर्ड |
| `ANDROID_KEY_PASSWORD` | key का पासवर्ड (अक्सर वही) |

हर APK उसी keystore से हस्ताक्षर होना चाहिए, वरना Android पुराने ऐप के ऊपर नया install नहीं करेगा।
