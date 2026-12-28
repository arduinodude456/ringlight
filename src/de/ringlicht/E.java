package de.ringlicht;
import android.content.*; import android.graphics.Color; import android.os.*; import android.widget.Toast; import java.util.Random;
/** Effekt-Maschine, unabhängig von der Oberfläche */
class E implements Runnable {
  static final String[] MODES={"Dauerlicht","Blinken","Farbwechsel","Regenbogen","Atmen","Polizei","Zufall","Aus"};
  static final int[] COLORS={0xFFFF0000,0xFFFF8000,0xFFFFE000,0xFF00FF40,0xFF00E5FF,0xFF0040FF,0xFF9000FF,0xFFFF2D95,0xFFFFFFFF};
  static final E I=new E();
  static int mode=7,color=0xFFFF2D95,speed=50,bright=100,style=12,current=0;
  static Context app; static Runnable ui; static String status="";
  final Handler h=new Handler(Looper.getMainLooper()); final Random rnd=new Random(); int step,pulse;

  static void start(Context c,int m){
    app=c.getApplicationContext(); mode=m; I.step=0; I.h.removeCallbacks(I);
    Intent s=new Intent(app,S.class);
    try{
      if(m==7){ app.stopService(s); }
      else if(Build.VERSION.SDK_INT>=26) Context.class.getMethod("startForegroundService",Intent.class).invoke(app,s);
    }catch(Exception e){ status="Fehler: "+e; }
    if(m==7){ I.pulse=0; send(0); current=0; refresh(); } else I.run();
  }
  static void pick(Context c,int col){ color=col; start(c,mode==1||mode==4?mode:0); }
  static void refresh(){ if(G.inst!=null) G.inst.update(); if(ui!=null) ui.run(); }

  public void run(){
    int m=mode; if(m==7) return;
    int v=color; long d=2900; int s=speed;
    int slow=(100-s)*(100-s)*4/10+80; pulse=0;
    float[] hsv={0,1,1};
    if(m==1){ if(step%2!=0)v=0; d=(100-s)*(100-s)*9/100+50; }
    else if(m==2){ int[] a={0xFFFF0000,0xFF00FF00,0xFF0000FF,0xFFFFE000,0xFFFF00FF,0xFF00FFFF}; v=a[step%6]; d=slow; }
    else if(m==3){ hsv[0]=step*4%360; v=Color.HSVToColor(hsv); d=100-s*8/10; }
    else if(m==4){ pulse=Math.max(600,slow); d=pulse; }
    else if(m==5){ v=step%2==0?0xFFFF0000:0xFF0000FF; d=slow; }
    else if(m==6){ hsv[0]=rnd.nextInt(360); v=Color.HSVToColor(hsv); d=slow; }
    step++;
    current=v;
    if(v!=0){ float f=0.2f+bright*0.008f; v=Color.rgb((int)(Color.red(v)*f),(int)(Color.green(v)*f),(int)(Color.blue(v)*f)); }
    send(v); refresh();
    h.postDelayed(this,d);
  }
  /* Kennung -1 hebt die Sperre des Licht-Dienstes auf, danach folgt der echte Licht-Typ */
  static void send(int c){ if(c!=0) raw(c,-1); raw(c,style); }
  static void raw(int c,int type){
    Parcel d=Parcel.obtain(), r=Parcel.obtain();
    try{
      IBinder b=(IBinder)Class.forName("android.os.ServiceManager").getMethod("getService",String.class).invoke(null,"miui.lights.ILightsManager");
      if(b==null){ status="Licht-Dienst nicht gefunden"; return; }
      int p=I.pulse; boolean br=c!=0&&p>0; int rise=p*2/5, hold=p/10;
      d.writeInterfaceToken("miui.lights.ILightsManager");
      d.writeInt(c); d.writeInt(c!=0&&!br?1:0);
      d.writeInt(c==0?0:br?(rise<<16|hold):5000);
      d.writeInt(br?(rise<<16|(p-2*rise-hold)):0);
      d.writeInt(0); d.writeString("com.android.camera"); d.writeInt(type); d.writeInt(0);
      boolean ok=b.transact(4,d,r,0); r.readException(); status=ok?"Befehl gesendet":"Befehl abgelehnt";
    }catch(Exception e){ status="Fehler: "+e; }
    finally{ d.recycle(); r.recycle(); }
  }
}
