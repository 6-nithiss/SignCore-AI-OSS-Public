package org.signcore.oss.tracking;

import android.content.Context;
import android.graphics.Bitmap;
import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker;

/** One worker owns all native calls. Caller retains bitmap ownership by using a copy. */
public final class HandTracker implements AutoCloseable {
    private final Thread owner=Thread.currentThread();
    private final HandLandmarker tracker;
    public HandTracker(Context context){
        tracker=HandLandmarker.createFromOptions(context,HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build())
            .setRunningMode(RunningMode.VIDEO).setNumHands(1).build());
    }
    private void check(){if(Thread.currentThread()!=owner)throw new IllegalStateException("Tracker thread ownership");}
    public float[] detect(Bitmap bitmap,long timestamp){
        check();
        Bitmap owned=bitmap.copy(Bitmap.Config.ARGB_8888,false);
        if(owned==null)throw new IllegalStateException("Bitmap allocation failed");
        try(MPImage image=new BitmapImageBuilder(owned).build()){
            var hands=tracker.detectForVideo(image,timestamp).landmarks();
            if(hands.size()!=1||hands.get(0).size()!=21)return null;
            float[] p=new float[42];float aspect=(float)bitmap.getWidth()/bitmap.getHeight();
            for(int i=0;i<21;i++){p[2*i]=hands.get(0).get(i).x()*aspect;p[2*i+1]=hands.get(0).get(i).y();}
            for(float x:p)if(!Float.isFinite(x)||Math.abs(x)>4)return null;
            return p;
        }
    }
    @Override public void close(){check();tracker.close();}
}
