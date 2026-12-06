<div align="center">

<img src="assets/banner.svg" alt="Jio JHSD200: launcher, voice and remote experiments" width="100%" />

![status](https://img.shields.io/badge/status-experimental-orange)
![license](https://img.shields.io/badge/docs-CC%20BY%204.0-lightgrey)

</div>

# Jio JHSD200: launcher, voice and remote experiments

Notes from setting up one Jio JHSD200 set-top box (Android 11): getting ADB access, switching Home to CleanYourTV, adding remote shortcuts with SmartRemote, and finding out why a shortcut sometimes sent the screen back Home.

**In short:** I got CleanYourTV running as Home and fixed a shortcut that kept bouncing back to the launcher. The remote-mapper app I used wipes your accessibility settings, and I haven't found a fix for that.

## Is this for you?

This is a write-up of what I did, not a script you can replay. The modified APK and the unlock scripts aren't included, and I only tested one box. Read it to understand the setup, the shortcut bug and the accessibility problem. Only try any of it on a device and network you own, at your own risk. It may breach your ISP's terms.

> [!WARNING]
> **The SmartRemote service I used clears your enabled accessibility services every time it starts.** If you rely on a screen reader or another accessibility service, don't use it. Details in [accessibility and privacy](docs/accessibility-and-privacy.md).

## Start here

Read the [walkthrough](docs/walkthrough.md). Before changing anything on your own box, save a baseline with [rollback](docs/rollback.md) and check [setup](docs/setup.md).

## What worked

- The real JHSD200 registered with a local GenieACS setup after earlier connection failures.
- CleanYourTV became the default Home launcher.
- A modified SmartRemoteService v2.69 and a small boot helper ran on the device.
- Hard-coded Monet launcher fallbacks were redirected to CleanYourTV.
- The shortcut bug was fixed: the tested shortcut now opens its app instantly.
- The renamed boot helper requested SmartRemote to start after a reboot on this box. A test app without the required permission was denied access to its receiver.

<img src="assets/home-screen.webp" alt="CleanYourTV home screen on the JHSD200 with a row of streaming apps" width="720" />

*CleanYourTV running as the default Home launcher on the JHSD200.*

## The shortcut bug

Pressing the JioTV+ button made Android log a `GlobalKeyManager` line that named the stock launcher. SmartRemote treated any mention of the launcher package as a launcher start and sent the screen Home, so the app and Home raced each other.

```mermaid
flowchart LR
    A[Remote button] --> B[GlobalKeyManager log line<br/>names stock launcher]
    B --> C[SmartRemote sees<br/>launcher package]
    C --> D[Sends screen Home]
    A --> E[Opens the app]
    D -. races .- E
```

The fix was to match only an activity component (`cmp=...`) instead of any mention of the package, and to point the hard-coded launcher fallbacks at CleanYourTV. More in [remote shortcuts](docs/remote-shortcuts.md).

## What I did, and what I didn't

**What I did**

I worked through all of this with assistance, and tested it on my own JHSD200.

- Tracked down why the JioTV+ shortcut bounced back to Home (a broad log match) and narrowed it to `cmp=`. The one-line change is in [remote shortcuts](docs/remote-shortcuts.md#the-one-line-change).
- Redirected the hard-coded Monet launcher fallbacks in the SmartRemote APK to CleanYourTV.
- Built and tested a small boot helper, and protected its receiver with the `DUMP` permission so ordinary apps can't trigger it.
- Wrote down what broke along the way.

**What I didn't do**
- I didn't make CleanYourTV, SmartRemote or stb-enhance, and I'm not affiliated with them.
- I didn't find the Jio unlock. I adapted and tested work from [sideload-jiostb](https://github.com/ilikechocopies/sideload-jiostb).
- I haven't fixed the accessibility wipe.

Upstream projects and licenses are in [CREDITS.md](CREDITS.md).

## What I haven't checked

| Area | Status |
| --- | --- |
| The shortcut fix after a reboot | Not rechecked |
| Every other remote key | Not tested |
| Voice and casting | Not tested |
| Rollback | Not established |
| A clean install on another device or firmware | Not tested |

## All guides

| Guide | What's inside |
| --- | --- |
| [Setup](docs/setup.md) | Prerequisites and what to record first |
| [Walkthrough](docs/walkthrough.md) | The whole experiment, in order |
| [Remote shortcuts](docs/remote-shortcuts.md) | The bug and the fix |
| [Accessibility and privacy](docs/accessibility-and-privacy.md) | Permissions and the accessibility problem |
| [Test history](docs/test-history.md) | What was tried and what happened |
| [Troubleshooting](docs/troubleshooting.md) | Common failures |
| [Rollback](docs/rollback.md) | What to save before changing anything |
| [Boot helper](boot-helper/README.md) | Source and build notes |
| [Credits](CREDITS.md) | Upstream projects |

## Contributing

Report the exact model, firmware, button, what you expected and what happened. Remove IP addresses, device and customer IDs, ADB keys, tokens, raw logs and unredacted screenshots first. One success on one box doesn't prove a whole model works. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

Documentation is [CC BY 4.0](LICENSE). The boot helper code is [MIT](boot-helper/LICENSE). Third-party material keeps its own terms.
