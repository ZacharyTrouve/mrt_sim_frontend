package com.example.demo.canvasmodules;

import com.example.demo.Frontend_GUI;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class CanvasMultiselectOptions extends CanvasModule {

    private final String[] options;
    private final CanvasMultiselect top;
    public CanvasMultiselectOptions(double w, double h, String[] options, CanvasMultiselect initial) {
        super(w, h * options.length - (options.length - 1) * margin);
        this.options = options;
        this.top = initial;
        this.top.value = this.options[0];
    }

    private int cur_sel = 0, cur_press = 0;


    protected static double margin = 1.2, SECOND_MARGIN = 0.4;
    @Override
    protected void draw() {
        this.cmm.setFill(Color.BLACK);
        this.cmm.fillRect(this, SECOND_MARGIN, SECOND_MARGIN, this.w - 2 * SECOND_MARGIN, this.h - 2 * SECOND_MARGIN);
        final double rect_height = (this.h - (this.options.length * 0.5 + 2) * margin) / options.length;
        for (int i = 0; i < options.length; i++) {
            this.cmm.setFill(i == cur_sel ? CanvasButton.BODY_HOVER : CanvasButton.BODY_DEFAULT);
            this.cmm.fillRect(this, margin + SECOND_MARGIN, margin + SECOND_MARGIN + i * (margin * 0.5 + rect_height), this.w - 2 * margin - 2 * SECOND_MARGIN, rect_height);
//

            this.cmm.setFill(Color.BLACK);
            this.cmm.setFont(Frontend_GUI.smallFont, TextAlignment.LEFT);
            this.cmm.fillText(this, options[i], 7, 1.25 * margin + (i + 0.5) * (margin * 0.5 + rect_height), this.w - 2 * 7);
        }
    }

    public void setVisible (boolean value) {
        //no effect!
    }

    public void appear () {
        super.setVisible(true);
        cur_sel = 0;
        this.draw();
    }

    private void disappear() {
//        System.out.println("disappear!");
        this.visible = false;
        this.cmm.setFill(Frontend_GUI.BACKGROUND_COLOR);
        this.cmm.fillRect(this, 0, 0, this.w, this.h);
        CanvasModuleManager parent = this.cmm;
        while (parent.cmm != null) parent = parent.cmm;
        parent.drawIfVisible();
    }

    public void outsideClick () {
//        System.out.println("outsideClick!");
        this.disappear();
    }

    private int getIndexOfEvent(MouseEvent e) {
        return (int)(this.options.length * (this.cmm.translateY(this, e) - margin) / (this.h - 2 * margin));
    }
    protected void mouseMoved(MouseEvent e) {
        cur_sel = this.getIndexOfEvent(e);
    }
    protected void mousePressed(MouseEvent e) {
//        System.out.println("press!");
        cur_press = this.getIndexOfEvent(e);
    }
    protected void mouseReleased(MouseEvent e) {
        if (e == this.top.most_recent_event) return;
//        System.out.println("release!");
        if (cur_press == this.getIndexOfEvent(e)) {
            top.value = this.options[cur_press];
            this.options[cur_press] = this.options[0];
            this.options[0] = top.value;
        }
        this.disappear();
        top.draw();
    }

    public void setValue (String s) {
        for (int i = 0; i < this.options.length; i++) {
            final String cur = this.options[i];
            if (!cur.equals(s)) continue;
            top.value = s;
            this.options[i] = this.options[0];
            this.options[0] = top.value;
            return;
        }
    }
}
