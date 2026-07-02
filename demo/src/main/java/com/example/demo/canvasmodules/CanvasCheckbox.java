package com.example.demo.canvasmodules;

import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class CanvasCheckbox extends CanvasModule {
    private static final double margin = 1;

    private boolean state, focus, primed;
    public CanvasCheckbox(double w, boolean defaultState) {
        super(w, w);
        this.state = defaultState;
    }

    public String getValue () {
        return this.state + "";
    }

    protected void noLongerAffected() {
        this.focus = false;
        this.primed = false;
    }

    protected void mouseMoved(MouseEvent e) {
        this.focus = true;
    }

    protected void mousePressed(MouseEvent e) {
        this.primed = true;
    }

    protected void mouseReleased(MouseEvent e) {
        if (this.primed) this.state = !this.state;
    }
    @Override
    protected void draw() {
        cmm.setFill(Color.BLACK);
        cmm.fillRect(this, 0, 0, this.w, this.h);
        cmm.setFill(this.focus ? CanvasModule.BODY_PRIMED : CanvasModule.BODY_DEFAULT);
        cmm.fillRect(this, margin, margin, this.w - 2 * margin, this.h - 2 * margin);
        if (this.state) {
            cmm.setFill(this.focus ? Color.color(0.2, 0.2, 0.2) : Color.BLACK);
            cmm.fillRect(this, this.w / 4, this.h / 4, this.w / 2, this.h / 2);
        }
    }

    public void setValue (String s) {
        try {
            this.state = Boolean.parseBoolean(s);
        } catch (Exception ignored) {}
    }
}
