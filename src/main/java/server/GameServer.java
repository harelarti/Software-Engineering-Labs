package server;

import common.State;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class GameServer extends AbstractServer {
    private final List<ConnectionToClient> players = new ArrayList<>();
    private Game game = new Game();

    public GameServer(int port) {
        super(port);
    }

    @Override
    protected synchronized void clientConnected(ConnectionToClient client) {
        if (players.size() == 2) {
            try {
                client.sendToClient(new State("         ", '-', ' ', "Game full"));
                client.close();
            } catch (IOException ignored) { }
            return;
        }
        players.add(client);
        if (players.size() == 2) game.start();
        publish();
    }

    @Override
    protected synchronized void handleMessageFromClient(Object message, ConnectionToClient client) {
        int player = players.indexOf(client);
        if (players.size() == 2 && player >= 0 && message instanceof Integer cell) {
            game.move(player, cell);
            publish();
        }
    }

    private void publish() {
        System.out.println(players.size() + " connected | " + game.state(0).status());
        for (int i = 0; i < players.size(); i++) {
            ConnectionToClient client = players.get(i);
            try {
                client.sendToClient(game.state(i));
            } catch (IOException failure) {
                clientDisconnected(client);
                return;
            }
        }
    }

    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        if (players.remove(client)) {
            game = new Game();
            publish();
        }
    }

    @Override
    protected void clientException(ConnectionToClient client, Throwable error) {
        clientDisconnected(client);
    }

    public static void main(String[] args) throws IOException {
        GameServer server = new GameServer(args.length == 0 ? 3000 : Integer.parseInt(args[0]));
        server.listen();
        System.out.println("Tic-tac-toe listening on port " + server.getPort());
    }
}
