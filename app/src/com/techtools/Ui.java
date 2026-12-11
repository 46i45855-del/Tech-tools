package com.techtools;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

/** Small helpers that keep every screen large, readable and easy for a screen reader. */
final class Ui {

    static final int INK = Color.parseColor("#251F21");
    static final int INK_SOFT = Color.parseColor("#585254");
    static final int PAPER = Color.parseColor("#FDFCFB");

    private Ui() { }

    static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    static LinearLayout column(Context context) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(PAPER);
        column.setPadding(dp(context, 20), dp(context, 20), dp(context, 20), dp(context, 32));
        return column;
    }

    static ScrollView scroll(Context context, View content) {
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    static TextView heading(Context context, String text, boolean major) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(INK);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, major ? 26 : 21);
        view.setPadding(0, dp(context, major ? 8 : 20), 0, dp(context, 8));
        if (Build.VERSION.SDK_INT >= 28) {
            view.setAccessibilityHeading(true);
        }
        return view;
    }

    static TextView body(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(INK);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        view.setPadding(0, dp(context, 6), 0, dp(context, 6));
        view.setLineSpacing(dp(context, 4), 1f);
        return view;
    }

    static TextView note(Context context, String text) {
        TextView view = body(context, text);
        view.setTextColor(INK_SOFT);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        return view;
    }

    /** A live region so TalkBack reads a changing status without the user hunting for it. */
    static TextView status(Context context) {
        TextView view = body(context, "");
        view.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        view.setTextColor(INK_SOFT);
        return view;
    }

    static Button button(Context context, String label) {
        Button view = new Button(context);
        view.setText(label);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        view.setAllCaps(false);
        view.setMinHeight(dp(context, 56));
        view.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));
        return view;
    }

    static Button primaryButton(Context context, String label) {
        Button view = button(context, label);
        view.setBackgroundColor(INK);
        view.setTextColor(Color.WHITE);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    static Button rowButton(Context context, String label) {
        Button view = button(context, label);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        return view;
    }

    static EditText edit(Context context, String hint, int lines) {
        EditText view = new EditText(context);
        view.setHint(hint);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        view.setMinLines(lines);
        view.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        view.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));
        return view;
    }

    static EditText singleLine(Context context, String hint) {
        EditText view = edit(context, hint, 1);
        view.setSingleLine(true);
        view.setMinLines(1);
        return view;
    }

    static Spinner spinner(Context context) {
        Spinner view = new Spinner(context);
        view.setMinimumHeight(dp(context, 56));
        view.setPadding(0, dp(context, 8), 0, dp(context, 8));
        return view;
    }

    static void gap(Context context, LinearLayout parent, int height) {
        View space = new View(context);
        space.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, height)));
        parent.addView(space);
    }

    static void add(LinearLayout parent, View child) {
        parent.addView(child, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}
