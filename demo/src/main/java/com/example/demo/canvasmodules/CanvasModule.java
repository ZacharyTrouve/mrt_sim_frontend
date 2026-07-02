package com.example.demo.canvasmodules;

import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

public abstract class CanvasModule {
    public final double w, h;
    public int index;
    public CanvasModuleManager cmm;
    protected boolean visible = false;

    public CanvasModule (double w, double h) {
        this.w = w;
        this.h = h;
    }

    public void setVisible (boolean value) {
        this.visible = value;
    }

    public void onNoLongerAffected () {
        this.noLongerAffected();
        if (!(this instanceof CanvasModuleManager)) this.drawIfVisible();
    }
    public void onMouseMoved (MouseEvent e) {
        this.mouseMoved(e);
        if (!(this instanceof CanvasModuleManager)) this.drawIfVisible();
    }
    public void onMousePressed (MouseEvent e) {
        this.mousePressed(e);
        if (!(this instanceof CanvasModuleManager)) this.drawIfVisible();
    }
    public void onMouseReleased (MouseEvent e) {
        this.mouseReleased(e);
        if (!(this instanceof CanvasModuleManager)) this.drawIfVisible();
    }

    public void onKeyPressed (KeyEvent e) {
        this.keyPressed(e);
        if (!(this instanceof CanvasModuleManager)) this.drawIfVisible();
    }

    public void drawIfVisible () {
        if (visible) draw();
    }

    public boolean acceptingKeys() {
        return false;
    }

    protected void noLongerAffected() {}
    protected void mouseMoved(MouseEvent e) {}
    protected void mousePressed(MouseEvent e) {}
    protected void mouseReleased(MouseEvent e) {}
    protected void keyPressed(KeyEvent e) {}
    protected abstract void draw();

    public String getValue () {
        return null;
    }

    public void setValue (String s) {

    }

    public static final Color
            BORDER_DEFAULT = Color.color(0.2, 0.2, 0.2),
            BORDER_HOVER = Color.color(0.2, 0.2, 0.2),
            BORDER_PRIMED = Color.color(0.3, 0.3, 0.3),
            BODY_DEFAULT = Color.color(0.8, 0.8, 0.8),
            BODY_DARK = Color.color(0.7, 0.7, 0.7),
            BODY_HOVER = Color.color(0.84, 0.84, 0.84),
            BODY_PRIMED = Color.color(0.93, 0.93, 0.93),
            BODY_PRIMED_LIGHTER = Color.color(0.97, 0.97, 0.97),
            INVALID_BODY = Color.color(1, 0.72, 0.72),
            INVALID_TEXT = Color.color(0.6, 0.2, 0.2);

}
