package com.example.demo.canvasmodules;

import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class CanvasTitle extends CanvasModule {
    private final Font f;
    private final String body;
    public CanvasTitle(double w, double h, String body, Font f) {
        super(w, h);
        this.f = f;
        this.body = body;
    }

    @Override
    protected void draw() {
        cmm.setFill(Color.BLACK);
        cmm.setFont(this.f, TextAlignment.CENTER);
        cmm.fillText(this, this.body, this.w / 2, this.h / 2, this.w);
    }

    //prevent re-drawing of text
    public void onNoLongerAffected (){}
    public void onMouseMoved (MouseEvent e) {}
    public void onMousePressed (MouseEvent e) {}
    public void onMouseReleased (MouseEvent e) {}
    public void onKeyPressed (KeyEvent e) {}
}
