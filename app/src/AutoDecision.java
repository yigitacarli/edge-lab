package com.edgecam.lab;

// No Android dependencies. Input is downsampled preview luma and sensor metadata.
final class AutoDecision {
    static final int W=96,H=72;
    private int[] previous=new int[W*H];
    private long lastSample=-1,stillSince=-1,lastLight=-1,lastPress=-1;
    private boolean dim;
    private int darkFrames;
    void light(long now,int iso,long ns){
        if(iso<=0||ns<=0)return;
        if(now-lastLight>450){invalidate();dim=false;darkFrames=0;}
        lastLight=now;
        // ISO times exposure in milliseconds, with separate entry and exit thresholds.
        double load=iso*(ns/1000000.0);
        if(load<13500){invalidate();dim=false;darkFrames=0;}
        else if(load>=21000){if(++darkFrames>=5)dim=true;}
        else darkFrames=0;
    }
    boolean needsMotion(){return dim;}
    void invalidate(){lastSample=stillSince=-1;}
    void sample(long now,int[] y){
        if(!dim){invalidate();return;}
        boolean reset=lastSample<0||now-lastSample>360;
        int sum=0;
        for(int i=0;i<y.length;i++)sum+=y[i]-previous[i];
        int drift=sum/y.length;
        int changed=0,peak=0;
        for(int row=0;row<H;row+=8)for(int col=0;col<W;col+=8){
            int count=0;
            for(int r=row;r<row+8;r++)for(int c=col;c<col+8;c++){
                int i=r*W+c;
                if(Math.abs(y[i]-previous[i]-drift)>18)count++;
            }
            changed+=count;peak=Math.max(peak,count);
        }
        if(reset||Math.abs(drift)>10||changed>y.length/32||peak>=24)stillSince=now;
        System.arraycopy(y,0,previous,0,y.length);lastSample=now;
    }
    boolean useStill(long now,boolean focused){
        boolean repeat=lastPress>=0&&now-lastPress<1250;
        lastPress=now;
        return !repeat&&focused&&dim&&now-lastLight<=350&&lastSample>=0&&now-lastSample<=270
                &&stillSince>=0&&now-stillSince>=650;
    }
}