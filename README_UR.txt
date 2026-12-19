ROSHNI RECORDER - ANDROID PROJECT

یہ ZIP ایک ابتدائی Android/Kotlin پروجیکٹ ہے، تیار شدہ APK نہیں۔

اس ورژن میں:
- English interface
- Urdu/English Text-to-Speech announcement preference
- Android MediaProjection permission flow
- Screen video + microphone recording کا بنیادی نفاذ
- GitHub Actions کے ذریعے Debug APK build workflow

ابھی شامل نہیں:
- Intro/Outro editor اور background music mixing
- Internal audio capture
- Pause/Resume UI
- Floating controls
- Screenshot
- Whisper offline transcription
- مکمل device-by-device accessibility/compatibility testing

موبائل سے APK بنانے کا طریقہ:
1. ZIP کو GitHub پر ایک نئے repository میں upload کریں۔
2. GitHub repository میں Actions tab کھولیں۔
3. "Build Roshni Recorder APK" workflow منتخب کریں۔
4. Run workflow دبائیں۔
5. کامیابی کے بعد workflow کے Artifacts حصے سے RoshniRecorder-debug-apk ڈاؤن لوڈ کریں۔
6. ZIP artifact کھولیں؛ اس کے اندر app-debug.apk ہوگا۔

نوٹ:
- GitHub account درکار ہوگا۔
- یہ Debug APK ہے، Play Store release/signing کے لیے الگ signing درکار ہے۔
- Android کی اجازتوں، OEM پابندیوں اور API version کے باعث حقیقی ڈیوائس پر ٹیسٹ ضروری ہے۔
- اس پروجیکٹ کو error-free یا تمام مطلوبہ فیچرز والا مکمل recorder قرار نہیں دیا جا رہا۔
