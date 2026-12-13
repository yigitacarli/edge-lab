package com.edgecam.lab;
import java.util.Arrays;
public class AutoDecisionTest {
    static final int N=96*72;
    static int[] solid(int v){int[] a=new int[N];Arrays.fill(a,v);return a;}
    static AutoDecision stable(){
        AutoDecision d=new AutoDecision();
        for(int i=0;i<=10;i++){
            d.light(125*i,1200,30000000);
            d.sample(125*i,solid(90+i%2));
        }
        return d;
    }
    static void check(String name,boolean ok){if(!ok)throw new AssertionError(name);System.out.println("PASS "+name);}
    public static void main(String[] args){
        AutoDecision d=stable();
        check("dim stable",d.useStill(1250,true));
        d.light(1375,1300,30000000);d.sample(1375,solid(90));
        check("repeat",!d.useStill(1375,true));
        check("focus searching",!stable().useStill(1250,false));
        check("missing",!new AutoDecision().useStill(1250,true));
        check("stale",!stable().useStill(1800,true));
        d=stable();d.light(1300,100,8000000);
        check("daylight",!d.useStill(1300,true));
        d=stable();d.light(1300,800,20000000);
        check("hysteresis",d.useStill(1300,true));
        int[] frame=solid(90);
        for(int i=0;i<8;i++)Arrays.fill(frame,i*96,i*96+5,150);
        d=stable();d.sample(1375,frame);
        check("moving detail",!d.useStill(1375,true));
        d=stable();d.sample(1375,solid(128));
        check("light jump",!d.useStill(1375,true));
        d=stable();d.invalidate();
        check("new focus point",!d.useStill(1250,true));
        d=stable();d.sample(1375,frame);
        for(int i=12;i<=18;i++){d.light(i*125,1400,30000000);d.sample(i*125,frame);}
        check("motion stopped",d.useStill(2250,true));
    }
}