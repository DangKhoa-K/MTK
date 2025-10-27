
package com.tdmu.phonestore;

import com.tdmu.phonestore.ui.MainFrame;

import javax.swing.*;

public class UIMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
