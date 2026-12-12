package com.github.BrandtNganjo.LogicLab.UI;

import com.github.BrandtNganjo.LogicLab.logic.Circuit;

import javax.swing.*;

public class Scene extends JFrame {

    public Scene() {
        this(new Circuit());
    }

    public Scene(Circuit circuit){
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        add(new GraphPanel(circuit));
        setVisible(true);
    }
}
