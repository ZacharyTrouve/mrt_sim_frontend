package com.example.demo.canvasmodules;

import javafx.scene.paint.Color;

public class CanvasDivider extends CanvasModule {
    private final double thickness, margin;
    private final Color color;
    public CanvasDivider(double w, double h, double thickness, double margin, Color color) {
        super(w, h);
        this.thickness = thickness;
        this.margin = margin;
        this.color = color;
    }

    @Override
    protected void draw() {
        cmm.setFill(this.color);
        cmm.fillRect(this, margin, this.h / 2 - thickness / 2, this.w - 2 * margin, thickness);
    }
}
