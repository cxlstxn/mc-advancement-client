package chatservice.dev.client.Websocket;

import chatservice.dev.client.AdvancementGame;
import chatservice.dev.client.Websocket.Packets.MessagePacket;
import chatservice.dev.client.Websocket.Packets.Packet;
import chatservice.dev.client.Websocket.Packets.PacketType;
import chatservice.dev.client.Websocket.Packets.QueuePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

import static chatservice.dev.client.Websocket.Packets.PacketType.GAME_QUEUED;

public class WebSocketManager extends WebSocketClient {

    public WebSocketManager() {
        super(URI.create("ws://localhost:8080"));
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        System.out.println("Connected to WebSocket!");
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
                case GAME_QUEUED -> {
                    AdvancementGame.queueGame(packet.data());
                }
                case GAME_START -> {

                }
                case GAME_END -> {
                    AdvancementGame.endGame(packet.data());
                }
                default -> {}
            }
        } catch (com.google.gson.JsonParseException e) {
            System.err.println("Invalid packet received");
        }
    }

    public void addClientToQueue() {
        Packet queuePacket = Packet.create(PacketType.QUEUE_REQUEST, new QueuePacket(Minecraft.getInstance().getUser().getName()));
        send(queuePacket.toJson());
    }

    public void sendPacket(PacketType type, Object data) {
        if (!isOpen()) {
            System.err.println("Can't send " + type + ": not connected");
            return;
        }
        send(Packet.create(type, data).toJson());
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