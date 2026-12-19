# Build SYNQ using only your Android phone

This starter project can be built in GitHub's cloud, so you do not need a PC. The workflow in `.github/workflows/android.yml` builds a **debug APK** and uploads it as a downloadable artifact.

## Steps
1. In your phone browser, sign in to GitHub or create an account at github.com.
2. Create a new repository named `SYNQ` (a public repository is simplest for a first build; do not upload private keys or secrets).
3. Extract this ZIP on your phone. Open the extracted `SYNQ` folder.
4. In the repository on GitHub, use **Add file → Upload files**. Upload the *contents* of the `SYNQ` folder, including the hidden `.github` folder. If your mobile browser cannot show hidden files or upload folders, use GitHub's browser desktop-site mode or the GitHub mobile app/browser file picker; ensure `.github/workflows/android.yml` is included.
5. Commit the files to the `main` branch. The workflow should start automatically. If it does not, open the repository's **Actions** tab, choose **Build SYNQ APK**, and tap **Run workflow**.
6. Open the completed workflow run. Under **Artifacts**, download `SYNQ-debug-apk`, extract it, and install `app-debug.apk`. Android may ask you to allow installs from that browser/file manager.

## Important
- This builds the current starter player only. It does **not** include AI frame interpolation yet.
- Keep the repository free of passwords, signing keys, or private personal files.
- If the build fails, send me a screenshot of the failed Actions log and I can help diagnose it.
