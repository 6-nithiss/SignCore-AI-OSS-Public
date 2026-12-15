package org.signcore.oss;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.activity.ComponentActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import org.signcore.oss.practice.Motion;
import org.signcore.oss.tracking.HandTracker;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.*;

public final class MainActivity extends ComponentActivity {

    private static final int MINT=0xff6ef2c7;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final Handler ui=new Handler(Looper.getMainLooper());
    private PreviewView preview;
    private Diagram diagram;
    private TextView status;
    private Button camera,reference,attempt;
    private ProcessCameraProvider provider;
    private ImageAnalysis analysis;
    private HandTracker tracker;
    private volatile int generation;
    private volatile boolean destroyed;
    private boolean live,starting,foreground,pending,referenceMode,dark;
    private Motion.Capture capture;
    private List<Motion.Sample> saved;
    private int missing,page,lesson,ink,accent,panel;
    private long since;
    private android.content.SharedPreferences prefs;
    private LinearLayout body;
    private final String[] titles={"Open palm","Finger fan","Wrist glide","Pinch and release"};
    private final String[] cues={
        "Face your palm toward the lens. Hold your fingers comfortably apart for two seconds. Repeat at the same angle.",
        "Start with fingers together. Spread them slowly, then bring them back together. Keep your wrist still.",
        "With an open palm, slide one palm width to the side and return. Repeat in the same direction without rotating.",
        "Touch your thumb to your index fingertip, then gently separate them. Keep the other fingers relaxed and visible."
    };
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private android.graphics.drawable.GradientDrawable glass(int color){
        var g=new android.graphics.drawable.GradientDrawable();
        g.setColor(color);g.setCornerRadius(dp(22));g.setStroke(dp(1),dark?0x48ffffff:0x45006448);return g;
    }
    private void add(LinearLayout parent,View v,boolean equal){
        var l=new LinearLayout.LayoutParams(equal?0:-1,-2,equal?1:0);
        l.setMargins(dp(3),dp(4),dp(3),dp(4));parent.addView(v,l);
    }
    private LinearLayout stack(LinearLayout parent,boolean row){
        var v=new LinearLayout(this);v.setOrientation(row?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);add(parent,v,false);return v;
    }
    private LinearLayout card(){
        var v=stack(body,false);v.setBackground(glass(panel));v.setPadding(dp(14),dp(12),dp(14),dp(12));return v;
    }
    private TextView label(LinearLayout v,String s,int size){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(ink);
        if(size>=20){t.setTypeface(Typeface.DEFAULT_BOLD);androidx.core.view.ViewCompat.setAccessibilityHeading(t,true);}
        add(v,t,false);return t;
    }
    private Button button(LinearLayout v,String s,boolean primary,Runnable action){
        Button t=new Button(this);t.setAllCaps(false);t.setText(s);t.setTextSize(15);t.setMinWidth(0);
        t.setMinimumWidth(0);t.setMinHeight(dp(50));t.setPadding(dp(6),dp(10),dp(6),dp(10));
        t.setTextColor(primary?0xff002e24:ink);
        t.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x55008763),glass(primary?MINT:panel),null));
        t.setOnClickListener(x->action.run());add(v,t,v.getOrientation()==LinearLayout.HORIZONTAL);return t;
    }
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("studio",MODE_PRIVATE);
        lesson=prefs.getInt("lesson",0);
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true){
            public void handleOnBackPressed(){if(page==0)finish();else show(0);}
        });
        show(b==null?0:b.getInt("page"));
    }
    @Override protected void onSaveInstanceState(Bundle b){b.putInt("page",page);super.onSaveInstanceState(b);}
    private void show(int next){
        if(live||starting)stopCamera();
        pending=false;page=next;
        dark=prefs.getBoolean("dark",(getResources().getConfiguration().uiMode&48)==32);
        ink=dark?0xffebfff7:0xff092e28;accent=dark?MINT:0xff00674a;panel=dark?0xb5193937:0xccffffff;
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            dark?new int[]{0xff104539,0xff071c20,0xff071419}:new int[]{0xffbceede,0xfff4faf8,0xffdeeee9}));
        int pad=dp(Math.max(10,(getResources().getConfiguration().screenWidthDp-620)/2));
        root.setPadding(pad,dp(8),pad,dp(8));
        ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);scroll.addView(body);
        String[] tabs={"Learn","Practice","History","Settings"};
        boolean wideText=getResources().getConfiguration().fontScale>1.2f||getResources().getConfiguration().screenWidthDp<350;
        LinearLayout nav=stack(root,true);
        for(int i=0;i<4;i++){
            if(i==2&&wideText)nav=stack(root,true);
            int n=i;button(nav,tabs[i],i==page,()->{if(page!=n)show(n);}).setSelected(i==page);
        }
        setContentView(root);
        label(body,"SIGNCORE   /   "+tabs[page],14).setTextColor(accent);
        if(page==0){
            label(body,"Beyond words",32);
            label(body,"Explore hand shape and motion. Compare with your own recording. No sign language grading.",16);
            for(int i=0;i<titles.length;i++){
                int n=i;var box=card();label(box,"0"+(i+1)+"    "+titles[i],21);label(box,cues[i],16);
                button(box,prefs.contains("clip"+i)?"Practise again":"Try exercise",i==lesson,()->{
                    lesson=n;prefs.edit().putInt("lesson",n).apply();show(1);
                });
            }
        }else if(page==1){
            label(body,titles[lesson],25);label(body,cues[lesson],15);
            var row=stack(body,true);
            preview=new PreviewView(this);preview.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
            preview.setScaleType(PreviewView.ScaleType.FIT_CENTER);
            diagram=new Diagram();diagram.setContentDescription("Live hand landmarks");
            for(View v:new View[]{preview,diagram})row.addView(v,new LinearLayout.LayoutParams(0,dp(174),1));
            preview.setVisibility(View.GONE);
            saved=restore();
            status=label(body,saved==null?"Start camera to record your reference.":"Reference saved. Start camera to repeat.",16);
            status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            camera=button(body,"Start camera",true,()->{if(live||starting)stopCamera();else requestCamera();});
            row=stack(body,true);
            reference=button(row,"Record reference",false,()->begin(true));
            attempt=button(row,"Repeat",true,()->begin(false));
            controls();
            label(body,"Each take lasts two seconds. Use the same hand and camera distance. Recording replaces this exercise’s reference only after a valid take.",15);
        }else if(page==2){
            label(body,"Recent practice",28);
            label(body,"Last 40 comparisons. Errors are in palm lengths. Lower values mean a closer match to your reference.",16);
            String log=prefs.getString("history","");
            if(log.isEmpty())label(card(),"Repeat a recording to see your first comparison.",18);
            else for(String line:log.split("\n"))label(card(),line,16);
        }else{
            label(body,"Settings",28);
            button(body,dark?"Use light theme":"Use dark theme",false,()->{prefs.edit().putBoolean("dark",!dark).apply();show(3);});
            button(body,"Camera permission settings",false,()->startActivity(new android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName()))));
            label(card(),"Only reference coordinates and comparison history stay on this device. Camera images are processed in memory. No account or network required.",16);
            button(body,"Erase practice data",false,()->new android.app.AlertDialog.Builder(this).setTitle("Erase all references and history?").setNegativeButton("Cancel",null).setPositiveButton("Erase",(x,y)->{
                prefs.edit().clear().putBoolean("dark",dark).apply();saved=null;lesson=0;show(0);
            }).show());
            label(body,"MediaPipe Hand Landmarker · Google · Apache 2.0",15);
            button(body,"Open notices",false,()->{
                try(var r=new java.io.BufferedReader(new java.io.InputStreamReader(getAssets().open("NOTICE.txt"),java.nio.charset.StandardCharsets.UTF_8))){
                    StringBuilder text=new StringBuilder();String l;while((l=r.readLine())!=null)text.append(l).append((char)10);
                    new android.app.AlertDialog.Builder(this).setMessage(text).setPositiveButton("Close",null).show();
                }catch(java.io.IOException e){Toast.makeText(this,"Notice unavailable",Toast.LENGTH_SHORT).show();}
            });
        }
    }
    private List<Motion.Sample> restore(){
        String raw=prefs.getString("clip"+lesson,null);if(raw==null)return null;
        try(var in=new java.io.DataInputStream(new java.io.ByteArrayInputStream(android.util.Base64.decode(raw,2)))){
            Motion.Capture c=new Motion.Capture();
            while(in.available()>0){long t=in.readLong();float[] points=new float[42];for(int i=0;i<42;i++)points[i]=in.readFloat();c.add(new Motion.Sample(t,points));}
            return c.finish();
        }catch(Exception e){prefs.edit().remove("clip"+lesson).apply();return null;}
    }
    private void controls(){
        if(reference==null||attempt==null)return;
        reference.setEnabled(live&&capture==null);attempt.setEnabled(reference.isEnabled()&&saved!=null);
        for(Button b:new Button[]{reference,attempt})b.setAlpha(b.isEnabled()?1:.48f);
    }
    private final Runnable end=()->finishCapture();
    private void reset(){ui.removeCallbacks(end);capture=null;missing=0;controls();}
    private void begin(boolean ref){
        reset();referenceMode=ref;capture=new Motion.Capture();since=SystemClock.elapsedRealtime();controls();
        status.setText("Recording · 2 seconds");ui.postDelayed(end,2000);
    }
    private void receive(float[] p,long ts){
        if(capture==null)return;
        if(p==null){missing++;status.setText("Hand lost · move into frame");return;}
        try{
            capture.add(new Motion.Sample(ts,p));
            status.setText(SystemClock.elapsedRealtime()-since<1000?"Recording · 2 seconds":"Recording · 1 second");
        }catch(IllegalArgumentException e){reset();status.setText("Recording interrupted. Try again.");}
    }
    private void finishCapture(){
        if(capture==null)return;
        try{
            var clip=capture.finish();
            if(missing>3||clip.get(clip.size()-1).ms-clip.get(0).ms<1500)throw new IllegalArgumentException();
            if(referenceMode){
                var buf=new java.io.ByteArrayOutputStream();var out=new java.io.DataOutputStream(buf);
                for(var frame:clip){out.writeLong(frame.ms);for(float x:frame.points())out.writeFloat(x);}
                prefs.edit().putString("clip"+lesson,android.util.Base64.encodeToString(buf.toByteArray(),2)).apply();
                saved=clip;status.setText("Reference ready. Tap Repeat and match your motion.");
            }else{
                var r=Motion.compare(saved,clip);
                String score=String.format(Locale.getDefault(),"Shape error %.2f  ·  Path error %.2f",r.shapeError,r.movementError);
                String line=java.text.DateFormat.getDateTimeInstance(3,3).format(new java.util.Date())+"   "+titles[lesson]+"   "+score;
                String[] lines=(line+(char)10+prefs.getString("history","")).split("\n");
                prefs.edit().putString("history",String.join(String.valueOf((char)10),java.util.Arrays.copyOf(lines,Math.min(40,lines.length)))).apply();
                status.setText(score+"\nLower is closer. "+(r.shapeError>r.movementError?"Check finger spacing and palm angle.":"Trace the same wrist path and timing."));
            }
        }catch(IllegalArgumentException|java.io.IOException e){status.setText("Keep your whole hand visible for two seconds. Try again.");}
        reset();
    }
    private void requestCamera(){
        if(checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.CAMERA},7);
        else startCamera();
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){
        super.onRequestPermissionsResult(r,p,g);
        if(r!=7||page!=1)return;
        if(g.length==0||g[0]!=PackageManager.PERMISSION_GRANTED)status.setText("Camera denied. Allow camera access in Settings to practise.");
        else if(foreground)startCamera();else pending=true;
    }
    private void startCamera(){if(destroyed||!foreground||starting||live)return;reset();starting=true;int token=++generation;camera.setText("Stop camera");controls();status.setText("Opening local camera…");
        worker.execute(()->{try{if(token!=generation)return;tracker=new HandTracker(getApplicationContext());runOnUiThread(()->{if(!destroyed&&token==generation)bind(token);});}catch(RuntimeException|LinkageError e){runOnUiThread(()->{if(!destroyed&&token==generation){stopCamera();status.setText("Tracker unavailable. Retry or check camera access.");}});}});}
    private void bind(int token){var f=ProcessCameraProvider.getInstance(this);f.addListener(()->{if(destroyed||token!=generation)return;try{
        provider=f.get();preview.setVisibility(View.VISIBLE);Preview p=new Preview.Builder().build();p.setSurfaceProvider(preview.getSurfaceProvider());
        analysis=new ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888).build();
        analysis.setAnalyzer(worker,img->analyze(img,token));provider.bindToLifecycle(this,provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)?CameraSelector.DEFAULT_FRONT_CAMERA:CameraSelector.DEFAULT_BACK_CAMERA,p,analysis);starting=false;live=true;controls();status.setText("Show one hand. Capture and repeat a movement.");
        }catch(Exception e){stopCamera();status.setText("Camera unavailable. Retry or check camera access.");}},ContextCompat.getMainExecutor(this));}
    private void analyze(ImageProxy img,int token){Bitmap raw=null,rot=null;try{if(token!=generation||tracker==null)return;raw=img.toBitmap();int angle=img.getImageInfo().getRotationDegrees();if(angle==0)rot=raw;else{Matrix m=new Matrix();m.postRotate(angle);rot=Bitmap.createBitmap(raw,0,0,raw.getWidth(),raw.getHeight(),m,true);}long ts=img.getImageInfo().getTimestamp()/1_000_000L;float[] p=tracker.detect(rot,ts);runOnUiThread(()->{if(!destroyed&&token==generation){diagram.setPoints(p);receive(p,ts);}});}catch(RuntimeException|LinkageError e){runOnUiThread(()->{if(!destroyed&&token==generation){stopCamera();status.setText("Tracking interrupted. Retry or check camera access.");}});}finally{if(rot!=null&&rot!=raw)rot.recycle();if(raw!=null)raw.recycle();img.close();}}
    private void stopCamera(){generation++;live=starting=false;if(analysis!=null){analysis.clearAnalyzer();analysis=null;}if(provider!=null){provider.unbindAll();provider=null;}worker.execute(()->{if(tracker!=null){try{tracker.close();}finally{tracker=null;}}});preview.setVisibility(View.GONE);camera.setText("Start camera");reset();diagram.setPoints(null);status.setText("Camera off");}
    @Override protected void onStart(){super.onStart();foreground=true;if(pending && page==1){pending=false;startCamera();}}
    @Override protected void onStop(){foreground=false;ui.removeCallbacks(end);if(live||starting)stopCamera();else reset();super.onStop();}
    @Override protected void onDestroy(){destroyed=true;generation++;ui.removeCallbacks(end);if(analysis!=null)analysis.clearAnalyzer();if(provider!=null)provider.unbindAll();worker.execute(()->{if(tracker!=null){tracker.close();tracker=null;}});worker.shutdown();super.onDestroy();}
    private final class Diagram extends View{private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);private float[] p;Diagram(){super(MainActivity.this);}void setPoints(float[] v){p=v;invalidate();}protected void onDraw(Canvas c){c.drawColor(0xff172d34);if(p==null)return;float minx=p[0],maxx=p[0],miny=p[1],maxy=p[1];for(int i=0;i<21;i++){minx=Math.min(minx,p[2*i]);maxx=Math.max(maxx,p[2*i]);miny=Math.min(miny,p[2*i+1]);maxy=Math.max(maxy,p[2*i+1]);}float scale=.88f*Math.min(getWidth()/Math.max(.22f,maxx-minx),getHeight()/Math.max(.22f,maxy-miny));float cx=(minx+maxx)/2,cy=(miny+maxy)/2;paint.setColor(MINT);paint.setStrokeWidth(dp(2));for(int f=0;f<5;f++)for(int j=0;j<4;j++){int k=1+f*4+j,a=j==0?0:k-1;c.drawLine(getWidth()/2f+(p[2*a]-cx)*scale,getHeight()/2f+(p[2*a+1]-cy)*scale,getWidth()/2f+(p[2*k]-cx)*scale,getHeight()/2f+(p[2*k+1]-cy)*scale,paint);}for(int i=0;i<21;i++)c.drawCircle(getWidth()/2f+(p[2*i]-cx)*scale,getHeight()/2f+(p[2*i+1]-cy)*scale,dp(3),paint);}}
}
