package com.example.demo.canvasmodules;

import com.example.demo.Frontend_GUI;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class CanvasLabledTextField extends CanvasModule {
    private final String name, shadow;
    private String value;
    private final boolean numerical_only;
    public CanvasLabledTextField(double w, double h, String name, String shadow, String default_val, int char_offset, boolean numerical) {
        super(w, h);
        this.name = name;
        this.value = default_val;
        this.shadow = shadow;
        this.numerical_only = numerical;


        text_portion = char_offset * TEXT_WIDTH + text_margin;
        editable_start = margin + text_portion + text_margin;
    }

    private boolean isPrimed = false, currently_invalid = false;
    private int cursor_offset = 0;
    @Override
    public void mousePressed(MouseEvent e) {
        isPrimed = true;
        final double local_x = this.cmm.translateX(this, e) - editable_start;
        if (local_x > 0) {
            if (value.isEmpty()) {
                cursor_offset = 0;
                return;
            }
//            //binary search, local_x is our value, we need the index, value(index) = text(0 up to index).bounds.xvalue()
//            int start = 0, end = this.value.length() - 1;
//            while (start != end) {
//                int cur_index = (start + end) / 2;
//                final Text sample = new Text(value.substring(0, cur_index));
//                sample.setFont(Frontend_GUI.smallFont);
//                final double str_len = sample.getLayoutBounds().getWidth();
//                if (str_len < local_x) end = cur_index; //search left
//                else start = cur_index;//search right
//            }
            int best_index = 0;
            double best_value = local_x;
            for (int i = 1; i <= value.length(); i++) {
                final Text sample = new Text(value.substring(0, i));
                sample.setFont(Frontend_GUI.smallFont);
                final double diff_len = Math.abs(sample.getLayoutBounds().getWidth() - local_x);
                if (diff_len < best_value) {
                    best_value = diff_len;
                    best_index = i;
                } else break; //greedy works. as soon as we're no longer approaching we found the best choice.
            }
            cursor_offset = best_index;
        }
    }

    public void outsideClick () {
        isPrimed = false;
        this.drawIfVisible();
//        System.out.println("outsideClick");
    }

    public boolean acceptingKeys () {
        return isPrimed;
    }

    public void keyPressed (KeyEvent e) {
        final KeyCode code = e.getCode();
        if (code == KeyCode.ESCAPE || code == KeyCode.ENTER) isPrimed = false;
        else if (code == KeyCode.BACK_SPACE && !value.isEmpty() && cursor_offset != 0) {
            //delete @ cursor location
            value = value.substring(0, cursor_offset - 1) + value.substring(cursor_offset);
            cursor_offset--;
        }
        else if (code.isDigitKey() || code.isLetterKey() ||
                code == KeyCode.PERIOD || code == KeyCode.MINUS || code == KeyCode.SPACE) {
            String c = code.getChar();
            if (this.cmm.pressed_keys.contains(KeyCode.SHIFT)) c = c.toUpperCase();
            else c = c.toLowerCase();
            if (c.matches("[a-zA-Z0-9.\\-]")) {
                //insert @ cursor location
                value = value.substring(0, cursor_offset) + c + value.substring(cursor_offset);
                cursor_offset++;
            }
        } else if (code == KeyCode.LEFT || code == KeyCode.RIGHT) {
            final boolean left = code == KeyCode.LEFT;
            if (left && cursor_offset > 0) cursor_offset --;
            else if (!left && cursor_offset < value.length()) cursor_offset ++;
        }

       this.currently_invalid = numerical_only && !value.matches("-?\\d+(\\.\\d+)?");
    }


    private static final double margin = 1, text_margin = 7, TEXT_WIDTH = 5.4;
    private final double text_portion, editable_start;

    @Override
    protected void draw() {
        this.cmm.setFont(Frontend_GUI.smallFont, TextAlignment.LEFT);

        this.cmm.setFill(Frontend_GUI.BACKGROUND_COLOR);
        this.cmm.fillRect(this, 0, 0, text_portion, h);
        this.cmm.setFill(Color.BLACK);
        this.cmm.fillText(this, this.name, text_margin, this.h / 2.0, text_portion - 2 * text_margin);

        this.cmm.setFill(BORDER_DEFAULT);
        this.cmm.fillRect(this, text_portion, 0, w - text_portion, h);
        if (currently_invalid) this.cmm.setFill(INVALID_BODY);
        else this.cmm.setFill(isPrimed ? BODY_PRIMED_LIGHTER : BODY_PRIMED);
        this.cmm.fillRect(this, text_portion + margin, margin, this.w - 2 * margin - text_portion, this.h - 2 * margin);
        if (currently_invalid) this.cmm.setFill(INVALID_TEXT);
        else this.cmm.setFill(Color.BLACK);

        final String text = this.value.isEmpty() ? this.shadow : this.value;
        if (this.value.isEmpty()) this.cmm.setFill(Color.GRAY);

        this.cmm.fillText(this, text, editable_start, this.h / 2.0, this.w - text_portion - text_margin - 2 * margin);

        //now for the cursor :'(
        if (isPrimed) {
            Text sampleText = new Text(text.substring(0, cursor_offset));
            sampleText.setFont(Frontend_GUI.smallFont);
            final double cursor_offset_w = sampleText.getLayoutBounds().getWidth();
            //        this.cmm.setFill(Color.BLACK);
            final double cursor_h = 2 * margin + Frontend_GUI.smallFont.getSize();
            this.cmm.fillRect(this, editable_start + cursor_offset_w, (this.h - cursor_h) / 2.0, 1.5, cursor_h, true);
        }
    }

    public String getValue() {
        return this.value;
    }

    public void setValue (String s) {
        if (numerical_only) {
            try {
                this.value = "" + Double.parseDouble(s);
            } catch (Exception ignored) {
                this.value = "";
            }
        } else this.value = s;
    }
}
