package ui.components;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Loads the project logo without depending on a machine-specific absolute path. */
public final class BrandLogo {
    private static final BufferedImage SOURCE = loadLogo();

    private BrandLogo() { }

    public static Icon fullIcon(int size) {
        return scaledIcon(SOURCE, size);
    }

    public static Icon markIcon(int size) {
        if (SOURCE == null) return null;
        int x = (int) (SOURCE.getWidth() * 0.26);
        int y = (int) (SOURCE.getHeight() * 0.16);
        int width = Math.min((int) (SOURCE.getWidth() * 0.48), SOURCE.getWidth() - x);
        int height = Math.min((int) (SOURCE.getHeight() * 0.54), SOURCE.getHeight() - y);
        return scaledIcon(SOURCE.getSubimage(x, y, width, height), size);
    }

    private static ImageIcon scaledIcon(BufferedImage source, int size) {
        if (source == null) return null;
        BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = canvas.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, size, size);
        double scale = Math.min((double) size / source.getWidth(), (double) size / source.getHeight());
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(source, (size - width) / 2, (size - height) / 2, width, height, null);
        g2.dispose();
        return new ImageIcon(canvas);
    }

    private static BufferedImage loadLogo() {
        Path[] candidates = {Paths.get("logo.jpeg"), Paths.get("resources", "logo.jpeg")};
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                try { return ImageIO.read(candidate.toFile()); } catch (Exception ignored) { }
            }
        }
        return null;
    }
}
