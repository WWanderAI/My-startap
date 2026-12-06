# Vendored dependencies and provenance

The source below is vendored (not fetched as a Git submodule during build), so a checkout is self-contained. Each dependency keeps its own license/notice files in its directory where available.

| Path | Upstream | Pinned snapshot | Purpose |
| --- | --- | --- | --- |
| `app/src/main/cpp/byedpi` | [hufrea/byedpi](https://github.com/hufrea/byedpi) | `ba532298de7b28cfe854aea83d061369d13ca290` | Local userspace DPI-desynchronization engine |
| `app/src/main/jni/hev-socks5-tunnel` | [heiher/hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) | `4d6c334dbfb68a79d1970c2744e62d09f71df12f` | TUN-to-SOCKS transport |
| `app/src/main/jni/hev-socks5-tunnel/src/core` | [heiher/hev-socks5-core](https://github.com/heiher/hev-socks5-core) | `4be2e621813ba0315cfacd995bf501bde91d6996` | Hev core library |
| `app/src/main/jni/hev-socks5-tunnel/third-part/hev-task-system` | [heiher/hev-task-system](https://github.com/heiher/hev-task-system) | `8d83bbbf79557138726c8ee5a5fae99cbb978d61` | Hev task system |
| `app/src/main/jni/hev-socks5-tunnel/third-part/lwip` | [heiher/lwip](https://github.com/heiher/lwip) | `07dbf162c718cc78ddedb9e67c6ebd17065eaf13` | Lightweight IP stack |
| `app/src/main/jni/hev-socks5-tunnel/third-part/yaml` | [heiher/yaml](https://github.com/heiher/yaml) | `efa36117a8646d26d12b58e05bac472d7854a70d` | YAML configuration parser |
| `app/src/rootJni` | [bol-van/zapret](https://github.com/bol-van/zapret), v72.13 | See `app/src/rootJni/LICENSE.txt` | Optional root-only Flowseal mode; not used by the rootless Connect flow |
| `app/src/main/assets/flowseal` | [Flowseal/zapret-discord-youtube](https://github.com/Flowseal/zapret-discord-youtube) | Source commit recorded in app README | Lists, sample payloads and optional root-mode profiles |

The app itself derives from the Android project linked in the main README and is GPL-3.0. Flowseal and engine assets retain their own licenses; see the included license notices rather than treating this table as a relicensing statement.
