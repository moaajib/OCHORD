<p align="center"><img src="Logo.png" width="80" alt="OCHORD"></p>

# OCHORD 3.0 · Stable Build 94

**Discord Rich Presence with the Discord Social SDK** · **Custom fonts and wordmarks** · **Adaptive Glass**

[Download for Android](https://moaajib.github.io/OCHORD/#install) · [Full changelog](https://github.com/moaajib/OCHORD/releases/tag/v3.0) · [See the new designs](https://moaajib.github.io/OCHORD/) · [Upgrade guide](https://moaajib.github.io/OCHORD/update.html)

![OCHORD 3.0 on Android phones](website/public/v3/launch.png)

## Share what’s playing on Discord

OCHORD now uses the [Discord Social SDK](https://docs.discord.com/developers/discord-social-sdk/development-guides/setting-rich-presence). If you used Discord in 2.0, reconnect once in Settings. Choose **Use Discord on this device** with the signed-in Discord app, or **Connect with Discord** to authorize a linked account.

Customize your activity wording, buttons and quality details. Private Listening pauses sharing. Disconnect at any time. The old Discord web login and direct user-token connection have been removed.

![Discord Rich Presence and an example activity](website/public/v3/discord.png)

## Make the lettering yours

In **Settings → Typography**, import up to 12 TTF or OTF files. Choose separate fonts for the interface, album titles, artist names, player titles and lyrics. Preview album and artist lettering at 75–300% and align each independently.

For an individual album or artist, enable **Custom wordmarks**, open its three-dot menu and choose a PNG or WebP. Reset typography any time without losing the imported fonts.

![Custom lettering on album and artist pages](website/public/v3/type.png)

## From cover to controls

- **Adaptive Glass** starts off. Theme Aware uses artwork colors and keeps your theme brightness. Dynamic follows the artwork’s brightness too.
- **Player controls** let you rearrange Lyrics and Queue alongside up to two of Cast, Audio pipeline, Shuffle and Loop. Tap the time display to switch duration formats.
- **Library and downloads** now keep guest saves across launches. Download eligible albums and public playlists independently of their library status. Album credits can display a verified UPC or EAN when the edition matches.
- **Storage & Cache** shows artwork, animation, translation and temporary file usage separately from private downloads. Automatic streamed-song caching is off. The managed cache defaults to 512 MB.
- **Landscape tablets** can keep the player centered or put lyrics, the queue or track info beside the cover.

![Synced lyrics on a landscape tablet](website/public/v3/tablet.png)

## What changed for 2.0 users

- **Artist History** and the **Now Playing screensaver** have been removed. Weekly, monthly and yearly Replay remain.
- **Smart playlists, personal folders and saved queues** from the former library tools are gone. Standard playlists and the active queue remain.
- **Cover Studio** and its generated playlist designs have been removed. You can still choose a photo or preset cover.
- **Legacy Discord login, direct account-token access and account status controls** have been retired. Use the Social SDK connection above.
- **Manual layout controls** for navigation and mini-player dimensions, icon and artwork sizes, content offset, top-bar depth and quality badge opacity have been removed. The Keep screen on selector, Automatic song caching and the cache-folder switch have also been removed.
- **Show Audio Output** has been replaced by Bottom controls. The separate Show total duration switch has moved to the player’s time display.

## Choose your APK

**Already on an earlier 3.0 test build?** The updater compares version names. Download the matching Build 94 APK below and install it over your current copy.

Android 8.0 or later. Install over your existing copy and confirm in Android. [Verify the SHA-256 checksums](https://github.com/moaajib/OCHORD/releases/download/v3.0/SHA256SUMS.txt).

| Device | APK |
| --- | --- |
| Most modern phones and tablets | [arm64-v8a](https://github.com/moaajib/OCHORD/releases/download/v3.0/OCHORD-v3.0_arm64-v8a.apk) |
| All supported architectures | [Universal](https://github.com/moaajib/OCHORD/releases/download/v3.0/OCHORD-v3.0.apk) |
| Older ARM devices | [armeabi-v7a](https://github.com/moaajib/OCHORD/releases/download/v3.0/OCHORD-v3.0_armeabi-v7a.apk) |
| Intel or AMD tablets and emulators | [x86_64](https://github.com/moaajib/OCHORD/releases/download/v3.0/OCHORD-v3.0_x86_64.apk) |

## More ways to listen

Enjoy synced lyrics, translation and pronunciation, your own API provider with OCHORD Intelligence, Live Canvas, 8D Audio, EQ, crossfade, Automix, gapless playback, Listen Together, Replay, private listening, local music, playlist imports, widgets, Drive backups and compatible USB DAC output. Hi-Res Lossless, Dolby Atmos and motion artwork depend on the recording, provider and device. Add-ons requiring the separate BitChord authentication server remain unavailable in this build.

## Community and support

[Discord](https://discord.gg/gCgmFUJWJ5) · [X](https://x.com/aajib_mohammad) · [Instagram](https://instagram.com/aajib_mohammad) · [Razorpay](https://pages.razorpay.com/fundforacamerabyaajib) · [Buy Me a Coffee](https://buymeacoffee.com/aajib)

[Privacy Policy](https://moaajib.github.io/OCHORD/privacy.html) · [Terms](https://moaajib.github.io/OCHORD/terms.html)

## Credits

- **Forked from & built on:** [**BitChord**](https://github.com/kushagrasinghx/BitChord) by Kushagra Singh and all upstream BitChord contributors — preserved here with full attribution under **GNU GPL v3.0**.
- **Design & feature inspirations:** Apple Music, [Dial](https://github.com/shteeeb/Dial), and upstream credits including [am-lyrics](https://github.com/binimum/am-lyrics), [lrc.red](https://lrc.red), [BiniLyrics](https://github.com/binimum), [BetterLyrics](https://github.com/better-lyrics/better-lyrics), [LyricsPlus](https://github.com/ibratabian17/YouLyPlus), [SimpMusic](https://github.com/maxrave-dev/SimpMusic), [Unison](https://unison.boidu.dev), [LRCLIB](https://lrclib.net), [Genius](https://genius.com), and [Mornye](https://github.com/mornyeapp/Mornye).

---

## Disclaimer

OCHORD is an independent, third-party audio player and client. It does not host, upload, or distribute copyrighted music files. Users are responsible for complying with applicable local laws and third-party terms of service.

## License

Licensed under the **GNU General Public License v3.0 (GPLv3)** — see [LICENSE](LICENSE). All modifications remain open source under the same license.
