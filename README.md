# Spoongram 🥄

Telegram Android 13.3.1 fork (upstream commit `5fc363d`) with a **Spoongram** section in Settings.

The repo is small on purpose: it holds only the patch. GitHub Actions downloads the pinned Telegram source,
applies `apply.py` + `overlay/`, and builds the APK.

## How to build
1. Create a new GitHub repo and upload everything from this archive (keep the `.github/workflows/build.yml` path).
2. Actions → **Build Spoongram** → Run workflow.
3. When it finishes, download the `Spoongram-13.3.1` artifact (contains `app.apk`).

## Optional: your own API keys
Get `api_id` / `api_hash` at https://my.telegram.org and add them in
Settings → Secrets and variables → Actions as `TG_API_ID` and `TG_API_HASH`.
Without them the build uses the upstream keys.

## Mod settings (Settings → Spoongram)
- Don't send the "typing…" status
- Hide sponsored messages
- Hide Premium / Business / Gifts rows in Settings
- Hide Stars / Gram rows in Settings

## Notes
- Package id: `org.spoongram.messenger` (installs next to the official Telegram).
- Firebase push is removed (google-services.json belongs to the official package),
  so turn on "Keep-alive service" in Notifications settings for background messages.
- New mod options: add a key in `SpoonSettings.java`, a row in `SpoonSettingsActivity.java`, and a hook in `apply.py`.
