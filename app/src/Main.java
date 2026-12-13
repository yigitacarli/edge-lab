package com.edgecam.lab;
import android.app.Activity;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.*;
import android.hardware.camera2.params.MeteringRectangle;
import android.media.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import android.util.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.Executors;
import static android.hardware.camera2.CaptureRequest.*;

public class Main extends Activity implements SurfaceHolder.Callback {
    final Handler h=new Handler(Looper.getMainLooper());
    final java.util.concurrent.ExecutorService io=Executors.newSingleThreadExecutor();
    final int gold=0xffffd574;
    SurfaceView preview;
    FrameLayout frame;
    TextView status,ring,ev,shutter;
    CameraDevice camera;
    CameraCaptureSession session;
    CameraCharacteristics info;
    ImageReader reader;
    CaptureRequest.Builder live;
    boolean resumed,opening,busy;
    int generation,angle,comp;
    OrientationEventListener orientation;
    boolean locked,wantLock,pending,settled,drag,held;
    int revision,stillAngle;
    float downX,downY,anchor;
    long pressed,pressNs;
    TextView badge;
    final Runnable lockDeadline=()->{
        if(wantLock){wantLock=false;message("Odak kilitlenemedi",true);}
    };
    final Runnable hold=()->{
        if(session==null||busy)return;
        held=true;focus(downX,downY);wantLock=true;
        preview.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        h.postDelayed(lockDeadline,1600);
    };
    boolean touch(View v,MotionEvent e){
        float y=e.getY();
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                drag=held=false;downX=e.getX();downY=anchor=y;
                h.postDelayed(hold,480);break;
            case MotionEvent.ACTION_MOVE:
                if(Math.abs(y-downY)>dp(10)){drag=true;h.removeCallbacks(hold);}
                if(drag&&!busy){
                    int ticks=(int)((anchor-y)/dp(28));
                    if(ticks!=0){expose(ticks);anchor-=ticks*dp(28);}
                }break;
            case MotionEvent.ACTION_UP:
                h.removeCallbacks(hold);
                if(!drag&&!held&&!busy){
                    if(locked||wantLock)reset.run();else focus(e.getX(),y);
                }break;
            case MotionEvent.ACTION_CANCEL:h.removeCallbacks(hold);break;
        }
        return true;
    }
    int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    TextView label(String s,int size,int color){
        TextView t=new TextView(this); t.setText(s); t.setGravity(Gravity.CENTER);
        t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.create("sans-serif-medium",0));return t;
    }
    GradientDrawable shape(int fill,int stroke,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(2),stroke);return d;
    }
    LinearLayout row(LinearLayout p,int height){
        LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER);p.addView(r,-1,dp(height));return r;
    }
    void space(LinearLayout p){p.addView(new View(this),new LinearLayout.LayoutParams(0,0,1));}
    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff0b0c0e);setContentView(root);
        root.setOnApplyWindowInsetsListener((v,i)->{
            Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(a.left,a.top,a.right,a.bottom);return i;});
        LinearLayout head=row(root,48);head.setPadding(dp(20),0,dp(20),0);
        TextView brand=label("EDGE",14,Color.WHITE);brand.setLetterSpacing(.19f);head.addView(brand);
        space(head);
        head.addView(label("4 : 3     •     12 MP",12,0xffdadbdf));
        space(root);
        frame=new FrameLayout(this);root.addView(frame,-1,getResources().getDisplayMetrics().widthPixels*4/3);
        preview=new SurfaceView(this);frame.addView(preview,-1,-1);
        ring=label("",1,gold);ring.setBackground(shape(0,gold,10));ring.setVisibility(View.INVISIBLE);
        frame.addView(ring,dp(58),dp(58));
        status=label("Kamera açılıyor",12,Color.WHITE);status.setBackground(shape(0x99000000,0,20));
        status.setPadding(dp(14),dp(6),dp(14),dp(6));
        FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        sp.topMargin=dp(16);frame.addView(status,sp);
        preview.getHolder().setFixedSize(1440,1080);preview.getHolder().addCallback(this);
        badge=label("AE / AF KİLİDİ",12,Color.BLACK);badge.setBackground(shape(gold,0,8));
        badge.setVisibility(View.GONE);
        FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(dp(116),dp(30),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        bp.bottomMargin=dp(16);frame.addView(badge,bp);
        preview.setOnTouchListener(this::touch);
        space(root);
        LinearLayout controls=row(root,50);
        TextView minus=label("−",23,Color.WHITE),plus=label("+",22,Color.WHITE);
        ev=label("☀   0.0 EV",14,gold);ev.setBackground(shape(0xff222429,0,24));
        controls.addView(minus,dp(56),dp(48));controls.addView(ev,dp(112),dp(38));controls.addView(plus,dp(56),dp(48));
        minus.setOnClickListener(v->expose(-1));plus.setOnClickListener(v->expose(1));ev.setOnClickListener(v->expose(0));
        LinearLayout bottom=row(root,100);
        shutter=label("",10,Color.WHITE);shutter.setContentDescription("Fotoğraf çek");
        shutter.setBackground(shape(0,Color.WHITE,48));shutter.setPadding(dp(6),dp(6),dp(6),dp(6));
        FrameLayout button=new FrameLayout(this);button.addView(shutter,-1,-1);
        View center=new View(this);center.setBackground(shape(Color.WHITE,0,40));
        button.addView(center,new FrameLayout.LayoutParams(dp(64),dp(64),Gravity.CENTER));
        bottom.addView(button,dp(78),dp(78));shutter.setOnClickListener(v->shoot());
        TextView mode=label("1×    FOTOĞRAF",11,gold);mode.setLetterSpacing(.12f);root.addView(mode,-1,dp(32));
        orientation=new OrientationEventListener(this){public void onOrientationChanged(int a){
            if(a>=0 && Math.abs(a-90*((a+45)/90))<32)angle=((a+45)/90*90)%360;}};
        if(checkSelfPermission("android.permission.CAMERA")!=0)requestPermissions(new String[]{"android.permission.CAMERA"},1);
    }
    final Runnable hide=()->status.setVisibility(View.INVISIBLE);
    void message(String s,boolean brief){h.removeCallbacks(hide);status.setText(s);status.setVisibility(View.VISIBLE);if(brief)h.postDelayed(hide,1600);}
    void fail(Exception e){Log.e("EdgeLab","Camera",e);message("Kamera açılamadı · Yeniden denemek için dokun",false);
        status.setOnClickListener(v->{close();start();});}
    public void onRequestPermissionsResult(int n,String[] p,int[] r){super.onRequestPermissionsResult(n,p,r);
        if(r.length>0&&r[0]==0)start();else message("Kamera izni gerekli",false);}
    protected void onResume(){super.onResume();resumed=true;orientation.enable();start();}
    protected void onPause(){resumed=false;orientation.disable();close();super.onPause();}
    protected void onDestroy(){io.shutdown();super.onDestroy();}
    public void surfaceCreated(SurfaceHolder s){}
    public void surfaceChanged(SurfaceHolder s,int f,int w,int z){start();}
    public void surfaceDestroyed(SurfaceHolder s){close();}
    boolean buffered=true,usingBuffer;
    AutoDecision scene=new AutoDecision();
    final Runnable watch=this::sampleMotion;
    final int[] pixels=new int[AutoDecision.W*AutoDecision.H*16];
    void sampleMotion(){
        if(session==null||writer==null)return;
        if(!scene.needsMotion()||busy){
            scene.invalidate();h.postDelayed(watch,150);return;
        }
        final int token=generation;
        final int rev=revision;
        final Bitmap small=Bitmap.createBitmap(AutoDecision.W*4,AutoDecision.H*4,Bitmap.Config.ARGB_8888);
        try{
            PixelCopy.request(preview.getHolder().getSurface(),small,code->{
                if(token!=generation){small.recycle();return;}
                if(code==PixelCopy.SUCCESS&&rev==revision&&!busy){
                    int[] y=new int[AutoDecision.W*AutoDecision.H];
                    final int stride=AutoDecision.W*4;
                    small.getPixels(pixels,0,stride,0,0,stride,AutoDecision.H*4);
                    // Average 4x4 blocks before motion detection to suppress high ISO noise.
                    for(int i=0;i<y.length;i++){
                        int base=(i/AutoDecision.W)*4*stride+(i%AutoDecision.W)*4;
                        int total=0;
                        for(int j=0;j<4;j++)for(int k=0;k<4;k++){
                            int c=pixels[base+j*stride+k];
                            total+=54*Color.red(c)+183*Color.green(c)+19*Color.blue(c);
                        }
                        y[i]=total>>12;
                    }
                    scene.sample(SystemClock.elapsedRealtime(),y);
                }else scene.invalidate();
                Arrays.fill(pixels,0);small.recycle();h.postDelayed(watch,120);
            },h);
        }catch(IllegalArgumentException e){
            small.recycle();scene.invalidate();h.postDelayed(watch,250);
        }
    }
    void recover(Exception e){
        if(!buffered){fail(e);return;}
        Log.w("EdgeLab","Standard fallback",e);
        buffered=false;close();
        message("Kamera hazırlanıyor",true);h.postDelayed(this::start,200);
    }
    ImageReader buffer;
    ImageWriter writer;
    final Map<Long,TotalCaptureResult> results=new LinkedHashMap<>();
    final Map<Long,Image> frames=new LinkedHashMap<>();
    void match(){
        while(results.size()>6)results.remove(results.keySet().iterator().next());
        while(frames.size()>3)frames.remove(frames.keySet().iterator().next()).close();
        if(!pending||!usingBuffer||writer==null)return;
        for(long time:frames.keySet()){
            TotalCaptureResult meta=results.get(time);
            // SENSOR_TIMESTAMP uses the phone's elapsedRealtimeNanos clock.
            if(meta==null||time<pressNs-15000000L)continue;
            // For a fresh tap, give active AF a bounded chance to land.
            if(time<pressNs+125000000L){
                Integer af=meta.get(CaptureResult.CONTROL_AF_STATE);
                if(Objects.equals(af,CONTROL_AF_STATE_ACTIVE_SCAN)||
                    (live.get(CONTROL_AF_MODE)==CONTROL_AF_MODE_AUTO&&!Objects.equals(af,CONTROL_AF_STATE_FOCUSED_LOCKED)))continue;
            }
            try{
                CaptureRequest.Builder b=camera.createReprocessCaptureRequest(meta);
                b.addTarget(reader.getSurface());
                b.set(JPEG_ORIENTATION,(info.get(CameraCharacteristics.SENSOR_ORIENTATION)+stillAngle)%360);
                b.set(JPEG_QUALITY,(byte)95);
                Image image=frames.remove(time);
                try{writer.queueInputImage(image);}catch(Exception e){image.close();throw e;}
                session.capture(b.build(),new CameraCaptureSession.CaptureCallback(){
                    public void onCaptureFailed(CameraCaptureSession s,CaptureRequest q,CaptureFailure reason){
                        if(s==session&&busy){pending=true;captureNow();}
                    }
                },h);
                shutter.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                Log.i("EdgeLab","sensorMs="+(time-pressNs)/1000000+" submitMs="+(SystemClock.elapsedRealtime()-pressed)+" iso="+meta.get(CaptureResult.SENSOR_SENSITIVITY)+" exp="+meta.get(CaptureResult.SENSOR_EXPOSURE_TIME));
                pending=false;h.removeCallbacks(deadline);
            }catch(Exception e){Log.e("EdgeLab","reprocess",e);captureNow();}
            return;
        }
    }
    void close(){
        generation++;h.removeCallbacks(watch);scene=new AutoDecision();
        if(session!=null)session.close();
        if(writer!=null)writer.close();writer=null;
        for(Image im:frames.values())im.close();
        frames.clear();results.clear();if(buffer!=null)buffer.close();buffer=null;
        opening=false;h.removeCallbacks(hold);h.removeCallbacks(lockDeadline);
        locked=wantLock=settled=false;badge.setVisibility(View.GONE);h.removeCallbacks(reset);ring.setVisibility(View.INVISIBLE);
        if(camera!=null)camera.close();if(reader!=null)reader.close();
        session=null;camera=null;live=null;reader=null;ready();
    }
    void start(){
        if(!resumed||opening||camera!=null||!preview.getHolder().getSurface().isValid()||checkSelfPermission("android.permission.CAMERA")!=0)return;
        final int token=++generation;opening=true;
        try{
            CameraManager m=getSystemService(CameraManager.class);
            String id="0";info=m.getCameraCharacteristics(id);
            m.openCamera(id,new CameraDevice.StateCallback(){
                public void onOpened(CameraDevice c){
                    if(token!=generation){c.close();return;}camera=c;opening=false;
                    try{
                        Surface s=preview.getHolder().getSurface();
                        reader=ImageReader.newInstance(4000,3000,ImageFormat.JPEG,2);
                        reader.setOnImageAvailableListener(r->{if(token==generation)save(r);},h);
                        live=c.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);live.addTarget(s);
                        live.set(CONTROL_AE_TARGET_FPS_RANGE,new Range<>(15,30));
                        live.set(CONTROL_AF_MODE,CONTROL_AF_MODE_CONTINUOUS_PICTURE);
                        CameraCaptureSession.StateCallback cb=new CameraCaptureSession.StateCallback(){
                            public void onConfigured(CameraCaptureSession ss){
                                if(token!=generation){ss.close();return;}
                                session=ss;
                                try{
                                    if(buffered)writer=ImageWriter.newInstance(ss.getInputSurface(),2);
                                    status.setOnClickListener(null);hide.run();expose(0);
                                    if(writer!=null)h.post(watch);
                                    Log.i("EdgeLab","Preview ready buffered="+buffered);
                                }catch(Exception e){recover(e);}
                            }
                            public void onConfigureFailed(CameraCaptureSession ss){if(token==generation)recover(new Exception("session"));}
                        };
                        if(!buffered){c.createCaptureSession(Arrays.asList(s,reader.getSurface()),cb,h);return;}
                        buffer=ImageReader.newInstance(4000,3000,ImageFormat.PRIVATE,6);
                        buffer.setOnImageAvailableListener(r->{
                            if(token!=generation)return; Image im=r.acquireNextImage();if(im==null)return;
                            frames.put(im.getTimestamp(),im);match();
                        },h);
                        live.addTarget(buffer.getSurface());
                        c.createReprocessableCaptureSession(new android.hardware.camera2.params.InputConfiguration(4000,3000,ImageFormat.PRIVATE),Arrays.asList(s,reader.getSurface(),buffer.getSurface()),cb,h);
                    }catch(Exception e){recover(e);}
                }
                public void onDisconnected(CameraDevice c){onError(c,0);}
                public void onError(CameraDevice c,int e){c.close();if(token==generation){close();fail(new Exception("device "+e));}}
            },h);
        }catch(Exception e){opening=false;fail(e);}
    }
    final CameraCaptureSession.CaptureCallback feedback=new CameraCaptureSession.CaptureCallback(){
        public void onCaptureCompleted(CameraCaptureSession s,CaptureRequest q,TotalCaptureResult result){
            if(s!=session||!Integer.valueOf(revision).equals(q.getTag()))return;
            Integer af=result.get(CaptureResult.CONTROL_AF_STATE),ae=result.get(CaptureResult.CONTROL_AE_STATE);
            boolean sharp=Objects.equals(af,CONTROL_AF_STATE_FOCUSED_LOCKED)||Objects.equals(af,CONTROL_AF_STATE_PASSIVE_FOCUSED);
            boolean lit=Objects.equals(ae,CONTROL_AE_STATE_CONVERGED)||Objects.equals(ae,CONTROL_AE_STATE_LOCKED)||Objects.equals(ae,CONTROL_AE_STATE_FLASH_REQUIRED);
            settled=sharp&&lit;
            Integer iso=result.get(CaptureResult.SENSOR_SENSITIVITY);
            Long ns=result.get(CaptureResult.SENSOR_EXPOSURE_TIME);
            if(iso!=null&&ns!=null)scene.light(SystemClock.elapsedRealtime(),iso,ns);
            if(wantLock&&settled&&Objects.equals(af,CONTROL_AF_STATE_FOCUSED_LOCKED)){
                wantLock=false;locked=true;h.removeCallbacks(reset);h.removeCallbacks(lockDeadline);
                live.set(CONTROL_AE_LOCK,true);badge.setVisibility(View.VISIBLE);repeat();return;
            }
            if(writer!=null){
                results.put(result.get(CaptureResult.SENSOR_TIMESTAMP),result);match();
            }else if(pending&&settled)captureNow();
        }
    };
    void repeat(){
        try{scene.invalidate();settled=false;live.setTag(++revision);session.setRepeatingRequest(live.build(),feedback,h);}
        catch(Exception e){fail(e);}
    }
    void expose(int d){
        if(session==null||pending)return;
        float step=info.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_STEP).floatValue();
        comp=info.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE).clamp(d==0?0:comp+d*Math.max(1,Math.round(.33f/step)));
        live.set(CONTROL_AE_EXPOSURE_COMPENSATION,comp);repeat();
        ev.setText(String.format(Locale.US,"☀   %.1f EV",step*comp));
    }
    final Runnable reset=this::resetFocus;
    void resetFocus(){
        if(busy){h.postDelayed(reset,300);return;}
        locked=wantLock=false;badge.setVisibility(View.GONE);h.removeCallbacks(lockDeadline);
        ring.setVisibility(View.INVISIBLE);if(session==null)return;
        live.set(CONTROL_AE_LOCK,false);
        // Explicitly clear the previous tap region on HALs that retain omitted keys.
        MeteringRectangle[] clear={new MeteringRectangle(0,0,0,0,0)};
        live.set(CONTROL_AF_REGIONS,clear);live.set(CONTROL_AE_REGIONS,clear);
        live.set(CONTROL_AF_MODE,CONTROL_AF_MODE_CONTINUOUS_PICTURE);repeat();
    };
    void focus(float x,float y){
        if(session==null)return;
        wantLock=locked=false;h.removeCallbacks(lockDeadline);badge.setVisibility(View.GONE);
        live.set(CONTROL_AE_LOCK,false);
        Rect a=info.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
        int w=preview.getWidth(),z=preview.getHeight(),r=a.width()/18;
        int cx=Math.max(a.left+r,Math.min(a.right-r,a.left+(int)(y/z*a.width())));
        int cy=Math.max(a.top+r,Math.min(a.bottom-r,a.top+(int)((1-x/w)*a.height())));
        MeteringRectangle[] box={new MeteringRectangle(cx-r,cy-r,2*r,2*r,950)};
        ring.setX(Math.max(0,Math.min(w-dp(58),x-dp(29))));ring.setY(Math.max(0,Math.min(z-dp(58),y-dp(29))));
        ring.setVisibility(View.VISIBLE);h.removeCallbacks(reset);h.postDelayed(reset,3500);
        try{
            if(info.get(CameraCharacteristics.CONTROL_MAX_REGIONS_AF)>0)live.set(CONTROL_AF_REGIONS,box);
            if(info.get(CameraCharacteristics.CONTROL_MAX_REGIONS_AE)>0){
                // Meter a wider patch than the AF target to damp exposure jumps.
                int side=a.height()/2;
                int left=Math.max(a.left,Math.min(a.right-side,cx-side/2));
                int top=Math.max(a.top,Math.min(a.bottom-side,cy-side/2));
                live.set(CONTROL_AE_REGIONS,new MeteringRectangle[]{new MeteringRectangle(left,top,side,side,650)});
            }
            live.set(CONTROL_AF_MODE,CONTROL_AF_MODE_AUTO);
            live.set(CONTROL_AF_TRIGGER,CONTROL_AF_TRIGGER_CANCEL);session.capture(live.build(),null,h);
            live.set(CONTROL_AF_TRIGGER,CONTROL_AF_TRIGGER_START);session.capture(live.build(),null,h);
            live.set(CONTROL_AF_TRIGGER,CONTROL_AF_TRIGGER_IDLE);repeat();
        }catch(Exception e){fail(e);}
    }
    final Runnable timeout=()->{ready();message("Çekim zaman aşımına uğradı",true);};
    final Runnable deadline=this::captureNow;
    void ready(){busy=pending=false;h.removeCallbacks(deadline);shutter.setAlpha(1);h.removeCallbacks(timeout);}
    void shoot(){
        if(session==null||busy)return;busy=true;shutter.setAlpha(.35f);h.postDelayed(timeout,7000);
        pending=true;pressNs=SystemClock.elapsedRealtimeNanos();pressed=SystemClock.elapsedRealtime();stillAngle=angle;
        usingBuffer=writer!=null&&!scene.useStill(pressed,settled);
        Log.i("EdgeLab","auto="+(usingBuffer?"buffer":"still")+" dim="+scene.needsMotion()+" settled="+settled);
        if(usingBuffer){h.postDelayed(deadline,360);match();}
        else if(settled)captureNow();else h.postDelayed(deadline,240);
    }
    void captureNow(){
        if(!pending||session==null)return;
        pending=false;h.removeCallbacks(deadline);
        Log.i("EdgeLab","focusWaitMs="+(SystemClock.elapsedRealtime()-pressed)+" settled="+settled);
        try{
            CaptureRequest.Builder b=camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
            b.addTarget(reader.getSurface());b.set(CONTROL_AF_MODE,live.get(CONTROL_AF_MODE));
            b.set(CONTROL_AE_REGIONS,live.get(CONTROL_AE_REGIONS));b.set(CONTROL_AF_REGIONS,live.get(CONTROL_AF_REGIONS));
            b.set(CONTROL_AE_EXPOSURE_COMPENSATION,comp);
            b.set(CONTROL_AE_LOCK,locked);
            b.set(CONTROL_AWB_MODE,CONTROL_AWB_MODE_AUTO);
            if(Boolean.TRUE.equals(info.get(CameraCharacteristics.CONTROL_AWB_LOCK_AVAILABLE)))b.set(CONTROL_AWB_LOCK,true);
            b.set(JPEG_ORIENTATION,(info.get(CameraCharacteristics.SENSOR_ORIENTATION)+stillAngle)%360);
            b.set(JPEG_QUALITY,(byte)95);
            session.capture(b.build(),new CameraCaptureSession.CaptureCallback(){
                public void onCaptureCompleted(CameraCaptureSession s,CaptureRequest q,TotalCaptureResult r){
                    Log.i("EdgeLab","iso="+r.get(CaptureResult.SENSOR_SENSITIVITY)+" expNs="+r.get(CaptureResult.SENSOR_EXPOSURE_TIME));
                }
                public void onCaptureStarted(CameraCaptureSession s,CaptureRequest q,long t,long n){
                    if(s==session){shutter.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        Log.i("EdgeLab","sensorMs="+((t-pressNs)/1000000)+" startCallbackMs="+(SystemClock.elapsedRealtime()-pressed));}
                }
                public void onCaptureFailed(CameraCaptureSession s,CaptureRequest q,CaptureFailure f){
                    if(s==session){ready();message("Çekim başarısız",true);}
                }
            },h);
        }catch(Exception e){ready();message("Çekim başarısız",true);Log.e("EdgeLab","capture",e);}
    }
    void save(ImageReader r){
        try(Image im=r.acquireNextImage()){
            if(im==null||!busy)return;java.nio.ByteBuffer buf=im.getPlanes()[0].getBuffer();
            byte[] data=new byte[buf.remaining()];buf.get(data);h.removeCallbacks(timeout);
            final int token=generation;
            Log.i("EdgeLab","jpegMs="+(SystemClock.elapsedRealtime()-pressed)+" bytes="+data.length);
            io.execute(()->{
                ContentResolver cr=getContentResolver();Uri uri=null;
                try{
                    ContentValues v=new ContentValues();v.put(MediaStore.MediaColumns.DISPLAY_NAME,"Edge_"+System.currentTimeMillis()+".jpg");
                    v.put(MediaStore.MediaColumns.MIME_TYPE,"image/jpeg");v.put(MediaStore.MediaColumns.RELATIVE_PATH,"DCIM/EdgeCamLab");v.put(MediaStore.MediaColumns.IS_PENDING,1);
                    uri=cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);
                    try(OutputStream out=cr.openOutputStream(uri)){out.write(data);}
                    v.clear();v.put(MediaStore.MediaColumns.IS_PENDING,0);if(cr.update(uri,v,null,null)!=1)throw new IOException("Publish failed");
                    h.post(()->{if(token!=generation)return;ready();message("Kaydedildi",true);});
                }catch(Exception e){Log.e("EdgeLab","save",e);h.post(()->{if(token!=generation)return;ready();message("Kaydedilemedi",true);});
                    if(uri!=null)cr.delete(uri,null,null);}
            });
        }
    }
}
