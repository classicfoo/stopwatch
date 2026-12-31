package com.classicfoo.stopwatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** All source times are monotonic elapsed-realtime milliseconds, never wall clock. */
final class StopwatchMath {
    static final int MAX_LAPS = 1000;
    long accumulated, anchor;
    boolean running;
    final List<Long> laps = new ArrayList<>();

    long elapsed(long now) {
        long delta = running ? Math.max(0, now-anchor) : 0;
        return delta > Long.MAX_VALUE-accumulated ? Long.MAX_VALUE : accumulated+delta;
    }
    void start(long now){if(!running){anchor=now;running=true;}}
    void pause(long now){if(running){accumulated=elapsed(now);anchor=0;running=false;}}
    boolean lap(long now){
        if(!running || laps.size()>=MAX_LAPS)return false;
        long e=elapsed(now);
        long last=laps.isEmpty()?0:laps.get(laps.size()-1);
        if(e<=last)return false;
        laps.add(e);return true;
    }
    void reset(){running=false;accumulated=0;anchor=0;laps.clear();}
    long lapDuration(int i){return laps.get(i)-(i==0?0:laps.get(i-1));}
    long currentLap(long now){return elapsed(now)-(laps.isEmpty()?0:laps.get(laps.size()-1));}

    // A process restart keeps the original anchor. A device reboot invalidates it.
    void restore(long persistedAccumulated,long persistedAnchor,boolean persistedRunning,
                 long checkpoint,long previousBoot,long currentBoot,long now,List<Long> marks){
        reset(); long e=Math.max(0,checkpoint);
        accumulated=Math.max(0,persistedAccumulated);
        boolean sameBoot=previousBoot>=0&&previousBoot==currentBoot&&persistedAnchor>=0&&persistedAnchor<=now;
        running=persistedRunning&&sameBoot;anchor=running?persistedAnchor:0;
        if(persistedRunning&&!running)accumulated=Math.max(accumulated,e);
        long limit=elapsed(now);
        long previous=0;
        for(Long mark:marks){
            if(mark==null||mark<=previous||mark>limit||laps.size()>=MAX_LAPS)break;
            laps.add(mark);previous=mark;
        }
    }
    static String display(long millis){
        long cs=Math.max(0,millis)/10, seconds=cs/100, h=seconds/3600, m=seconds/60%60, s=seconds%60;
        return h>0?String.format(Locale.US,"%d:%02d:%02d.%02d",h,m,s,cs%100):
                   String.format(Locale.US,"%02d:%02d.%02d",m,s,cs%100);
    }
}
