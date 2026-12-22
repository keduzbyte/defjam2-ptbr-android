package com.datfooldive.defjam;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

// The on-screen HUD ("Block Night"): every control is an instrument face drawn here in real time -- dark glass, an
// accent rim per action, three slow compass arcs, a white action picture and a PT-BR action word (SOCO, CHUTE,
// AGARRAR, CORRER, DEFENDER, PESADO, ALVO, INICIAR, VOLTAR) -- no Xbox pad letters anywhere. Each press animates:
// the face springs in with a little overshoot, its icon pops, a halo lights up, the arcs speed up and a ripple with
// six sparks runs out from the finger. The touch goes to the game over JNI (native/touch.cpp) on the event itself
// (unbuffered dispatch, so Android does not hold it for the next frame); the view only redraws while something moves.
@SuppressLint("ViewConstructor")
class TouchControls extends View {

    // native/touch.cpp: what the fingers hold, and the layout
    private static native void nativeTouchPad(int buttons, int analog, float lx, float ly, float rx, float ry);
    private static native void nativeTouchSwipe(float dx, float dy);
    private static native void nativeTouchMacro(int index);
    private static native float[] nativeControls();
    private static native void nativeControlSet(int unit, float x, float y, float scale, boolean commit);
    private static native void nativeControlsReset();

    // the layout's controls, in native/touch.cpp's Unit order
    static final int STICK = 0, A = 1, B = 2, X = 3, Y = 4, DPAD = 5, START = 6, BACK = 7, LT = 8, RT = 9, L3 = 10,
            R3 = 11, GEAR = 12, WHITE = 13, BLACK = 14, RSTICK = 15, HARD_PUNCH = 16, HARD_KICK = 17,
            HARD_GRAB = 18, UNITS = 19;
    // the layout editor's names, by the action each control does (never by pad button)
    static final String[] NAMES = {"MOVER", "AGARRAR", "CORRER", "CHUTE", "SOCO", "D-PAD", "INICIAR", "VOLTAR",
            "PESADO", "DEFENDER", "L3", "R3", "AJUSTES", "ALVO", "BLACK", "CÂMERA", "SOCO FORTE", "CHUTE FORTE",
            "AGARRAR FORTE"};

    // the pad's buttons as input::Pad has them: the digital ones' bits, and the analog ones' places
    private static final int UP = 1, DOWN = 1 << 1, LEFT = 1 << 2, RIGHT = 1 << 3, BIT_START = 1 << 4,
            BIT_BACK = 1 << 5, LEFT_THUMB = 1 << 6, RIGHT_THUMB = 1 << 7;
    private static final int AN_A = 0, AN_B = 1, AN_X = 2, AN_Y = 3, AN_BLACK = 4, AN_WHITE = 5, AN_LT = 6, AN_RT = 7;

    // the round buttons other than the face buttons, and what each presses: a digital bit, or an analog place (-1 none)
    private static final int[] ROUND = {START, BACK, LT, RT, WHITE};
    private static final int[] ROUND_BIT = {BIT_START, BIT_BACK, 0, 0, 0};
    private static final int[] ROUND_ANALOG = {-1, -1, AN_LT, AN_RT, AN_WHITE};
    private static final int[] FACE_ANALOG = {AN_A, AN_B, AN_X, AN_Y};
    private static final int[] ARROW_BIT = {UP, DOWN, LEFT, RIGHT};
    private static final float[][] DIRS = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
    // the macro buttons, in native/touch.cpp's kMacros order: a press runs the whole move there
    private static final int[] MACRO = {HARD_PUNCH, HARD_KICK, HARD_GRAB};

    // what a finger is doing
    private static final int NONE = -1, ROLE_STICK = 0, ROLE_CAMERA = 1, ROLE_GEAR = 2, ROLE_FACE = 10,
            ROLE_ROUND = 20, ROLE_ARROW = 30, ROLE_MACRO = 40;

    // the panel's RIGHT STICK
    private static final int FLOATING = 0, FIXED = 1, SWIPE = 2;

