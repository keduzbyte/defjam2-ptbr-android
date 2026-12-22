package com.datfooldive.defjam;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

// "Block Night": the port's own dark interface (obsidian glass, gold gauge accents, ice highlights), shared by the
// in-game settings panel (SettingsDialog) and the layout editor's bar (LayoutEditor) so both read as one native
// Android app instead of a toolbox drawn over the game. Rounded corners, hairline borders, medium-weight labels.
final class Theme {

    // Block Night palette, matched to the new HUD (glass #0A141E, gold #F2C14E, ice #7FD7FF, amber #FFB347)
    static final int BG = 0xF00B131C;         // obsidian glass, a hair translucent over the dimmed game
    static final int BORDER = 0xFF24384C;     // hairline around panels, chips and frames
    static final int TITLE = 0xFF102638;      // header band
    static final int TEXT = 0xFFFFFFFF;
    static final int DIM = 0xFF93A7BA;
    static final int FRAME = 0xFF0F2030;      // slider tracks, combo fields, switch tracks
    static final int BUTTON = 0xFF17314A;
    static final int BUTTON_ON = 0xFF1F6A8A;  // active tab, confirmation buttons
    static final int GRAB = 0xFF3B8FBF;       // slider grab
    static final int GRAB_ON = 0xFF7FD7FF;    // slider grab held, switch on, combo arrows
    static final int GOLD = 0xFFF2C14E;       // HUD accent: header mark, gauge details
    static final int ICE = 0xFF7FD7FF;
    static final int AMBER = 0xFFFFB347;

    private static final float CORNER_DP = 7f;
    private static final String MEDIUM = "sans-serif-medium";

    private Theme() {}

    static float density() {
        return Resources.getSystem().getDisplayMetrics().density;
    }

    static int cornerPx() {
        return Math.round(CORNER_DP * density());
    }

    static int dp(Context c, float value) {
        return (int) (value * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    static TextView text(Context c, String s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        return t;
    }

    // medium weight, the panel's button and title face
    static void medium(TextView t) {
        t.setTypeface(Typeface.create(MEDIUM, Typeface.NORMAL));
    }

    // a button of the panel: rounded, medium weight, centered
    static TextView chip(Context c, String s, float sp) {
        TextView t = text(c, s, sp, TEXT);
        medium(t);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(BUTTON, true));
        t.setClickable(true);
        t.setFocusable(true);
        t.setPadding(dp(c, 6), dp(c, 5), dp(c, 6), dp(c, 5));
        return t;
    }

    // rounded, filled, a hairline border when asked (7dp corners, as the HUD's glass)
    static GradientDrawable box(int color, boolean border) {
        return box(color, border, CORNER_DP);
    }

    static GradientDrawable box(int color, boolean border, float cornerDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(color);
        d.setCornerRadius(cornerDp * density());
        if (border) d.setStroke(Math.max(1, Math.round(density())), BORDER);
        return d;
    }

    // a box rounded only at the top, for a window's header
    static GradientDrawable boxTop(int color, float cornerDp) {
        float r = cornerDp * density();
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(color);
        d.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        return d;
    }

    // separator hairline
    static View line(Context c) {
        View rule = new View(c);
        rule.setBackgroundColor(BORDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(density() * 0.5f)));
        lp.setMargins(0, dp(c, 4), 0, dp(c, 4));
        rule.setLayoutParams(lp);
        return rule;
    }

    // A rounded slider: a pill track, a rounded grab under the value, the value written across the middle. A finger
    // anywhere on it takes the grab there, and the value is written once more when it lets go.
    static class Slider extends View {
        interface Listener {
            void changed(int progress);
            void released(int progress);
        }

        final int max;
        int progress;
        Listener listener;
        private String text = "";
        private boolean held;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density, grabW, pad, stroke, corner;

        Slider(Context c, int max) {
            super(c);
            this.max = Math.max(max, 1);
            density = c.getResources().getDisplayMetrics().density;
            grabW = 14 * density;
            pad = 3 * density;
            stroke = Math.max(1f, density);
            corner = CORNER_DP * density;
            paint.setTextSize(13 * c.getResources().getDisplayMetrics().scaledDensity);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.create(MEDIUM, Typeface.NORMAL));
            setClickable(true);
        }

        void setProgress(int p) {
            progress = Math.max(0, Math.min(p, max));
            invalidate();
        }

        void setText(String s) {
            text = s;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float r = Math.min(corner, h / 2f);

            // the track
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(FRAME);
            canvas.drawRoundRect(0, 0, w, h, r, r, paint);
            float inset = stroke / 2f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setColor(BORDER);
            canvas.drawRoundRect(inset, inset, w - inset, h - inset, Math.max(0f, r - inset), Math.max(0f, r - inset),
                    paint);

            // the grab, rounded, inside the track
            float gx = pad + (w - 2 * pad - grabW) * progress / max;
            float gr = Math.min(corner, (h - 2 * pad) / 2f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(held ? GRAB_ON : GRAB);
            canvas.drawRoundRect(gx, pad, gx + grabW, h - pad, gr, gr, paint);

            // the value over it, with a soft shadow so it holds on the held (ice) grab
            paint.setColor(TEXT);
            paint.setShadowLayer(3 * density, 0, 0, 0xB0000000);
            canvas.drawText(text, w / 2, h / 2 - (paint.descent() + paint.ascent()) / 2, paint);
            paint.clearShadowLayer();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    held = true;
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    // fall through: the press moves the grab as a drag does
                case MotionEvent.ACTION_MOVE: {
                    float span = Math.max(getWidth() - 2 * pad - grabW, 1f);
                    int p = Math.round((e.getX() - pad - grabW / 2) / span * max);
                    p = Math.max(0, Math.min(p, max));
                    if (p != progress) {
                        progress = p;
                        if (listener != null) listener.changed(p);
                    }
                    invalidate();
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    held = false;
                    invalidate();
                    if (listener != null) listener.released(progress);
                    return true;
                default:
                    return true;
            }
        }
    }

    // The panel's switch, as Android draws one: a rounded track that lights up in ice when on and a knob that sits
    // left (off) or right (on). Used for the toggles and the cheat rows alike.
    static class Toggle extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density, stroke;
        private boolean on;

        Toggle(Context c) {
            super(c);
            density = c.getResources().getDisplayMetrics().density;
            stroke = Math.max(1f, density);
            setClickable(true);
            setFocusable(true);
        }

        void setOn(boolean value) {
            if (on != value) {
                on = value;
                invalidate();
            }
        }

        boolean isOn() {
            return on;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float r = h / 2f;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(on ? BUTTON_ON : FRAME);
            canvas.drawRoundRect(0, 0, w, h, r, r, paint);

            float inset = stroke / 2f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setColor(on ? GRAB_ON : BORDER);
            canvas.drawRoundRect(inset, inset, w - inset, h - inset, Math.max(0f, r - inset),
                    Math.max(0f, r - inset), paint);

            paint.setStyle(Paint.Style.FILL);
            float kr = Math.max(1f, r - 4 * density);
            float cx = on ? w - r : r;
            paint.setColor(on ? GRAB_ON : DIM);
            canvas.drawCircle(cx, h / 2f, kr, paint);
        }
    }
}
