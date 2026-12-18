package chatservice.dev.client;

import chatservice.dev.MessagePacket;
import chatservice.dev.Packet;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class WebSocketManager extends WebSocketClient {

    public WebSocketManager() {
        super(URI.create("ws://localhost:8080"));
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        System.out.println("Connected to WebSocket!");
        send("""
                {
                  "type": "LOGIN",
                  "data": {
                    "username": "Steve",
                  }
                }
                """);
    }

    @Override
    public void onMessage(String message) {
        try {
            Packet packet = Packet.fromJson(message);

            if (packet == null || packet.type() == null || packet.data() == null) {
                return;
            }

            switch (packet.type()) {
                case CHAT_MESSAGE -> {
                    MessagePacket chat = packet.getData(MessagePacket.class);

                    Minecraft client = Minecraft.getInstance();

                    client.execute(() -> {
                        if (client.player != null) {
                            client.player.sendSystemMessage(
                                    Component.literal(chat.id() + ": " + chat.message())
                            );
                        }
                    });
                }
                default -> {}
            }
        } catch (com.google.gson.JsonParseException e) {
            System.err.println("Invalid packet received");
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("Disconnected: " + reason);
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
    }



}