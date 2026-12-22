package com.datfooldive.defjam;

import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

// The settings panel, drawn by Android rather than by the game: the activity's own dialog over the running picture,
// in the port's own dark look ("Block Night", see Theme) and in PT-BR. The values live in
// native/settings_bridge.cpp, which this reads once when it opens and writes back one at a time; a slider only
// writes the file when it is let go, not on every step of a drag.
class SettingsDialog extends Dialog {

    // the numbers native/settings_bridge.cpp reads and writes, in its order
    static final int RESOLUTION = 0, ANTI_ALIAS = 1, ANISO = 2, VSYNC = 3, FRAME_SKIP = 4, ASPECT = 5, FPS = 6,
            HDR = 7, HDR_AVAILABLE = 8, OPACITY = 9, OUT_W = 10, OUT_H = 11, CAMERA = 12, CAMERA_MODE = 13,
            FRAME_RATE = 14, DISABLE_VENUE_FILTER = 15, SCREEN_FILTER = 16, BRIGHTNESS = 17, COUNT = 18;

    // the panel's look lives in Theme, shared with the layout editor
    private static final int BG = Theme.BG, BORDER = Theme.BORDER, TITLE = Theme.TITLE, TEXT = Theme.TEXT,
            DIM = Theme.DIM, FRAME = Theme.FRAME, BUTTON = Theme.BUTTON, BUTTON_ON = Theme.BUTTON_ON,
            GRAB = Theme.GRAB, GRAB_ON = Theme.GRAB_ON;

    // the visible texts are PT-BR; the order and the stored indices are native/settings_bridge.cpp's
    private static final String[] kAntiAlias = {"DESLIGADO", "SMAA", "MSAA 2X", "MSAA 4X"};
    private static final String[] kAniso = {"PADRÃO DO JOGO", "2X", "4X", "8X", "16X"};
    private static final int[] kAnisoValues = {0, 2, 4, 8, 16};
    private static final String[] kAspect = {"ORIGINAL", "TELA CHEIA"};
    private static final String[] kCameraMode = {"FLUTUANTE", "FIXO", "DESLIZAR"};
    private static final String[] kFrameRate = {"AUTO", "30 FPS"};
    private static final String[] kScreenFilter = {"DESLIGADO", "NÍTIDO", "VÍVIDO", "SCANLINES", "CRT", "HDR"};

    private final DefJamActivity activity;  // the dialog's own context is a wrapper around it, not it
    private final int[] v = new int[COUNT];
    private final Theme.Slider[] bars = new Theme.Slider[COUNT];
    private boolean loading;  // a reload filling the widgets is not a change to write back

    private final TextView[] tabs = new TextView[5];
    private final LinearLayout[] pages = new LinearLayout[5];
    private ScrollView scroll;

    private TextView antiAliasText, anisoText, aspectText, cameraModeText, frameRateText, screenFilterText;
    private Theme.Toggle vsync, frameSkip, fps, hdr, disableVenueFilter;

    SettingsDialog(DefJamActivity activity) {
        super(activity);
        this.activity = activity;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);

        // never taller than most of the screen: past that the pages scroll between the tabs and the footer
        LinearLayout frame = new LinearLayout(activity) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                int most = (int) (getResources().getDisplayMetrics().heightPixels * 0.9f);
                if (MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED || MeasureSpec.getSize(heightSpec) > most)
                    heightSpec = MeasureSpec.makeMeasureSpec(most, MeasureSpec.AT_MOST);
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setBackground(box(BG, true));
        frame.setPadding(dp(1), dp(1), dp(1), dp(1));

