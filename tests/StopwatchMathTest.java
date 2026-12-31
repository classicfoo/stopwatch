package com.classicfoo.stopwatch;
import java.util.List;
public final class StopwatchMathTest {
    static void eq(long expected,long n){if(expected!=n)throw new AssertionError(expected+" != "+n);}
    static void yes(boolean condition){if(!condition)throw new AssertionError();}
    public static void main(String[] args){
        StopwatchMath s=new StopwatchMath();
        eq(0,s.elapsed(1000));yes(!s.lap(1000));
        s.start(1000);s.start(2000);eq(2000,s.elapsed(3000));
        yes(s.lap(3000));yes(!s.lap(3000));eq(2000,s.lapDuration(0));
        s.pause(3500);eq(2500,s.elapsed(9000));yes(!s.lap(9000));
        s.start(9000);yes(s.lap(10000));eq(3500,s.elapsed(10000));eq(1500,s.lapDuration(1));
        eq(1000,s.currentLap(11000));
        StopwatchMath restored=new StopwatchMath();
        restored.restore(s.accumulated,s.anchor,s.running,s.elapsed(10000),42,42,11000,s.laps);
        yes(restored.running);eq(4500,restored.elapsed(11000));eq(1000,restored.currentLap(11000));
        restored.restore(s.accumulated,s.anchor,s.running,s.elapsed(10000),42,43,100,s.laps);
        yes(!restored.running);eq(3500,restored.elapsed(100000));eq(2,restored.laps.size());
        restored.restore(2500,0,false,2500,42,43,100,List.of(2000L));yes(!restored.running);eq(2500,restored.elapsed(10000));
        s.reset();eq(0,s.elapsed(1000));eq(0,s.laps.size());yes(!s.running);
        yes(StopwatchMath.display(0).equals("00:00.00"));yes(StopwatchMath.display(61567).equals("01:01.56"));
        yes(StopwatchMath.display(3661009).equals("1:01:01.00"));
        for(int i=0;i<1000;i++){s.start(1000);yes(s.lap(1001+i));}
        yes(!s.lap(3000));
        System.out.println("Stopwatch timing, pause/resume, splits, persistence, reboot and limits passed.");
    }
}
