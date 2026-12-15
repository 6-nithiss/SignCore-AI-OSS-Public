package org.signcore.oss.practice;

import java.util.ArrayList;
import java.util.List;

/** A generic hand-shape and wrist-trajectory comparison, not language recognition. */
public final class Motion {
    public static final int POINTS = 21, WIDTH = 42, MAX_FRAMES = 120, MIN_FRAMES = 8;
    private Motion() {}
    public static final class Sample {
        public final long ms;
        private final float[] xy;
        public Sample(long ms, float[] xy) {
            if (ms < 0 || xy == null || xy.length != WIDTH) throw new IllegalArgumentException("Invalid sample");
            this.ms = ms; this.xy = xy.clone();
            for (float x : this.xy) if (!Float.isFinite(x) || Math.abs(x) > 4) throw new IllegalArgumentException("Invalid coordinate");
        }
        public float[] points() { return xy.clone(); }
    }
    public static final class Result {
        public final double shapeError, movementError;
        Result(double s, double m) { shapeError = s; movementError = m; }
    }
    private static double palm(Sample s) {
        double d=0; for(int i:new int[]{5,9,13,17})d+=Math.hypot(s.xy[2*i]-s.xy[0],s.xy[2*i+1]-s.xy[1]);
        return d/4;
    }
    private static void validate(List<Sample> a) {
        if(a==null || a.size()<MIN_FRAMES || a.size()>MAX_FRAMES)throw new IllegalArgumentException("Need 8–120 samples");
        long prev=-1;
        for(Sample s:a){if(s==null||s.ms<=prev||(prev>=0&&s.ms-prev>500)||palm(s)<.015)throw new IllegalArgumentException("Tracking gap or hand too small");prev=s.ms;}
        if(a.get(a.size()-1).ms-a.get(0).ms<400)throw new IllegalArgumentException("Motion too short");
    }
    private static float[] interpolate(List<Sample> a,double t){
        int j=1;while(j<a.size()-1&&a.get(j).ms<t)j++;
        Sample l=a.get(j-1),r=a.get(j);double w=Math.max(0,Math.min(1,(t-l.ms)/(r.ms-l.ms)));
        float[] p=new float[WIDTH];for(int i=0;i<WIDTH;i++)p[i]=(float)(l.xy[i]*(1-w)+r.xy[i]*w);return p;
    }
    public static Result compare(List<Sample> reference,List<Sample> attempt){
        validate(reference);validate(attempt);double shape=0,movement=0;
        double rs=palm(reference.get(0)),as=palm(attempt.get(0));
        for(int i=0;i<24;i++){
            double u=i/23.0;
            float[] a=interpolate(reference,reference.get(0).ms+u*(reference.get(reference.size()-1).ms-reference.get(0).ms));
            float[] b=interpolate(attempt,attempt.get(0).ms+u*(attempt.get(attempt.size()-1).ms-attempt.get(0).ms));
            double pa=palm(new Sample(0,a)),pb=palm(new Sample(0,b));
            if(pa<.015||pb<.015)throw new IllegalArgumentException("Interpolated hand too small");
            for(int j=1;j<POINTS;j++)shape+=Math.hypot((a[2*j]-a[0])/pa-(b[2*j]-b[0])/pb,(a[2*j+1]-a[1])/pa-(b[2*j+1]-b[1])/pb);
            movement+=Math.hypot((a[0]-reference.get(0).xy[0])/rs-(b[0]-attempt.get(0).xy[0])/as,(a[1]-reference.get(0).xy[1])/rs-(b[1]-attempt.get(0).xy[1])/as);
        }
        return new Result(shape/(24*20),movement/24);
    }
    public static final class Capture {
        private final List<Sample> frames=new ArrayList<>();
        public void add(Sample s){if(frames.size()>=MAX_FRAMES)throw new IllegalArgumentException("Capture limit");if(!frames.isEmpty()&&s.ms<=frames.get(frames.size()-1).ms)throw new IllegalArgumentException("Timestamp order");frames.add(s);}
        public List<Sample> finish(){validate(frames);return java.util.Collections.unmodifiableList(new ArrayList<>(frames));}
        public int size(){return frames.size();}
    }
}
