# Experimental boot helper

This is an experimental revision of the local helper source, included for review. It listens for Android's protected boot broadcast and asks Android to start the exported SmartRemote key service. Android 11 package visibility is declared in its manifest. The exported custom activation action used by the earlier helper has been removed; the receiver is exported and requires `android.permission.DUMP`.

It does not fix SmartRemote's accessibility-clearing behavior. The previously tested build used a local debug signing key; that key and binary are intentionally absent. A differently signed build is not an in-place update for an existing helper signed with another key.

To build for development, install JDK 17, Android SDK platform 34, and a compatible Gradle 8.9 distribution; run `gradle assembleDebug` from this directory. Dependencies must be obtainable from the configured repositories. The original machine-specific offline build disabled release lint, so no release-lint pass is claimed here.

Android can keep a newly installed, never-launched package stopped. On one JHSD200 running Android 11, a separately named test build of this receiver was installed fresh and activated once using an explicit ADB shell broadcast with no action. The equivalent command for this renamed package is below; it has not yet been tested:

```sh
adb shell am broadcast -n io.github.becomputerscientist.jhsboothelper/.BootReceiver
```

The earlier test package changed from `stopped=true, notLaunched=true` to `stopped=false, notLaunched=false`. The broadcast had no action, so the receiver returned without starting SmartRemote. The separately named test package was removed afterward. The command above targets the renamed package, not the one used in that test.

On the same JHSD200 running Android 11 / 11.4.5, the earlier DUMP-protected helper was installed, activated, and tested through a reboot. Its log reported a service-start request and Android listed SmartRemote's `RemoteKeyService` running afterward. An ordinary test app without DUMP then sent an explicit broadcast; Android logged permission denial. The temporary test app was removed. These are single-device results for the earlier package, not proof for the renamed package or all firmware. Rollback and accessibility preservation remain unresolved: SmartRemote still cleared the accessibility-service list.

This renamed package is a different Android application identity from the version previously installed on the tested TV. It will not update or replace that existing installation, and migration, activation, reboot behavior and removal of the older helper require a separate test.
