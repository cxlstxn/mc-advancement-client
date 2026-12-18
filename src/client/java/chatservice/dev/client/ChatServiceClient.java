package chatservice.dev.client;

import chatservice.dev.MessagePacket;
import chatservice.dev.Packet;
import chatservice.dev.PacketType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;

public class ChatServiceClient implements ClientModInitializer {
    private static WebSocketManager webSocket;

    @Override
    public void onInitializeClient() {
        webSocket = new WebSocketManager();
        webSocket.connect();
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {

            String username = Minecraft.getInstance().getUser().getName();

            if (!message.isEmpty() && webSocket.isOpen()) {
                webSocket.send(Packet.create(PacketType.CHAT_MESSAGE, new MessagePacket(username, message)
                ).toJson());
            }

            return false;
        });

    }

    public static WebSocketManager getWebSocket() {
        return webSocket;
    }
}