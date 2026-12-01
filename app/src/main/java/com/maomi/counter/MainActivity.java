package com.maomi.counter;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREFS="maomi_daily_counter", TOTAL="all_time_total", GOAL="daily_goal";
    private SharedPreferences prefs;
    private LinearLayout root, content;
    private TextView countView, goalText, streakText, totalText, weekText;
    private RingView ring;
    private final SimpleDateFormat keyFmt=new SimpleDateFormat("yyyy-MM-dd",Locale.getDefault());
    private final SimpleDateFormat titleFmt=new SimpleDateFormat("M月d日 E",Locale.CHINA);
    private int blue=Color.rgb(65,119,230), ink=Color.rgb(30,39,54), muted=Color.rgb(139,148,163);
    private int bg=Color.rgb(246,247,251), cardColor=Color.WHITE;

    private String dayKey(Date d){return "day_"+keyFmt.format(d);}
    private String goalKey(Date d){return "goal_"+keyFmt.format(d);}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    private TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout.LayoutParams params(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void pad(View v,int l,int t,int r,int b){v.setPadding(dp(l),dp(t),dp(r),dp(b));}
    private TextView centered(String s,int size,int color,boolean bold){TextView t=label(s,size,color,bold);t.setGravity(Gravity.CENTER);return t;}
    private TextView pill(String s,Runnable action){
        TextView t=centered(s,14,blue,true);t.setBackground(shape(Color.rgb(237,243,255),22));pad(t,16,10,16,10);
        t.setOnClickListener(v->action.run());return t;
    }
    private LinearLayout card(){
        LinearLayout c=vertical();c.setBackground(shape(cardColor,24));pad(c,20,18,20,18);
        c.setElevation(dp(2));return c;
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        prefs=getSharedPreferences(PREFS,MODE_PRIVATE);
        Date now=new Date();String old=prefs.getString("date","");
        if(!prefs.contains(dayKey(now))&&keyFmt.format(now).equals(old)){
            int oldCount=prefs.getInt("count",0);
            prefs.edit().putInt(dayKey(now),oldCount).putInt(TOTAL,Math.max(prefs.getInt(TOTAL,0),oldCount)).apply();
        }
        if(!prefs.contains(GOAL))prefs.edit().putInt(GOAL,100).apply();
        if(!prefs.contains(goalKey(now)))prefs.edit().putInt(goalKey(now),prefs.getInt(GOAL,100)).apply();
        build();
    }
    private void build(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);
        root=vertical();pad(root,20,18,20,22);scroll.addView(root);
        LinearLayout top=horizontal();
        LinearLayout heading=vertical();TextView brand=label("猫咪",28,ink,true);TextView sub=label("把每一次努力，都认真记录。",13,muted,false);
        heading.addView(brand);heading.addView(sub);top.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        TextView avatar=centered("🐱",25,ink,false);avatar.setBackground(shape(Color.WHITE,30));avatar.setElevation(dp(1));top.addView(avatar,params(52,52));
        root.addView(top);space(root,20);
        content=vertical();root.addView(content,new LinearLayout.LayoutParams(-1,-2));showToday();
        LinearLayout nav=horizontal();nav.setBackground(shape(Color.WHITE,24));pad(nav,8,8,8,8);
        String[] tabs={"今日","历史","统计","设置"};String[] icons={"⌂","▦","◔","⚙"};
        for(int i=0;i<tabs.length;i++){final int index=i;LinearLayout item=vertical();item.setGravity(Gravity.CENTER);
            TextView tx=centered(icons[i]+"  "+tabs[i],13,i==0?blue:muted,true);
            if(i==0)tx.setBackground(shape(Color.rgb(237,243,255),18));pad(tx,8,12,8,12);
            item.addView(tx);item.setOnClickListener(v->{for(int j=0;j<nav.getChildCount();j++)nav.getChildAt(j).setBackgroundColor(Color.TRANSPARENT);tx.setTextColor(blue);if(index==0)showToday();if(index==1)showHistoryPage();if(index==2)showStats();if(index==3)showSettings();});
            nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));}
        LinearLayout.LayoutParams np=params(-1,-2);np.topMargin=dp(16);root.addView(nav,np);
        setContentView(scroll);
    }
    private void space(LinearLayout p,int h){View v=new View(this);p.addView(v,params(1,h));}
    private void sectionTitle(String s,String right,Runnable action){
        LinearLayout row=horizontal();TextView t=label(s,18,ink,true);row.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        if(right!=null){TextView r=label(right,13,blue,true);row.addView(r);r.setOnClickListener(v->action.run());}
        content.addView(row);space(content,10);
    }
    private void showToday(){
        content.removeAllViews();Date today=new Date();int n=prefs.getInt(dayKey(today),0),goal=prefs.getInt(goalKey(today),prefs.getInt(GOAL,100));
        int pct=Math.min(100,Math.round(n*100f/Math.max(1,goal)));
        TextView date=label(titleFmt.format(today)+" · 今日",14,muted,true);content.addView(date);space(content,12);
        LinearLayout hero=card();hero.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView cap=centered("今日已完成",15,muted,true);hero.addView(cap);space(hero,4);
        countView=centered(String.valueOf(n),58,ink,true);hero.addView(countView);
        hero.addView(centered("道题",14,muted,false));space(hero,12);
        ring=new RingView(this,pct);hero.addView(ring,params(132,132));space(hero,8);
        goalText=centered("目标 "+goal+" 道 · 完成 "+pct+"%",14,muted,true);hero.addView(goalText);
        LinearLayout.LayoutParams hp=params(-1,-2);content.addView(hero,hp);space(content,16);
        sectionTitle("快速记录","自定义数量",()->showAddDialog());
        LinearLayout quick=horizontal();
        int[] vals={10,20,50,100};
        for(int v:vals){TextView q=pill("+"+v,()->addCount(v));LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(0,dp(46),1);qp.setMargins(dp(3),0,dp(3),0);quick.addView(q,qp);}
        content.addView(quick);space(content,9);
        TextView custom=pill("＋ 输入本次完成题数",()->showAddDialog());content.addView(custom,params(-1,48));space(content,8);
        LinearLayout actions=horizontal();
        TextView undo=pill("撤销 1 道",()->addCount(-1));TextView batch=pill("批量录入",()->showAddDialog());
        actions.addView(undo,new LinearLayout.LayoutParams(0,dp(44),1));actions.addView(batch,new LinearLayout.LayoutParams(0,dp(44),1));content.addView(actions);space(content,18);
        sectionTitle("学习概览",null,null);
        LinearLayout stats=horizontal();
        stats.addView(metric("🔥",String.valueOf(streak()),"连续学习天"),new LinearLayout.LayoutParams(0,dp(104),1));
        stats.addView(metric("🏆",String.valueOf(prefs.getInt(TOTAL,0)),"累计完成题数"),new LinearLayout.LayoutParams(0,dp(104),1));
        content.addView(stats);space(content,18);
        sectionTitle("最近 7 天","查看全部",()->showHistoryPage());
        LinearLayout week=card();weekText=label(weekSummary(),14,muted,false);weekText.setLineSpacing(dp(5),1f);week.addView(weekText);content.addView(week);
        TextView foot=centered("数据仅保存在本机 · 无需联网",12,muted,false);content.addView(foot,params(-1,44));
    }
    private LinearLayout metric(String emoji,String value,String caption){
        LinearLayout c=card();c.setGravity(Gravity.CENTER);TextView e=centered(emoji,19,ink,false);c.addView(e);
        TextView v=centered(value,25,ink,true);c.addView(v);c.addView(centered(caption,12,muted,false));return c;
    }
    private String weekSummary(){
        StringBuilder b=new StringBuilder();Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-6);int sum=0;
        for(int i=0;i<7;i++){Date d=c.getTime();int x=prefs.getInt(dayKey(d),0);sum+=x;
            b.append(titleFmt.format(d)).append("     ").append(x).append(" 道");if(i<6)b.append("\n");c.add(Calendar.DAY_OF_YEAR,1);}
        return b+"\n\n近 7 天合计："+sum+" 道";
    }
    private int streak(){Calendar c=Calendar.getInstance();if(prefs.getInt(dayKey(c.getTime()),0)==0)c.add(Calendar.DAY_OF_YEAR,-1);int x=0;
        while(prefs.getInt(dayKey(c.getTime()),0)>0&&x<36500){x++;c.add(Calendar.DAY_OF_YEAR,-1);}return x;}
    private void addCount(int delta){
        Date d=new Date();int old=prefs.getInt(dayKey(d),0);int actual=delta<0?-Math.min(old,-delta):delta;
        if(actual==0)return;int updated=old+actual;
        prefs.edit().putInt(dayKey(d),updated).putInt(TOTAL,Math.max(0,prefs.getInt(TOTAL,0)+actual)).apply();showToday();
    }
    private void showAddDialog(){
        EditText input=new EditText(this);input.setSingleLine(true);input.setText("100");input.setSelectAllOnFocus(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);input.setTextSize(24);input.setGravity(Gravity.CENTER);
        LinearLayout box=vertical();pad(box,22,8,22,4);box.addView(centered("输入这一次完成的题数",14,muted,false));box.addView(input,params(-1,62));
        new AlertDialog.Builder(this).setTitle("批量记录").setView(box).setNegativeButton("取消",null)
            .setPositiveButton("确认添加",(d,w)->{try{int v=Integer.parseInt(input.getText().toString().trim());if(v>0&&v<=100000)addCount(v);else toast("请输入 1 到 100000 的整数");}catch(Exception e){toast("请输入有效题数");}}).show();
    }
    private void showHistoryPage(){
        content.removeAllViews();sectionTitle("刷题日历",null,null);
        TextView hint=label("选择日期，查看当天完成情况",14,muted,false);content.addView(hint);space(content,12);
        TextView pick=pill("选择日期",()->pickDate());content.addView(pick,params(-1,50));space(content,16);
        LinearLayout c=card();c.addView(label("最近 30 天",18,ink,true));space(c,10);
        Calendar cal=Calendar.getInstance();cal.add(Calendar.DAY_OF_YEAR,-29);int sum=0;
        for(int i=0;i<30;i++){Date d=cal.getTime();int v=prefs.getInt(dayKey(d),0);sum+=v;
            LinearLayout row=horizontal();row.addView(label(titleFmt.format(d),13,muted,false),new LinearLayout.LayoutParams(0,-2,1));
            row.addView(label(v+" 道",14,v>0?blue:muted,true));c.addView(row);space(c,7);cal.add(Calendar.DAY_OF_YEAR,1);}
        c.addView(label("近 30 天合计："+sum+" 道",15,ink,true));content.addView(c);
    }
    private void pickDate(){Calendar c=Calendar.getInstance();DatePickerDialog p=new DatePickerDialog(this,(v,y,m,d)->{
        Calendar x=Calendar.getInstance();x.set(y,m,d,12,0,0);Date date=x.getTime();int done=prefs.getInt(dayKey(date),0);
        int goal=prefs.getInt(goalKey(date),prefs.getInt(GOAL,100));int rate=Math.min(100,Math.round(done*100f/Math.max(1,goal)));
        new AlertDialog.Builder(this).setTitle(keyFmt.format(date)).setMessage("完成题数："+done+" 道\n每日目标："+goal+" 道\n完成率："+rate+"%\n"+(done>=goal?"已达成目标 🎉":"未达成目标"))
            .setPositiveButton("关闭",null).show();},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH));
        p.getDatePicker().setMaxDate(System.currentTimeMillis());p.show();}
    private void showStats(){
        content.removeAllViews();sectionTitle("学习统计",null,null);
        Calendar c=Calendar.getInstance();int week=0,month=0,best=0,days=0;Calendar start=(Calendar)c.clone();start.add(Calendar.DAY_OF_YEAR,-6);
        for(int i=0;i<365;i++){Date d=c.getTime();int n=prefs.getInt(dayKey(d),0);if(i<7)week+=n;if(i<30)month+=n;if(n>0)days++;best=Math.max(best,n);c.add(Calendar.DAY_OF_YEAR,-1);}
        LinearLayout a=card();a.addView(statRow("近 7 天完成",week+" 道"));a.addView(statRow("近 30 天完成",month+" 道"));
        a.addView(statRow("近一年有记录天数",days+" 天"));a.addView(statRow("单日最高记录",best+" 道"));a.addView(statRow("累计完成",prefs.getInt(TOTAL,0)+" 道"));content.addView(a);
    }
    private View statRow(String left,String right){LinearLayout r=horizontal();TextView l=label(left,14,muted,false);r.addView(l,new LinearLayout.LayoutParams(0,dp(42),1));r.addView(label(right,16,ink,true));return r;}
    private void showSettings(){
        content.removeAllViews();sectionTitle("设置",null,null);
        LinearLayout c=card();c.addView(statRow("每日刷题目标",prefs.getInt(GOAL,100)+" 道"));
        TextView goal=pill("修改每日目标",()->{
            EditText e=new EditText(this);e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setText(String.valueOf(prefs.getInt(GOAL,100)));
            new AlertDialog.Builder(this).setTitle("每日目标").setView(e).setNegativeButton("取消",null).setPositiveButton("保存",(d,w)->{try{int v=Integer.parseInt(e.getText().toString());if(v>0&&v<=100000){prefs.edit().putInt(GOAL,v).putInt(goalKey(new Date()),v).apply();showSettings();}}catch(Exception ex){toast("请输入有效目标");}}).show();
        });c.addView(goal,params(-1,46));content.addView(c);space(content,12);
        TextView reset=pill("重置今天的记录",()->new AlertDialog.Builder(this).setTitle("确定重置？").setMessage("今天的记录将从累计题数中扣除。").setNegativeButton("取消",null).setPositiveButton("重置",(d,w)->{int n=prefs.getInt(dayKey(new Date()),0);prefs.edit().putInt(dayKey(new Date()),0).putInt(TOTAL,Math.max(0,prefs.getInt(TOTAL,0)-n)).apply();showSettings();}).show());
        content.addView(reset,params(-1,46));
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private class RingView extends View{
        Paint p=new Paint(3);int percent;RingView(Activity a,int v){super(a);percent=v;}
        protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight(),cx=w/2,cy=h/2,r=Math.min(w,h)*.39f;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(11));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(Color.rgb(235,239,247));c.drawCircle(cx,cy,r,p);
            p.setColor(blue);c.drawArc(new RectF(cx-r,cy-r,cx+r,cy+r),-90,percent*3.6f,false,p);
            p.setStyle(Paint.Style.FILL);p.setColor(ink);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(27));c.drawText(percent+"%",cx,cy+dp(9),p);
            p.setColor(muted);p.setTypeface(Typeface.DEFAULT);p.setTextSize(dp(10));c.drawText("目标完成率",cx,cy+dp(27),p);
        }
    }
}