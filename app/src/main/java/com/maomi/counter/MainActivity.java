package com.maomi.counter;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "maomi_daily_counter";
    private static final String KEY_DATE = "date";
    private static final String KEY_COUNT = "count";
    private SharedPreferences prefs;
    private TextView countView;
    private TextView dateView;
    private int count;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        loadTodayCount();
        buildScreen();
        refreshCount();
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private void loadTodayCount() {
        if (!today().equals(prefs.getString(KEY_DATE, ""))) {
            count = 0;
            prefs.edit().putString(KEY_DATE, today()).putInt(KEY_COUNT, 0).apply();
        } else {
            count = prefs.getInt(KEY_COUNT, 0);
        }
    }

    private void saveCount() {
        prefs.edit().putString(KEY_DATE, today()).putInt(KEY_COUNT, count).apply();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView makeText(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width < 0 ? width : dp(width),
                height < 0 ? height : dp(height));
    }

    private void buildScreen() {
        int ink = Color.rgb(38, 45, 56);
        int muted = Color.rgb(117, 127, 140);
        int blue = Color.rgb(74, 112, 190);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(34), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(244, 247, 252));

        TextView title = makeText("🐱 猫咪", 28, ink);
        title.setTypeface(null, 1);
        root.addView(title, lp(-1, 54));

        dateView = makeText("", 14, muted);
        root.addView(dateView, lp(-1, 34));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(18), dp(24), dp(18), dp(24));
        LinearLayout.LayoutParams cardLp = lp(-1, 250);
        cardLp.topMargin = dp(36);
        root.addView(card, cardLp);

        card.addView(makeText("今日已完成", 17, muted), lp(-1, 34));
        countView = makeText("0", 68, blue);
        countView.setTypeface(null, 1);
        card.addView(countView, lp(-1, 110));
        card.addView(makeText("道题", 16, muted), lp(-1, 30));

        Button add = new Button(this);
        add.setText("＋  做完一道题");
        add.setTextSize(18);
        LinearLayout.LayoutParams addLp = lp(-1, 58);
        addLp.topMargin = dp(30);
        root.addView(add, addLp);
        add.setOnClickListener(v -> {
            count++;
            saveCount();
            refreshCount();
        });

        Button subtract = new Button(this);
        subtract.setText("－  撤销一道");
        LinearLayout.LayoutParams subLp = lp(-1, 52);
        subLp.topMargin = dp(12);
        root.addView(subtract, subLp);
        subtract.setOnClickListener(v -> {
            if (count > 0) {
                count--;
                saveCount();
                refreshCount();
            }
        });

        Button reset = new Button(this);
        reset.setText("重置今天的记录");
        LinearLayout.LayoutParams resetLp = lp(-1, 48);
        resetLp.topMargin = dp(8);
        root.addView(reset, resetLp);
        reset.setOnClickListener(v -> {
            count = 0;
            saveCount();
            refreshCount();
        });

        TextView tip = makeText("每天自动开启新的计数 · 记录保存在本机", 12, muted);
        LinearLayout.LayoutParams tipLp = lp(-1, 54);
        tipLp.topMargin = dp(18);
        root.addView(tip, tipLp);
        setContentView(root);
    }

    private void refreshCount() {
        countView.setText(String.valueOf(count));
        dateView.setText("今天 · " + today());
    }
}
