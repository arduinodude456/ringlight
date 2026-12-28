package de.ringlicht;
import android.content.Context; import android.graphics.*; import android.os.SystemClock; import android.view.View;
/** Leuchtender Ring: große Vorschau in der App und Intro-Animation. */
class RingView extends View {
  private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final boolean intro; private final long start=SystemClock.uptimeMillis();
  RingView(Context c,boolean intro){ super(c); this.intro=intro; }
  protected void onDraw(Canvas c){
    float w=getWidth(), h=getHeight(), d=getResources().getDisplayMetrics().density;
    long t=SystemClock.uptimeMillis()-start;
    float x=w/2, y=intro?h*0.42f:h/2, r=intro?w*0.22f:Math.min(w,h)*0.33f;
    float grow=intro?Math.min(1f,t/1100f):1f; grow=1-(1-grow)*(1-grow);
    if(intro) c.drawColor(V.BG);
    boolean off=!intro&&E.mode==7;
    int col=E.current!=0?E.current:E.color;
    int[] colors=intro?new int[]{0xFFFF2D95,0xFF9000FF,0xFF00E5FF,0xFFFFB020,0xFFFF2D95}
                      :off?new int[]{0xFF33334A,0xFF4A4A66,0xFF33334A}:new int[]{col,(col&0xFFFFFF)|0x66000000,col};
    c.save(); c.rotate(-90+(t/(intro?6f:25f))%360,x,y);
    p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setShader(new SweepGradient(x,y,colors,null));
    RectF o=new RectF(x-r,y-r,x+r,y+r);
    /* Schein aus mehreren breiten, durchsichtigen Ringen (funktioniert mit Hardwarebeschleunigung) */
    for(int i=8;i>0;i--){ p.setStrokeWidth(14*d+i*6*d); p.setAlpha(off?5:16); c.drawArc(o,0,360*grow,false,p); }
    p.setStrokeWidth(14*d); p.setAlpha(255); c.drawArc(o,0,360*grow,false,p);
    c.restore();
    p.setShader(null); p.setStyle(Paint.Style.FILL); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
    if(intro){
      int a=(int)(255*Math.max(0,Math.min(1,(t-500)/600f)));
      p.setColor(V.TEXT); p.setAlpha(a); p.setTextSize(w*0.11f); c.drawText("Ring Light",x,y+r+w*0.24f,p);
      p.setColor(V.DIM); p.setAlpha(a); p.setTextSize(w*0.045f); c.drawText("by arduinodude456",x,y+r+w*0.33f,p);
    }else{
      p.setColor(off?V.DIM:V.TEXT); p.setTextSize(20*d); c.drawText(E.MODES[E.mode],x,y+7*d,p);
    }
    postInvalidateDelayed(intro?16:40);
  }
}
