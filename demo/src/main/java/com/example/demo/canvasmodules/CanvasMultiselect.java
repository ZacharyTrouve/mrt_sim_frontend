package com.example.demo.canvasmodules;

import com.example.demo.Frontend_GUI;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class CanvasMultiselect extends CanvasModule {
    public String value;
    private boolean focus = false;
    public CanvasMultiselectOptions canvasOptions;

    public MouseEvent most_recent_event = null;
    public CanvasMultiselect(double w, double h) {
        super(w, h);
    }

    public String getValue () {
        return value;
    }


    @Override
    protected void draw() {
        this.cmm.setFill(Color.BLACK);
        this.cmm.fillRect(this, 0, 0, this.w, this.h);
        this.cmm.setFill(this.focus ? CanvasButton.BODY_HOVER : CanvasButton.BODY_DEFAULT);
        this.cmm.fillRect(this, CanvasMultiselectOptions.margin, CanvasMultiselectOptions.margin, this.w - 2 * CanvasMultiselectOptions.margin, this.h - 2 * CanvasMultiselectOptions.margin);

        this.cmm.setFill(Color.BLACK);
        this.cmm.setFont(Frontend_GUI.smallFont, TextAlignment.LEFT);
        this.cmm.fillText(this, value, 7, this.h / 2, this.w - 2 * 7);
    }

    protected void noLongerAffected() {
        this.focus = false;
    }
    protected void mouseMoved(MouseEvent e) {
        this.focus = true;
    }
    protected void mouseReleased(MouseEvent e) {
        most_recent_event = e;
        this.canvasOptions.appear();
    }
    public void setValue (String s) {
        this.canvasOptions.setValue(s);
    }
}