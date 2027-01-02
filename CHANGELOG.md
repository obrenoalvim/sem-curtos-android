# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Added
- A notice when one minute is left of the daily limit for an app.

## [0.3.0] - 2026-12-30

### Added
- A "Keep it on" section that shows which permissions are missing, including Autostart on Xiaomi phones, which HyperOS resets on every update. The app also sends a notification when that happens.
- A check every 15 minutes: if the phone killed the service, the app turns it back on when it has the permission, or tells you.
- Snapchat Spotlight, TikTok Lite, Douyin, Edge and Vivaldi. Not tested on a phone yet.
- Browser detection for more short-video sites: Facebook Reels tab, VK clips, OK.ru and Rumble shorts, ShareChat, Douyin, Kuaishou, Xiaohongshu, Snack Video and more.
- Covers videos in the Instagram feed and scrolls to the next post when you stop on one.
- English and Portuguese, with a language choice in the app on Android 13 or later.

### Changed
- The app no longer shows in recent apps, so clearing them is less likely to kill the service.
- New look: one status card, daily limits with app icons and usage bars on the first screen, and options in sheets.
- With two permissions granted once over adb, the bank pause now ends about 1 minute after you leave the bank, instead of after 5 minutes.
- The bank pause now disables the whole accessibility service instead of only its switch, since some banks object to it just being available.
- The daily limit is now set per app, for Instagram, YouTube, Brave and Chrome, and counts all the time you use the app. When it runs out, the app closes until tomorrow. On Instagram, chats stay open and do not count. A limit set in 0.2.0 has to be chosen again.

### Fixed
- A video from an Instagram chat should no longer close when you hold it to speed it up or type a comment, and suggested videos after it now close.
- Shorts are also recognised by a second screen element, in case YouTube renames the first.
- When the Instagram daily limit runs out, profiles, posts, search results and stories opened without the tab bar now close too. Time spent on them also counts.
- Reels, Shorts, TikTok and Kwai always close. Before, they stayed open while the daily limit had time left.
- YouTube search links with "shorts" in the query are no longer treated as Shorts.
- Searching for a blocked site, such as www.tiktok.com on Google, no longer closes the results page.

## [0.2.0] - 2026-12-28

### Added
- Signed APK in the GitHub releases.
- Closes the video preview that opens when you press and hold a video in Instagram Explore.
- Chats-only switch for Instagram: it opens on your chats and leaves the other tabs. Off by default.
- Daily limit: allows 5, 10, 15 or 30 minutes of short videos a day before it starts leaving them. Off by default.
- Bank pause: turns the service off when you open one of the apps you choose, and reminds you to turn it back on. With a permission granted once over adb, it comes back by itself after about 5 minutes.

### Changed
- Renamed from Sem Curtos to Feed Exit. The application ID is now `com.feedexit`, so Android installs it as a new app: uninstall the old one and turn the accessibility switch on again.
- Videos opened from an Instagram chat stay open. A switch in the app turns this off.

### Fixed
- The status screen now follows the service itself, so it no longer shows the wrong state.

## [0.1.0] - 2026-12-27

### Added
- Accessibility service that leaves Reels on Instagram and Shorts on YouTube.
- Same for Shorts, Reels, TikTok and Kwai addresses opened in Brave or Chrome.
- Returns to the home screen when TikTok or Kwai opens.
- Status screen with a shortcut to the accessibility settings.