    // ---------------------------------------------------------------- the palette: one accent per action
    private static final int AMBER = 0xFFFFB347, ICE = 0xFF7FD7FF, MINT = 0xFF8BE6A8, VIOLET = 0xFFB69CFF,
            CYAN = 0xFF6FE3E1, FIRE = 0xFFFF8A4C, STEEL = 0xFFDCE6F2, GOLD = 0xFFF2C14E, SNOW = 0xFFEAF7FF;
    private static final int[] ACCENT = new int[UNITS];
    private static final int[] LITE = new int[UNITS];  // the label tint: the accent lifted 40% toward white
    private static final String[] LABEL = new String[UNITS];
    private static final String[][] LABEL_LINES = new String[UNITS][];  // two-line caption for the long "FORTE" names
    private static final int[] ICON_RES = new int[UNITS];
    static {
        ACCENT[STICK] = STEEL; ACCENT[RSTICK] = ICE; ACCENT[DPAD] = STEEL;
        ACCENT[A] = MINT; ACCENT[B] = VIOLET; ACCENT[X] = ICE; ACCENT[Y] = AMBER;
        ACCENT[LT] = FIRE; ACCENT[RT] = CYAN; ACCENT[WHITE] = SNOW; ACCENT[START] = GOLD; ACCENT[BACK] = STEEL;
        ACCENT[GEAR] = STEEL; ACCENT[L3] = STEEL; ACCENT[R3] = STEEL; ACCENT[BLACK] = STEEL;
        ACCENT[HARD_PUNCH] = 0xFFFF9E3D; ACCENT[HARD_KICK] = 0xFF6FC4FF; ACCENT[HARD_GRAB] = 0xFF7FE8BC;
        LABEL[A] = "AGARRAR"; LABEL[B] = "CORRER"; LABEL[X] = "CHUTE"; LABEL[Y] = "SOCO";
        LABEL[LT] = "PESADO"; LABEL[RT] = "DEFENDER"; LABEL[WHITE] = "ALVO";
        LABEL[START] = "INICIAR"; LABEL[BACK] = "VOLTAR";
        LABEL[HARD_PUNCH] = "SOCO FORTE"; LABEL[HARD_KICK] = "CHUTE FORTE"; LABEL[HARD_GRAB] = "AGARRAR FORTE";
        LABEL_LINES[HARD_PUNCH] = new String[]{"SOCO", "FORTE"};
        LABEL_LINES[HARD_KICK] = new String[]{"CHUTE", "FORTE"};
        LABEL_LINES[HARD_GRAB] = new String[]{"AGARRAR", "FORTE"};
        for (int u = 0; u < UNITS; u++) {
            int a = ACCENT[u];
            int r = Color.red(a), g = Color.green(a), b = Color.blue(a);
            LITE[u] = Color.rgb(r + (255 - r) * 2 / 5, g + (255 - g) * 2 / 5, b + (255 - b) * 2 / 5);
        }
        ICON_RES[A] = R.drawable.hud_agarrar; ICON_RES[B] = R.drawable.hud_correr; ICON_RES[X] = R.drawable.hud_chute;
        ICON_RES[Y] = R.drawable.hud_soco; ICON_RES[LT] = R.drawable.hud_pesado; ICON_RES[RT] = R.drawable.hud_defender;
        ICON_RES[WHITE] = R.drawable.hud_alvo; ICON_RES[START] = R.drawable.hud_iniciar;
        ICON_RES[BACK] = R.drawable.hud_voltar; ICON_RES[GEAR] = R.drawable.hud_engrenagem;
        ICON_RES[HARD_PUNCH] = R.drawable.hud_soco; ICON_RES[HARD_KICK] = R.drawable.hud_chute;
        ICON_RES[HARD_GRAB] = R.drawable.hud_agarrar;
    }

    // the animation slots: the controls, then the four D-pad arrows
    private static final int ANIM = UNITS + 4;
    private static final long POP_NS = 400_000_000L, RIPPLE_NS = 430_000_000L;
    private static final int RIPPLES = 12;

    private final DefJamActivity activity;
    private final float[] ux = new float[UNITS], uy = new float[UNITS], scale = new float[UNITS];
    private final Bitmap[] icon = new Bitmap[UNITS];
    private final float[] press = new float[ANIM], pressV = new float[ANIM], spin = new float[ANIM];
    private final long[] downAt = new long[ANIM], upAt = new long[ANIM];
    private final boolean[] wasDown = new boolean[ANIM];
    private final float[] ripX = new float[RIPPLES], ripY = new float[RIPPLES];
    private final int[] ripColor = new int[RIPPLES];
    private final long[] ripT = new long[RIPPLES];
    private int ripNext;
    private boolean animating;
    private long lastNs;
    private final float density;

    // paints, made once
    private final Paint glass = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint sparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint editPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chevronDark = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chevronWhite = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path chevron = new Path();
    private final RectF dst = new RectF();

    // the panel's settings the controls read
    private int opacity = 100, cameraMode = FIXED;
    private float sensitivity = 3;
    private boolean pad;  // a controller is plugged in: only the gear is left

    // the fingers
    private static final int MAX = 10;
    private final int[] ids = new int[MAX], roles = new int[MAX];
    private final float[] fx = new float[MAX], fy = new float[MAX], ox = new float[MAX], oy = new float[MAX];
    private int fingers;
    private int buttons, analog;
    private int macros;  // a bit per macro button a finger holds, for drawing it held
    private float lx, ly, rx, ry;
    private boolean camHeld;
    private float camX, camY;  // the floating right stick's middle while a finger holds it

    // the layout editor
    private boolean editing;
    private int selected = -1, drag = -1, dragId = -1;
    private float grabX, grabY;
    private LayoutEditor editor;

