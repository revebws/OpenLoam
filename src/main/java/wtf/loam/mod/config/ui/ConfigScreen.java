package wtf.loam.mod.config.ui;

import kotlin.Unit;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import wtf.loam.mod.config.ConfigManager;
import wtf.loam.mod.util.KotlinCompat;

/** Minecraft screen that forwards its input to {@link ConfigUi}. */
public final class ConfigScreen extends GuiScreen {
    private final ConfigUi configUi = new ConfigUi(ConfigManager.INSTANCE, () -> {
        this.mc.displayGuiScreen(null);
        return Unit.INSTANCE;
    });

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        this.configUi.onClosed();
        ConfigManager.INSTANCE.saveConfig();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.configUi.draw(Mouse.getX(), this.mc.displayHeight - Mouse.getY() - 1);
    }

    @Override
    public void handleMouseInput() {
        try {
            super.handleMouseInput();
            this.configUi.mouseScrolled(Mouse.getEventDWheel());
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button == 0) {
            this.configUi.mouseClicked(this.getEventMouseX(), this.getEventMouseY());
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (button == 0) {
            this.configUi.mouseDragged(this.getEventMouseX(), this.getEventMouseY());
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        if (button == 0) {
            this.configUi.mouseReleased();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        this.configUi.keyTyped(typedChar, keyCode, GuiScreen.isShiftKeyDown(), GuiScreen.isCtrlKeyDown());
    }

    private final int getEventMouseX() {
        return Mouse.getEventX();
    }

    private final int getEventMouseY() {
        return this.mc.displayHeight - Mouse.getEventY() - 1;
    }
}