        // the header band: obsidian glass, a gold gauge mark beside the title
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(Theme.boxTop(TITLE, 7f));
        header.setPadding(dp(12), dp(10), dp(12), dp(10));
        View mark = new View(activity);
        mark.setBackground(Theme.box(Theme.GOLD, false, 2f));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(dp(4), dp(20));
        mlp.rightMargin = dp(10);
        header.addView(mark, mlp);
        TextView title = text("Ajustes — Def Jam 2 PT-BR", 16, TEXT);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setLetterSpacing(0.01f);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        frame.addView(header);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(8), dp(12), dp(10));
        frame.addView(root);

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(0, dp(8), 0, dp(6));
        String[] names = {"GRÁFICOS", "DESEMPENHO", "TELA", "CONTROLES", "EXTRAS"};
        for (int i = 0; i < names.length; i++) {
            final int at = i;
            tabs[i] = chip(names[i], 12);
            tabs[i].setSingleLine(true);
            tabs[i].setAutoSizeTextTypeUniformWithConfiguration(8, 12, 1, TypedValue.COMPLEX_UNIT_SP);
            tabs[i].setOnClickListener(x -> select(at));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(34), 1f);
            lp.setMargins(i == 0 ? 0 : dp(4), 0, 0, 0);
            bar.addView(tabs[i], lp);
        }
        root.addView(bar);
        root.addView(line());

        for (int i = 0; i < pages.length; i++) {
            pages[i] = new LinearLayout(activity);
            pages[i].setOrientation(LinearLayout.VERTICAL);
            pages[i].setVisibility(View.GONE);
        }
        graphics(pages[0]);
        performance(pages[1]);
        display(pages[2]);
        controls(pages[3]);
        cheats(pages[4]);

        LinearLayout holder = new LinearLayout(activity);
        holder.setOrientation(LinearLayout.VERTICAL);
        for (LinearLayout p : pages) holder.addView(p);
        scroll = new ScrollView(activity);
        scroll.addView(holder);
        // the weight lets the page shrink to what the footer leaves it, rather than push the footer off
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        root.addView(line());
        root.addView(footer());

        setContentView(frame);
        select(0);
        reload();
    }

    // the panel a share of the screen wide, as tall as its rows ask for
    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window == null) return;
        window.setBackgroundDrawable(new ColorDrawable(0));
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.dimAmount = 0.65f;
        lp.gravity = Gravity.CENTER;
        int screenW = getContext().getResources().getDisplayMetrics().widthPixels;
        lp.width = Math.min((int) (screenW * 0.66f), dp(680));
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        window.setAttributes(lp);
    }

    // ---------------------------------------------------------------- the rows

    private void graphics(LinearLayout box) {
        slider(box, "RESOLUÇÃO", RESOLUTION, 20, 200, 5);
        antiAliasText = stepper(box, "ANTI-ALIASING", kAntiAlias, ANTI_ALIAS);
        anisoText = stepper(box, "FILTRO ANISOTRÓPICO", kAniso, ANISO);
        screenFilterText = stepper(box, "FILTRO DE TELA", kScreenFilter, SCREEN_FILTER);
        disableVenueFilter = toggle(box, "DESATIVAR FILTRO DE ARENA", DISABLE_VENUE_FILTER);
    }

    private void performance(LinearLayout box) {
        frameRateText = stepper(box, "TAXA DE QUADROS", kFrameRate, FRAME_RATE);
        vsync = toggle(box, "VSYNC (SEM RASGAR)", VSYNC);
        frameSkip = toggle(box, "PULAR QUADROS", FRAME_SKIP);
    }

    private void display(LinearLayout box) {
        slider(box, "BRILHO", BRIGHTNESS, 50, 200, 5);
        aspectText = stepper(box, "PROPORÇÃO DA TELA", kAspect, ASPECT);
        fps = toggle(box, "CONTADOR DE FPS", FPS);
        hdr = toggle(box, "SAÍDA HDR", HDR);
    }

    private void controls(LinearLayout box) {
        slider(box, "OPACIDADE DOS BOTÕES", OPACITY, 20, 100, 1);
        cameraModeText = stepper(box, "STICK DIREITO", kCameraMode, CAMERA_MODE);
        slider(box, "SENSIBILIDADE DA CÂMERA", CAMERA, 50, 300, 5);

        TextView edit = chip("MOVER CONTROLES", 13);
        edit.setPadding(0, dp(9), 0, dp(9));
        edit.setOnClickListener(x -> {
            activity.beginLayoutEdit();
            dismiss();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        box.addView(edit, lp);
    }

    // the game has no codes for these: they are kept up by the port (src/common/cheats.cpp), and saved with the settings
    private void cheats(LinearLayout box) {
        String[] names = {"DESBLOQUEAR TUDO", "DESBLOQUEAR ITENS", "PONTOS DE DESENVOLVIMENTO INFINITOS",
                "DINHEIRO INFINITO", "DEFESA PERFEITA"};
        boolean[] on = DefJamActivity.nativeCheats();
        for (int i = 0; i < names.length; i++) {
            final int at = i;
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(6), 0, dp(6));
            row.addView(text(names[i], 13, TEXT), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Theme.Toggle sw = new Theme.Toggle(getContext());
            sw.setOnClickListener(x -> {
                boolean next = !sw.isOn();
                paint(sw, next);
                DefJamActivity.nativeCheatSet(at, next);
            });
            paint(sw, at < on.length && on[at]);
            row.setOnClickListener(x -> sw.performClick());
            row.addView(sw, new LinearLayout.LayoutParams(dp(44), dp(24)));
            box.addView(row);
        }
    }

    // a row whose value is dragged: the label, and a rounded slider with the value inside it
    private void slider(LinearLayout box, String label, int key, int min, int max, int step) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(5), 0, dp(5));
        row.addView(text(label, 13, TEXT), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Theme.Slider bar = new Theme.Slider(getContext(), (max - min) / step);
        bar.listener = new Theme.Slider.Listener() {
            @Override
            public void changed(int progress) {
                if (loading) return;
                DefJamActivity.nativeSettingsSet(key, min + progress * step, false);
                activity.settingsChanged();
                show(key, min, step);
            }

            @Override
            public void released(int progress) {
                DefJamActivity.nativeSettingsSet(key, min + progress * step, true);
                activity.settingsChanged();
            }
        };
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(32), 1.1f);
        blp.leftMargin = dp(6);
        row.addView(bar, blp);
        box.addView(row);
        bars[key] = bar;
    }

    // a slider's value inside it: the percentage, and for the resolution the pixels it makes
    private void show(int key, int min, int step) {
        int value = min + bars[key].progress * step;
        if (key == RESOLUTION)
            bars[key].setText(String.format(Locale.US, "%d%% (%dx%d)", value, v[OUT_W] * value / 100,
                    v[OUT_H] * value / 100));
        else bars[key].setText(String.format(Locale.US, "%d%%", value));
    }

    private TextView stepper(LinearLayout box, String label, String[] names, int key) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(5), 0, dp(5));
        row.addView(text(label, 13, TEXT), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // a rounded value field, the arrows as buttons beside it
        LinearLayout control = new LinearLayout(getContext());
        control.setOrientation(LinearLayout.HORIZONTAL);
        TextView value = text(names[0], 13, TEXT);
        Theme.medium(value);
        value.setGravity(Gravity.CENTER);
        value.setSingleLine(true);
        value.setAutoSizeTextTypeUniformWithConfiguration(9, 13, 1, TypedValue.COMPLEX_UNIT_SP);
        value.setBackground(box(FRAME, true));
        value.setPadding(dp(4), 0, dp(4), 0);

        TextView down = chip("‹", 18);
        down.setTextColor(GRAB_ON);
        TextView up = chip("›", 18);
        up.setTextColor(GRAB_ON);
        down.setOnClickListener(x -> step(key, -1, names.length, value, names));
        up.setOnClickListener(x -> step(key, 1, names.length, value, names));
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(dp(30), ViewGroup.LayoutParams.MATCH_PARENT);
        gap.setMargins(dp(4), 0, 0, 0);
        control.addView(value, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        control.addView(down, gap);
        control.addView(up, new LinearLayout.LayoutParams(gap));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(32), 1.1f);
        clp.leftMargin = dp(6);
        row.addView(control, clp);
        box.addView(row);
        return value;
    }

    private void step(int key, int delta, int count, TextView value, String[] names) {
        int i = (index(key, count) + delta) % count;
        if (i < 0) i += count;
        int written = key == ANISO ? kAnisoValues[i] : i;
        v[key] = written;
        DefJamActivity.nativeSettingsSet(key, written, true);
        activity.settingsChanged();
        value.setText(names[i]);
    }

    // the index the setting's value sits at in its table
    private int index(int key, int count) {
        if (key == ANISO) {
            for (int i = 0; i < kAnisoValues.length; i++)
                if (kAnisoValues[i] == v[ANISO]) return i;
            return 0;
        }
        return Math.max(0, Math.min(v[key], count - 1));
    }

    // A switch of this panel's own, as Android draws one: android.widget.Switch and CheckBox draw nothing at all
    // under the game's bare theme (Theme.NoTitleBar.Fullscreen has no style for them, so they come out empty)
    private Theme.Toggle toggle(LinearLayout box, String label, int key) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(5), 0, dp(5));
        row.addView(text(label, 13, TEXT), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Theme.Toggle sw = new Theme.Toggle(getContext());
        sw.setOnClickListener(x -> {
            if (loading || !sw.isEnabled()) return;
            boolean on = !sw.isOn();
            paint(sw, on);
            DefJamActivity.nativeSettingsSet(key, on ? 1 : 0, true);
            activity.settingsChanged();
        });
        paint(sw, false);
        row.setOnClickListener(x -> {
            if (sw.isEnabled()) sw.performClick();
        });
        row.addView(sw, new LinearLayout.LayoutParams(dp(44), dp(24)));
        box.addView(row);
        return sw;
    }

    // the switch as it reads for a state, whether that came from a tap or from the file
    private void paint(Theme.Toggle sw, boolean on) {
        sw.setOn(on);
    }

    // ---------------------------------------------------------------- the panel

    private void select(int at) {
        for (int i = 0; i < pages.length; i++) {
            pages[i].setVisibility(i == at ? View.VISIBLE : View.GONE);
            tabs[i].setBackground(box(i == at ? BUTTON_ON : BUTTON, i != at));
        }
        scroll.scrollTo(0, 0);
    }

    private LinearLayout footer() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, 0);
        row.addView(text("As mudanças são salvas na hora", 11, DIM),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView back = chip("VOLTAR", 13);
        back.setSingleLine(true);
        back.setAutoSizeTextTypeUniformWithConfiguration(9, 13, 1, TypedValue.COMPLEX_UNIT_SP);
        back.setOnClickListener(x -> dismiss());
        TextView defaults = chip("PADRÕES", 13);
        defaults.setSingleLine(true);
        defaults.setAutoSizeTextTypeUniformWithConfiguration(9, 13, 1, TypedValue.COMPLEX_UNIT_SP);
        defaults.setOnClickListener(x -> {
            DefJamActivity.nativeSettingsDefaults();
            activity.settingsChanged();
            reload();
        });
        LinearLayout.LayoutParams one = new LinearLayout.LayoutParams(dp(94), dp(34));
        one.setMargins(dp(6), 0, 0, 0);
        LinearLayout.LayoutParams two = new LinearLayout.LayoutParams(dp(94), dp(34));
        two.setMargins(dp(6), 0, 0, 0);
        row.addView(back, one);
        row.addView(defaults, two);
        return row;
    }

    // the values as the file has them now, into the widgets
    private void reload() {
        System.arraycopy(DefJamActivity.nativeSettings(), 0, v, 0, COUNT);
        loading = true;
        bars[RESOLUTION].setProgress((v[RESOLUTION] - 20) / 5);
        show(RESOLUTION, 20, 5);
        bars[BRIGHTNESS].setProgress((v[BRIGHTNESS] - 50) / 5);
        show(BRIGHTNESS, 50, 5);
        antiAliasText.setText(kAntiAlias[Math.min(v[ANTI_ALIAS], 3)]);
        anisoText.setText(kAniso[index(ANISO, kAniso.length)]);
        screenFilterText.setText(kScreenFilter[Math.min(v[SCREEN_FILTER], kScreenFilter.length - 1)]);
        paint(disableVenueFilter, v[DISABLE_VENUE_FILTER] != 0);
        paint(vsync, v[VSYNC] != 0);
        paint(frameSkip, v[FRAME_SKIP] != 0);
        frameRateText.setText(kFrameRate[Math.min(v[FRAME_RATE], 1)]);
        aspectText.setText(kAspect[Math.min(v[ASPECT], kAspect.length - 1)]);
        paint(fps, v[FPS] != 0);
        paint(hdr, v[HDR] != 0);
        hdr.setEnabled(v[HDR_AVAILABLE] != 0);
        hdr.setAlpha(v[HDR_AVAILABLE] != 0 ? 1f : 0.4f);
        bars[OPACITY].setProgress(v[OPACITY] - 20);
        show(OPACITY, 20, 1);
        bars[CAMERA].setProgress((v[CAMERA] - 50) / 5);
        show(CAMERA, 50, 5);
        cameraModeText.setText(kCameraMode[Math.min(v[CAMERA_MODE], 2)]);
        loading = false;
    }

    // ---------------------------------------------------------------- the pieces

    private TextView text(String s, float sp, int color) {
        return Theme.text(getContext(), s, sp, color);
    }

    // a rounded button of the panel
    private TextView chip(String s, float sp) {
        return Theme.chip(getContext(), s, sp);
    }

    // rounded, filled, a hairline border when asked
    private static GradientDrawable box(int color, boolean border) {
        return Theme.box(color, border);
    }

    // a separator hairline
    private View line() {
        return Theme.line(getContext());
    }

    private int dp(float value) {
        return Theme.dp(getContext(), value);
    }
}
