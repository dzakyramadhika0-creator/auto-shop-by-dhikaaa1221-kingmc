package autoshop;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

public class AutoShopClient implements ClientModInitializer {
    private ShopConfig config;   // null = tidak berjalan
    private int step;
    private int bought;
    private int ticks;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("autoshop", "main"));
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autoshop.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (config == null) start(client);
                else stop(client, "dihentikan");
            }
            if (config != null) tick(client);
        });
    }

    private void start(Minecraft client) {
        if (client.player == null) return;
        try {
            config = ShopConfig.load();
        } catch (Exception e) {
            message(client, "config error: " + e.getMessage());
            return;
        }
        step = 0;
        bought = 0;
        ticks = 0;
        client.player.connection.sendCommand(config.command);
        message(client, "mulai");
    }

    private void tick(Minecraft client) {
        if (client.player == null || client.gameMode == null) {
            config = null;
            return;
        }
        if (++ticks < config.delayTicks) return;
        if (ticks > config.timeoutTicks) {
            stop(client, "gagal: tidak menemukan " + config.steps.get(step));
            return;
        }

        AbstractContainerMenu menu = client.player.containerMenu;
        if (menu == client.player.inventoryMenu) return;   // menu shop belum terbuka

        for (Slot slot : menu.slots) {
            if (slot.container == client.player.getInventory() || !slot.hasItem()) continue;
            String id = BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).toString();
            if (!id.equals(config.steps.get(step))) continue;

            client.gameMode.handleInventoryMouseClick(
                    menu.containerId, slot.index, 0, ClickType.PICKUP, client.player);
            ticks = 0;
            if (step < config.steps.size() - 1) {
                step++;
            } else if (++bought >= config.buyCount) {
                client.player.closeContainer();
                stop(client, "selesai, klik beli " + bought + "x");
            }
            return;
        }
    }

    private void stop(Minecraft client, String reason) {
        config = null;
        message(client, reason);
    }

    private void message(Minecraft client, String text) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("[AutoShop] " + text), false);
        }
    }
}
