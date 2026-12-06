# Software Engineering - Lab 6

SimpleChat on top of OCSF (Object Client-Server Framework): an echo server and a
console client. [REPORT.md](REPORT.md) (Hebrew) has the class explanations and screenshots.

| Package | Classes |
|---------|---------|
| `ocsf.client`, `ocsf.server` | The OCSF framework, unchanged (only line endings converted) |
| `common` | `ChatIF`, the display interface |
| `client` | `ChatClient` (extends `AbstractClient`), `ClientConsole` (keyboard UI, `main`) |
| `server` | `EchoServer` (extends `AbstractServer`, `main`) |

Typing `send` in the client sends our last names, IDs and address to the server
instead of the text.

## Run

In IntelliJ: open `EchoServer` and run its `main` (green gutter arrow), then the same
for `ClientConsole`, and type into the client's Run console.

From a terminal, with the prebuilt jars:

```sh
java -jar jars/SimpleChatServer.jar [port]          # default port 3000
java -jar jars/SimpleChatClient.jar [host] [port]   # default localhost 3000
```

`mvn package` rebuilds them as `target/lab6-1.0-server.jar` and `target/lab6-1.0-client.jar`.

## Two computers

Start the server on one machine and pass its IPv4 address to the client on the other
(`ipconfig` on Windows, `ipconfig getifaddr en0` on macOS):

```sh
java -jar jars/SimpleChatClient.jar 192.168.1.140
```

Both machines must be on the same network (a phone hotspot works; the campus Wi-Fi
blocks it), and the firewall must allow incoming connections on the port. Through
ngrok: run `ngrok tcp 3000` on the server machine and pass the host and port it prints
to the client.
