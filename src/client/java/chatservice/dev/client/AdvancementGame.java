package chatservice.dev.client;

import chatservice.dev.client.Websocket.ChatServiceClient;
import chatservice.dev.client.Websocket.Packets.PacketType;
import chatservice.dev.client.Websocket.Packets.QueuePacket;
import chatservice.dev.client.Websocket.WebSocketManager;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.Map;

public class AdvancementGame {

    private static volatile String opponent;
    private static volatile String seed;
    private static volatile String sessionId;
    private static volatile boolean waitingForWorld = false;

    public static void queueGame(JsonObject data) {

        WebSocketManager webSocketManager = ChatServiceClient.getWebSocket();
        seed = data.get("seed").getAsString();
        String playerA = data.get("playerA").getAsString();
        String playerB = data.get("playerB").getAsString();
        String client = Minecraft.getInstance().getUser().getName();
        String sessionId = data.get("sessionId").getAsString();
        if (client.equals(playerA)) {
            opponent = playerB;
        } else {
            opponent = playerA;
        }
        createAndLoadWorld(Long.parseLong(seed), sessionId);
    }

    private static void createAndLoadWorld(long seed, String sessionId) {
        Minecraft mc = Minecraft.getInstance();

        mc.execute(() -> {                      // must run on the game thread
            if (mc.level != null) {
                mc.disconnectWithProgressScreen(); // leave any world you're already in
            }

            String levelName = "advgame-" + sessionId.substring(0, 8);

            LevelSettings settings = new LevelSettings(
                    levelName,
                    GameType.SURVIVAL,
                    new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false), // difficulty, hardcore, locked
                    false,                                                                 // allow commands (cheats)
                    WorldDataConfiguration.DEFAULT
            );

            WorldOptions options = new WorldOptions(seed, true, false); // seed, structures, bonus chest

            waitingForWorld = true;
            mc.createWorldOpenFlows().createFreshLevel(
                    levelName,
                    settings,
                    options,
                    WorldPresets::createNormalWorldDimensions, // normal overworld
                    new TitleScreen()                          // screen shown if creation fails
            );
        });
    }
    public static void onWorldJoined() {
        if (!waitingForWorld) return;
        waitingForWorld = false;
        ChatServiceClient.getWebSocket().sendPacket(
                PacketType.WORLD_LOADED, Map.of("sessionId", sessionId));
    }
}
