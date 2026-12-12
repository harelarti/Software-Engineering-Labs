package client;

import common.State;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public final class GameApp extends Application {
    private final ExecutorService network = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        return thread;
    });
    private final Button[] cells = new Button[9];
    private TextField host, port;
    private Button connect;
    private Label status;
    private GameClient client;

    @Override
    public void start(Stage stage) {
        host = new TextField("localhost");
        host.setPrefColumnCount(12);
        port = new TextField("3000");
        port.setPrefColumnCount(4);
        connect = new Button("Connect");
        connect.setOnAction(e -> toggle());
        HBox controls = new HBox(8, new Label("Host"), host, new Label("Port"), port, connect);
        controls.setAlignment(Pos.CENTER);
        status = new Label("Connect to join a game");
        status.setStyle("-fx-font-size: 17; -fx-font-weight: bold;");
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(5);
        grid.setVgap(5);
        for (int i = 0; i < cells.length; i++) {
            int cell = i;
            Button button = cells[i] = new Button();
            button.setPrefSize(100, 100);
            button.setDisable(true);
            button.setOnAction(e -> play(cell));
            grid.add(button, i % 3, i / 3);
        }
        VBox root = new VBox(20, controls, status, grid);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #eef3fa; -fx-padding: 24;");
        stage.setScene(new Scene(root, 500, 470));
        stage.setTitle("Tic-tac-toe | Lab 7");
        EventBus.getDefault().register(this);
        stage.show();
    }

    private void toggle() {
        if (client != null) {
            leave("Disconnected");
            return;
        }
        int number;
        try {
            number = Integer.parseInt(port.getText().trim());
            if (number < 1 || number > 65535 || host.getText().isBlank()) throw new NumberFormatException();
        } catch (NumberFormatException invalid) {
            status.setText("Enter a host and port (1–65535)");
            return;
        }
        GameClient current = client = new GameClient(host.getText().trim(), number);
        host.setDisable(true);
        port.setDisable(true);
        connect.setText("Disconnect");
        status.setText("Connecting...");
        network.execute(() -> {
            try {
                current.openConnection();
            } catch (IOException error) {
                Platform.runLater(() -> {
                    if (client == current) leave("Cannot connect. Check host and port.");
                });
            }
        });
    }

    private void play(int cell) {
        GameClient current = client;
        for (Button button : cells) button.setDisable(true);
        network.execute(() -> {
            try {
                current.sendToServer(cell);
            } catch (IOException error) {
                Platform.runLater(() -> {
                    if (current == client) leave("Connection lost");
                });
            }
        });
    }

    @Subscribe
    public void onUpdate(GameClient.Update update) {
        Platform.runLater(() -> {
            if (client != update.source()) return;
            State state = update.state();
            if (state == null || state.mark() == '-') {
                leave(state == null ? "Connection lost" : state.status());
                return;
            }
            boolean active = state.turn() == state.mark();
            status.setText("You are " + state.mark() + "   |   " + (active ? "Your turn" : state.status()));
            for (int i = 0; i < cells.length; i++) {
                char mark = state.board().charAt(i);
                String color = mark == 'X' ? "#1553ac" : "#af4128";
                cells[i].setText(String.valueOf(mark));
                cells[i].setStyle("-fx-font-size: 42; -fx-font-weight: bold; -fx-opacity: 1; -fx-text-fill: " + color
                        + "; -fx-background-color: " + (active && mark == ' ' ? "white" : "#d8e3f1"));
                cells[i].setDisable(!active || mark != ' ');
            }
        });
    }

    private void leave(String message) {
        GameClient previous = client;
        client = null;
        network.execute(() -> {
            try {
                previous.closeConnection();
            } catch (IOException ignored) { }
        });
        host.setDisable(false);
        port.setDisable(false);
        connect.setText("Connect");
        status.setText(message);
        for (Button button : cells) {
            button.setDisable(true);
            button.setText("");
        }
    }

    @Override
    public void stop() {
        EventBus.getDefault().unregister(this);
        if (client != null) leave("Disconnected");
        network.shutdown();
    }
}
