package com.classicfoo.stopwatch;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import org.json.JSONArray;
import java.util.ArrayList;

public final class MainActivity extends Activity {
    private static final int BG=0xfffafaf8,INK=0xff151515,MUTED=0xff676767,LINE=0xffdededb,RED=0xffc92b35;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final StopwatchMath watch=new StopwatchMath();
    private long boot;
    private boolean visible;
    private TextView time,currentLap,lapTitle,empty,mode;
    private Button reset,lap,toggle;
    private Dial dial;
    private LinearLayout lapRows;
    private final Runnable ticker=new Runnable(){@Override public void run(){if(visible){updateClock();handler.postDelayed(this,32);}}};
    int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return t;
    }
    LinearLayout column(){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.VERTICAL);return r;}
    LinearLayout row(){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER_VERTICAL);return r;}
    void spacer(LinearLayout root,int h){root.addView(new View(this),new LinearLayout.LayoutParams(1,dp(h)));}
    void weighted(LinearLayout r,View v,float weight,int right){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,weight);p.rightMargin=dp(right);r.addView(v,p);}
    GradientDrawable box(int color,int border,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));if(border!=0)g.setStroke(dp(1),border);return g;}
    Button button(String label,boolean primary,Runnable action){
        Button b=new Button(this);b.setAllCaps(false);b.setText(label);b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setTextColor(primary?Color.WHITE:INK);b.setMinHeight(dp(54));b.setMinimumHeight(dp(54));b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(8),0,dp(8),0);b.setStateListAnimator(null);b.setElevation(0);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(primary?0x33ffffff:0x18000000),box(primary?INK:BG,primary?0:LINE,28),null));b.setOnClickListener(v->action.run());return b;
    }
    void rule(LinearLayout r){View v=new View(this);v.setBackgroundColor(LINE);r.addView(v,new LinearLayout.LayoutParams(-1,dp(1)));}
    long now(){return SystemClock.elapsedRealtime();}
    SharedPreferences prefs(){return getSharedPreferences("stopwatch",MODE_PRIVATE);}
    void load(){
        boot=Settings.Global.getInt(getContentResolver(),Settings.Global.BOOT_COUNT,-1);
        SharedPreferences p=prefs();ArrayList<Long> laps=new ArrayList<>();
        try{JSONArray a=new JSONArray(p.getString("laps","[]"));for(int i=0;i<a.length();i++)laps.add(a.getLong(i));}catch(Exception ignored){}
        watch.restore(p.getLong("accumulated",0),p.getLong("anchor",0),p.getBoolean("running",false),p.getLong("checkpoint",0),p.getLong("boot",-2),boot,now(),laps);
        save();
    }
    boolean save(){JSONArray a=new JSONArray();for(long mark:watch.laps)a.put(mark);
        return prefs().edit().putLong("accumulated",watch.accumulated).putLong("anchor",watch.anchor).putBoolean("running",watch.running).putLong("checkpoint",watch.elapsed(now())).putLong("boot",boot).putString("laps",a.toString()).commit();}
    void persist(){if(!save())Toast.makeText(this,"Could not save stopwatch state.",Toast.LENGTH_SHORT).show();}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);load();
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
        LinearLayout root=column();root.setPadding(dp(22),dp(20),dp(22),dp(24));scroll.addView(root,new ScrollView.LayoutParams(-1,-2));
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets safe=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(safe.left,safe.top,safe.right,safe.bottom);return insets;});
        setContentView(scroll);
        LinearLayout header=row();weighted(header,text("Stopwatch",31,INK,true),1,8);
        mode=text("",13,MUTED,false);header.addView(mode);root.addView(header);
        spacer(root,14);
        dial=new Dial();LinearLayout.LayoutParams dialP=new LinearLayout.LayoutParams(-1,-2);dialP.gravity=Gravity.CENTER_HORIZONTAL;root.addView(dial,dialP);
        spacer(root,8);
        time=text("00:00.00",47,INK,false);time.setGravity(Gravity.CENTER);time.setSingleLine(true);time.setFontFeatureSettings("tnum");time.setAutoSizeTextTypeUniformWithConfiguration(24,47,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        root.addView(time,new LinearLayout.LayoutParams(-1,dp(65)));
        currentLap=text("",14,MUTED,false);currentLap.setGravity(Gravity.CENTER);currentLap.setFontFeatureSettings("tnum");root.addView(currentLap);
        spacer(root,23);
        LinearLayout controls=row();
        reset=button("Reset",false,()->{watch.reset();persist();updateAll();});
        lap=button("Lap",false,()->{if(watch.lap(now())){persist();updateAll();}});
        toggle=button("Start",true,()->{long n=now();if(watch.running)watch.pause(n);else watch.start(n);persist();updateAll();});
        weighted(controls,reset,1,10);weighted(controls,lap,1,10);weighted(controls,toggle,1.45f,0);root.addView(controls);
        spacer(root,28);
        lapTitle=text("Laps",19,INK,true);root.addView(lapTitle);spacer(root,10);rule(root);
        LinearLayout table=row();
        weighted(table,text("Lap",12,MUTED,true),.6f,0);
        TextView split=text("Lap time",12,MUTED,true);split.setGravity(Gravity.END);weighted(table,split,1.25f,0);
        TextView total=text("Total time",12,MUTED,true);total.setGravity(Gravity.END);weighted(table,total,1.25f,0);
        table.setPadding(0,dp(12),0,dp(12));root.addView(table);
        lapRows=column();root.addView(lapRows);
        empty=text("Record a lap while the stopwatch is running.",14,MUTED,false);empty.setGravity(Gravity.CENTER);empty.setPadding(0,dp(20),0,dp(16));root.addView(empty);
        updateAll();
    }
    private void enable(Button b,boolean on){b.setEnabled(on);b.setAlpha(on?1f:.42f);}
    private void updateAll(){
        toggle.setText(watch.running?"Pause":watch.accumulated>0?"Resume":"Start");
        mode.setText(watch.running?"● Running":watch.accumulated>0?"Paused":"Ready");
        enable(reset,!watch.running&&(watch.accumulated>0||!watch.laps.isEmpty()));
        enable(lap,watch.running&&watch.laps.size()<StopwatchMath.MAX_LAPS);
        lapRows.removeAllViews();lapTitle.setText(watch.laps.isEmpty()?"Laps":"Laps  ·  "+watch.laps.size());empty.setVisibility(watch.laps.isEmpty()?View.VISIBLE:View.GONE);
        for(int i=watch.laps.size()-1;i>=0;i--){
            rule(lapRows);LinearLayout r=row();r.setPadding(0,dp(12),0,dp(12));
            weighted(r,text(String.format(java.util.Locale.US,"%02d",i+1),14,INK,true),.6f,0);
            TextView split=text(StopwatchMath.display(watch.lapDuration(i)),14,INK,false);split.setFontFeatureSettings("tnum");split.setGravity(Gravity.END);weighted(r,split,1.25f,0);
            TextView total=text(StopwatchMath.display(watch.laps.get(i)),14,MUTED,false);total.setFontFeatureSettings("tnum");total.setGravity(Gravity.END);weighted(r,total,1.25f,0);
            lapRows.addView(r);
        }
        updateClock();
    }
    private void updateClock(){
        long n=now(),e=watch.elapsed(n);time.setText(StopwatchMath.display(e));dial.setValue(e);
        currentLap.setText(watch.laps.isEmpty()?"": "Current lap  "+StopwatchMath.display(watch.currentLap(n)));
        currentLap.setVisibility(watch.laps.isEmpty()?View.GONE:View.VISIBLE);
    }
    @Override protected void onResume(){super.onResume();visible=true;updateAll();handler.removeCallbacks(ticker);handler.post(ticker);}
    @Override protected void onPause(){visible=false;handler.removeCallbacks(ticker);persist();super.onPause();}
    @Override protected void onStop(){save();super.onStop();}
    private final class Dial extends View{
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);long elapsed;
        Dial(){super(MainActivity.this);setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
        void setValue(long value){elapsed=value;invalidate();}
        @Override protected void onMeasure(int w,int h){int size=Math.min(MeasureSpec.getSize(w),dp(344));setMeasuredDimension(size,size);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)-dp(5);if(r<=0)return;
            float outer=r-dp(1.5f),band=r*.10f,arcR=outer-band/2;
            float fraction=(elapsed%60000)/60000f;
            p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.BUTT);p.setStrokeWidth(band);p.setColor(0xffd3d3d0);
            if(fraction>0)c.drawArc(new RectF(x-arcR,y-arcR,x+arcR,y+arcR),-90,360*fraction,false,p);
            for(int i=0;i<120;i++){double a=i*2*Math.PI/120-Math.PI/2;float vx=(float)Math.cos(a),vy=(float)Math.sin(a);
                boolean major=i%10==0,second=i%2==0;float inner=outer-r*(major?.115f:second?.075f:.045f);
                p.setStrokeWidth(dp(major?1.5f:second?1.05f:.65f));p.setColor(major?0xff777777:0xffbdbdb9);
                c.drawLine(x+vx*inner,y+vy*inner,x+vx*outer,y+vy*outer,p);
                if(major){p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(r*.078f);p.setColor(MUTED);float label=outer-r*.215f;
                    c.drawText(Integer.toString(i/2),x+vx*label,y+vy*label-(p.ascent()+p.descent())/2,p);p.setStyle(Paint.Style.STROKE);}
            }
            double a=fraction*2*Math.PI-Math.PI/2;float ax=(float)Math.cos(a),ay=(float)Math.sin(a);
            p.setColor(RED);p.setStrokeWidth(dp(2.1f));p.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(x-ax*r*.075f,y-ay*r*.075f,x+ax*outer,y+ay*outer,p);
            p.setStyle(Paint.Style.FILL);p.setColor(BG);c.drawCircle(x,y,dp(4),p);p.setStyle(Paint.Style.STROKE);p.setColor(RED);p.setStrokeWidth(dp(1.8f));c.drawCircle(x,y,dp(4),p);
        }
    }
}
