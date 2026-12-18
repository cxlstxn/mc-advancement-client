package chatservice.dev.client.Menu;

import chatservice.dev.client.Websocket.ChatServiceClient;
import chatservice.dev.client.Websocket.WebSocketManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class QueueMenu extends Screen {
    public QueueMenu(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        Button buttonWidget = Button.builder(Component.literal("Join Queue"), (btn) -> {

            WebSocketManager webSocketManager = ChatServiceClient.getWebSocket();
            webSocketManager.addClientToQueue();

            this.minecraft.gui.toastManager().addToast(
                    new SystemToast(SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.nullToEmpty("Queued"), Component.nullToEmpty("You are now in Queue"))
            );
        }).bounds(40, 40, 120, 20).build();
        // x, y, width, height
        // It's recommended to use the fixed height of 20 to prevent rendering issues with the button
        // textures.

        // Register the button widget.
        this.addRenderableWidget(buttonWidget);

    }

}
