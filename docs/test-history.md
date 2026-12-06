# Test history

[← Back to README](../README.md)

What I tried, roughly in order. These results come from one device and don't prove anything about a whole model.

| Attempt | What happened |
| --- | --- |
| **C200A Stage 1** | GenieACS started but never found a real STB. That script targets a different model, and a missing Ethernet connection also got in the way earlier. |
| **Synthetic Inform** | A simulated device got picked automatically. That isn't proof a real STB connected. The real JHSD200 registered later. |
| **Windows offline approach** | Port 53 clashed with Internet Connection Sharing, and stopping that service failed or behaved inconsistently. I restored the network and firewall afterwards. |
| **Original workflow on Windows** | Problems with Docker readiness, Python/cryptography, shell quoting and PowerShell stderr. Docker's progress output showed as an error even when the pull had worked. |
| **Synthetic health check** | The TLS Inform/session steps passed, but another check returned HTTP 405. That doesn't show the real device works. |
| **Router DNS** | Pointed at a PC-hosted DNS server for testing, then put back to DNS Proxy. A router-wide DNS change affects every device and depends on that PC being up. |
| **Upstream SmartRemote boot receiver** | Reading the code showed it clears accessibility settings and launches Monet. ADB couldn't disable just that receiver on this firmware. |
| **Modified mapper** | I removed the receiver declaration. The service still clears accessibility settings. I redirected the Monet launcher fallbacks to CleanYourTV. |
| **Helper** | Fixed package activation and Android 11 package-visibility problems. An earlier version started the mapper after reboot. |
| **Protected helper** | The DUMP-protected helper started SmartRemote after a reboot. An ordinary test app was denied access to the receiver, then removed. Accessibility still cleared. |
| **Renamed helper** | On the same box, a fresh debug build was activated and tested after a reboot with the old helper disabled. It requested SmartRemote to start, and the service was running. A temporary ordinary app without DUMP was denied access to the renamed receiver and removed. |
| **App shortcut** | A log substring caused unwanted Home launches. After I narrowed the match, the tested shortcut opened instantly. I haven't retested the final patch after a reboot. |
| **JMSB200A fixes** | Different model, firmware and root workflow. I didn't apply the firmware-specific binaries or module. |

## Still unverified

Each remote shortcut individually, the final patch after a reboot, voice and casting, accessibility preservation, whether rollback is complete, a clean install on another device, and any other model or firmware.

---

Back to [README](../README.md) · [Troubleshooting](troubleshooting.md)
