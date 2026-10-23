# WireCat

A JavaFX network packet analyzer built with Java 17 and Pcap4J. Choose an
interface and BPF filter, inspect decoded packets and conversations, and export
captures for later analysis. **Capture and inspection work without an AI key.**

[Run locally](#run-locally) · [Architecture](#architecture) ·
[Security and limitations](docs/SECURITY.md)

![Actual JavaFX settings window, rendered without capturing traffic](docs/assets/settings.png)

The screenshot uses the real JavaFX scene in a headless test environment without
a native capture library. Capture stays disabled when no interfaces are available.

## Implemented features

- Interface selection, BPF capture filters and a configurable packet limit.
- Packet table, protocol/search filters, hex/ASCII inspection and HTTP metadata.
- Conversation grouping and protocol/traffic statistics.
- PCAP and CSV export.
- Optional, explicitly confirmed analysis of one selected packet through Gemini.

## Run locally

Install a **JDK 17**, **Maven 3.9+**, and your platform's capture library:
libpcap on Linux/macOS or Npcap on Windows. A graphical desktop is required.
JavaFX dependencies are resolved by Maven; no Windows-specific SDK path is needed.

```sh
git clone https://github.com/yacrb/WireCat.git
cd WireCat
mvn --batch-mode --no-transfer-progress verify
mvn -pl core-capture javafx:run
```

The settings window lets you select an interface, BPF expression and packet limit.
Capture requires the corresponding OS permissions. Set a finite packet limit for
longer sessions. See [capture permissions](docs/SECURITY.md#capture-permissions).

<details>
<summary>Optional selected-packet AI analysis</summary>

The app runs without a `.env` file. To enable external analysis, supply the values
shown in [.env.example](.env.example) through environment variables or a local
`.env` file. Choose an available model ID from your own Google AI project.

`WIRECAT_ENABLE_AI=true` enables the action; a confirmation dialog still appears
before each disclosure. The request includes addresses, ports and part of the
packet's hex dump. Do not send traffic you are not allowed to disclose.

</details>

## Architecture

![Local capture and optional external-analysis boundaries](docs/assets/architecture.svg)

`CaptureService` converts native packets into `PacketModel` records. A queue feeds
the JavaFX view, which applies display filters, updates conversations and opens
the inspector. Captures can be exported locally. The external analysis client is
called only for a user-selected packet after confirmation.

## Repository map

| Path | Responsibility |
|---|---|
| `core-capture/.../service/` | Capture lifecycle and optional provider client. |
| `core-capture/.../model/` | Decoded packets, details and conversations. |
| `core-capture/.../ui/panel/` | Settings, packet table, inspector and statistics. |
| `core-capture/.../filter/` | Composable protocol, address and port predicates. |
| `core-capture/src/test/` | Packet identity/time and default privacy regressions. |

All Java source paths above start at `core-capture/src/main/java/com/wirecat/core_capture/`.
The project currently has one Maven application module, `core-capture`.

## Validation and scope

The [CI workflow](https://github.com/yacrb/WireCat/actions/workflows/maven.yml)
compiles the app and runs unit tests without capturing traffic or calling Google.
This is an academic prototype. Risk scores are heuristics, large-capture behavior
is unverified, and native capture support must be checked on each target OS.
