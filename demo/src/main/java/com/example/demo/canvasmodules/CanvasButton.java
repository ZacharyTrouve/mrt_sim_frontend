package com.example.demo.canvasmodules;

import javafx.scene.input.MouseEvent;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.HashMap;
import java.util.HashSet;

public class CanvasButton extends CanvasModule {
    private static final HashMap<CanvasModuleManager, CanvasButton> cur_selected_button = new HashMap<>();
    public static final HashSet<CanvasModuleManager> exceptions = new HashSet<>();
    private boolean statically_pressed = false;
    public String wording;
    public Runnable action;
    private final Font f;
    public CanvasButton (double w, double h, String wording, Runnable r, Font f) {
        super(w, h);
        this.action = r;
        this.wording = wording;
        this.f = f;
    }

    boolean primed = false, hovering = false;

    @Override
    public void mouseMoved(MouseEvent e) {
        hovering = true;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        primed = true;
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (primed && !this.statically_pressed) {
            action.run();
            primed = false;

            CanvasButton prev_pressed = cur_selected_button.getOrDefault(this.cmm, null);
            if (prev_pressed != null) {
                prev_pressed.statically_pressed = false;
                prev_pressed.drawIfVisible();
            }
            if (!exceptions.contains(this.cmm)) this.statically_pressed = true;
            cur_selected_button.put(this.cmm, this);
        }
    }

    @Override
    public void noLongerAffected() {
        primed = false;
        hovering = false;
    }

    public void trigger () {
        this.primed = true;
        this.statically_pressed = false;
        this.mouseReleased(null);
        this.drawIfVisible();
    }

    private static final double margin = 1.5, text_margin = 7;

    @Override
    protected void draw () {
//        System.out.printf("\t" + wording + " button hovering = %b, primed = %b\n", hovering, primed);
        this.cmm.setFill(this.primed ? BORDER_PRIMED : (this.hovering ? BORDER_HOVER : BORDER_DEFAULT));
        this.cmm.fillRect(this, 0, 0, this.w, this.h);
        this.cmm.setFill(this.primed ? BODY_PRIMED : (this.hovering ? BODY_HOVER : BODY_DEFAULT));
        if (this.statically_pressed) this.cmm.setFill(BODY_DARK);
        this.cmm.fillRect(this, margin, margin, this.w - 2 * margin, this.h - 2 * margin);
        this.cmm.setFill(this.primed ? BORDER_PRIMED : BORDER_DEFAULT);
        this.cmm.setFont(this.f, TextAlignment.CENTER);
        this.cmm.fillText(this, this.wording, this.w / 2.0, this.h / 2.0, this.w - 2 * text_margin);
    }
}
