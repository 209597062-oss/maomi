package com.maomi.counter;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "maomi_daily_counter";
    private static final String TOTAL = "all_time_total";
    private static final String GOAL = "daily_goal";
    private SharedPreferences prefs;
    private TextView countView, dateView, totalView, weekView, goalView, streakView;
    private int count;
    private final SimpleDateFormat day = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat label = new SimpleDateFormat("M月d日 E", Locale.CHINA);

    private String dayKey(Date d) { return "day_" + day.format(d); }
    private String goalKey(Date d) { return "goal_" + day.format(d); }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }
    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(color); t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Date today = new Date();
        String oldDate = prefs.getString("date", "");
        if (!prefs.contains(dayKey(today)) && day.format(today).equals(oldDate)) {
            int oldCount = prefs.getInt("count", 0);
            prefs.edit().putInt(dayKey(today), oldCount)
                    .putInt(TOTAL, Math.max(prefs.getInt(TOTAL, 0), oldCount)).apply();
        }
        if (!prefs.contains(GOAL)) prefs.edit().putInt(GOAL, 100).apply();
        if (!prefs.contains(goalKey(today)))
            prefs.edit().putInt(goalKey(today), prefs.getInt(GOAL, 100)).apply();
        count = prefs.getInt(dayKey(today), 0);
        buildScreen();
        refresh();
    }

    private void buildScreen() {
        int ink = Color.rgb(38,45,56), muted = Color.rgb(117,127,140);
        int blue = Color.rgb(74,112,190);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1);
        root.setGravity(Gravity.CENTER_HORIZONTAL); root.setPadding(dp(22),dp(18),dp(22),dp(22));
        root.setBackgroundColor(Color.rgb(244,247,252)); scroll.addView(root);
        root.addView(text("🐱 猫咪",29,ink,true),lp(-1,48));
        dateView = text("",14,muted,false); root.addView(dateView,lp(-1,28));

        LinearLayout card = new LinearLayout(this); card.setOrientation(1);
        card.setGravity(Gravity.CENTER); card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(14),dp(10),dp(14),dp(10));
        LinearLayout.LayoutParams cp=lp(-1,196); cp.topMargin=dp(12); root.addView(card,cp);
        card.addView(text("今日已完成",16,muted,false),lp(-1,25));
        countView=text("0",60,blue,true); card.addView(countView,lp(-1,80));
        card.addView(text("道题",15,muted,false),lp(-1,22));
        goalView=text("",15,ink,true); card.addView(goalView,lp(-1,36));

        Button goalButton=new Button(this); goalButton.setText("设置每日目标");
        LinearLayout.LayoutParams gp=lp(-1,46); gp.topMargin=dp(8); root.addView(goalButton,gp);
        goalButton.setOnClickListener(v->showGoalDialog());
        streakView=text("",16,blue,true); root.addView(streakView,lp(-1,40));
        totalView=text("",16,ink,true); root.addView(totalView,lp(-1,38));

        Button add=new Button(this); add.setText("＋  做完一道题"); add.setTextSize(18);
        LinearLayout.LayoutParams ap=lp(-1,54); ap.topMargin=dp(5); root.addView(add,ap);
        add.setOnClickListener(v->{count++; prefs.edit().putInt(dayKey(new Date()),count)
                .putInt(TOTAL,prefs.getInt(TOTAL,0)+1).apply(); refresh();});
        Button undo=new Button(this); undo.setText("－  撤销一道");
        root.addView(undo,lp(-1,44));
        undo.setOnClickListener(v->{if(count>0){count--;prefs.edit().putInt(dayKey(new Date()),count)
                .putInt(TOTAL,Math.max(0,prefs.getInt(TOTAL,0)-1)).apply();refresh();}});
        Button reset=new Button(this); reset.setText("重置今天的记录"); root.addView(reset,lp(-1,42));
        reset.setOnClickListener(v->new android.app.AlertDialog.Builder(this)
                .setTitle("重置今天的记录？").setMessage("今天的 "+count+" 道题将从累计总数中扣除。")
                .setNegativeButton("取消",null).setPositiveButton("确认",(d,w)->{
                    prefs.edit().putInt(dayKey(new Date()),0)
                            .putInt(TOTAL,Math.max(0,prefs.getInt(TOTAL,0)-count)).apply();
                    count=0;refresh();}).show());

        LinearLayout history=new LinearLayout(this); history.setOrientation(1);
        history.setBackgroundColor(Color.WHITE); history.setPadding(dp(12),dp(8),dp(12),dp(8));
        LinearLayout.LayoutParams hp=lp(-1,-2);hp.topMargin=dp(14);root.addView(history,hp);
        history.addView(text("最近 7 天",17,ink,true),lp(-1,34));
        weekView=text("",14,muted,false);weekView.setGravity(Gravity.CENTER_VERTICAL);
        weekView.setPadding(dp(8),dp(4),dp(8),dp(4));history.addView(weekView,lp(-1,-2));
        Button historyButton=new Button(this);historyButton.setText("按日期查看历史记录");
        LinearLayout.LayoutParams hbp=lp(-1,46);hbp.topMargin=dp(10);root.addView(historyButton,hbp);
        historyButton.setOnClickListener(v->showDatePicker());
        root.addView(text("数据仅保存在本机 · 无需联网",12,muted,false),lp(-1,38));
        setContentView(scroll);
    }

    private void showGoalDialog() {
        EditText input=new EditText(this);input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);input.setText(String.valueOf(prefs.getInt(GOAL,100)));
        new android.app.AlertDialog.Builder(this).setTitle("设置每日刷题目标")
                .setMessage("请输入每天希望完成的题数").setView(input)
                .setNegativeButton("取消",null).setPositiveButton("保存",(d,w)->{
                    try {
                        int n=Integer.parseInt(input.getText().toString().trim());
                        if(n<1||n>100000)throw new NumberFormatException();
                        prefs.edit().putInt(GOAL,n).putInt(goalKey(new Date()),n).apply();refresh();
                    } catch(Exception e) {
                        new android.app.AlertDialog.Builder(this).setMessage("请输入 1 到 100000 之间的整数。")
                                .setPositiveButton("知道了",null).show();
                    }
                }).show();
    }

    private void showDatePicker() {
        Calendar c=Calendar.getInstance();
        DatePickerDialog p=new DatePickerDialog(this,(view,y,m,d)->{
            Calendar selected=Calendar.getInstance();selected.set(y,m,d,12,0,0);
            selected.set(Calendar.MILLISECOND,0);showHistory(selected.getTime());
        },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH));
        p.getDatePicker().setMaxDate(System.currentTimeMillis());p.show();
    }

    private void showHistory(Date date) {
        int done=prefs.getInt(dayKey(date),0);
        int target=prefs.getInt(goalKey(date),prefs.getInt(GOAL,100));
        int rate=Math.min(100,Math.round(done*100f/Math.max(1,target)));
        new android.app.AlertDialog.Builder(this).setTitle(day.format(date)+" 的刷题记录")
                .setMessage("完成题数："+done+" 道\n每日目标："+target+" 道\n完成率："+rate+"%\n"+
                        (done>=target?"已达成目标 🎉":"尚未达成目标"))
                .setPositiveButton("关闭",null).show();
    }

    private int streak() {
        Calendar c=Calendar.getInstance();
        if(prefs.getInt(dayKey(c.getTime()),0)==0)c.add(Calendar.DAY_OF_YEAR,-1);
        int n=0;
        while(prefs.getInt(dayKey(c.getTime()),0)>0 && n<36500){n++;c.add(Calendar.DAY_OF_YEAR,-1);}
        return n;
    }

    private void refresh() {
        Date today=new Date();count=prefs.getInt(dayKey(today),0);
        int target=prefs.getInt(goalKey(today),prefs.getInt(GOAL,100));
        int rate=Math.min(100,Math.round(count*100f/Math.max(1,target)));
        countView.setText(String.valueOf(count));dateView.setText("今天 · "+day.format(today));
        goalView.setText("目标 "+target+" 道 · 完成率 "+rate+"%"+(count>=target?" 🎉":""));
        streakView.setText("🔥 连续学习 "+streak()+" 天");
        totalView.setText("累计完成 "+prefs.getInt(TOTAL,0)+" 道题");
        StringBuilder b=new StringBuilder();int sum=0;
        Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-6);
        for(int i=0;i<7;i++){Date d=c.getTime();int n=prefs.getInt(dayKey(d),0);sum+=n;
            b.append(label.format(d)).append("     ").append(n).append(" 道题");
            if(i<6)b.append("\n");c.add(Calendar.DAY_OF_YEAR,1);}
        weekView.setText(b+"\n\n近 7 天合计："+sum+" 道");
    }
}