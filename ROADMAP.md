# VictorTether roadmap

**Last checked November 30, 2026.** Start by bringing the preview features onto `main` and verifying Wi-Fi Direct on two phones. Then finish the hardware checks and release packaging.

## What exists today

| Build | Implemented | Verification |
|---|---|---|
| [Main source](https://github.com/Victorious93/VictorTether/tree/5614ee455b495fbef5ce111bcd257c2789177af9) | Local-only hotspot plus proxy, Wi-Fi Direct, proxy-only mode, and Stealth hotspot backends for root and Shizuku. PR #6 stops the session after confirmed Wi-Fi Direct group loss. | [Main CI](https://github.com/Victorious93/VictorTether/actions/runs/45753750886) built the debug APK and passed lint. |
| [Feature preview source](https://github.com/Victorious93/VictorTether/tree/a8855f260c649249110384304becd17522057213) on `codex/proxy-dns` | Redesigned controls, Wi-Fi Direct recovery and band selection, USB proxy mode, selectable upstream, SOCKS4a and SOCKS5 UDP, per-IP client limits, custom DNS and AdGuard, VPN sharing and a Victorious Mesh launch button, and opt-in session restore. | All 44 JVM tests passed for this snapshot. [Preview CI](https://github.com/Victorious93/VictorTether/actions/runs/45855817226) passed tests, assembly and lint and published a debug APK inside the artifact ZIP. |

The branches diverged after the initial Wi-Fi Direct work. The preview features are ready for integration review. [Compare the branches](https://github.com/Victorious93/VictorTether/compare/main...codex/proxy-dns).

## Remaining build work

- [ ] **Integrate the feature preview.** Reconcile [PR #6](https://github.com/Victorious93/VictorTether/pull/6) with the preview's Wi-Fi Direct recovery in `WifiDirectBackend` and `TetherService`. Keep confirmation of group loss, bounded recovery, clean manual Stop, and the original auto-stop deadline. Verify the app leaves any unrelated Wi-Fi Direct group alone.
- [ ] **Run the full suite in main CI.** Use the preview's test, assemble and lint command in the integration PR. Keep coverage for group-loss decisions, route selection, shutdown on Stop, SOCKS UDP, and client quotas. Add coverage for any lifecycle regression found during integration. Remove the tracked Kotlin compiler error log as part of preparing a clean build.
- [ ] **Turn hardware findings into fixes.** Record results from the checks below. Use the observed behavior to fix lifecycle, routing, or UI issues. For Stealth, show a clear error when the phone's Android build denies the Shizuku helper access.
- [ ] **Finish release packaging.** Confirm the distribution application ID and owner-managed signing key. Verify a fresh install and an update over the intended previous release, including saved settings. Document how to reproduce the build and publish a signed APK with version and checksum.

Build from the integration checkout with JDK 21, the version used by Actions.

```bash
./gradlew --no-daemon testDebugUnitTest assembleDebug lintDebug
```

## Physical-device checks

| Area | Pass condition |
|---|---|
| Wi-Fi Direct over Wi-Fi | Join the password-protected group from a second phone and browse through the shown proxy. The host keeps its Wi-Fi upstream. With Wi-Fi selected, client traffic pauses during a Wi-Fi outage and resumes on Wi-Fi when it returns. Check group loss and rejoin, both with the screen on and after locking it. |
| Session lifecycle | Test permission prompts, notification and tile controls, background and screen-off sharing, manual Stop, and auto-stop. With restore enabled, verify the selected route and timer survive an Android service restart. Confirm that a deliberate Stop ends sharing. |
| Mesh, VPN, and DNS | With a Mesh exit node active, compare the host and proxied client's public egress IPs. Verify TCP, SOCKS5 UDP, and DNS on the selected route. Disconnect and reconnect the VPN and check that proxy traffic pauses while it is unavailable. Exercise System DNS, AdGuard and a custom HTTPS resolver. |
| Clients and USB | Confirm IP-based totals, blocking, rate limits and transfer quotas using connected clients. Test USB mode with a data cable and Android USB tethering enabled. Verify that unplugging and reconnecting gives the expected pause and recovery. |
| Hotspot and Stealth | Test LocalOnlyHotspot on stock Android. Exercise the root and Shizuku Stealth paths, including grant or denial, hidden SSID, QR join, internet access and cleanup after Stop. Record where OEM privileges affect the result. |

Record the commit and APK used, test device and Android or ROM version, sharing mode, upstream type, result, and any sanitized error. Update this roadmap when each check has evidence.

## Platform boundaries

Wi-Fi Direct advertises a password-protected `DIRECT-…` group. Android's public Wi-Fi Direct builder has no hidden-SSID option. Hidden SSID belongs to the separate Stealth hotspot mode. The Wi-Fi Direct host needs hardware support for Wi-Fi and Direct at the same time. [Android Wi-Fi Direct configuration](https://developer.android.com/reference/android/net/wifi/p2p/WifiP2pConfig.Builder) · [Android Wi-Fi interface concurrency](https://source.android.com/docs/core/connect/wifi-hal#wi-fi_multi-interface_concurrency)

Client rules, DNS and optional VPN routing apply to traffic sent through the proxy. For SOCKS5 UDP, the client app must support UDP ASSOCIATE. The Mesh launch button opens the installed VPN app, where the owner selects and manages the connection. [Preview setup guide](https://github.com/Victorious93/VictorTether/blob/a8855f260c649249110384304becd17522057213/GUIDE.md)
