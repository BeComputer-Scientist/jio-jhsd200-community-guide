# Troubleshooting

[← Back to README](../README.md)

<details>
<summary><b>A device named "simulated" or "test" appears</b></summary>

A synthetic Inform probably created it. Find the real device and don't queue tasks against the test record.

</details>

<details>
<summary><b>The STB doesn't appear</b></summary>

Check the physical connection, the network setup, and that your model and build are supported. A local server starting doesn't mean the STB connected.

</details>

<details>
<summary><b>Windows DNS port 53 is occupied</b></summary>

Find out which process and service owns it. Don't kill a shared service host or change network services blindly, and remember router-wide DNS changes affect everyone on the network.

</details>

<details>
<summary><b>Docker progress shows as a PowerShell error</b></summary>

Check the exit status and the full output. Docker writes ordinary progress to stderr, but don't assume all stderr is harmless either.

</details>

<details>
<summary><b>A shortcut opens Home</b></summary>

See [the shortcut bug](remote-shortcuts.md). Don't install a modified binary until you've checked its source, signing, permissions and compatibility.

</details>

<details>
<summary><b>The internet stopped after testing</b></summary>

Put the router and STB DNS and proxy settings back to what you recorded. Make sure the DNS server is reachable before changing router-wide DNS. Don't touch the fiber cabling.

</details>

<details>
<summary><b>Accessibility disappeared</b></summary>

Restore the settings you captured and stop using the service that clears them. SmartRemote does this on every startup. See [rollback](rollback.md).

</details>

---

Back to [README](../README.md) · [Test history](test-history.md)
