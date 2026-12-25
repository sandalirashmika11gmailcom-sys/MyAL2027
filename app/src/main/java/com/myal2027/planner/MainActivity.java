package com.myal2027.planner;

import android.app.*;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.content.*;
import android.text.InputType;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    final int PURPLE=Color.rgb(116,83,174), LAV=Color.rgb(244,237,255), BG=Color.rgb(251,249,255), INK=Color.rgb(48,39,61), MUTED=Color.rgb(119,108,135);
    LinearLayout root, content, tabs; String selected="ජීව විද්‍යාව";
    String[] subjects={"ජීව විද්‍යාව","භෞතික විද්‍යාව","රසායන විද්‍යාව"};
    android.content.SharedPreferences prefs;
    @Override public void onCreate(Bundle b){super.onCreate(b); prefs=getSharedPreferences("planner",0); showHome();}
    TextView text(String s,int size,boolean bold,int color){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(null,Typeface.BOLD); t.setPadding(0,dp(3),0,dp(3)); return t; }
    int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void base(){ root=vertical();root.setBackgroundColor(BG); ScrollView sc=new ScrollView(this); content=vertical();content.setPadding(dp(18),dp(18),dp(18),dp(28));sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root); }
    void card(LinearLayout parent, View child){LinearLayout box=vertical();box.setPadding(dp(16),dp(13),dp(16),dp(13));box.setBackground(bg(Color.WHITE,18));box.addView(child);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);parent.addView(box,p);}
    void showHome(){base(); content.addView(text("මගේ A/L 2027",27,true,INK));content.addView(text("ඔයාගේ ඉලක්කයට දවසින් දවස ළං වෙන්න ✨",14,false,MUTED));
        LinearLayout count=vertical();count.setPadding(dp(17),dp(16),dp(17),dp(16));count.setBackground(bg(LAV,20));count.addView(text("විභාගයට ඉතිරි දවස්",15,true,PURPLE));String date=prefs.getString("exam_date", "2027-08-01");count.addView(text(daysLeft(date)+" දවස්",32,true,INK));Button setDate=button("විභාග දිනය සකසන්න");setDate.setOnClickListener(v->pickDate());count.addView(setDate);card(content,count);
        content.addView(text("ඔයාගේ විෂයන්",19,true,INK)); for(String s:subjects){LinearLayout row=horizontal();TextView name=text(s,17,true,INK);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));TextView prog=text(progress(s)+"%",16,true,PURPLE);row.addView(prog);Button open=button("විවෘත කරන්න");open.setOnClickListener(v->{selected=s;showSubject();});row.addView(open);card(content,row);}
        content.addView(text("අදට මතක තබාගන්න",18,true,INK));content.addView(text("කුඩා කොටසක් හරි අවසන් කරන්න. නිතරම ඉදිරියට යන්න!",14,false,MUTED));
    }
    Button button(String label){Button b=new Button(this);b.setText(label);b.setTextSize(12);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackground(bg(PURPLE,14));return b;}
    int daysLeft(String d){try{Date target=new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(d);long diff=target.getTime()-System.currentTimeMillis();return (int)Math.max(0,(diff+86400000L-1)/86400000L);}catch(Exception e){return 0;}}
    void pickDate(){Calendar c=Calendar.getInstance();new DatePickerDialog(this,(v,y,m,d)->{String val=String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d);prefs.edit().putString("exam_date",val).apply();showHome();},2027,7,1).show();}
    String key(String s){return "lessons_"+s;}
    JSONArray lessons(String s){try{return new JSONArray(prefs.getString(key(s),"[]"));}catch(Exception e){return new JSONArray();}}
    int progress(String s){JSONArray a=lessons(s);if(a.length()==0)return 0;int done=0;for(int i=0;i<a.length();i++)if(a.optJSONObject(i).optBoolean("done"))done++;return done*100/a.length();}
    void save(String s,JSONArray a){prefs.edit().putString(key(s),a.toString()).apply();}
    void showSubject(){base();LinearLayout head=horizontal();Button back=button("← ආපසු");back.setOnClickListener(v->showHome());head.addView(back);head.addView(text("   "+selected,21,true,INK));content.addView(head);JSONArray a=lessons(selected);content.addView(text("සම්පූර්ණයි: "+progress(selected)+"%",17,true,PURPLE));
        Button add=button("+ අලුත් පාඩම් කොටසක් එකතු කරන්න");add.setOnClickListener(v->addLesson());LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.bottomMargin=dp(12);content.addView(add,ap);
        if(a.length()==0)content.addView(text("තවම පාඩම් කොටස් එකතු කරලා නැහැ. ඉහළ බොත්තම ඔබලා පටන් ගන්න.",15,false,MUTED));
        for(int i=0;i<a.length();i++){final int ix=i;JSONObject o=a.optJSONObject(i);LinearLayout row=horizontal();CheckBox cb=new CheckBox(this);cb.setButtonTintList(android.content.res.ColorStateList.valueOf(PURPLE));cb.setChecked(o.optBoolean("done"));row.addView(cb);TextView label=text(o.optString("name"),16,false,INK);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));Button del=button("×");row.addView(del);cb.setOnCheckedChangeListener((b,checked)->{JSONArray now=lessons(selected);JSONObject lesson=now.optJSONObject(ix);if(lesson==null){Toast.makeText(this,"පාඩම යාවත්කාලීන කිරීමට නොහැකි විය.",Toast.LENGTH_LONG).show();return;}try{lesson.put("done",checked);save(selected,now);showSubject();}catch(JSONException e){Toast.makeText(this,"පාඩම යාවත්කාලීන කිරීමට නොහැකි විය.",Toast.LENGTH_LONG).show();}});del.setOnClickListener(v->{JSONArray now=lessons(selected);JSONArray n=new JSONArray();for(int j=0;j<now.length();j++)if(j!=ix)n.put(now.opt(j));save(selected,n);showSubject();});card(content,row);}
    }
    void addLesson(){EditText input=new EditText(this);input.setHint("උදා: සෛල බෙදීම - මූලික කොටස");input.setTextSize(16);new AlertDialog.Builder(this).setTitle("පාඩම් කොටසක් එකතු කරන්න").setView(input).setNegativeButton("අවලංගු",null).setPositiveButton("එකතු කරන්න",(d,w)->{String val=input.getText().toString().trim();if(!val.isEmpty()){JSONArray a=lessons(selected);JSONObject o=new JSONObject();try{o.put("name",val);o.put("done",false);a.put(o);}catch(Exception e){}save(selected,a);showSubject();}}).show();}
}
