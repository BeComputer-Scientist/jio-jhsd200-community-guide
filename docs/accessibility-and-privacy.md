# Accessibility and privacy

[← Back to README](../README.md)

> [!WARNING]
> SmartRemoteService cleared the system's enabled accessibility-service list every time its key service started. This can break screen readers and any other accessibility service you use.

## What I saw

- It kept clearing the list even after I removed the upstream boot receiver from the modified APK.
- In the final state accessibility was off and the enabled list was empty.
- An earlier helper of mine briefly restored one stock key-monitor service. That was specific to my device and could overwrite a user's other services, so the current helper doesn't do it.

A general fix would have to keep the user's whole existing list, and be tested across service restarts and reboots. I haven't built that.

## Permissions

SmartRemote is a prebuilt third-party app. Its manifest and setup asked for or used:

| Capability | What it means |
| --- | --- |
| Microphone | Voice features |
| Logs | Reads system logs to detect key events |
| Secure settings | Can change system settings |
| Overlay | Draws over other apps |
| Notification access | Can read notifications |
| Cloud speech (optional) | Sends audio to a cloud service |

I didn't do a full security or privacy audit. Read the upstream code and the permission prompts before you install anything like it.

## Never publish

Device snapshots, serial numbers, MAC addresses, customer IDs, passwords, private keys, tokens, personal IP addresses or raw logs.

---

Next: [Rollback](rollback.md) · [Troubleshooting](troubleshooting.md)
