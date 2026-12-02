# SmartTube YT – setup

SmartTube with a YouTube-like look (home, search, player), rebuilt by GitHub Actions every time
SmartTube puts out a new **stable** version. It installs as a separate app ("SmartTube YT",
package `org.smarttube.ytstyle`), next to the official SmartTube.

First build is based on SmartTube stable **32.80** (upstream commit `077009ca`).

---

## 1. Fork and add the files (once)

1. On GitHub, fork https://github.com/yuliskov/SmartTube.
2. On your computer:

```bash
git clone --recurse-submodules https://github.com/<you>/SmartTube.git
cd SmartTube
git checkout -b yt-style 077009ca3ff3e38745e369c6879b45a54ae928e7
git submodule update --init --recursive
git apply --binary /path/to/ytstyle.patch
git status          # check the changes
git add -A
git commit -m "Add YT Style"
git push -u origin yt-style
```

(If you used the zip instead of the patch: unzip it over the repo, then delete the 4 upstream
workflows listed in `ytstyle/PATCHES.md`, then `git add -A`.)

## 2. GitHub settings for your fork (once)

1. **Settings > General > Default branch:** switch to `yt-style`.
   Scheduled workflows only run on the default branch.
2. **Settings > General > Features:** tick **Issues** (the sync opens issues when something needs you).
3. **Actions tab:** click "I understand my workflows, go ahead and enable them".
4. **Settings > Actions > General > Workflow permissions:** "Read and write permissions".

## 3. Signing key (once – keep it safe)

Every build must be signed with the same key, or the TV refuses the update.
Make the key once and keep a backup of the `.jks` file and passwords.

```bash
keytool -genkeypair -v -keystore ytstyle.jks -alias ytstyle \
        -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 ytstyle.jks > ytstyle.jks.b64      # macOS: base64 -i ytstyle.jks -o ytstyle.jks.b64
```

**Settings > Secrets and variables > Actions > New repository secret:**

| Name | Value |
|---|---|
| `SIGNING_KEY` | contents of `ytstyle.jks.b64` |
| `KEY_STORE_PASSWORD` | the keystore password |
| `ALIAS` | `ytstyle` |
| `KEY_PASSWORD` | the key password (same as keystore password if you pressed Enter) |

## 4. First build

**Actions > "YT Style - Build" > Run workflow** (branch `yt-style`). Takes about 10–15 minutes.
When it is done, the APKs are under **Releases > SmartTube YT (latest)**.

## 5. Install on the Nebula Cosmos

Easiest: install **Downloader** (by AFTVnews) on the projector and enter:

```
https://github.com/<you>/SmartTube/releases/download/yt-latest/smarttube_yt_armeabi-v7a.apk
```

Or with adb: `adb connect <projector-ip>` then `adb install smarttube_yt_armeabi-v7a.apk`.

After installing, in the app:
- **Settings > User interface > Color scheme:** "Dark Grey" (the default). The YT look is built on this scheme.
- Optional, closer to YouTube: **Settings > User interface** turn off "Auto-scroll cropped title".
- Optional: **Settings > Player > Setup player buttons** hide the buttons you never use.

## 6. Updates (automatic)

- Every day the **sync** workflow checks the official SmartTube stable version. When there is a
  new one, it merges it into `yt-style` and starts the build.
- The app checks `yt-latest` by itself and offers the update (**Settings > About** to check by hand).
- You get a GitHub notification if something fails.

### When an issue is opened

- **"Merge conflict with SmartTube stable X":** nothing was pushed. Follow the steps in the issue
  (merge on your computer, fix the files, push). The build runs after your push.
- **"Check YT Style after SmartTube X":** the build still ran, but upstream changed a file that
  YT Style copied. Open that screen on the TV. If something looks wrong or crashes, compare the
  upstream change (link in the issue) with the copy listed in `ytstyle/PATCHES.md`.

Run the sync by hand anytime: **Actions > "YT Style - Sync with SmartTube stable" > Run workflow**
(tick "Build even if there is no new stable version" to rebuild).

## Changing the look

See "Quick tweaks" in `ytstyle/PATCHES.md`. Push to `yt-style`, and the build runs.
