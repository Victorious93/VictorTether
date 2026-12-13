# CLAUDE.md — Victorious Tether

Victorious Framework fleet app: share the phone's connection through a built-in HTTP/SOCKS proxy, or run a real hotspot with a hidden SSID (root or Shizuku). Kotlin + Compose, Android 11+.

## Read first

- [GUIDE.md](GUIDE.md) — the living guide: status, modes, architecture (§3), the root helper and Shizuku backends (§4, §4b, both unverified), security decisions (§5), maintenance (§7), remaining work (§8).
- [ROADMAP.md](ROADMAP.md) — what exists, remaining build work, and the physical-device checks with their pass conditions.

## Build and test

```bash
./gradlew --no-daemon testDebugUnitTest assembleDebug lintDebug   # what .github/workflows/build.yml runs (JDK 21)
```

## Where things live

`app/src/main/java/com/victorious/tether/`: `proxy/` (HTTP, SOCKS4a, SOCKS5 with UDP, clients and quotas, DNS-over-HTTPS), `hotspot/` (LocalOnlyHotspot, Wi-Fi Direct, root and Shizuku backends), `root/` (SoftAp helper), `service/` (TetherService, recovery, upstream routing, Quick Settings tile), `data/`, `util/`, `ui/`.

## Rules for working here

- Keep GUIDE §5's security decisions: login where the guide requires it (proxy-only and USB modes force it), `allowBackup` off, no ads, billing or analytics.
- Wi-Fi Direct tears down only a group this session owns or one matching a restored identity; never an unrelated group.
- The root and Shizuku paths are unverified on hardware; say so in any claim about them. Record device results in ROADMAP's physical-device table.
- Keep GUIDE.md and ROADMAP.md in step with code changes. Label claims [Certain], [Likely] or [Guessing].
- Open draft PRs. No releases unless the owner asks.

Next build item: ROADMAP "Remaining build work" — turn hardware findings into fixes, starting with a clear Stealth error when Shizuku access is denied.

---
Victorious Framework · written 2026-12-12 from the code at 8ac62c3
