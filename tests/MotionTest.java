import org.signcore.oss.practice.Motion;
import java.util.*;
public class MotionTest {
 static List<Motion.Sample> clip(float scale,float shift,float movement, int step){List<Motion.Sample> a=new ArrayList<>();for(int i=0;i<12;i++){float[] p=new float[42];float x=.3f+shift+movement*i/11f;for(int j=0;j<21;j++){p[2*j]=x+scale*(j%5)*.02f;p[2*j+1]=.7f-scale*(j/5)*.03f;}a.add(new Motion.Sample(i*step,p));}return a;}
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void reject(Runnable r){try{r.run();throw new AssertionError("Expected rejection");}catch(IllegalArgumentException expected){}}
 public static void main(String[] args){var a=clip(1,0,.2f,100);var same=Motion.compare(a,a);check(same.shapeError==0&&same.movementError==0);var scaled=Motion.compare(a,clip(2,.1f,.4f,150));check(scaled.shapeError<1e-5&&scaled.movementError<1e-5);check(Motion.compare(a,clip(1,0,-.2f,100)).movementError>.2);reject(()->Motion.compare(a,a.subList(0,3)));reject(()->Motion.compare(a,clip(1,0,.2f,600)));reject(()->new Motion.Sample(0,new float[5]));float[] bad=new float[42];bad[0]=Float.NaN;reject(()->new Motion.Sample(0,bad));var c=new Motion.Capture();c.add(a.get(0));reject(()->c.add(a.get(0)));reject(c::finish);float[] copy=a.get(0).points();copy[0]=99;check(a.get(0).points()[0]!=99);System.out.println("PASS: 10 motion-core assertions");}
}
