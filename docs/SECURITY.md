# WireCat security and verification

## Local capture and optional disclosure

Normal capture, packet inspection and export stay on the local machine.
`CaptureService` does not send packets to an AI provider. The unused alternative
view and its per-packet analysis executor have been removed.

The selected-packet **Ask AI** action is disabled unless `WIRECAT_ENABLE_AI=true`.
It also requires `GEMINI_API_KEY` and an available `GEMINI_MODEL` ID. The dialog
asks for confirmation before sending protocol, addresses, ports, size, the local
risk heuristic and up to 50 characters of the packet's hex dump to Google.
Those hex characters can include sensitive traffic. They are not anonymized.

Keys are sent in the `x-goog-api-key` header rather than the request URL. Requests
have a 30-second timeout. Provider error bodies are not echoed into the UI.
Configuration follows the [Gemini API reference](https://ai.google.dev/api).
No live provider request is needed for the automated tests.

## Capture permissions

Live capture requires the native libpcap/Npcap library and operating-system
permission to use the selected interface. Do not give a shared Java executable
permanent packet-capture capabilities merely to launch this prototype. Use a
dedicated lab environment and inspect capture permissions for that environment.

Capture only networks you are authorized to inspect. PCAP/CSV exports can contain
addresses and application data; keep recordings and API credentials outside Git.

## Current limits

- The risk score is a simple packet heuristic, not an intrusion-detection verdict.
- A zero packet limit permits unbounded retention in memory. Set a finite limit
  for longer sessions; large-capture performance has not been validated.
- The PCAP exporter currently declares Ethernet link type. Other capture link
  types need validation before relying on their exported files.
- Linux compilation and unit tests do not establish cross-platform capture,
  packet-loss behavior, native-library installation or a physical network test.
- No live Gemini call, private traffic capture or API-key disclosure was used for
  the repository cleanup.

## Verification

```sh
mvn --batch-mode --no-transfer-progress verify
```

The tests check that display conversion preserves packet identity/time and that
the default AI configuration refuses a request before opening a connection.
[GitHub Actions](../.github/workflows/maven.yml) runs the same build and tests.