    TouchControls(DefJamActivity activity) {
        super(activity);
        this.activity = activity;
        density = getResources().getDisplayMetrics().density;
        glass.setStyle(Paint.Style.FILL);
        ringPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        tickPaint.setStyle(Paint.Style.STROKE);
        tickPaint.setStrokeCap(Paint.Cap.ROUND);
        sparkPaint.setStyle(Paint.Style.FILL);
        editPaint.setStyle(Paint.Style.STROKE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        textPaint.setLetterSpacing(0.05f);
        chevronDark.setStyle(Paint.Style.STROKE);
        chevronDark.setStrokeCap(Paint.Cap.ROUND);
        chevronDark.setStrokeJoin(Paint.Join.ROUND);
        chevronDark.setColor(0xFF06111A);
        chevronWhite.setStyle(Paint.Style.STROKE);
        chevronWhite.setStrokeCap(Paint.Cap.ROUND);
        chevronWhite.setStrokeJoin(Paint.Join.ROUND);
        chevronWhite.setColor(0xFFF4FAFF);
        chevron.moveTo(-0.50f, 0.26f);
        chevron.lineTo(0f, -0.28f);
        chevron.lineTo(0.50f, 0.26f);
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        for (int u = 0; u < UNITS; u++)
            if (ICON_RES[u] != 0) icon[u] = BitmapFactory.decodeResource(getResources(), ICON_RES[u], o);
        reloadLayout();
        reloadSettings();
    }

    // ---------------------------------------------------------------- what native and the panel tell it

    void reloadLayout() {
        float[] v = nativeControls();
        if (v == null) return;
        for (int i = 0; i < UNITS && i * 3 + 2 < v.length; i++) {
            ux[i] = v[i * 3];
            uy[i] = v[i * 3 + 1];
            scale[i] = v[i * 3 + 2];
        }
        wake();
    }

    void reloadSettings() {
        int[] v = DefJamActivity.nativeSettings();
        if (v == null) return;
        opacity = Math.max(20, Math.min(v[SettingsDialog.OPACITY], 100));
        cameraMode = Math.max(FLOATING, Math.min(v[SettingsDialog.CAMERA_MODE], SWIPE));
        sensitivity = Math.max(0.5f, Math.min(v[SettingsDialog.CAMERA] / 100f, 3f));
        wake();
    }

    void setPad(boolean connected) {
        if (pad == connected) return;
        pad = connected;
        if (pad) releaseAll();
        wake();
    }

    // what the fingers held lets go: the panel opened, the game went behind, or a controller took over
    void releaseAll() {
        fingers = 0;
        camHeld = false;
        buttons = analog = macros = 0;
        lx = ly = rx = ry = 0;
        send();
        wake();
    }

    // ---------------------------------------------------------------- the layout editor

    void beginEdit(LayoutEditor editor) {
        releaseAll();
        this.editor = editor;
        editing = true;
        selected = drag = -1;
        wake();
    }

    void endEdit() {
        editing = false;
        selected = drag = -1;
        editor = null;
        wake();
    }

    // the editor's size bar: the selected control's size, written to the file when it is let go
    void setSelectedScale(int percent, boolean commit) {
        if (selected < 0) return;
        scale[selected] = percent / 100f;
        nativeControlSet(selected, ux[selected], uy[selected], scale[selected], commit);
        wake();
    }

    void resetLayout() {
        nativeControlsReset();
        reloadLayout();
        if (editor != null && selected >= 0) editor.select(selected, Math.round(scale[selected] * 100));
    }

    // ---------------------------------------------------------------- the layout: each control's centre and radius

    private float side() {
        return Math.min(getWidth(), getHeight());
    }

    private float cx(int u) {
        return ux[u] * getWidth();
    }

    private float cy(int u) {
        return uy[u] * getHeight();
    }

    private float dp(float v) {
        return v * density;
    }

    // a control's radius, its kind's times its own size: native/touch.cpp's sizes before it moved here
    private float radius(int u) {
        float k = side() * Math.max(0.5f, Math.min(scale[u], 1.5f));
        switch (u) {
            case STICK: case RSTICK: return k * 0.11f;
            case A: case B: case X: case Y: return k * 0.075f;
            case LT: case RT: return k * 0.06f;
            case DPAD: return k * 0.057f;  // an arrow's
            case GEAR: return k * 0.0322f * 1.3f;
            // the three "FORTE" macros are a touch larger so their two-line captions and badges breathe
            case HARD_PUNCH: case HARD_KICK: case HARD_GRAB: return k * 0.060f;
            default: return k * 0.055f;
        }
    }

    // an arrow's centre: around the d-pad's middle
    private float arrowX(int a) {
        return cx(DPAD) + DIRS[a][0] * side() * scale[DPAD] * 0.100f;
    }

    private float arrowY(int a) {
        return cy(DPAD) + DIRS[a][1] * side() * scale[DPAD] * 0.100f;
    }

    // the right stick's reach in a swipe
    private float camReach() {
        return side() * scale[RSTICK] * 0.10f / sensitivity;
    }

    private static boolean in(float x, float y, float cx, float cy, float r) {
        return (x - cx) * (x - cx) + (y - cy) * (y - cy) <= r * r;
    }

    // ---------------------------------------------------------------- the animation clock

    private void wake() {
        if (!animating) lastNs = 0;  // a fresh idle start; while frames are already running keep the real clock
        postInvalidateOnAnimation();
    }

    private int slotOfDown(int role) {
        if (role == ROLE_STICK) return STICK;
        if (role == ROLE_CAMERA) return RSTICK;
        if (role >= ROLE_MACRO) return MACRO[role - ROLE_MACRO];
        if (role >= ROLE_ARROW) return UNITS + (role - ROLE_ARROW);
        if (role >= ROLE_ROUND) return ROUND[role - ROLE_ROUND];
        return A + (role - ROLE_FACE);
    }

    private static int slotColor(int s) {
        return s < UNITS ? ACCENT[s] : STEEL;
    }

    private boolean slotDown(int s) {
        if (s >= UNITS) return (buttons & ARROW_BIT[s - UNITS]) != 0;
        switch (s) {
            case STICK:
                for (int f = 0; f < fingers; f++) if (roles[f] == ROLE_STICK) return true;
                return false;
            case RSTICK:
                for (int f = 0; f < fingers; f++) if (roles[f] == ROLE_CAMERA) return true;
                return false;
            default:
                if (s >= A && s <= Y) return (analog & (1 << FACE_ANALOG[s - A])) != 0;
                for (int i = 0; i < ROUND.length; i++)
                    if (ROUND[i] == s)
                        return ROUND_BIT[i] != 0 ? (buttons & ROUND_BIT[i]) != 0 : (analog & (1 << ROUND_ANALOG[i])) != 0;
                for (int i = 0; i < MACRO.length; i++)
                    if (MACRO[i] == s) return (macros & (1 << i)) != 0;
        }
        return false;
    }

    // springs, pops, spins and ripples; stops the frame loop once everything is at rest
    private void step(long now) {
        float dt = lastNs == 0 ? 0.016f : (now - lastNs) / 1e9f;
        lastNs = now;
        if (dt > 0.05f) dt = 0.05f;
        boolean busy = false;
        for (int s = 0; s < ANIM; s++) {
            boolean down = slotDown(s);
            if (down && !wasDown[s]) downAt[s] = now;
            if (!down && wasDown[s]) upAt[s] = now;
            wasDown[s] = down;
            float target = down ? 1f : 0f;
            float p = press[s], v = pressV[s];
            v += ((target - p) * 420f - v * 30f) * dt;
            p += v * dt;
            if (p < 0f) { p = 0f; if (v < 0f) v = 0f; }
            if (p > 1.3f) { p = 1.3f; if (v > 0f) v = 0f; }
            press[s] = p;
            pressV[s] = v;
            if (Math.abs(target - p) > 0.003f || Math.abs(v) > 0.02f) busy = true;
            if (down) spin[s] += dt * (1.2f + 2.6f * Math.min(p, 1f));
            if (downAt[s] != 0 && now - downAt[s] < POP_NS) busy = true;
            if (upAt[s] != 0 && now - upAt[s] < POP_NS) busy = true;
        }
        for (int i = 0; i < RIPPLES; i++) if (ripT[i] != 0 && now - ripT[i] < RIPPLE_NS) busy = true;
        animating = busy;
    }

    private float pc(int s) {
        return Math.max(0f, Math.min(1f, press[s]));
    }

    private float pop(int s, long now) {
        float v = 1f;
        long d = downAt[s];
        if (d != 0 && now - d >= 0 && now - d < POP_NS) {
            float t = (now - d) / 1e9f;
            v += 0.30f * (float) (Math.exp(-t * 11.0) * Math.sin(t * 30.0));
        }
        long r = upAt[s];
        if (r != 0 && now - r >= 0 && now - r < POP_NS) {
            float t = (now - r) / 1e9f;
            v -= 0.18f * (float) (Math.exp(-t * 12.0) * Math.sin(t * 28.0));
        }
        return v;
    }

    private void addRipple(float x, float y, int color) {
        int at = ripNext++ % RIPPLES;
        ripX[at] = x;
        ripY[at] = y;
        ripColor[at] = color;
        ripT[at] = System.nanoTime();
    }

    // accent colour with the panel's opacity and a multiplier applied
    private int withA(int color, float mul) {
        float a = Color.alpha(color) * (opacity / 100f) * mul;
        int v = Math.round(a);
        if (v < 0) v = 0;
        if (v > 255) v = 255;
        return (color & 0x00FFFFFF) | (v << 24);
    }

    // ---------------------------------------------------------------- drawing

    private void sheen(Canvas c, float x, float y, float rs, float p) {
        arcPaint.setColor(withA(0xFFFFFFFF, 0.07f + 0.05f * p));
        arcPaint.setStrokeWidth(rs * 0.09f);
        c.drawArc(x - rs * 0.84f, y - rs * 0.84f, x + rs * 0.84f, y + rs * 0.84f, 204f, 82f, false, arcPaint);
    }

    private void arcs(Canvas c, float x, float y, float rs, float spinRad, float p, int accent) {
        arcPaint.setColor(withA(accent, 0.44f + 0.40f * p));
        arcPaint.setStrokeWidth(rs * 0.036f);
        float base = (float) Math.toDegrees(spinRad);
        for (int k = 0; k < 3; k++)
            c.drawArc(x - rs * 0.895f, y - rs * 0.895f, x + rs * 0.895f, y + rs * 0.895f, base + k * 120f, 44f,
                    false, arcPaint);
    }

    private void ticks(Canvas c, float x, float y, float r, float spinRad, float p, int accent) {
        tickPaint.setColor(withA(accent, 0.30f + 0.30f * p));
        for (int k = 0; k < 24; k++) {
            double a = spinRad * 0.5 + k * Math.PI / 12.0;
            boolean longMark = k % 6 == 0;
            float r0 = r * (longMark ? 0.835f : 0.850f), r1 = r * 0.872f;
            float sn = (float) Math.sin(a), cs = (float) Math.cos(a);
            tickPaint.setStrokeWidth(r * (longMark ? 0.026f : 0.016f));
            c.drawLine(x + sn * r0, y - cs * r0, x + sn * r1, y - cs * r1, tickPaint);
        }
    }

    private void glowAt(Canvas c, float x, float y, float r, int color, float mul) {
        if (mul <= 0.01f || !(r > 1f)) return;
        glowPaint.setShader(new RadialGradient(x, y, r, withA(color, 0.42f * mul), withA(color, 0f), Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, glowPaint);
        glowPaint.setShader(null);
    }

    private void drawText(Canvas c, String s, float x, float yCenter, float ts, int lite) {
        textPaint.setTextSize(ts);
        textPaint.setColor(withA(lite, 1.0f));
        textPaint.setShadowLayer(dp(2.2f), 0f, dp(0.8f), withA(0xFF000000, 0.9f));
        c.drawText(s, x, yCenter + ts * 0.36f, textPaint);
        textPaint.clearShadowLayer();
    }

    // the action word under the icon: one centred line, or two for "SOCO / FORTE"; shrunk until its corners
    // stay inside the rim ring
    private void label(Canvas c, int u, float x, float y, float rs) {
        String[] lines = LABEL_LINES[u];
        if (lines == null) {
            String s = LABEL[u];
            float ts = rs * 0.34f;
            textPaint.setTextSize(ts);
            float w = textPaint.measureText(s);
            float max = rs * 1.34f;
            if (w > max) ts *= max / w;
            drawText(c, s, x, y + rs * 0.54f, ts, LITE[u]);
        } else {
            float ts = rs * 0.34f;
            textPaint.setTextSize(ts);
            float w = Math.max(textPaint.measureText(lines[0]), textPaint.measureText(lines[1]));
            float max = rs * 1.36f;
            if (w > max) ts *= max / w;
            drawText(c, lines[0], x, y + rs * 0.40f, ts, LITE[u]);
            drawText(c, lines[1], x, y + rs * 0.70f, ts, LITE[u]);
        }
    }

    private void badge(Canvas c, float x, float y, float r, int accent) {
        glass.setColor(withA(0xF20A141E, 0.95f));
        c.drawCircle(x, y, r, glass);
        ringPaint.setColor(withA(accent, 0.9f));
        ringPaint.setStrokeWidth(r * 0.14f);
        c.drawCircle(x, y, r * 0.94f, ringPaint);
        Bitmap b = icon[LT];  // the lightning bolt: "hard"
        if (b != null) {
            iconPaint.setAlpha(Color.alpha(withA(accent, 1.0f)));
            dst.set(x - r * 0.72f, y - r * 0.72f, x + r * 0.72f, y + r * 0.72f);
            c.drawBitmap(b, null, dst, iconPaint);
        }
    }

    // a round action control: instrument face, icon, PT-BR action word, animations
    private void round(Canvas c, int u, float x, float y, float r, long now) {
        int accent = ACCENT[u];
        int slot = u;
        float p = clampP(press[slot]);
        float rs = r * (1f - 0.085f * p);
        String word = LABEL[u];
        boolean hard = u >= HARD_PUNCH && u <= HARD_GRAB;

        glowAt(c, x, y, rs * 2.1f, accent, p * 0.9f);

        glass.setColor(withA(0xF40A141E, 0.88f + 0.08f * p));
        c.drawCircle(x, y, rs, glass);
        sheen(c, x, y, rs, p);

        ringPaint.setColor(withA(0xFF000000, 0.62f));
        ringPaint.setStrokeWidth(rs * 0.105f);
        c.drawCircle(x, y, rs * 0.992f, ringPaint);
        ringPaint.setColor(withA(accent, 0.82f + 0.18f * p));
        ringPaint.setStrokeWidth(rs * (0.052f + 0.022f * p));
        c.drawCircle(x, y, rs * 0.960f, ringPaint);
        ringPaint.setColor(withA(accent, 0.16f + 0.32f * p));
        ringPaint.setStrokeWidth(rs * 0.022f);
        c.drawCircle(x, y, rs * 0.800f, ringPaint);

        arcs(c, x, y, rs, spin[slot] + u * 0.73f, p, accent);

        Bitmap ic = icon[u];
        if (ic != null) {
            boolean twoLine = LABEL_LINES[u] != null;
            float pp = pop(slot, now);
            float half = rs * (word == null ? 0.52f : twoLine ? 0.44f : 0.50f) * pp;
            float cyy = y - rs * (word == null ? 0f : twoLine ? 0.20f : 0.16f);
            iconPaint.setAlpha(Color.alpha(withA(0xFFFFFFFF, 0.97f)));
            dst.set(x - half, cyy - half, x + half, cyy + half);
            c.drawBitmap(ic, null, dst, iconPaint);
        }
        if (hard) badge(c, x + rs * 0.60f, y - rs * 0.56f, rs * 0.32f, accent);
        if (word != null) label(c, u, x, y, rs);
    }

    // the D-pad arrow: a glass disc with a chevron that pops when held
    private void arrowGauge(Canvas c, int a, float x, float y, float r, long now) {
        int slot = UNITS + a;
        float p = clampP(press[slot]);
        float rs = r * (1f - 0.09f * p);
        int accent = STEEL;
        if (p > 0.02f) glowAt(c, x, y, rs * 2.2f, accent, p * 0.8f);
        glass.setColor(withA(0xF40A141E, 0.84f + 0.10f * p));
        c.drawCircle(x, y, rs, glass);
        ringPaint.setColor(withA(0xFF000000, 0.62f));
        ringPaint.setStrokeWidth(rs * 0.12f);
        c.drawCircle(x, y, rs * 0.99f, ringPaint);
        ringPaint.setColor(withA(accent, 0.62f + 0.32f * p));
        ringPaint.setStrokeWidth(rs * (0.075f + 0.03f * p));
        c.drawCircle(x, y, rs * 0.94f, ringPaint);

        c.save();
        c.translate(x, y);
        c.rotate(a == 0 ? 0f : a == 1 ? 180f : a == 2 ? 270f : 90f);
        float k = rs * 0.95f * pop(slot, now);
        c.scale(k, k);
        chevronDark.setStrokeWidth(0.24f);
        chevronDark.setAlpha(Color.alpha(withA(0xFF06111A, 1f)));
        c.drawPath(chevron, chevronDark);
        chevronWhite.setStrokeWidth(0.12f);
        chevronWhite.setAlpha(Color.alpha(withA(0xFFFFFFFF, 0.96f)));
        c.drawPath(chevron, chevronWhite);
        c.restore();
    }

    // the steering stick: ice instrument well, ticks, arcs, a glass knob that lights while held
    private void stick(Canvas c, float x, float y, float r, float px, float py, boolean held, int slot, long now) {
        int accent = ACCENT[STICK];
        float p = clampP(press[slot]);
        float rs = r * (1f - 0.05f * p);
        if (p > 0.02f) glowAt(c, x, y, rs * 2.0f, accent, p * 0.8f);
        glass.setColor(withA(0xF40A141E, 0.86f + 0.08f * p));
        c.drawCircle(x, y, rs, glass);
        sheen(c, x, y, rs, p);
        ringPaint.setColor(withA(0xFF000000, 0.62f));
        ringPaint.setStrokeWidth(rs * 0.06f);
        c.drawCircle(x, y, rs * 0.995f, ringPaint);
        ringPaint.setColor(withA(accent, 0.84f + 0.16f * p));
        ringPaint.setStrokeWidth(rs * (0.035f + 0.012f * p));
        c.drawCircle(x, y, rs * 0.968f, ringPaint);
        ticks(c, x, y, rs, spin[slot] + 0.4f, p, accent);
        arcs(c, x, y, rs, spin[slot] * 0.9f + 1.1f, p, accent);
        ringPaint.setColor(withA(accent, 0.16f + 0.20f * p));
        ringPaint.setStrokeWidth(rs * 0.016f);
        c.drawCircle(x, y, rs * 0.62f, ringPaint);

        // direction beam and tilt arc while pushed
        if (held && (px != 0f || py != 0f)) {
            double ang = Math.toDegrees(Math.atan2(-py, px));
            arcPaint.setColor(withA(accent, 0.30f + 0.25f * p));
            arcPaint.setStrokeWidth(rs * 0.15f);
            c.drawArc(x - rs * 0.80f, y - rs * 0.80f, x + rs * 0.80f, y + rs * 0.80f, (float) ang - 0.10f * 57.3f,
                    0.20f * 57.3f, false, arcPaint);
            arcPaint.setColor(withA(accent, 0.85f));
            arcPaint.setStrokeWidth(rs * 0.055f);
            c.drawArc(x - rs * 0.955f, y - rs * 0.955f, x + rs * 0.955f, y + rs * 0.955f, (float) ang - 0.38f * 57.3f,
                    0.76f * 57.3f, false, arcPaint);
        }

        // the knob
        float kx = x + px * rs * 0.55f, ky = y - py * rs * 0.55f;
        float kr = rs * 0.42f;
        if (held) glowAt(c, kx, ky, kr * 2.4f, accent, 0.8f);
        glass.setColor(withA(held ? 0xFF16394D : 0xFF0D1C27, 0.92f));
        c.drawCircle(kx, ky, kr, glass);
        ringPaint.setColor(withA(accent, held ? 0.98f : 0.72f));
        ringPaint.setStrokeWidth(kr * (held ? 0.10f : 0.07f));
        c.drawCircle(kx, ky, kr * 0.93f, ringPaint);
        sparkPaint.setColor(withA(0xFFFFFFFF, 0.90f));
        c.drawCircle(kx, ky, kr * 0.14f, sparkPaint);
        ringPaint.setColor(withA(accent, 0.55f));
        ringPaint.setStrokeWidth(kr * 0.07f);
        c.drawCircle(kx, ky, kr * 0.34f, ringPaint);
    }

    // the floating right stick: a glass well under the thumb wherever it went down
    private void floatingCamera(Canvas c, float x, float y, float r, float px, float py, long now) {
        if (!(r > 1f)) r = 1f;
        int accent = ACCENT[RSTICK];
        glass.setColor(withA(0xF40A141E, 0.72f));
        c.drawCircle(x, y, r, glass);
        ringPaint.setColor(withA(accent, 0.80f));
        ringPaint.setStrokeWidth(r * 0.045f);
        c.drawCircle(x, y, r * 0.96f, ringPaint);
        arcs(c, x, y, r, spin[RSTICK] + 0.4f, 1f, accent);
        float kr = r * 0.36f;
        float kx = x + px * r * 0.64f, ky = y - py * r * 0.64f;  // ry is up-positive, the screen's y down
        glowAt(c, kx, ky, kr * 2.2f, accent, 0.7f);
        glass.setColor(withA(0xFF143647, 0.94f));
        c.drawCircle(kx, ky, kr, glass);
        ringPaint.setColor(withA(accent, 0.95f));
        ringPaint.setStrokeWidth(kr * 0.09f);
        c.drawCircle(kx, ky, kr * 0.93f, ringPaint);
        sparkPaint.setColor(withA(0xFFFFFFFF, 0.9f));
        c.drawCircle(kx, ky, kr * 0.16f, sparkPaint);
    }

    private static float clampP(float p) {
        return Math.max(0f, Math.min(1f, p));
    }

    private void drawRipples(Canvas c, long now) {
        for (int i = 0; i < RIPPLES; i++) {
            long t0 = ripT[i];
            if (t0 == 0) continue;
            float u = (now - t0) / (float) RIPPLE_NS;
            if (u < 0f || u >= 1f) continue;
            float e = 1f - (1f - u) * (1f - u) * (1f - u);
            int color = ripColor[i];
            float rr = dp(4f) + dp(52f) * e;
            float fade = (1f - u) * (1f - u);
            float x = ripX[i], y = ripY[i];
            glowPaint.setShader(new RadialGradient(x, y, rr * 1.7f, withA(color, Math.min(1f, 0.40f * fade * 1.4f)),
                    withA(color, 0f), Shader.TileMode.CLAMP));
            c.drawCircle(x, y, rr * 1.7f, glowPaint);
            glowPaint.setShader(null);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setColor(withA(color, Math.min(1f, 1.10f * fade)));
            ringPaint.setStrokeWidth(dp(2.6f) * (1f - 0.5f * u));
            c.drawCircle(x, y, rr, ringPaint);
            if (u < 0.62f) {
                float v = u / 0.62f, sr = dp(5f) + dp(38f) * (1f - (1f - v) * (1f - v) * (1f - v));
                sparkPaint.setColor(withA(color, Math.min(1f, 1.1f * fade)));
                for (int k = 0; k < 6; k++) {
                    double ang = k * Math.PI / 3.0 + 0.3;
                    c.drawCircle(x + (float) Math.cos(ang) * sr, y + (float) Math.sin(ang) * sr,
                            dp(2.0f) * (1f - 0.45f * v), sparkPaint);
                }
            }
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = System.nanoTime();
        if (!editing) step(now);

        // the gear stays even with a controller in (it opens the settings panel)
        round(c, GEAR, cx(GEAR), cy(GEAR), radius(GEAR), now);
        if (pad) {
            if (editing) drawEditor(c);
            return;
        }

        stick(c, cx(STICK), cy(STICK), radius(STICK), lx, ly, slotDown(STICK), STICK, now);
        if (cameraMode == FIXED) {
            stick(c, cx(RSTICK), cy(RSTICK), radius(RSTICK), rx, ry, slotDown(RSTICK), RSTICK, now);
        } else if (camHeld && cameraMode == FLOATING) {
            floatingCamera(c, camX, camY, camReach(), rx, ry, now);
        }
        for (int u = A; u <= Y; u++) round(c, u, cx(u), cy(u), radius(u), now);
        for (int a = 0; a < 4; a++) arrowGauge(c, a, arrowX(a), arrowY(a), radius(DPAD), now);
        for (int u : ROUND) round(c, u, cx(u), cy(u), radius(u), now);
        for (int u : MACRO) round(c, u, cx(u), cy(u), radius(u), now);

        if (editing) drawEditor(c);
        drawRipples(c, now);
        if (!editing && animating) postInvalidateOnAnimation();
    }

    // the editor: every control ringed in the panel's amber, the one the size bar sizes solid and thicker
    private void drawEditor(Canvas c) {
        for (int u = 0; u < UNITS; u++) {
            if (u == RSTICK && cameraMode != FIXED) continue;
            if (u == L3 || u == R3 || u == BLACK) continue;
            boolean on = u == selected;
            editPaint.setColor(on ? Theme.GRAB_ON : (Theme.GRAB & 0x00FFFFFF) | 0xC0000000);
            editPaint.setStrokeWidth((on ? 3f : 1.5f) * density);
            c.drawCircle(cx(u), cy(u), u == DPAD ? radius(DPAD) * 2.6f : radius(u) * 1.08f, editPaint);
        }
    }

    // ---------------------------------------------------------------- the fingers

    // the control under a finger, for the editor: -1 when none is
    private int hitUnit(float x, float y) {
        if (in(x, y, cx(GEAR), cy(GEAR), radius(GEAR) * 1.25f)) return GEAR;
        for (int u : ROUND)
            if (in(x, y, cx(u), cy(u), radius(u) * 1.2f)) return u;
        for (int u : MACRO)
            if (in(x, y, cx(u), cy(u), radius(u) * 1.2f)) return u;
        for (int u = A; u <= Y; u++)
            if (in(x, y, cx(u), cy(u), radius(u) * 1.08f)) return u;
        if (in(x, y, cx(DPAD), cy(DPAD), radius(DPAD) * 2.6f)) return DPAD;
        if (in(x, y, cx(STICK), cy(STICK), radius(STICK) * 1.08f)) return STICK;
        if (cameraMode == FIXED && in(x, y, cx(RSTICK), cy(RSTICK), radius(RSTICK) * 1.08f)) return RSTICK;
        return -1;
    }

    private int hitRole(float x, float y) {
        if (in(x, y, cx(GEAR), cy(GEAR), radius(GEAR) * 1.25f)) return ROLE_GEAR;
        if (pad) return NONE;
        // roomier targets for thumbs: a fifth past the drawn rim, without reaching a neighbour
        for (int i = 0; i < 4; i++)
            if (in(x, y, cx(A + i), cy(A + i), radius(A + i) * 1.2f)) return ROLE_FACE + i;
        for (int i = 0; i < ROUND.length; i++)
            if (in(x, y, cx(ROUND[i]), cy(ROUND[i]), radius(ROUND[i]) * 1.2f)) return ROLE_ROUND + i;
        for (int i = 0; i < MACRO.length; i++)
            if (in(x, y, cx(MACRO[i]), cy(MACRO[i]), radius(MACRO[i]) * 1.2f)) return ROLE_MACRO + i;
        for (int a = 0; a < 4; a++)
            if (in(x, y, arrowX(a), arrowY(a), radius(DPAD) * 1.14f)) return ROLE_ARROW + a;
        float w = getWidth();
        if (x < w * 0.45f && in(x, y, cx(STICK), cy(STICK), radius(STICK) * 1.75f)) return ROLE_STICK;
        if (cameraMode == FIXED) return in(x, y, cx(RSTICK), cy(RSTICK), radius(RSTICK) * 1.75f) ? ROLE_CAMERA : NONE;
        return x > w * 0.45f ? ROLE_CAMERA : NONE;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (editing) return editTouch(e);
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) requestUnbufferedDispatch(e);  // no frame-long batching on a press
        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                int i = e.getActionIndex();
                down(e.getPointerId(i), e.getX(i), e.getY(i));
                break;
            }
            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < e.getPointerCount(); i++) move(e.getPointerId(i), e.getX(i), e.getY(i));
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP: {
                int i = e.getActionIndex();
                up(e.getPointerId(i));
                break;
            }
            case MotionEvent.ACTION_CANCEL:
                releaseAll();
                return true;
            default:
                return true;
        }
        send();
        wake();
        return true;
    }

    private void down(int id, float x, float y) {
        int role = hitRole(x, y);
        if (role == NONE || fingers >= MAX) return;
        tap();
        if (role == ROLE_GEAR) {
            // what the fingers held lets go: the panel opens over the game, which reads no touch until it closes
            releaseAll();
            activity.showSettings();
            return;
        }
        addRipple(x, y, slotColor(slotOfDown(role)));
        int f = fingers++;
        ids[f] = id;
        roles[f] = role;
        fx[f] = ox[f] = x;
        fy[f] = oy[f] = y;
        if (role == ROLE_STICK) stickTo(x, y);
        else if (role == ROLE_CAMERA && cameraMode == FIXED) rightStickTo(x, y, cx(RSTICK), cy(RSTICK));
        else if (role == ROLE_CAMERA && cameraMode == FLOATING) {
            camX = x;
            camY = y;
            camHeld = true;
        } else if (role >= ROLE_MACRO) {
            macros |= 1 << (role - ROLE_MACRO);
            nativeTouchMacro(role - ROLE_MACRO);
        } else if (role >= ROLE_ARROW) buttons |= ARROW_BIT[role - ROLE_ARROW];
        else if (role >= ROLE_ROUND) press(role - ROLE_ROUND, true);
        else if (role >= ROLE_FACE) analog |= 1 << FACE_ANALOG[role - ROLE_FACE];
    }

    private void move(int id, float x, float y) {
        for (int f = 0; f < fingers; f++) {
            if (ids[f] != id) continue;
            float dx = x - fx[f], dy = y - fy[f];
            fx[f] = x;
            fy[f] = y;
            if (roles[f] == ROLE_STICK) {
                stickTo(x, y);
            } else if (roles[f] == ROLE_CAMERA && cameraMode == FIXED) {
                rightStickTo(x, y, cx(RSTICK), cy(RSTICK));
            } else if (roles[f] == ROLE_CAMERA && cameraMode == SWIPE) {
                // a drag turns the view: each pixel adds to the stick's push, which native eases back, so the turn
                // follows the swipe's speed; at 300% sensitivity a twenty-fifth of the short side is a full push
                float full = side() * 0.12f / sensitivity;
                if (dx != 0 || dy != 0) nativeTouchSwipe(dx / full, -dy / full);
            } else if (roles[f] == ROLE_CAMERA) {
                // the right stick, its middle where the finger went down: held over as long as the finger stays, as
                // the command menu's choice needs; past its reach the middle follows the finger
                float reach = camReach();
                float sx = (x - ox[f]) / reach, sy = (y - oy[f]) / reach;
                float len = (float) Math.hypot(sx, sy);
                if (len > 1) {
                    sx /= len;
                    sy /= len;
                    ox[f] = x - sx * reach;
                    oy[f] = y - sy * reach;
                    camX = ox[f];
                    camY = oy[f];
                }
                rx = sx;
                ry = -sy;
            }
            // an arrow stays the one first touched, wherever the thumb slides: no direction changes by itself
            return;
        }
    }

    private void up(int id) {
        for (int f = 0; f < fingers; f++) {
            if (ids[f] != id) continue;
            int role = roles[f];
            if (role == ROLE_STICK) {
                lx = ly = 0;
            } else if (role == ROLE_CAMERA) {
                // a swipe's turn eases out in native, as the flick it was; a stick held lets go at once
                rx = ry = 0;
                camHeld = false;
            } else if (role >= ROLE_MACRO) {
                macros &= ~(1 << (role - ROLE_MACRO));
            } else if (role >= ROLE_ARROW) {
                buttons &= ~ARROW_BIT[role - ROLE_ARROW];
            } else if (role >= ROLE_ROUND) {
                press(role - ROLE_ROUND, false);
            } else if (role >= ROLE_FACE) {
                analog &= ~(1 << FACE_ANALOG[role - ROLE_FACE]);
            }
            fingers--;
            ids[f] = ids[fingers];
            roles[f] = roles[fingers];
            fx[f] = fx[fingers];
            fy[f] = fy[fingers];
            ox[f] = ox[fingers];
            oy[f] = oy[fingers];
            return;
        }
    }

    private void press(int round, boolean down) {
        if (ROUND_BIT[round] != 0) buttons = down ? buttons | ROUND_BIT[round] : buttons & ~ROUND_BIT[round];
        else {
            int bit = 1 << ROUND_ANALOG[round];
            analog = down ? analog | bit : analog & ~bit;
        }
    }

    private void stickTo(float x, float y) {
        float r = radius(STICK);
        float dx = (x - cx(STICK)) / r, dy = (y - cy(STICK)) / r;
        float len = (float) Math.hypot(dx, dy);
        if (len > 1) {
            dx /= len;
            dy /= len;
        }
        lx = dx;
        ly = -dy;  // screen y down, the stick's up
    }

    // the fixed right stick: its push from its middle, a full one at the sensitivity's reach
    private void rightStickTo(float x, float y, float cx, float cy) {
        float reach = camReach();
        float sx = (x - cx) / reach, sy = (y - cy) / reach;
        float len = (float) Math.hypot(sx, sy);
        if (len > 1) {
            sx /= len;
            sy /= len;
        }
        rx = sx;
        ry = -sy;
    }

    // a light tap for the finger, never a permission or a global override: the system setting decides
    private void tap() {
        try {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Throwable ignored) {
            // some ROMs throw from the haptic service; the press must still go through
        }
    }

    private void send() {
        nativeTouchPad(buttons, analog, lx, ly, rx, ry);
    }

    // the editor: a finger takes the control under it, moves it, and selects it for the size bar
    private boolean editTouch(MotionEvent e) {
        int i = e.getActionIndex();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                if (drag >= 0) break;
                float x = e.getX(i), y = e.getY(i);
                int u = hitUnit(x, y);
                if (u < 0) break;
                drag = u;
                dragId = e.getPointerId(i);
                grabX = x - cx(u);
                grabY = y - cy(u);
                if (selected != u) {
                    selected = u;
                    tap();
                    if (editor != null) editor.select(u, Math.round(scale[u] * 100));
                }
                invalidate();
                break;
            }
            case MotionEvent.ACTION_MOVE: {
                if (drag < 0) break;
                int p = e.findPointerIndex(dragId);
                if (p < 0) break;
                ux[drag] = Math.max(0, Math.min((e.getX(p) - grabX) / getWidth(), 1));
                uy[drag] = Math.max(0, Math.min((e.getY(p) - grabY) / getHeight(), 1));
                nativeControlSet(drag, ux[drag], uy[drag], scale[drag], false);
                invalidate();
                break;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                if (drag >= 0 && (e.getActionMasked() == MotionEvent.ACTION_CANCEL || e.getPointerId(i) == dragId)) {
                    nativeControlSet(drag, ux[drag], uy[drag], scale[drag], true);
                    drag = -1;
                }
                break;
            default:
                break;
        }
        return true;
    }
}
