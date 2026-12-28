package de.ringlicht;
import android.accessibilityservice.AccessibilityService; import android.content.Context; import android.content.res.Configuration;
import android.graphics.*; import android.view.*; import android.view.accessibility.AccessibilityEvent; import android.widget.*;
/** Leuchten um die Frontkamera samt Schnellmenü */
public class G extends AccessibilityService {
  static G inst; WindowManager wm; Glow glow; View panel; V controls; int cx,cy,hole,size;
  protected void onServiceConnected(){ inst=this; E.app=getApplicationContext(); wm=(WindowManager)getSystemService(WINDOW_SERVICE); update(); }
  public boolean onUnbind(android.content.Intent i){ hide(); inst=null; return false; }
  public void onAccessibilityEvent(AccessibilityEvent e){}
  public void onInterrupt(){}
  public void onConfigurationChanged(Configuration c){ super.onConfigurationChanged(c); if(wm!=null){ hide(); update(); } }

  void update(){
    if(E.mode==7){ hide(); return; }
    if(glow==null){
      find(); glow=new Glow(this);
      glow.setContentDescription("Ringlicht Schnellmenü");
      glow.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ if(panel==null) open(); else close(); }});
      WindowManager.LayoutParams p=params(size,size); p.x=cx-size/2; p.y=cy-size/2;
      try{ wm.addView(glow,p); }catch(Exception e){ glow=null; return; }
    }
    if(glow.color!=E.current){ glow.color=E.current; glow.invalidate(); }
    if(panel!=null) controls.mark(this);
  }
  void find(){
    Point s=new Point(); wm.getDefaultDisplay().getRealSize(s);
    cx=s.x/2; cy=V.dp(this,18); hole=V.dp(this,11);
    try{
      Object cut=Display.class.getMethod("getCutout").invoke(wm.getDefaultDisplay());
      if(cut!=null){ java.util.List<?> l=(java.util.List<?>)cut.getClass().getMethod("getBoundingRects").invoke(cut);
        if(!l.isEmpty()){ Rect r=(Rect)l.get(0); cx=r.centerX(); cy=r.centerY(); hole=Math.min(r.width(),r.height())/2;
          } }
    }catch(Exception e){}
    size=(hole+V.dp(this,14))*2;
    cy+=getSharedPreferences("ring",0).getInt("dy",0);
  }
  WindowManager.LayoutParams params(int w,int h){
    /* 2032 = Bedienungshilfen-Overlay: liegt über der Statusleiste und ist antippbar */
    WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,h,2032,8|32|0x100|0x200|0x40000,PixelFormat.TRANSLUCENT);
    p.gravity=Gravity.TOP|Gravity.LEFT;
    try{ WindowManager.LayoutParams.class.getField("layoutInDisplayCutoutMode").setInt(p,3); }catch(Exception e){}
    return p;
  }
  void open(){
    LinearLayout l=new LinearLayout(this); l.setOrientation(1); int d=V.dp(this,10); l.setPadding(d,d,d,d); l.setBackground(V.box(this,0xF2101018,22));
    controls=new V(this,l);
    ScrollView sc=new ScrollView(this){ public boolean onTouchEvent(android.view.MotionEvent e){ if(e.getAction()==MotionEvent.ACTION_OUTSIDE){ close(); return true; } return super.onTouchEvent(e); }};
    sc.addView(l);
    Point s=new Point(); wm.getDefaultDisplay().getRealSize(s);
    int w=Math.min(s.x-d*2,V.dp(this,380)), top=cy+size/2;
    l.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.UNSPECIFIED);
    WindowManager.LayoutParams p=params(w,Math.min(l.getMeasuredHeight(),s.y-top-d)); p.x=(s.x-w)/2; p.y=top;
    panel=sc; wm.addView(panel,p);
  }
  void close(){ if(panel!=null){ try{wm.removeView(panel);}catch(Exception e){} panel=null; } }
  void hide(){ close(); if(glow!=null){ try{wm.removeView(glow);}catch(Exception e){} glow=null; } }

  class Glow extends View {
    int color; final Paint p=new Paint(1);
    Glow(Context c){ super(c); }
    public boolean onTouchEvent(MotionEvent e){ if(e.getAction()==MotionEvent.ACTION_OUTSIDE) return false; return super.onTouchEvent(e); }
    protected void onDraw(Canvas c){
      float m=size/2f, in=hole/m; int col=color&0xFFFFFF;
      p.setShader(new RadialGradient(m,m,m,new int[]{col,col,0xFF000000|col,col},new float[]{0,in*0.95f,Math.min(0.9f,in*1.12f),1},Shader.TileMode.CLAMP));
      if(color!=0) c.drawCircle(m,m,m,p);
    }
  }
}
