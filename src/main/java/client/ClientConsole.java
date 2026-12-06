// Based on ClientConsole from "Object Oriented Software Engineering" (www.lloseng.com).
package client;

import common.ChatIF;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Console UI for the chat client. Reads lines from the keyboard and hands them
 * to {@link ChatClient}; prints whatever the server sends back.
 */
public class ClientConsole implements ChatIF {
    public static final int DEFAULT_PORT = 3000;

    private final ChatClient client;

    public ClientConsole(String host, int port) {
        ChatClient c = null;
        try {
            c = new ChatClient(host, port, this);
        } catch (IOException e) {
            System.out.println("Error: Can't setup connection to " + host + ":" + port + "! Terminating client.");
            System.exit(1);
        }
        client = c;
        System.out.println("Connected to " + host + ":" + port + ". Type a message, 'send' for our details.");
    }

    /** Reads keyboard lines until end of input. */
    public void accept() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = in.readLine()) != null) {
                client.handleMessageFromClientUI(line);
            }
        } catch (IOException e) {
            System.out.println("Unexpected error while reading from console!");
        }
        client.quit();
    }

    @Override
    public void display(String message) {
        System.out.println("> " + message);
    }

    /** args[0] = server host (default localhost), args[1] = port (default 3000). */
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        new ClientConsole(host, port).accept();
    }
}
