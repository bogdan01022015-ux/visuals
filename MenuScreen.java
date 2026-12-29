package visuals;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Visuals"));
    }

    @Override
    protected void init() {
        toggle(0, "HUD", () -> Visuals.hud, () -> Visuals.hud = !Visuals.hud);
        toggle(1, "China Hat", () -> Visuals.hat, () -> Visuals.hat = !Visuals.hat);
        toggle(2, "Trail", () -> Visuals.trail, () -> Visuals.trail = !Visuals.trail);
        toggle(3, "Hit Particles", () -> Visuals.hits, () -> Visuals.hits = !Visuals.hits);
    }

    private void toggle(int row, String name, BooleanSupplier state, Runnable flip) {
        addRenderableWidget(Button.builder(label(name, state), b -> {
            flip.run();
            b.setMessage(label(name, state));
        }).bounds(width / 2 - 75, height / 2 - 48 + row * 24, 150, 20).build());
    }

    private static Component label(String name, BooleanSupplier state) {
        return Component.literal(name + ": " + (state.getAsBoolean() ? "ON" : "OFF"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
