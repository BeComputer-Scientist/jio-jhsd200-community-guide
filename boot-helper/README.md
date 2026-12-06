# Experimental boot helper

This is an experimental revision of the local helper source, included for review. It listens for Android's protected boot broadcast and asks Android to start the exported SmartRemote key service. Android 11 package visibility is declared in its manifest. The exported custom activation action used by the earlier helper has been removed; the receiver is exported and requires `android.permission.DUMP`.

It does not fix SmartRemote's accessibility-clearing behavior. The previously tested build used a local debug signing key; that key and binary are intentionally absent. A differently signed build is not an in-place update for an existing helper signed with another key.

To build for development, install JDK 17, Android SDK platform 34, and a compatible Gradle 8.9 distribution; run `gradle assembleDebug` from this directory. Dependencies must be obtainable from the configured repositories. The original machine-specific offline build disabled release lint, so no release-lint pass is claimed here.

Android can keep a newly installed, never-launched package stopped. On the tested JHSD200, the renamed helper was installed and activated once with this explicit ADB shell broadcast:

```sh
adb shell am broadcast -n io.github.becomputerscientist.jhsboothelper/.BootReceiver
```

After activation, Android reported `stopped=false, notLaunched=false`. The broadcast had no action, so the receiver returned without starting SmartRemote.

On one JHSD200 running Android 11 / 11.4.5, the renamed debug build was tested through a reboot with the earlier helper disabled. Its log reported a SmartRemote service-start request, and Android listed `RemoteKeyService` running afterward. A temporary ordinary app without DUMP sent an explicit broadcast to the renamed receiver; Android logged a permission denial. The test app was removed. These are single-device results, not proof for other devices or firmware. Rollback and accessibility preservation remain unresolved: SmartRemote can clear the accessibility-service list.

The renamed package is a different Android application identity from the earlier version: installing it does not replace the old helper. For this test the old helper was disabled, not removed; migration and removal of the older helper remain untested.
