package client;

import common.State;
import ocsf.client.AbstractClient;
import org.greenrobot.eventbus.EventBus;

final class GameClient extends AbstractClient {
    record Update(GameClient source, State state) {}

    GameClient(String host, int port) {
        super(host, port);
    }

    @Override
    protected void handleMessageFromServer(Object message) {
        if (message instanceof State state) {
            EventBus.getDefault().post(new Update(this, state));
        }
    }

    @Override
    protected void connectionException(Exception error) {
        EventBus.getDefault().post(new Update(this, null));
    }
}
