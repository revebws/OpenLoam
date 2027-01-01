package wtf.loam.mod.forge;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import kotlin.ExceptionsKt;
import kotlin.ResultKt;
import net.minecraft.command.CommandHandler;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.common.FMLCommonHandler;
import wtf.loam.mod.Loam;
import wtf.loam.mod.platform.Platform;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.BuildInfoLoader;

/** {@link Platform} of a plain Forge client. */
public final class ForgePlatform implements Platform {
    public static final ForgePlatform INSTANCE = new ForgePlatform();

    private ForgePlatform() {
    }

    @Override
    public CommandHandler getCommandHandler() {
        return ClientCommandHandler.instance;
    }

    @Override
    public PlatformType getType() {
        return PlatformType.Forge;
    }

    @Override
    public Void failInitialization(Throwable e) {
        Loam.getLogger().error("Failed to initialize Loam", e);
        this.showMessageDialog("Failed to initialize Loam", BuildInfoLoader.getBuildInfo().isDevelop() ? ExceptionsKt.stackTraceToString(e) : String.valueOf(e), JOptionPane.ERROR_MESSAGE);
        FMLCommonHandler.instance().exitJava(1, false);
        throw new IllegalStateException("unreachable".toString());
    }

    public final void showMessageDialog(String title, String content, int messageType) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Throwable e) {
            ResultKt.createFailure(e);
        }

        JFrame frame = new JFrame();
        frame.setAlwaysOnTop(true);
        frame.setUndecorated(true);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        JOptionPane.showMessageDialog(frame, content, title, messageType);
    }
}
