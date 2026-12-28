package frogyfyy;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Frogify implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping("Open FrogyFyy menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) mc.setScreen(new MenuScreen());
            Giveaway.tick();
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("frogify", "hud"), (g, delta) -> {
            if (Giveaway.visible() && !(Minecraft.getInstance().screen instanceof MoveScreen)) drawHud(g);
        });
    }

    static void drawHud(GuiGraphics g) {
        var font = Minecraft.getInstance().font;
        Config c = Config.get();
        int x = c.hudX, y = c.hudY;
        g.fill(x - 1, y - 1, x + 161, y + 67, 0xFF008CFF);
        g.fill(x, y, x + 160, y + 66, 0xE0020F26);
        g.drawString(font, "GIVEAWAY  " + Giveaway.players.size() + " joined", x + 5, y + 4, 0xFF00BFFF, true);
        g.drawString(font, Giveaway.status(), x + 5, y + 16, 0xFFFFFFFF, true);
        g.drawString(font, "Type: " + c.joinWord + " <username>", x + 5, y + 28, 0xFFAAAAAA, true);
        g.drawString(font, "Prize: " + c.prize + " | " + Giveaway.GAMES[c.game], x + 5, y + 40, 0xFFAAAAAA, true);
        g.drawString(font, Giveaway.recent(), x + 5, y + 52, 0xFF55FF55, true);
    }
}
