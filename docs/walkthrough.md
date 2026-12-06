# From powering on the STB to testing shortcuts

[← Back to README](../README.md)

This is what I did on one JHSD200, in order. It's a record of the experiment, not a tested unlock installer. The modified mapper, its dependencies and a generic rollback aren't included, and commands may differ on other firmware or upstream versions.

> [!WARNING]
> The mapper I used clears accessibility settings. Read [accessibility and privacy](accessibility-and-privacy.md) first.

| Step | What it covers |
| --- | --- |
| [1](#1-identify-the-box-and-connect-the-screen) | Identify the box and connect the screen |
| [2](#2-record-the-network) | Record the network |
| [3](#3-the-adb-experiment) | The ADB experiment |
| [4](#4-connect-adb) | Connect ADB |
| [5](#5-save-a-baseline-and-set-up-home) | Save a baseline and set up Home |
| [6](#6-the-remote-mapper-and-voice) | The remote mapper and voice |
| [7](#7-the-shortcut-bug) | The shortcut bug |
| [8](#8-restore-the-network-and-test) | Restore the network and test |
| [Errors](#errors-i-hit) | What went wrong |

---

## 1. Identify the box and connect the screen

1. Connect the STB's HDMI **output** to a TV or monitor HDMI **input**, pick that input, then plug in the STB's power. A PC's HDMI output can't show the STB's picture; use a real display or a capture device.
2. Keep the screen visible. ADB authorization shows a prompt on the TV and you need the remote to approve it.
3. Open the About screen and note the model and build. Mine showed JHSD200, first on build 11.3.46, later 11.4.5.
4. For the Wi-Fi method, keep the PC and STB on the same trusted network. My first direct-Ethernet attempt needed a real cable from the PC to the STB and a matching network configuration, so check the cable is actually connected.

> [!CAUTION]
> The Details screen shows the serial number, customer ID and MAC addresses. Don't share them.

To cold-restart the STB, unplug **its power adapter**, wait a few seconds, and plug it back in. Don't touch the router's fiber cable.

## 2. Record the network

On the STB, note the Wi-Fi network, DHCP or static IP settings, gateway, prefix length, DNS and proxy. On the router, note the original LAN/DHCP DNS setup. Keep these notes private.

A router-wide DNS change affects the whole household. If you point it at your PC, every device loses name resolution when the PC or its DNS server stops.

I temporarily pointed DNS at a local PC running Technitium, with a local record for the ACS hostname pointing at that PC's LAN address. The STB then needed manual network settings, which I reached through a music-player route into Android settings, and it needed a valid network prefix. I can't say that menu path works on every build. Afterwards I put the router back to DNS Proxy and the internet worked. Don't copy anyone else's IP addresses or credentials.

## 3. The ADB experiment

The C200A/JMSC200A Stage 1 script I started with didn't work for this JHSD200. Then I used parts of [sideload-jiostb](https://github.com/ilikechocopies/sideload-jiostb): Docker with GenieACS, its JHS proxy and its Stage 1 workflow. That redirects the STB's ACS traffic to local services and generates a certificate chain, as the upstream project describes. Read its current instructions and security implications yourself. I'm not bundling it or promising it works.

On Windows this used Docker Desktop, Python dependencies and a local DNS service. A machine-specific launcher created temporary LAN-scoped firewall rules and removed them during cleanup. When the services were ready I power-cycled the STB and waited for the **real** device to appear in GenieACS. I had earlier mistaken a synthetic `SIMULATED` record for the STB, so check that the device is real and recently connected.

> [!WARNING]
> The original `stage1.sh` queues USB debugging and debug-validity tasks **and also queues disabling FOTA and enabling downgrade**. That changes firmware-update behavior and isn't just ADB. Queued doesn't mean applied. Read the task list before running it, and don't assume it suits another device.

My earlier PC-offline and direct-Ethernet attempts ran into Windows Internet Connection Sharing on port 53 and never finished. Don't kill service-host processes or change system-wide networking without recording how to restore it. See [test history](test-history.md).

## 4. Connect ADB

Once the STB has network ADB on, find **its LAN IP** in its network settings or your router's device list. On the PC, with the official Android Platform Tools:

```sh
adb connect <STB_IP>:5555
adb devices
```

Approve the prompt on the TV only if the computer is yours.

| `adb devices` shows | Meaning |
| --- | --- |
| `unauthorized` | Authorization isn't finished |
| `device` | Authorized connection |

A TCP connection alone doesn't prove you're authorized, or that the earlier TR-069 tasks applied.

> [!CAUTION]
> Don't post the address or your ADB keys. Turn network ADB off when you're done, and never expose it to the internet.

## 5. Save a baseline and set up Home

Before changing anything, follow [rollback](rollback.md) and keep the first copy of your baseline. Install only a launcher you trust that works on this device, keep a fallback, and choose Home through supported settings or ADB.

I used [CleanYourTV](https://github.com/Gathin23/cleanyourtv). Get it from its upstream project and check it yourself. This repository doesn't include a reproducible install package.

## 6. The remote mapper and voice

I reviewed the standalone mapper from [stb-enhance](https://github.com/Adityaraj3136/stb-enhance). Its installer and app use sensitive permissions and change accessibility, and its boot receiver launches Monet. ADB refused to disable that receiver on its own on this firmware, so I removed the receiver declaration from the APK and redirected the launcher references. The helper in [`boot-helper/`](../boot-helper/README.md) is the boot-start approach I tested.

> [!WARNING]
> **The mapper service still cleared the enabled accessibility services.**

The modified APK and `input_helper.dex` aren't included until I've sorted out redistribution rights and more testing. This isn't a ready-to-run mapper guide. Having stock Jio Voice Assist installed also doesn't prove voice works end to end.

## 7. The shortcut bug

Even after that, the mapper read a `GlobalKeyManager` line about the stock launcher as "a launcher started" and sent the screen Home right after a shortcut app opened. I narrowed the match and switched the launcher fallback to CleanYourTV, and the shortcut then opened instantly. Details in [the shortcut bug](remote-shortcuts.md). Test each button yourself; I haven't retested the final patch after a reboot.

## 8. Restore the network and test

Put the router DNS, STB proxy and IP settings, PC firewall rules and services back to **your own** baseline. After I did, router DNS Proxy and an internet ping worked, which doesn't prove every streaming service did. Check browsing, streaming, DNS, voice and the remote. Remove any temporary lab services, and compare accessibility settings against your baseline.

For a reboot test, record Home, accessibility and service state before and after, and keep a way to recover. Don't publish raw logs or identifiers.

---

## Errors I hit

| Problem | What to know |
| --- | --- |
| Docker engine unavailable | Wait for Docker Desktop's Linux engine to start. A pulled image doesn't mean the daemon is up. |
| Python or `cryptography` missing, or the Microsoft Store alias picked | Check which interpreter and environment you're really using. A deprecation warning isn't necessarily a failure. |
| Port 53 held by Windows `SharedAccess` | Find the owning service. My attempt to stop it didn't work. |
| Synthetic GenieACS device selected | Pick the real STB, not `TEST` or `SIMULATED`. |
| `HTTP 405` in a synthetic check | A successful TLS exchange doesn't mean the check passed. |
| Static IP rejected | The prefix field was blank at first. Use values for your own network. |
| STB lost internet after DNS changes | Restore the router and STB settings you recorded. |
| Mapper component disable rejected | The firmware raised `SecurityException`. I found no general ADB workaround. |
| Lint dependencies unavailable offline | My local build skipped release lint, so there's no lint result. |
| Mapper returned to Home | The false log match; see [step 7](#7-the-shortcut-bug). |

More detail: [test history](test-history.md).
