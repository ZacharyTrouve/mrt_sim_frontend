package com.example.demo.canvasmodules;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.HashSet;

public class CanvasModuleManager extends CanvasModule {
    protected final ArrayList<Bundle> arr = new ArrayList<>(), interceptable = new ArrayList<>();
    private final GraphicsContext gc;
    private final double ctlx, ctly;
    public final HashSet<KeyCode> pressed_keys;
    public CanvasModuleManager (GraphicsContext gc, double tlx, double tly, HashSet<KeyCode> pressed_keys) {
        super(-1, -1);
        this.gc = gc;
        this.ctlx = tlx;
        this.ctly = tly;
        this.pressed_keys = pressed_keys;
    }

    @Override
    public void setVisible(boolean value) {
        super.setVisible(value);
        for (Bundle b : arr) b.cm.setVisible(value);
    }

    public void addModule (CanvasModule cm, double tlx, double tly) {
        this.addModule(cm, tlx, tly, false);
    }

    public void addModule (CanvasModule cm, double tlx, double tly, boolean interceptable) {
        cm.index = this.arr.size();
        cm.cmm = this;
        final Bundle b = new Bundle(cm, false, tlx, tly);
        this.arr.add(b);
        if (interceptable) this.interceptable.add(b);
    }

    public double translateX (CanvasModule cm, MouseEvent e) {
        return e.getX() - this.arr.get(cm.index).tlx;
    }

    public double translateY (CanvasModule cm, MouseEvent e) {
        return e.getY() - this.arr.get(cm.index).tly - this.ctly;
    }

    public final void setFill(Color c) {
        gc.setFill(c);
    }

    public final void setLineWidth(double w) {
        gc.setLineWidth(w);
    }

    public final void setFont(Font f, TextAlignment ts) {
        gc.setTextAlign(ts);
        gc.setFont(f);
    }

    public final void fillText(CanvasModule cm, String s, double v1, double v2, double maxwidth) {
        final Bundle b = this.arr.get(cm.index);
        gc.fillText(s, v1 + b.tlx + this.ctlx, v2 + b.tly + this.ctly, maxwidth);
    }

    public final void fillRect (CanvasModule cm, double tlx, double tly, double w, double h) {
        this.fillRect(cm, tlx, tly, w, h, false);
    }

    public final void fillRect (CanvasModule cm, double tlx, double tly, double w, double h, boolean suppress_error) {
        final Bundle b = this.arr.get(cm.index);
        boolean all_inside = (tlx > -1 && tlx + w < b.cm.w + 1 && tly > -1 && tly + h < b.cm.h + 1);
        if (!suppress_error && !all_inside) throw new RuntimeException("Rect params do not fit inside configured box");
        gc.fillRect(b.tlx + tlx + this.ctlx, b.tly + tly + this.ctly, w, h);
    }

    public void onMouseMoved(MouseEvent e) {
//        System.out.println("CMM.onMouseMoved");
        for (Bundle b : interceptable) {
            if (b.inBounds(e)) {
                b.prevAffected = true;
                b.cm.onMouseMoved(e);
                return;
            }
        }
        for (Bundle b : arr)
            if (b.inBounds(e)) {
                b.prevAffected = true;
                b.cm.onMouseMoved(e);
            }
            else {
                if (b.prevAffected) b.cm.onNoLongerAffected();
                b.prevAffected = false;
            }
    }

    public void onMousePressed(MouseEvent e) {
//        System.out.println("CMM.onMousePressed");
        for (Bundle b : interceptable) {
            if (b.inBounds(e)) {
                b.prevAffected = true;
                b.cm.onMousePressed(e);
                return;
            }
        }
        for (Bundle b : arr)
            if (b.inBounds(e)) {
                b.prevAffected = true;
                b.cm.onMousePressed(e);
            }
            else {
                if (b.prevAffected) b.cm.onNoLongerAffected();
                b.prevAffected = false;

                if (b.cm instanceof CanvasLabledTextField ltf) ltf.outsideClick();
                else if (b.cm instanceof CanvasMultiselectOptions cmo && cmo.visible) cmo.outsideClick();
            }
    }

    public void onMouseReleased(MouseEvent e) {
        for (Bundle b : interceptable) {
            if (b.inBounds(e)) {
                b.prevAffected = true;
                b.cm.onMouseReleased(e);
                return;
            }
        }
        for (Bundle b : arr)
            if (b.inBounds(e)) {
                b.prevAffected = true;
                b.cm.onMouseReleased(e);
            }
            else {
                if (b.prevAffected) b.cm.onNoLongerAffected();
                b.prevAffected = false;
            }
    }

    public boolean acceptingKeys() {
        return true;
    }

    public void onKeyPressed(KeyEvent e) {
        for (Bundle b : arr)
            if (b.cm.acceptingKeys())
                b.cm.onKeyPressed(e);
    }

    @Override
    protected void draw() {
        if (!this.visible) return;
        for (Bundle b : arr) b.cm.drawIfVisible();
    }

    protected class Bundle {
        public final CanvasModule cm;
        public final double tlx, tly;
        public boolean prevAffected;
        public Bundle(CanvasModule cm, boolean prevAffected, double tlx, double tly) {
            this.cm = cm;
            this.prevAffected = prevAffected;
            this.tlx = tlx;
            this.tly = tly;
        }
        public boolean inBounds(MouseEvent e) {
            return cm.visible && (cm instanceof CanvasModuleManager || (e.getX() > this.tlx + ctlx && e.getX() < this.tlx + ctlx + this.cm.w &&
                    e.getY() > this.tly + ctly && e.getY() < this.tly + ctly + this.cm.h));
        }
    }
}
