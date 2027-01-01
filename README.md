# NIKSS Android starter (cloud-build)
This is an early installable Android prototype: Hindi speech recognition, Hindi text-to-speech, a dark NIKSS interface, and basic local demo replies.

It does NOT yet include an online AI backend, web search, or always-on wake-word listening.

## Cloud build
1. Create a GitHub repository named `NIKSS`.
2. Upload the contents of this folder to the repository (not the ZIP file itself).
3. Open the repository's Actions tab and run `Build NIKSS APK` (or wait for the push build).
4. Open the successful workflow run and download the `NIKSS-debug-APK` artifact.
5. Extract the artifact ZIP to get `app-debug.apk`.

The APK is a debug build. Android may ask you to allow installation from the browser/files app.
Never share GitHub password or OTP with anyone.
