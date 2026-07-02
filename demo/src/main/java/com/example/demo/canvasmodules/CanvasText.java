package com.example.demo.canvasmodules;

import com.example.demo.Frontend_GUI;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class CanvasText extends CanvasModule {

    private String text;
    public CanvasText(double w, double h, String text) {
        super(w, h);
        this.text = text;
    }

    @Override
    protected void draw() {
        this.cmm.setFont(Frontend_GUI.smallFont, TextAlignment.LEFT);

        this.cmm.setFill(Frontend_GUI.BACKGROUND_COLOR);
        this.cmm.fillRect(this, 0, 0, this.w, this.h);
        this.cmm.setFill(Color.BLACK);
        this.cmm.fillText(this, this.text, 7, this.h / 2.0, this.w - 2 * 7);
    }
}
