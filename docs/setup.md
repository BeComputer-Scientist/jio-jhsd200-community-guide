# Setup

[← Back to README](../README.md)

I tested this on one JHSD200 running Android 11: first on build `11.3.46`, later on `STB-JHSD200-11.4.5`. Check your own model and build before copying anything.

## What you need

- [ ] Your own STB, a TV you can see it on, and its working remote
- [ ] A PC and the STB on a trusted local network, with Android Platform Tools on the PC
- [ ] An authorized ADB connection. I don't cover the unlock itself; the upstream [sideload-jiostb guide](https://github.com/ilikechocopies/sideload-jiostb) does, so read it and check it supports your model and build
- [ ] A fallback launcher and a way to recover before you change Home or the remote

## Save a baseline first

Record the model, build, current Home, accessibility services, notification listeners, voice settings and DNS. Keep it private and outside the repo. Don't overwrite it on a retry, because it's your only snapshot of the original state. The commands are in [rollback](rollback.md).

## Launcher and remote

I installed CleanYourTV and set it as Home. For the remote I used a modified third-party SmartRemoteService APK plus a small helper I built. The APK and installer aren't published here because I haven't sorted out redistribution rights, the accessibility problem, or testing on a clean device. The helper's source is in [`boot-helper/`](../boot-helper/README.md) so you can read it.

If you use the original upstream tool, read its scripts and APK first. It does more than it advertises.

> [!WARNING]
> The service I used clears accessibility settings. If you need accessibility services, stop here.

Network ADB gives full control of the box. Use it only on a trusted network, turn it off when you're done, and never expose it to the internet.

---

Next: [Walkthrough](walkthrough.md) · [Rollback](rollback.md)
