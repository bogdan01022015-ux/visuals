package visuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

public class Visuals implements ClientModInitializer {
    public static boolean hud = true, hat = true, trail = true, hits = true;
    private int ticks;

    @Override
    public void onInitializeClient() {
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Visuals menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("visuals", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new MenuScreen());
            if (mc.player != null && mc.level != null && !mc.isPaused()) effects(mc);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("visuals", "hud"),
                (g, delta) -> drawHud(g));

        AttackEntityCallback.EVENT.register((player, level, hand, target, hit) -> {
            if (hits && level.isClientSide()) {
                for (int i = 0; i < 20; i++) {
                    level.addParticle(ParticleTypes.END_ROD,
                            target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(),
                            (Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.3);
                }
            }
            return InteractionResult.PASS;
        });
    }

    private static int rainbow(double offset) {
        float h = (float) ((System.currentTimeMillis() % 3000) / 3000.0 + offset);
        return java.awt.Color.HSBtoRGB(h, 0.7f, 1f);
    }

    private void effects(Minecraft mc) {
        LocalPlayer p = mc.player;
        ticks++;
        // Hat: third person only, so it does not block the view
        if (hat && ticks % 3 == 0 && !mc.options.getCameraType().isFirstPerson()) {
            for (int ring = 1; ring <= 3; ring++) {
                double r = ring * 0.2;
                int points = ring * 8;
                for (int i = 0; i < points; i++) {
                    double a = Math.PI * 2 * i / points;
                    mc.level.addParticle(new DustParticleOptions(rainbow((double) i / points) & 0xFFFFFF, 0.4f),
                            p.getX() + Math.cos(a) * r, p.getY() + p.getBbHeight() + 0.35 - ring * 0.09,
                            p.getZ() + Math.sin(a) * r, 0, 0, 0);
                }
            }
        }
        if (trail && p.getDeltaMovement().horizontalDistanceSqr() > 0.005) {
            mc.level.addParticle(new DustParticleOptions(rainbow(0) & 0xFFFFFF, 1f),
                    p.getX(), p.getY() + 0.1, p.getZ(), 0, 0, 0);
        }
    }

    private void drawHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!hud || mc.player == null) return;
        String[] lines = {
                "VISUALS",
                "FPS: " + mc.getFps(),
                String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()),
                "Facing: " + mc.player.getDirection().getName()
        };
        g.fill(4, 4, 124, 10 + lines.length * 11, 0x90000000);
        g.fill(4, 4, 6, 10 + lines.length * 11, rainbow(0));
        for (int i = 0; i < lines.length; i++) {
            g.drawString(mc.font, lines[i], 10, 9 + i * 11, i == 0 ? rainbow(0) : 0xFFFFFFFF, true);
        }
    }
}
