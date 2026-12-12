# Software Engineering - Lab 7

Two-player tic-tac-toe using OCSF, JavaFX and greenrobot EventBus.
[REPORT.md](REPORT.md) contains the Hebrew implementation and run instructions.

| Package | Classes |
|---------|---------|
| `ocsf.client`, `ocsf.server` | OCSF framework from Lab 6 |
| `common` | `State` is a personalized board snapshot |
| `server` | `GameServer` manages connections, `Game` checks turns and results |
| `client` | `Launcher` starts `GameApp`, which subscribes to `GameClient` updates |

## Run

Use JDK 21. The bundled client includes JavaFX for Apple Silicon macOS,
Windows x64 and Linux x64. From the project root, start the server once
and the client twice in separate terminals.

```sh
java -jar jars/GameServer.jar
java -jar jars/GameClient.jar
```

Click Connect in each window using localhost and port 3000. The first player
waits for the second. Marks and the opening turn are randomized independently.
Click an empty square on your turn. To play again, one player disconnects and
reconnects. An optional server port argument overrides 3000.

## Two computers

Use a trusted local network or personal hotspot. Run the server and one client
on the first computer. Run the other client on the second computer and enter
the first computer's LAN IPv4 address instead of localhost. Find it with
`ipconfig getifaddr en0` on macOS Wi-Fi or `ipconfig` on Windows.
Allow incoming TCP on the server port for that private network.

## Build

Open pom.xml in IntelliJ with JDK 21. Run `server.GameServer` and then
`client.Launcher` twice (enable Allow multiple instances for the launcher).
Alternatively, `mvn clean package` runs the tests and creates
`target/lab7-1.0-server.jar` and `target/lab7-1.0-client.jar`.
