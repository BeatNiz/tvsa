package com.batvss.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

/** Shared presentation for the two JDF themes. Stored choices 0–2 are the original themes. */
final class JdfUi {
    static final int LIGHT = 3, DARK = 4;

    static int mode(Context context) {
        int mode = State.prefs(context).getInt("appearance", LIGHT);
        return mode >= 0 && mode <= DARK ? mode : LIGHT;
    }

    static Context configured(Context base) {
        int mode = mode(base);
        if (mode < LIGHT) return base;
        Configuration config = new Configuration();
        int night = mode == DARK ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        config.uiMode = night;
        return base.createConfigurationContext(config);
    }

    private final Context context;
    JdfUi(Context context) { this.context = context; }
    int dp(int value) { return Math.round(value * context.getResources().getDisplayMetrics().density); }
    int color(int res) { return context.getColor(res); }

    GradientDrawable shape(int fill, int border, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill == 0 ? Color.TRANSPARENT : color(fill));
        g.setCornerRadius(dp(radius));
        if (border != 0) g.setStroke(1, color(border));
        return g;
    }

    void label(TextView view) {
        view.setTypeface(context.getResources().getFont(R.font.inter_semibold));
        view.setTextSize(13);
        view.setTextColor(color(R.color.muted));
        view.setLetterSpacing(0);
    }

    void title(TextView view, int size) {
        view.setTypeface(context.getResources().getFont(R.font.source_serif_4));
        view.setFontVariationSettings("'wght' 500");
        view.setTextSize(size);
        view.setLetterSpacing(0);
        view.setTextColor(color(R.color.ink));
    }

    void body(TextView view) {
        view.setTypeface(context.getResources().getFont(R.font.inter_regular));
        view.setTextSize(14);
        view.setLineSpacing(0, 1.15f);
        view.setTextColor(color(R.color.text_2));
    }

    void log(TextView view) {
        view.setTypeface(Typeface.MONOSPACE);
        view.setTextSize(13);
        view.setTextColor(color(R.color.log_text));
        view.setBackground(shape(R.color.log_background, 0, 8));
        view.setPadding(dp(12), dp(12), dp(12), dp(12));
    }

    void input(EditText field) {
        StateListDrawable states = new StateListDrawable();
        GradientDrawable focus = shape(R.color.paper, 0, 8);
        focus.setStroke(2, color(R.color.navy));
        states.addState(new int[]{android.R.attr.state_focused}, focus);
        states.addState(new int[]{}, shape(R.color.paper, R.color.input_border, 8));
        field.setBackground(states);
        field.setTextColor(color(R.color.ink));
        field.setHintTextColor(color(R.color.muted));
        field.setTextSize(14);
        field.setPadding(dp(12), dp(8), dp(12), dp(8));
        field.setMinHeight(dp(48));
    }

    Drawable ripple(int fill, int border, int foreground) {
        int highlight = Color.argb(30, Color.red(color(foreground)), Color.green(color(foreground)), Color.blue(color(foreground)));
        return new RippleDrawable(ColorStateList.valueOf(highlight), shape(fill, border, 100), shape(R.color.ink, 0, 100));
    }

    void button(Button b, boolean primary, boolean destructive) {
        int foreground = destructive ? R.color.coral : primary ? R.color.on_primary : R.color.ink;
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        b.setElevation(0);
        b.setLetterSpacing(0);
        b.setTextSize(14);
        b.setTypeface(context.getResources().getFont(R.font.inter_medium));
        b.setTextColor(color(foreground));
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(dp(48));
        b.setMinimumHeight(dp(48));
        b.setBackground(new InsetDrawable(ripple(primary ? R.color.primary : 0,
                primary ? 0 : foreground, foreground), 0, dp(4), 0, dp(4)));
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
    }

    ImageButton icon(int resource, String action, View.OnClickListener click) {
        ImageButton b = new ImageButton(context);
        b.setImageResource(resource);
        b.setImageTintList(ColorStateList.valueOf(color(R.color.ink)));
        b.setContentDescription(action);
        b.setTooltipText(action);
        b.setPadding(dp(12), dp(12), dp(12), dp(12));
        b.setBackground(new InsetDrawable(ripple(R.color.paper, R.color.hairline, R.color.ink), dp(4)));
        b.setOnClickListener(click);
        return b;
    }

    void chip(TextView view, int foreground, int fill) {
        if (Integer.valueOf(fill).equals(view.getTag())) return;
        view.setTag(fill);
        label(view);
        view.setTextColor(color(foreground));
        view.setBackground(shape(fill, 0, 100));
        view.setPadding(dp(12), dp(4), dp(12), dp(4));
    }

    class Dialog extends AlertDialog.Builder {
        private boolean terminal;
        Dialog() { super(context, R.style.JdfDialog); }

        @Override public Dialog setTitle(CharSequence text) {
            TextView heading = new TextView(getContext());
            title(heading, 24);
            heading.setText(text);
            heading.setPadding(dp(20), dp(16), dp(20), dp(8));
            setCustomTitle(heading);
            return this;
        }

        Dialog asLog() { terminal = true; return this; }

        @Override public AlertDialog show() {
            AlertDialog d = super.show();
            TextView message = d.findViewById(android.R.id.message);
            if (message != null) {
                if (terminal) {
                    log(message);
                    android.text.SpannableString lines = new android.text.SpannableString(message.getText());
                    java.util.regex.Matcher time = java.util.regex.Pattern.compile(
                            "(?m)^[0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}").matcher(lines);
                    while (time.find()) lines.setSpan(new android.text.style.ForegroundColorSpan(color(R.color.log_time)),
                            time.start(), time.end(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    message.setText(lines);
                }
                else body(message);
            }
            ListView list = d.getListView();
            if (list != null) {
                // Framework list rows may use their own TextAppearance, ignoring textColorPrimary.
                list.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                    @Override public void onChildViewAdded(View parent, View child) {
                        if (child instanceof TextView) body((TextView)child);
                    }
                    @Override public void onChildViewRemoved(View parent, View child) {}
                });
            }
            int width = 0;
            LinearLayout row = null;
            for (int id : new int[]{AlertDialog.BUTTON_NEUTRAL, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_POSITIVE}) {
                Button b = d.getButton(id);
                if (b == null || b.getVisibility() != View.VISIBLE) continue;
                boolean confirm = id == AlertDialog.BUTTON_POSITIVE;
                boolean clear = confirm && "Clear".contentEquals(b.getText());
                button(b, confirm && !clear, clear);
                if (!confirm) b.setBackground(ripple(0, 0, R.color.ink));
                b.setSingleLine(false);
                b.setMaxLines(Integer.MAX_VALUE);
                b.setEllipsize(null);
                b.measure(0, 0);
                width += b.getMeasuredWidth();
                if (b.getParent() instanceof LinearLayout) row = (LinearLayout)b.getParent();
            }
            int dialogWidth = Math.min(dp(520), context.getResources().getDisplayMetrics().widthPixels - dp(32));
            if (d.getWindow() != null) d.getWindow().setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (row != null && width > dialogWidth - dp(32)) {
                row.setOrientation(LinearLayout.VERTICAL);
                row.setGravity(Gravity.END);
                for (int i = 0; i < row.getChildCount(); i++) {
                    View child = row.getChildAt(i);
                    if (child instanceof Button) child.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    else child.setVisibility(View.GONE);
                }
            }
            return d;
        }
    }
}
