package chatservice.dev.client.Websocket.Packets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

public record Packet(PacketType type, JsonObject data) {
    private static final Gson GSON = new Gson();

    public static Packet create(PacketType type, Object data) {
        return new Packet(type, GSON.toJsonTree(data).getAsJsonObject());
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static Packet fromJson(String json) {
        return GSON.fromJson(json, Packet.class);
    }

    public <T> T getData(Class<T> clazz) {
        return GSON.fromJson(data, clazz);
    }
}
