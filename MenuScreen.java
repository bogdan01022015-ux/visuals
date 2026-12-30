package visuals;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] TITLES = {"HUD", "VISUALS", "CAMERA"};

    public MenuScreen() {
        super(Component.literal("Visuals"));
    }

    @Override
    protected void init() {
        toggle(0, 0, "Info", () -> Visuals.hud, () -> Visuals.hud = !Visuals.hud);
        toggle(0, 1, "Keystrokes", () -> Visuals.keys, () -> Visuals.keys = !Visuals.keys);
        toggle(1, 0, "China Hat", () -> Visuals.hat, () -> Visuals.hat = !Visuals.hat);
        toggle(1, 1, "Trail", () -> Visuals.trail, () -> Visuals.trail = !Visuals.trail);
        toggle(1, 2, "Hit Particles", () -> Visuals.hits, () -> Visuals.hits = !Visuals.hits);
        button(2, 0, () -> "AspectRatio: " + Visuals.ASPECT_NAMES[Visuals.aspect],
                () -> Visuals.aspect = (Visuals.aspect + 1) % Visuals.ASPECTS.length);
    }

    private int column(int col) {
        return width / 2 - 162 + col * 110;
    }

    private void toggle(int col, int row, String name, BooleanSupplier state, Runnable flip) {
        button(col, row, () -> (state.getAsBoolean() ? "§a" : "§7") + name, flip);
    }

    private void button(int col, int row, Supplier<String> label, Runnable click) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            click.run();
            b.setMessage(Component.literal(label.get()));
        }).bounds(column(col), height / 2 - 30 + row * 24, 104, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int top = height / 2 - 56;
        for (int col = 0; col < TITLES.length; col++) {
            g.fill(column(col) - 3, top, column(col) + 107, top + 100, 0xB0101018);
            g.fill(column(col) - 3, top, column(col) + 107, top + 2, 0xFF8A5CFF);
            g.drawCenteredString(font, TITLES[col], column(col) + 52, top + 10, 0xFFFFFFFF);
        }
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
