package de.aliba2468pr77pr77.savedcommands;

import com.mojang.blaze3d.platform.InputConstants;
import de.aliba2468pr77pr77.savedcommands.share.SharingManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class SavedCommandsClient implements ClientModInitializer {
    public static KeyMapping OpenCommandScreen;
    public static SavedCommandManager commandManager;
    public static List<InputConstants.Key> pressedPartialCombination;

    final static char VariablePlaceholder = '\uE177'; // Added in front of the abbreviation to ensure that it is a variable

    public static SharingManager sharingManager;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category SavedcommandsKeyindCategory = new KeyMapping.Category(Identifier.fromNamespaceAndPath("savedcommands", "savedcommands"));
        OpenCommandScreen = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.savedcommands.opencommandscreen",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_Y, // Y on QWERTY and Z on QWERTZ (key next to T)
                SavedcommandsKeyindCategory
        ));

        SettingsManager.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OpenCommandScreen.consumeClick()) {
                client.execute(() -> {
                    if (client.gui.screen() == null) {
                        client.gui.setScreen(new SavedCommandsScreen());
                    }
                });
            }
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, _) -> {
            if (sharingManager != null) {
                return sharingManager.shareHandler(message.getString());
            } else {
                return true;
            }
        });
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, _, sender, _, _) -> {
            if (sharingManager != null) {
                if (sender != null) {
                    return sharingManager.shareHandler(message.getString(), sender.name());
                } else {
                    return sharingManager.shareHandler(message.getString());
                }
            } else {
                return true;
            }
        });

        ClientPlayConnectionEvents.JOIN.register((_, _, _) -> {
            commandManager = new SavedCommandManager();
            sharingManager = new SharingManager();
        });
    }

    public static NarratableEntry NarratableEntryOfString(String text) {
        if (text == null) {
            return null;
        }
        return NarratableEntryOfComponent(Component.literal(text));
    }

    public static NarratableEntry NarratableEntryOfComponent(Component text) {
        if (text == null) {
            return null;
        }
        return new NarratableEntry() {
            @Override
            public @NonNull NarrationPriority narrationPriority(@NonNull NarrationTrigger narrationTrigger) {
                return NarrationPriority.HOVERED;
            }

            @Override
            public void updateNarration(@NonNull NarrationElementOutput output) {
                output.add(NarratedElementType.TITLE, text);
            }
        };
    }
}