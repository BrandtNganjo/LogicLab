package com.github.BrandtNganjo.LogicLab;

import com.github.BrandtNganjo.LogicLab.UI.AppWindow;
import com.github.BrandtNganjo.LogicLab.serialization.ChipLibrary;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try{
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            try {
                ChipLibrary chipLibrary = new ChipLibrary(Path.of("chips"));
                new AppWindow(chipLibrary);
            } catch(IOException e) {
                e.printStackTrace();
            }
        });
    }
}