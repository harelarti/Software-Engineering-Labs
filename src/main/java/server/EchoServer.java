// Based on EchoServer from "Object Oriented Software Engineering" (www.lloseng.com).
package server;

import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;

/** Server side of SimpleChat: prints every message and echoes it to all clients. */
public class EchoServer extends AbstractServer {
    public static final int DEFAULT_PORT = 3000;

    public EchoServer(int port) {
        super(port);
    }

    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        System.out.println("Message received: " + msg + " from " + client);
        sendToAllClients(msg);
    }

    @Override
    protected void serverStarted() {
        System.out.println("Server listening for connections on port " + getPort());
    }

    @Override
    protected void serverStopped() {
        System.out.println("Server has stopped listening for connections.");
    }

    @Override
    protected void clientConnected(ConnectionToClient client) {
        System.out.println("Client connected: " + client);
    }

    /**
     * OCSF stops listening on any IOException while accepting, e.g. a port probe
     * (Test-NetConnection, nc -z) that connects and closes before sending the stream
     * header. Print it and listen again once the old listener thread has finished.
     */
    @Override
    protected void listeningException(Throwable exception) {
        System.out.println("Listening interrupted (" + exception + "), restarting.");
        new Thread(() -> {
            try {
                while (isListening()) Thread.sleep(20);
                listen();
            } catch (Exception e) {
                System.out.println("ERROR - Could not restart listening: " + e.getMessage());
            }
        }).start();
    }

    /** args[0] = port to listen on (default 3000). */
    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        try {
            new EchoServer(port).listen();
        } catch (Exception e) {
            System.out.println("ERROR - Could not listen for clients on port " + port + ": " + e.getMessage());
        }
    }
}
