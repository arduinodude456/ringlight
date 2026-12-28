package de.ringlicht;
import android.app.Activity; import android.content.*; import android.graphics.*; import android.os.Bundle; import android.view.*; import android.widget.*;
public class M extends Activity {
  private V controls; private LinearLayout setup; private TextView status;

  protected void onCreate(Bundle saved){
    super.onCreate(saved); E.app=getApplicationContext();
    getWindow().setStatusBarColor(V.BG); getWindow().setNavigationBarColor(V.BG);
    LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
    l.setPadding(V.dp(this,16),V.dp(this,20),V.dp(this,16),V.dp(this,32));

    TextView title=V.label(this,l,"Ring Light",32,-1); title.setTypeface(Typeface.DEFAULT_BOLD);
    title.getPaint().setShader(new LinearGradient(0,0,V.dp(this,180),0,0xFF00E5FF,0xFFFF2D95,Shader.TileMode.CLAMP));
    l.addView(new RingView(this,false),new LinearLayout.LayoutParams(-1,V.dp(this,220)));

    setup=V.card(this,l,"EINRICHTEN");
    Button on=V.button(this,"Leuchten um die Kamera einschalten"); on.setBackground(V.accent(this,16)); setup.addView(on);
    on.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS")); }});

    controls=new V(this,l);
    advanced(l);
    status=V.label(this,l,"",12,V.DIM); status.setGravity(Gravity.CENTER);

    ScrollView scroll=new ScrollView(this); scroll.addView(l);
    final FrameLayout root=new FrameLayout(this); root.setBackgroundColor(V.BG); root.addView(scroll);
    setContentView(root);
    if(saved==null) intro(root);
  }

  private void intro(final FrameLayout root){
    final View v=new RingView(this,true); root.addView(v);
    final Runnable done=new Runnable(){ public void run(){ v.animate().alpha(0).setDuration(350).withEndAction(new Runnable(){ public void run(){ root.removeView(v); }}); }};
    v.setOnClickListener(new View.OnClickListener(){ public void onClick(View x){ root.removeView(v); }});
    v.postDelayed(done,2200);
  }

  private void advanced(LinearLayout l){
    LinearLayout card=V.card(this,l,"KAMERA-RING & GERÄT");
    LinearLayout row=new LinearLayout(this); card.addView(row);
    String[] names={"▲ höher","▼ tiefer"};
    for(int i=0;i<2;i++){
      final int dir=i==0?-2:2; Button b=V.button(this,names[i]); row.addView(b,V.weighted(this,48));
      b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
        SharedPreferences q=getSharedPreferences("ring",0); q.edit().putInt("dy",q.getInt("dy",0)+dir).apply();
        if(G.inst!=null){ G.inst.hide(); G.inst.update(); } }});
    }
    V.label(this,card,"Licht-Typ",14,V.TEXT);
    EditText t=new EditText(this); t.setInputType(2); t.setTextColor(V.TEXT); t.setText(String.valueOf(E.style)); card.addView(t);
    t.addTextChangedListener(new android.text.TextWatcher(){
      public void beforeTextChanged(CharSequence a,int x,int y,int z){}
      public void onTextChanged(CharSequence a,int x,int y,int z){}
      public void afterTextChanged(android.text.Editable a){ try{ E.style=Integer.parseInt(a.toString().trim()); }catch(NumberFormatException e){} }
    });
  }

  protected void onResume(){
    super.onResume(); setup.setVisibility(G.inst==null?View.VISIBLE:View.GONE);
    E.ui=new Runnable(){ public void run(){ controls.mark(M.this); if(!E.status.contentEquals(status.getText())) status.setText(E.status); }};
    E.ui.run();
  }
  protected void onPause(){ E.ui=null; super.onPause(); }
  public void onBackPressed(){ moveTaskToBack(true); }
}
