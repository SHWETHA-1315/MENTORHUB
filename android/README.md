# MentorHub Android (Java)

Native Android application source for MentorHub. The UI is written in Java with Android SDK widgets; it does not use a WebView or a third-party UI library.

## Open and build

Open the `android` folder in Android Studio, install Android SDK Platform 37 and Build Tools 37.0.0, then run the `app` configuration. The app targets Android API 35 and supports Android API 23+.

The GitHub Actions workflow builds a debug APK on pushes that change this folder. Download `mentorhub-debug-apk` from the workflow run's Artifacts section.

## Included native flows

- Demo sign-in screen and step-by-step profile setup with role, costs, routine, available hours, learning styles, and interests.
- Goal and target timeline setup, plus year/semester/month/today roadmap views with completion tracking.
- Learning topic search, transcript-paste summary, Android text-to-speech, and a local interest-based explanation preview.
- Daily performance coach, mentor check-in, educational milestones, savings estimator, scholarship lookup, opportunity searches, explainable progress indicator, and digital twin scenarios.
- Profile and progress values persist locally through Android `SharedPreferences`.

## Production integrations still needed

Google OAuth, cloud account sync, real AI-generated/source-grounded guidance, automatic YouTube subtitles, push notifications, and a verified live scholarships/opportunities feed are not connected. The progress and digital-twin numbers are illustrative rules, not validated predictions. No credentials or API keys are included.
