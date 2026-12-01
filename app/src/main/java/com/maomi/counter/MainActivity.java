package com.maomi.counter;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "maomi_daily_counter";
    private static final String KEY_TOTAL = "all_time_total";
    private static final String LEGACY_DATE = "date";
    private static final String LEGACY_COUNT = "count";
    private SharedPreferences prefs;
    private TextView countView, dateView, totalView, weekView;
    private int count;
    private final SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat weekFormat = new SimpleDateFormat("M月d日 E", Locale.CHINA);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String todayKey = keyForDate(new Date());
        if (!prefs.contains(todayKey) && dayFormat.format(new Date()).equals(prefs.getString(LEGACY_DATE, ""))) {
            int previousCount = prefs.getInt(LEGACY_COUNT, 0);
            prefs.edit().putInt(todayKey, previousCount)
                    .putInt(KEY_TOTAL, Math.max(prefs.getInt(KEY_TOTAL, 0), previousCount)).apply();
        }
        count = prefs.getInt(todayKey, 0);
        buildScreen();
        refreshScreen();
    }

    private String keyForDate(Date date) {
        return "day_" + dayFormat.format(date);
    }

    private Date dateOffset(int offset) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, offset);
        return calendar.getTime();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView makeText(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width < 0 ? width : dp(width),
                height < 0 ? height : dp(height));
    }

    private void addDivider(LinearLayout parent) {
        TextView line = new TextView(this);
        line.setBackgroundColor(Color.rgb(235, 239, 245));
        parent.addView(line, lp(-1, 1));
    }

    private void buildScreen() {
        int ink = Color.rgb(38, 45, 56);
        int muted = Color.rgb(117, 127, 140);
        int blue = Color.rgb(74, 112, 190);
        int background = Color.rgb(244, 247, 252);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(22), dp(24), dp(22), dp(24));
        root.setBackgroundColor(background);
        scroll.addView(root);

        root.addView(makeText("🐱 猫咪", 29, ink, true), lp(-1, 52));
        dateView = makeText("", 14, muted, false);
        root.addView(dateView, lp(-1, 30));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams cardLp = lp(-1, 218);
        cardLp.topMargin = dp(18);
        root.addView(card, cardLp);

        card.addView(makeText("今日已完成", 16, muted, false), lp(-1, 30));
        countView = makeText("0", 66, blue, true);
        card.addView(countView, lp(-1, 100));
        card.addView(makeText("道题", 15, muted, false), lp(-1, 26));

        totalView = makeText("累计完成 0 道题", 16, ink, true);
        LinearLayout.LayoutParams totalLp = lp(-1, 54);
        totalLp.topMargin = dp(12);
        root.addView(totalView, totalLp);

        Button add = new Button(this);
        add.setText("＋  做完一道题");
        add.setTextSize(18);
        LinearLayout.LayoutParams addLp = lp(-1, 58);
        addLp.topMargin = dp(12);
        root.addView(add, addLp);
        add.setOnClickListener(v -> {
            count++;
            prefs.edit().putInt(keyForDate(new Date()), count)
                    .putInt(KEY_TOTAL, prefs.getInt(KEY_TOTAL, 0) + 1).apply();
            refreshScreen();
        });

        Button subtract = new Button(this);
        subtract.setText("－  撤销一道");
        LinearLayout.LayoutParams subLp = lp(-1, 50);
        subLp.topMargin = dp(8);
        root.addView(subtract, subLp);
        subtract.setOnClickListener(v -> {
            if (count > 0) {
                count--;
                prefs.edit().putInt(keyForDate(new Date()), count)
                        .putInt(KEY_TOTAL, Math.max(0, prefs.getInt(KEY_TOTAL, 0) - 1)).apply();
                refreshScreen();
            }
        });

        Button reset = new Button(this);
        reset.setText("重置今天的记录");
        LinearLayout.LayoutParams resetLp = lp(-1, 46);
        resetLp.topMargin = dp(6);
        root.addView(reset, resetLp);
        reset.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
                .setTitle("重置今天的记录？")
                .setMessage("今天已完成的 " + count + " 道题将从累计总数中扣除。")
                .setNegativeButton("取消", null)
                .setPositiveButton("确认重置", (dialog, which) -> {
                    int total = Math.max(0, prefs.getInt(KEY_TOTAL, 0) - count);
                    count = 0;
                    prefs.edit().putInt(keyForDate(new Date()), 0).putInt(KEY_TOTAL, total).apply();
                    refreshScreen();
                }).show());

        LinearLayout historyCard = new LinearLayout(this);
        historyCard.setOrientation(LinearLayout.VERTICAL);
        historyCard.setBackgroundColor(Color.WHITE);
        historyCard.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams historyLp = lp(-1, -2);
        historyLp.topMargin = dp(18);
        root.addView(historyCard, historyLp);
        historyCard.addView(makeText("最近 7 天", 17, ink, true), lp(-1, 38));
        weekView = makeText("", 14, muted, false);
        weekView.setGravity(Gravity.CENTER_VERTICAL);
        weekView.setPadding(dp(8), dp(4), dp(8), dp(4));
        historyCard.addView(weekView, lp(-1, -2));

        TextView tip = makeText("数据仅保存在本机 · 每天自动分开记录", 12, muted, false);
        LinearLayout.LayoutParams tipLp = lp(-1, 48);
        tipLp.topMargin = dp(10);
        root.addView(tip, tipLp);
        setContentView(scroll);
    }

    private void refreshScreen() {
        Date today = new Date();
        count = prefs.getInt(keyForDate(today), 0);
        countView.setText(String.valueOf(count));
        dateView.setText("今天 · " + dayFormat.format(today));
        totalView.setText("累计完成 " + prefs.getInt(KEY_TOTAL, 0) + " 道题");

        StringBuilder history = new StringBuilder();
        int weekTotal = 0;
        for (int i = -6; i <= 0; i++) {
            Date date = dateOffset(i);
            int value = prefs.getInt(keyForDate(date), 0);
            weekTotal += value;
            history.append(weekFormat.format(date)).append("     ")
                    .append(value).append(" 道题");
            if (i < 0) history.append("\n");
        }
        weekView.setText(history.toString() + "\n\n近 7 天合计：" + weekTotal + " 道");
    }
}
