
package com.tdmu.phonestore.ui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;

public class ImageUtil {
    public static ImageIcon loadScaled(String pathOrResource, int w, int h) {
        try {
            Image img;
            if (pathOrResource.startsWith("classpath:")) {
                String res = pathOrResource.substring("classpath:".length());
                URL url = ImageUtil.class.getResource(res);
                if (url == null) return null;
                img = new ImageIcon(url).getImage();
            } else {
                img = new ImageIcon(pathOrResource).getImage();
            }
            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }
}
