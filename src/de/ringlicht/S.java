package de.ringlicht;
import android.app.*; import android.content.*; import android.os.*;
/** Vordergrunddienst: hält die Effekte im Hintergrund am Leben. */
public class S extends Service {
  private PowerManager.WakeLock lock;
  public IBinder onBind(Intent i){ return null; }
  public int onStartCommand(Intent i,int flags,int id){
    try{
      /* per Reflection, damit auch gegen ein altes android.jar gebaut werden kann */
      Class<?> ch=Class.forName("android.app.NotificationChannel");
      Object channel=ch.getConstructor(String.class,CharSequence.class,int.class).newInstance("run","Ringlicht aktiv",2);
      NotificationManager.class.getMethod("createNotificationChannel",ch).invoke(getSystemService(NOTIFICATION_SERVICE),channel);
      Notification.Builder b=Notification.Builder.class.getConstructor(Context.class,String.class).newInstance(this,"run");
      b.setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("Ringlicht aktiv")
       .setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,M.class),0x4000000));
      startForeground(1,b.build());
    }catch(Exception e){ E.status="Fehler: "+e; }
    if(lock==null){ lock=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(1,"ringlicht:run"); lock.acquire(); }
    return START_NOT_STICKY;
  }
  public void onDestroy(){ if(lock!=null)lock.release(); super.onDestroy(); }
}
