package com.maomi.counter;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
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
    private final SimpleDateFormat keyFmt=new SimpleDateFormat("yyyy-MM-dd",Locale.getDefault());
    private final SimpleDateFormat titleFmt=new SimpleDateFormat("M月d日 E",Locale.CHINA);
    private final int blue=Color.rgb(57,112,232), green=Color.rgb(35,163,112), red=Color.rgb(226,86,92);
    private final int ink=Color.rgb(29,38,53), muted=Color.rgb(132,143,160), bg=Color.rgb(246,247,251);
    private String dayKey(Date d){return "day_"+keyFmt.format(d);}
    private String correctKey(Date d){return "correct_"+keyFmt.format(d);}
    private String wrongKey(Date d){return "wrong_"+keyFmt.format(d);}
    private String goalKey(Date d){return "goal_"+keyFmt.format(d);}
    private static final String[] SUBJECTS={"基础知识","相关专业知识","专业知识","专业实践能力"};
    private String subjectCorrectKey(int subject,Date d){return "subject_"+subject+"_correct_"+keyFmt.format(d);}
    private String subjectWrongKey(int subject,Date d){return "subject_"+subject+"_wrong_"+keyFmt.format(d);}
    private int subjectCorrect(int subject,Date d){return prefs.getInt(subjectCorrectKey(subject,d),0);}
    private int subjectWrong(int subject,Date d){return prefs.getInt(subjectWrongKey(subject,d),0);}
    private String subjectAllKey(int subject){return "subject_"+subject+"_all_time";}
    private String subjectCorrectAllKey(int subject){return "subject_"+subject+"_correct_all_time";}
    private String subjectWrongAllKey(int subject){return "subject_"+subject+"_wrong_all_time";}
    private int subjectTotal(int subject){return prefs.getInt(subjectAllKey(subject),0);}
    private void showSubjectEditDialog(int subject){
        LinearLayout box=vertical();pad(box,20,4,20,4);
        EditText correctInput=numberInput(prefs.getInt(subjectCorrectAllKey(subject),0));
        EditText wrongInput=numberInput(prefs.getInt(subjectWrongAllKey(subject),0));
        TextView totalPreview=center("合计：0 道",18,blue,true);
        Runnable updateTotal=()->{
            int c=0,w=0;
            try{c=Integer.parseInt(correctInput.getText().toString().trim());}catch(Exception ignored){}
            try{w=Integer.parseInt(wrongInput.getText().toString().trim());}catch(Exception ignored){}
            totalPreview.setText("合计："+(c+w)+" 道");
        };
        correctInput.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int st,int before,int count){updateTotal.run();}
            public void afterTextChanged(android.text.Editable e){}
        });
        wrongInput.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int st,int before,int count){updateTotal.run();}
            public void afterTextChanged(android.text.Editable e){}
        });
        box.addView(label("正确数",14,green,true));box.addView(correctInput,lp(-1,52));
        box.addView(label("错误数",14,red,true));box.addView(wrongInput,lp(-1,52));
        gap(box,8);box.addView(totalPreview,lp(-1,42));
        new AlertDialog.Builder(this).setTitle("手动填写 · "+SUBJECTS[subject]).setView(box)
            .setNegativeButton("取消",null).setPositiveButton("保存修改",(dialog,which)->{
                try{
                    int correctCount=Integer.parseInt(correctInput.getText().toString().trim());
                    int wrongCount=Integer.parseInt(wrongInput.getText().toString().trim());
                    if(correctCount<0||wrongCount<0||(long)correctCount+wrongCount>10000000L){toast("请填写有效的非负整数");return;}
                    int total=correctCount+wrongCount;
                    prefs.edit().putInt(subjectAllKey(subject),total)
                        .putInt(subjectCorrectAllKey(subject),correctCount)
                        .putInt(subjectWrongAllKey(subject),wrongCount).apply();
                    showToday();
                }catch(Exception e){toast("请输入有效的整数");}
            }).show();
        updateTotal.run();
    }
    private EditText numberInput(int value){
        EditText input=new EditText(this);input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);input.setText(String.valueOf(value));input.setTextSize(18);
        return input;
    }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    private TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setIncludeFontPadding(true);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private TextView center(String s,int size,int color,boolean bold){TextView t=label(s,size,color,bold);t.setGravity(Gravity.CENTER);return t;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    private void gap(LinearLayout p,int h){p.addView(new View(this),lp(1,h));}
    private LinearLayout card(){LinearLayout c=vertical();c.setBackground(shape(Color.WHITE,22));pad(c,18,16,18,16);c.setElevation(dp(1));return c;}
    private int legacy(Date d){return prefs.getInt(dayKey(d),0);}
    private int correct(Date d){return prefs.getInt(correctKey(d),0);}
    private int wrong(Date d){return prefs.getInt(wrongKey(d),0);}
    private int totalToday(Date d){return legacy(d)+correct(d)+wrong(d);}
    private int target(Date d){return prefs.getInt(goalKey(d),prefs.getInt(GOAL,100));}
    private void saveBatch(int c,int w){saveBatch(c,w,-1);}
    private void saveBatch(int c,int w,int subject){
        long batch=(long)c+(long)w;
        if(c<0||w<0||batch<=0||batch>1000000){toast("请检查正确和错误数量");return;}
        Date d=new Date();
        SharedPreferences.Editor editor=prefs.edit()
            .putInt(correctKey(d),correct(d)+c).putInt(wrongKey(d),wrong(d)+w)
            .putInt(TOTAL,(int)Math.min(Integer.MAX_VALUE,(long)prefs.getInt(TOTAL,0)+batch));
        if(subject>=0&&subject<SUBJECTS.length){
            editor.putInt(subjectCorrectKey(subject,d),subjectCorrect(subject,d)+c)
                .putInt(subjectWrongKey(subject,d),subjectWrong(subject,d)+w)
                .putInt(subjectAllKey(subject),(int)Math.min(Integer.MAX_VALUE,(long)subjectTotal(subject)+batch))
                .putInt(subjectCorrectAllKey(subject),(int)Math.min(Integer.MAX_VALUE,(long)prefs.getInt(subjectCorrectAllKey(subject),0)+c))
                .putInt(subjectWrongAllKey(subject),(int)Math.min(Integer.MAX_VALUE,(long)prefs.getInt(subjectWrongAllKey(subject),0)+w));
        }
        editor.apply();
        showToday();
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(Color.WHITE);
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
    private int selectedTab=0;
    private ScrollView pageScroll;
    private LinearLayout navBar;
    private TextView[] navLabels;
    private void build(){
        root=vertical();
        root.setBackgroundColor(bg);
        pad(root,16,12,16,0);

        // Header stays in place while the page content scrolls.
        LinearLayout top=horizontal();
        LinearLayout title=vertical();
        title.addView(label("猫咪",26,ink,true));
        title.addView(label("今天的每一题，都算数。",12,muted,false));
        top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView cat=center("🐱",23,ink,false);
        cat.setBackground(shape(Color.WHITE,25));
        top.addView(cat,lp(46,46));
        root.addView(top);
        gap(root,10);

        // Only this middle area changes between tabs; bottom navigation is fixed.
        pageScroll=new ScrollView(this);
        pageScroll.setFillViewport(true);
        pageScroll.setClipToPadding(false);
        pageScroll.setVerticalScrollBarEnabled(false);
        pageScroll.setBackgroundColor(Color.TRANSPARENT);
        content=vertical();
        pad(content,0,8,0,16);
        pageScroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        root.addView(pageScroll,new LinearLayout.LayoutParams(-1,0,1));

        navBar=horizontal();
        navBar.setGravity(Gravity.CENTER);
        navBar.setBackground(shape(Color.WHITE,20));
        navBar.setElevation(dp(8));
        pad(navBar,5,5,5,5);
        String[] names={"今日","历史","统计","设置"};
        String[] icons={"⌂","▦","◔","⚙"};
        navLabels=new TextView[4];
        for(int i=0;i<4;i++){
            final int index=i;
            LinearLayout item=vertical();
            item.setGravity(Gravity.CENTER);
            TextView tx=center(icons[i]+"  "+names[i],13,muted,true);
            tx.setSingleLine(true);
            tx.setGravity(Gravity.CENTER);
            pad(tx,4,10,4,10);
            navLabels[i]=tx;
            item.addView(tx,lp(-1,42));
            item.setOnClickListener(v->switchTab(index));
            navBar.addView(item,new LinearLayout.LayoutParams(0,dp(46),1));
        }
        LinearLayout.LayoutParams navParams=lp(-1,56);
        navParams.topMargin=dp(8);
        navParams.bottomMargin=dp(8);
        root.addView(navBar,navParams);
        setContentView(root);
        showToday();
        updateTabStyle();
    }
    private void switchTab(int index){
        if(index==selectedTab)return;
        selectedTab=index;
        updateTabStyle();
        content.animate().cancel();
        content.setAlpha(0f);
        content.setTranslationY(dp(5));
        if(index==0)showToday();
        else if(index==1)showHistoryPage();
        else if(index==2)showStats();
        else showSettings();
        content.animate().alpha(1f).translationY(0).setDuration(170).start();
        pageScroll.scrollTo(0,0);
    }
    private void updateTabStyle(){
        if(navLabels==null)return;
        for(int i=0;i<navLabels.length;i++){
            TextView t=navLabels[i];
            boolean active=i==selectedTab;
            t.setTextColor(active?blue:muted);
            t.setBackground(active?shape(Color.rgb(237,243,255),14):shape(Color.TRANSPARENT,14));
        }
    }
    private void section(String s){content.addView(label(s,18,ink,true));gap(content,10);}
    private void showToday(){
        content.removeAllViews();Date today=new Date();
        int total=totalToday(today),c=correct(today),w=wrong(today),legacy=legacy(today),goal=target(today);
        int rate=(c+w)==0?0:Math.round(c*100f/(c+w));
        content.addView(label(titleFmt.format(today)+" · 今日",14,muted,true));gap(content,10);
        LinearLayout cumulative=card();cumulative.setOrientation(LinearLayout.HORIZONTAL);cumulative.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout cumulativeText=vertical();cumulativeText.addView(label("累计新增题数",13,muted,true));
        cumulativeText.addView(label(String.valueOf(prefs.getInt(TOTAL,0))+" 道",28,ink,true));
        cumulative.addView(cumulativeText,new LinearLayout.LayoutParams(0,-2,1));
        cumulative.addView(label("持续积累  ✦",12,blue,true));content.addView(cumulative);gap(content,12);
        LinearLayout hero=card();hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.addView(center("今日一共做了",14,muted,true));gap(hero,2);
        hero.addView(center(String.valueOf(total),58,ink,true));
        hero.addView(center("道题",15,muted,false));gap(hero,12);
        Ring ring=new Ring(this,Math.min(100,Math.round(total*100f/Math.max(1,goal))));
        hero.addView(ring,lp(116,116));gap(hero,7);
        hero.addView(center("每日目标 "+goal+" 道 · 已完成 "+Math.min(100,Math.round(total*100f/Math.max(1,goal)))+"%",13,muted,true));
        content.addView(hero);gap(content,14);
        LinearLayout pair=horizontal();
        pair.addView(scoreCard("✓  正确",c,green),new LinearLayout.LayoutParams(0,dp(104),1));
        View spacer=new View(this);pair.addView(spacer,lp(10,1));
        pair.addView(scoreCard("✕  错误",w,red),new LinearLayout.LayoutParams(0,dp(104),1));
        content.addView(pair);gap(content,10);
        LinearLayout rateCard=horizontal();rateCard.setBackground(shape(Color.WHITE,18));pad(rateCard,16,13,16,13);
        rateCard.addView(label("本次记录正确率",14,muted,false),new LinearLayout.LayoutParams(0,-2,1));
        rateCard.addView(label(rate+"%",22,rate>=80?green:blue,true));content.addView(rateCard);
        if(legacy>0){gap(content,8);TextView old=label("旧版历史记录："+legacy+" 道（未区分对错，已保留）",12,muted,false);content.addView(old);}
        gap(content,18);section("批量录入");
        TextView explain=label("做完一批题后，分别填写正确和错误数量。",13,muted,false);content.addView(explain);gap(content,10);
        TextView batch=button("＋ 录入这一批题目",blue,Color.WHITE,()->showBatchDialog());content.addView(batch,lp(-1,54));gap(content,10);
        LinearLayout presets=horizontal();
        TextView p1=button("正确 +10",green,Color.WHITE,()->saveBatch(10,0));
        TextView p2=button("错误 +10",red,Color.WHITE,()->saveBatch(0,10));
        presets.addView(p1,new LinearLayout.LayoutParams(0,dp(44),1));View sp=new View(this);presets.addView(sp,lp(10,1));presets.addView(p2,new LinearLayout.LayoutParams(0,dp(44),1));
        content.addView(presets);gap(content,18);
        section("四科刷题统计");
        TextView subjectHint=label("可以手动填写总题数、正确数和错误数；日常批量录入也会自动累计。",12,muted,false);content.addView(subjectHint);gap(content,8);
        for(int i=0;i<SUBJECTS.length;i++){
            final int subjectIndex=i;
            LinearLayout subjectCard=horizontal();subjectCard.setBackground(shape(Color.WHITE,16));pad(subjectCard,15,12,15,12);
            LinearLayout subjectInfo=vertical();subjectInfo.addView(label(SUBJECTS[i],14,ink,true));
            subjectInfo.addView(label("今日 "+(subjectCorrect(i,today)+subjectWrong(i,today))+" 道 · 对 "+subjectCorrect(i,today)+" / 错 "+subjectWrong(i,today),11,muted,false));
            subjectCard.addView(subjectInfo,new LinearLayout.LayoutParams(0,-2,1));
            subjectCard.addView(label(String.valueOf(subjectTotal(i)),22,blue,true));
            TextView editSubject=center("编辑",12,blue,true);pad(editSubject,10,8,2,8);
            editSubject.setOnClickListener(v->showSubjectEditDialog(subjectIndex));
            subjectCard.addView(editSubject);
            content.addView(subjectCard);gap(content,7);
        }
        section("学习概览");
        LinearLayout summary=horizontal();
        summary.addView(metric(String.valueOf(streak()),"连续学习天"),new LinearLayout.LayoutParams(0,dp(88),1));
        View sp2=new View(this);summary.addView(sp2,lp(10,1));
        summary.addView(metric(String.valueOf(prefs.getInt(TOTAL,0)),"累计新增题数"),new LinearLayout.LayoutParams(0,dp(88),1));
        content.addView(summary);gap(content,16);
        section("最近 7 天");
        LinearLayout week=card();week.addView(label(weekSummary(),13,muted,false));content.addView(week);
        content.addView(center("数据保存在本机 · 无需联网",11,muted,false),lp(-1,42));
    }
    private LinearLayout scoreCard(String title,int value,int color){
        LinearLayout c=card();c.setGravity(Gravity.CENTER);c.addView(center(title,14,color,true));gap(c,4);c.addView(center(String.valueOf(value),30,ink,true));return c;
    }
    private LinearLayout metric(String value,String caption){LinearLayout c=card();c.setGravity(Gravity.CENTER);c.addView(center(value,24,ink,true));c.addView(center(caption,12,muted,false));return c;}
    private TextView button(String s,int color,int textColor,Runnable action){
        TextView t=center(s,15,textColor,true);t.setBackground(shape(color,16));t.setOnClickListener(v->action.run());return t;
    }
    private String weekSummary(){
        StringBuilder b=new StringBuilder();Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-6);int sum=0;
        for(int i=0;i<7;i++){Date d=c.getTime();int n=totalToday(d);sum+=n;
            b.append(titleFmt.format(d)).append("    ").append(n).append(" 道  (对 ").append(correct(d)).append(" / 错 ").append(wrong(d)).append(")");
            if(i<6)b.append("\n");c.add(Calendar.DAY_OF_YEAR,1);}
        return b+"\n\n近 7 天合计："+sum+" 道";
    }
    private int streak(){Calendar c=Calendar.getInstance();if(totalToday(c.getTime())==0)c.add(Calendar.DAY_OF_YEAR,-1);int x=0;
        while(totalToday(c.getTime())>0&&x<36500){x++;c.add(Calendar.DAY_OF_YEAR,-1);}return x;}
    private void showBatchDialog(){
        EditText right=new EditText(this),wrongInput=new EditText(this);
        Spinner subjectPicker=new Spinner(this);
        ArrayAdapter<String> subjectAdapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,
            new String[]{"不指定科目", "基础知识","相关专业知识","专业知识","专业实践能力"});
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectPicker.setAdapter(subjectAdapter);
        right.setInputType(InputType.TYPE_CLASS_NUMBER);wrongInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        right.setSingleLine(true);wrongInput.setSingleLine(true);right.setText("0");wrongInput.setText("0");
        right.setTextSize(20);wrongInput.setTextSize(20);right.setGravity(Gravity.CENTER);wrongInput.setGravity(Gravity.CENTER);
        LinearLayout box=vertical();pad(box,20,4,20,4);
        box.addView(label("所属科目",14,blue,true));box.addView(subjectPicker,lp(-1,48));gap(box,8);
        box.addView(label("正确数量",14,green,true));box.addView(right,lp(-1,54));gap(box,8);
        box.addView(label("错误数量",14,red,true));box.addView(wrongInput,lp(-1,54));
        TextView tip=center("例如：正确 75，错误 25 = 共 100 道",12,muted,false);box.addView(tip,lp(-1,38));
        new AlertDialog.Builder(this).setTitle("批量录入").setView(box).setNegativeButton("取消",null)
            .setPositiveButton("保存记录",(d,which)->{try{
                int a=Integer.parseInt(right.getText().toString().trim());
                int b=Integer.parseInt(wrongInput.getText().toString().trim());
                int selected=subjectPicker.getSelectedItemPosition()-1;
                saveBatch(a,b,selected);
            }catch(Exception e){toast("请输入有效的整数");}}).show();
    }
    private void showHistoryPage(){
        content.removeAllViews();section("历史记录");
        TextView hint=label("每天的总题数、正确数、错误数和正确率",13,muted,false);content.addView(hint);gap(content,12);
        TextView pick=button("选择日期查看详情",blue,Color.WHITE,()->pickDate());content.addView(pick,lp(-1,48));gap(content,14);
        LinearLayout box=card();box.addView(label("最近 30 天",17,ink,true));gap(box,10);
        Calendar cal=Calendar.getInstance();cal.add(Calendar.DAY_OF_YEAR,-29);int sum=0;
        for(int i=0;i<30;i++){Date d=cal.getTime();int n=totalToday(d),c=correct(d),w=wrong(d);sum+=n;
            LinearLayout row=vertical();TextView first=label(titleFmt.format(d)+"     "+n+" 道",14,ink,true);row.addView(first);
            String detail="正确 "+c+" · 错误 "+w+(n>0&&c+w>0?" · 正确率 "+Math.round(c*100f/(c+w))+"%":"");
            row.addView(label(detail,12,muted,false));box.addView(row);gap(box,9);cal.add(Calendar.DAY_OF_YEAR,1);}
        box.addView(label("近 30 天合计："+sum+" 道",15,blue,true));content.addView(box);
    }
    private void pickDate(){
        Calendar c=Calendar.getInstance();new DatePickerDialog(this,(v,y,m,d)->{
            Calendar x=Calendar.getInstance();x.set(y,m,d,12,0,0);Date date=x.getTime();
            int n=totalToday(date),a=correct(date),b=wrong(date),old=legacy(date),g=target(date);
            int rate=a+b==0?0:Math.round(a*100f/(a+b));
            String msg="总题数："+n+" 道\n正确："+a+" 道\n错误："+b+" 道\n正确率："+rate+"%\n每日目标："+g+" 道";
            if(old>0)msg+="\n旧版未分类记录："+old+" 道";
            new AlertDialog.Builder(this).setTitle(keyFmt.format(date)).setMessage(msg).setPositiveButton("关闭",null).show();
        },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
    }
    private void showStats(){
        content.removeAllViews();section("学习统计");
        Calendar c=Calendar.getInstance();int week=0,month=0,best=0,days=0,allC=0,allW=0;
        for(int i=0;i<365;i++){Date d=c.getTime();int n=totalToday(d);if(i<7)week+=n;if(i<30)month+=n;if(n>0)days++;best=Math.max(best,n);allC+=correct(d);allW+=wrong(d);c.add(Calendar.DAY_OF_YEAR,-1);}
        LinearLayout box=card();
        box.addView(statRow("近 7 天完成",week+" 道"));box.addView(statRow("近 30 天完成",month+" 道"));
        box.addView(statRow("近一年有记录天数",days+" 天"));box.addView(statRow("单日最高记录",best+" 道"));
        box.addView(statRow("近一年正确题数",allC+" 道"));box.addView(statRow("近一年错误题数",allW+" 道"));
        box.addView(statRow("累计新增题数",prefs.getInt(TOTAL,0)+" 道"));content.addView(box);
        gap(content,12);content.addView(label("提示：旧版数据没有正确/错误分类，因此不会被擅自算入正确率。",12,muted,false));
    }
    private View statRow(String left,String right){LinearLayout r=horizontal();TextView l=label(left,14,muted,false);r.addView(l,new LinearLayout.LayoutParams(0,dp(42),1));r.addView(label(right,15,ink,true));return r;}
    private void showSettings(){
        content.removeAllViews();section("设置");
        LinearLayout box=card();box.addView(statRow("每日刷题目标",prefs.getInt(GOAL,100)+" 道"));
        TextView goal=button("修改每日目标",blue,Color.WHITE,()->{
            EditText e=new EditText(this);e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setText(String.valueOf(prefs.getInt(GOAL,100)));
            new AlertDialog.Builder(this).setTitle("每日目标").setView(e).setNegativeButton("取消",null).setPositiveButton("保存",(d,w)->{try{int v=Integer.parseInt(e.getText().toString());if(v>0&&v<=100000){prefs.edit().putInt(GOAL,v).putInt(goalKey(new Date()),v).apply();showSettings();}else toast("请输入合理的目标");}catch(Exception ex){toast("请输入有效目标");}}).show();
        });box.addView(goal,lp(-1,46));content.addView(box);gap(content,12);
        TextView reset=button("重置今天的记录",red,Color.WHITE,()->new AlertDialog.Builder(this).setTitle("确定重置今天？")
            .setMessage("今天的正确数和错误数都会清零，并从累计新增题数中扣除；各科目的今日记录和累计数也会同步扣减。旧版未分类记录会保留。")
            .setNegativeButton("取消",null).setPositiveButton("重置",(d,w)->{
                Date now=new Date();int n=correct(now)+wrong(now);
                SharedPreferences.Editor editor=prefs.edit()
                    .putInt(correctKey(now),0).putInt(wrongKey(now),0)
                    .putInt(TOTAL,Math.max(0,prefs.getInt(TOTAL,0)-n));
                for(int i=0;i<SUBJECTS.length;i++){
                    int sc=subjectCorrect(i,now),sw=subjectWrong(i,now);
                    if(sc+sw<=0)continue;
                    editor.putInt(subjectCorrectKey(i,now),0).putInt(subjectWrongKey(i,now),0)
                        .putInt(subjectAllKey(i),Math.max(0,subjectTotal(i)-(sc+sw)))
                        .putInt(subjectCorrectAllKey(i),Math.max(0,prefs.getInt(subjectCorrectAllKey(i),0)-sc))
                        .putInt(subjectWrongAllKey(i),Math.max(0,prefs.getInt(subjectWrongAllKey(i),0)-sw));
                }
                editor.apply();showSettings();
            }).show());
        content.addView(reset,lp(-1,48));
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private class Ring extends View{
        Paint p=new Paint(3);int percent;Ring(Activity a,int v){super(a);percent=v;}
        protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight(),cx=w/2,cy=h/2,r=Math.min(w,h)*.39f;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(10));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(Color.rgb(235,239,247));c.drawCircle(cx,cy,r,p);
            p.setColor(blue);c.drawArc(new RectF(cx-r,cy-r,cx+r,cy+r),-90,percent*3.6f,false,p);
            p.setStyle(Paint.Style.FILL);p.setColor(ink);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(25));c.drawText(percent+"%",cx,cy+dp(8),p);
            p.setColor(muted);p.setTypeface(Typeface.DEFAULT);p.setTextSize(dp(10));c.drawText("目标完成率",cx,cy+dp(25),p);
        }
    }
}