package chatservice.dev.client.Websocket;

import chatservice.dev.client.AdvancementGame;
import chatservice.dev.client.Menu.QueueMenu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.network.chat.Component;

public class ChatServiceClient implements ClientModInitializer {
    private static WebSocketManager webSocket;
    private boolean openQueueMenu = false;

    @Override
    public void onInitializeClient() {
        webSocket = new WebSocketManager();
        webSocket.connect();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            AdvancementGame.onWorldJoined();
        });

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (message.equalsIgnoreCase("!queue")) {
                openQueueMenu = true;
                return false;
            }

            return true;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openQueueMenu) {
                openQueueMenu = false;
                client.gui.setScreen(new QueueMenu(Component.empty()));
            }
        });
    }

    public static WebSocketManager getWebSocket() {
        return webSocket;
    }
}