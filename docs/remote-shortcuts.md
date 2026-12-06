# The shortcut bug

[← Back to README](../README.md)

| | |
| --- | --- |
| **Symptom** | A shortcut sometimes opened its app, then dropped back to Home, or needed several presses |
| **Cause** | A log line that named the stock launcher was read as "a launcher started" |
| **Fix** | Match an activity component (`cmp=`) instead of any mention of the package, and point the launcher fallbacks at CleanYourTV |
| **Result** | The tested shortcut opened instantly |

## What happened

Pressing the JioTV+ button made Android log a `GlobalKeyManager` line naming the stock launcher receiver. SmartRemote's match was too broad: it saw the launcher package name in that line, decided a launcher had started, and sent the screen Home. The app I wanted and Home then raced each other.

```mermaid
flowchart LR
    A[Remote button] --> B[GlobalKeyManager log line<br/>names stock launcher]
    B --> C[SmartRemote sees<br/>launcher package]
    C --> D[Sends screen Home]
    A --> E[Opens the app]
    D -. races .- E
```

SmartRemote also debounces for one second, which explains why quick repeat presses were skipped. It doesn't explain the slow first press.

## The fix

I narrowed the match to the activity-component form that starts with `cmp=`, and replaced SmartRemote's hard-coded Monet launcher targets with CleanYourTV. After installing it, the shortcut opened instantly.

### The one-line change

In the decompiled (smali) code, the check that decides "a launcher just started" runs `String.contains` on each log line. The only change to that check was the string it looks for:

```diff
- const-string v0, "com.iwedia.ui.rjio.launcher.reliance"
+ const-string v0, "cmp=com.iwedia.ui.rjio.launcher.reliance/"
```

The old string matches any log line that mentions the stock launcher package, including the `GlobalKeyManager` line a shortcut press produces. The new string is more specific: it only matches a line that names the launcher as an activity component (`cmp=<package>/`). In my testing that stopped the false Home launches. I haven't checked that every line it matches is a real launcher start.

This single constant is shown only to explain the fix. The modified APK and the rest of the code aren't included here.

## What I didn't check

- The final patch after a reboot
- Every other key
- All launcher and casting states

This is a patch to a prebuilt app, not a source fix. Changes like this need a rights review and a reproducible build before anyone else relies on them. Test that Home, Back and your accessibility settings still behave.

> [!WARNING]
> Don't paste raw device logs into public issues. Remove identifiers and connection details first.

---

Next: [Accessibility and privacy](accessibility-and-privacy.md) · [Test history](test-history.md)
