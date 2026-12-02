# YT Style – what was changed

Everything YT Style adds lives in new files, except **3 small edits** to upstream files.
Only those 3 edits (and the copied files below) can cause work when SmartTube updates.

## Edits to upstream files

| File | Change | Why |
|---|---|---|
| `smarttubetv/build.gradle` | 2 lines added at the end: `apply from: "ytstyle.gradle"` | Adds the `styt` flavor |
| `smarttubetv/src/main/java/.../tv/presenter/VideoCardPresenter.java` | 1 line at the top of `updateCardBackgroundColor()` | Hands video cards to `YtStyle` |
| `.github/workflows/` | Upstream workflows removed (CI, cleanup, stale, virustotal) | They would run in your fork. The sync ignores upstream changes to `.github/` |

## Upstream files copied and changed (in `smarttubetv/src/styt/res/`)

These replace the upstream file with the same name. If upstream changes the original, the sync opens an issue so you can bring the change over.

| Copy | Original | What is different |
|---|---|---|
| `layout/lb_playback_transport_controls_row.xml` | `src/main/res/layout/` | Progress bar above the buttons, time on the left under the bar, dark fade behind the controls |
| `layout/icon_header_item.xml` | `src/main/res/layout/` | Rounded pill on the focused left-menu item, more padding |
| `values/ytstyle_theme.xml` | Dark Grey styles in `src/main/res/values/styles.xml` | YouTube background color, row titles, player title/time text |
| `values/ytstyle_dimens.xml` | `card_width` / `card_height` in `src/main/res/values/dimens.xml` | 16:9 thumbnails |
| `values/strings.xml`, `mipmap-*` | `src/ststable/res/` | App name "SmartTube YT", same icons |
| `values/ytstyle_updates.xml` | `common/src/ststable/res/values/update_urls.xml` | Updater uses your own releases, never the official APK |

## New files

| File | What it does |
|---|---|
| `smarttubetv/ytstyle.gradle` | The `styt` flavor: own package `org.smarttube.ytstyle`, uses the stable variant of the libraries |
| `smarttubetv/src/main/java/.../tv/ytstyle/YtStyle.java` | Card look: rounded thumbnails, white outline on focus, no box behind the text, white title + grey info line, rounded duration badge |
| `smarttubetv/src/main/res/values/ytstyle.xml` | YT Style colors and sizes (change the look here). `ytstyle_enabled` is false here and true in the flavor |
| `smarttubetv/src/main/res/drawable/ytstyle_card_focus_ring.xml` | The white outline around the focused thumbnail |
| `smarttubetv/src/styt/res/values/ytstyle_enable.xml` | Turns YT Style on for this flavor |
| `smarttubetv/src/styt/res/drawable/ytstyle_header_bg.xml` | Left-menu pill |
| `smarttubetv/src/styt/res/drawable/ytstyle_player_gradient.xml` | Dark fade behind the player controls |
| `.github/workflows/ytstyle-sync.yml` | Daily: merge the new SmartTube stable, open issues on conflicts / changed copied files |
| `.github/workflows/ytstyle-build.yml` | Build, sign, publish releases and the update manifest |
| `ytstyle/scripts/find_stable_commit.sh` | Finds which upstream commit is the current stable release |
| `ytstyle/UPSTREAM_STABLE` | The stable version yt-style is based on (updated by the sync) |
| `ytstyle/OVERRIDES.txt` | Upstream files the sync watches |

## Quick tweaks

- **Colors, corner radius, outline width, text spacing:** `smarttubetv/src/main/res/values/ytstyle.xml`
- **Card size:** `smarttubetv/src/styt/res/values/ytstyle_dimens.xml`
- **Background, row titles, player text:** `smarttubetv/src/styt/res/values/ytstyle_theme.xml`
- **Player layout:** `smarttubetv/src/styt/res/layout/lb_playback_transport_controls_row.xml`

Push to `yt-style` and the build runs. The TV offers the update by itself (or reinstall from the `yt-latest` link).
