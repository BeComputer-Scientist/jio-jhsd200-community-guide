# Baseline and rollback

[← Back to README](../README.md)

> [!WARNING]
> I don't have a verified rollback script. Record the **original** values before you change anything, keep them private and outside the repo, and don't overwrite them on a retry.

## 1. Save a baseline

These commands only read. They assume one authorized device; if several are connected, add `-s <device-serial>` to every `adb` command. The output is sensitive, so keep it private.

```sh
adb devices
adb shell getprop ro.product.model
adb shell getprop ro.build.display.id
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
adb shell settings get secure accessibility_enabled
adb shell settings get secure enabled_accessibility_services
adb shell settings get secure enabled_notification_listeners
adb shell settings get secure voice_recognition_service
adb shell settings get secure voice_interaction_service
adb shell settings get secure assistant
adb shell settings get global private_dns_mode
adb shell settings get global private_dns_specifier
```

Also note which packages were enabled or disabled, their permissions, your network settings and any key mappings. This is a partial baseline: it doesn't capture app data, router configuration or every side effect.

## 2. Restore a setting

Use values from **your** baseline, never someone else's. This PowerShell example restores an accessibility list. Replace the placeholder with your exact captured list and keep every service, not just one. Stop the app that clears the setting first, or it will clear it again.

```powershell
adb shell settings put secure enabled_accessibility_services 'package.one/.Service:package.two/.Service'
adb shell settings put secure accessibility_enabled 1
adb shell settings get secure enabled_accessibility_services
adb shell settings get secure accessibility_enabled
```

> [!CAUTION]
> Those service names are placeholders, not defaults. If your captured value was `null` or empty, or accessibility was off, don't write the placeholder or `null` back. `settings delete` removes the key and isn't always the same as setting it empty, so check what your device expects.

Restore notification and voice settings only from their exact original values. For Home, pick the working launcher you captured instead of hard-coding another one.

## 3. Limits

- Removing the mapper or helper can erase their app data and mappings.
- An APK signed with a different key may need the old version uninstalled first.
- My own rollback was specific to one device and didn't prove everything was restored. Don't run it on another setup.

After restoring, check the remote, accessibility, network, Home, and everything again after a reboot.

---

Next: [Troubleshooting](troubleshooting.md) · [Walkthrough](walkthrough.md)
