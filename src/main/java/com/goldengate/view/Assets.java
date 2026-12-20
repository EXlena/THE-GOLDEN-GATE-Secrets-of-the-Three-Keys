package com.goldengate.view;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Pemuat gambar dari folder resources/assets. Bila berkas tidak ada, otomatis dibuat gambar
 * pengganti (kotak magenta berisi nama) supaya game tidak crash dan aset mudah diganti.
 */
public final class Assets {

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private Assets() {
    }

    public static synchronized BufferedImage get(String key) {
        BufferedImage img = CACHE.get(key);
        if (img == null) {
            img = load(key);
            CACHE.put(key, img);
        }
        return img;
    }

    private static BufferedImage load(String key) {
        try (InputStream in = Assets.class.getResourceAsStream("/assets/" + key + ".png")) {
            if (in != null) {
                BufferedImage src = ImageIO.read(in);
                if (src != null) {
                    BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g = out.createGraphics();
                    g.drawImage(src, 0, 0, null);
                    g.dispose();
                    return out;
                }
            }
        } catch (IOException e) {
            // jatuh ke gambar pengganti
        }
        return placeholder(key);
    }

    public static boolean exists(String key) {
        return Assets.class.getResource("/assets/" + key + ".png") != null;
    }

    private static BufferedImage placeholder(String key) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(255, 0, 255, 200));
        g.fillRect(0, 0, 16, 16);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 8, 8);
        g.fillRect(8, 8, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 6));
        g.drawString(key.length() > 3 ? key.substring(0, 3) : key, 1, 11);
        g.dispose();
        return img;
    }
}
