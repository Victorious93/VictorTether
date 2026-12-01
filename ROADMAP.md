# VictorTether roadmap

**Last checked December 1, 2026.** The feature preview from `codex/proxy-dns` has been integrated toward `main` on `integrate/proxy-dns`, with PR #6's confirmed group-loss handling used to start bounded recovery rather than to stop the session immediately. Physical-device checks and release packaging are still open.

## What exists today

| Build | Implemented | Verification |
|---|---|---|
| Integration source on `integrate/proxy-dns` | Local-only hotspot plus proxy, Wi-Fi Direct (band selection, confirmed group-loss and bounded recovery), proxy-only and USB modes, Stealth backends for root and Shizuku, selectable upstream, SOCKS4a and SOCKS5 UDP, per-IP client limits, custom DNS and AdGuard, VPN sharing with a Victorious Mesh launch button, opt-in session restore, and a dark-only brand theme (`#0B0F1A` / `#00E5FF` / `#FF2BD6`). | JVM tests cover proxy behaviour, client quotas, DNS and upstream selection, plus group-loss confirmation, recovery, Stop and auto-stop deadline rules (51 passing on a local `testDebugUnitTest` run of this integration). CI on this branch runs `testDebugUnitTest`, `assembleDebug` and `lintDebug` and publishes a debug APK. **Not physically verified.** |
| [Main source](https://github.com/Victorious93/VictorTether/tree/main) before this integration | Local-only hotspot plus proxy, Wi-Fi Direct, proxy-only mode, and Stealth hotspot backends. PR #6 stopped the session after confirmed Wi-Fi Direct group loss. | Main CI built the debug APK and passed lint, but did not run unit tests until this integration. |

## Remaining build work

- [x] **Integrate the feature preview.** Reconciled [PR #6](https://github.com/Victorious93/VictorTether/pull/6) with the preview's Wi-Fi Direct recovery in `WifiDirectBackend` and `TetherService`. A confirmed group loss (broadcast suspicion, 1.5 s settle, `groupInfo()` miss, with two poll misses as a fallback) starts bounded recovery. Manual Stop and the original auto-stop deadline still end the session and cancel recovery. Only a group this session owns, or one that matches a restored identity hash, is torn down; an unrelated Wi-Fi Direct group is left alone. Decision rules are covered by JVM tests. The broadcast path and reconnect behaviour are **not physically verified**.
- [x] **Run the full suite in main CI.** The integration branch (and the pull request onto `main`) uses `./gradlew --no-daemon testDebugUnitTest assembleDebug lintDebug`. Kotlin compiler error logs under `.kotlin/` are untracked and gitignored. Treat this item as CI-tested once the pull request checks are green; it was not physically verified.
- [ ] **Turn hardware findings into fixes.** Record results from the checks below. Use the observed behavior to fix lifecycle, routing, or UI issues. For Stealth, show a clear error when the phone's Android build denies the Shizuku helper access.
- [ ] **Finish release packaging.** Confirm the distribution application ID and owner-managed signing key. Verify a fresh install and an update over the intended previous release, including saved settings. Document how to reproduce the build and publish a signed APK with version and checksum.

Build from the integration checkout with JDK 21, the version used by Actions.

```bash
./gradlew --no-daemon testDebugUnitTest assembleDebug lintDebug
```

## Physical-device checks

| Area | Pass condition |
|---|---|
| Wi-Fi Direct over Wi-Fi | Join the password-protected group from a second phone and browse through the shown proxy. The host keeps its Wi-Fi upstream. With Wi-Fi selected, client traffic pauses during a Wi-Fi outage and resumes on Wi-Fi when it returns. Check group loss and rejoin, both with the screen on and after locking it. Confirm that a foreign Direct group is left alone, and that Stop ends recovery. |
| Session lifecycle | Test permission prompts, notification and tile controls, background and screen-off sharing, manual Stop, and auto-stop. With restore enabled, verify the selected route and timer survive an Android service restart. Confirm that a deliberate Stop ends sharing. |
| Mesh, VPN, and DNS | With a Mesh exit node active, compare the host and proxied client's public egress IPs. Verify TCP, SOCKS5 UDP, and DNS on the selected route. Disconnect and reconnect the VPN and check that proxy traffic pauses while it is unavailable. Exercise System DNS, AdGuard and a custom HTTPS resolver. |
| Clients and USB | Confirm IP-based totals, blocking, rate limits and transfer quotas using connected clients. Test USB mode with a data cable and Android USB tethering enabled. Verify that unplugging and reconnecting gives the expected pause and recovery. |
| Hotspot and Stealth | Test LocalOnlyHotspot on stock Android. Exercise the root and Shizuku Stealth paths, including grant or denial, hidden SSID, QR join, internet access and cleanup after Stop. Record where OEM privileges affect the result. |

Record the commit and APK used, test device and Android or ROM version, sharing mode, upstream type, result, and any sanitized error. Update this roadmap when each check has evidence.

## Platform boundaries

Wi-Fi Direct advertises a password-protected `DIRECT-…` group. Android's public Wi-Fi Direct builder has no hidden-SSID option. Hidden SSID belongs to the separate Stealth hotspot mode. The Wi-Fi Direct host needs hardware support for Wi-Fi and Direct at the same time. [Android Wi-Fi Direct configuration](https://developer.android.com/reference/android/net/wifi/p2p/WifiP2pConfig.Builder) · [Android Wi-Fi interface concurrency](https://source.android.com/docs/core/connect/wifi-hal#wi-fi_multi-interface_concurrency)

Client rules, DNS and optional VPN routing apply to traffic sent through the proxy. For SOCKS5 UDP, the client app must support UDP ASSOCIATE. The Mesh launch button opens the installed VPN app, where the owner selects and manages the connection. Setup notes live in [GUIDE.md](GUIDE.md).
