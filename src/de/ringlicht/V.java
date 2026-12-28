package de.ringlicht;
import android.content.Context; import android.content.res.ColorStateList; import android.graphics.drawable.GradientDrawable;
import android.view.*; import android.widget.*;
/** Gemeinsame Bedienelemente für App und Schnellmenü. */
class V {
  static final int BG=0xFF0B0B12, CARD=0xFF171724, TILE=0xFF222234, TEXT=0xFFEDEDF5, DIM=0xFF9494AD;
  private static final String[] ICONS={"●","◐","⇄","🌈","≋","🚨","✦","⏻"};
  private final Button[] modes=new Button[8];
  private final View[] swatches=new View[E.COLORS.length];
  private int shownMode=-1, shownColor=0;

  static int dp(Context c,int v){ return (int)(v*c.getResources().getDisplayMetrics().density); }
  static GradientDrawable box(Context c,int col,int r){ GradientDrawable g=new GradientDrawable(); g.setColor(col); g.setCornerRadius(dp(c,r)); return g; }
  static GradientDrawable accent(Context c,int r){ GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF7B4DFF,0xFFFF2D95}); g.setCornerRadius(dp(c,r)); return g; }
  static LinearLayout.LayoutParams weighted(Context c,int h){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(c,h),1); int m=dp(c,4); p.setMargins(m,m,m,m); return p; }
  static TextView label(Context c,LinearLayout l,String s,int size,int color){ TextView t=new TextView(c); t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setPadding(dp(c,4),dp(c,4),dp(c,4),dp(c,6)); l.addView(t); return t; }
  static LinearLayout card(Context c,LinearLayout parent,String title){
    LinearLayout l=new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL); int d=dp(c,12); l.setPadding(d,d,d,d); l.setBackground(box(c,CARD,24));
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(c,12); parent.addView(l,p);
    label(c,l,title,12,DIM).setLetterSpacing(0.15f);
    return l;
  }
  static Button button(Context c,String s){ Button b=new Button(c); b.setText(s); b.setAllCaps(false); b.setTextColor(TEXT); b.setStateListAnimator(null); b.setBackground(box(c,TILE,16)); return b; }

  V(final Context c,LinearLayout parent){
    LinearLayout l=card(c,parent,"FARBE"); LinearLayout row=null;
    for(int i=0;i<E.COLORS.length;i++){
      if(i%5==0){ row=new LinearLayout(c); l.addView(row); }
      final int col=E.COLORS[i]; FrameLayout cell=new FrameLayout(c); View v=new View(c); swatches[i]=v;
      cell.addView(v,new FrameLayout.LayoutParams(dp(c,40),dp(c,40),Gravity.CENTER)); row.addView(cell,weighted(c,44));
      v.setOnClickListener(new View.OnClickListener(){ public void onClick(View x){ E.pick(c,col); }});
    }
    row.addView(new View(c),weighted(c,44));
    l=card(c,parent,"MODUS");
    for(int i=0;i<8;i++){
      if(i%2==0){ row=new LinearLayout(c); l.addView(row); }
      final int m=i; modes[i]=button(c,ICONS[i]+"   "+E.MODES[i]); row.addView(modes[i],weighted(c,54));
      modes[i].setOnClickListener(new View.OnClickListener(){ public void onClick(View x){ E.start(c,m); }});
    }
    l=card(c,parent,"FEINTUNING");
    bar(c,l,"Tempo",E.speed,true); bar(c,l,"Helligkeit",E.bright,false);
    mark(c);
  }
  private void bar(Context c,LinearLayout l,String s,int val,final boolean speed){
    label(c,l,s,14,TEXT); SeekBar k=new SeekBar(c); k.setMax(100); k.setProgress(val); l.addView(k,new LinearLayout.LayoutParams(-1,dp(c,36)));
    k.setProgressTintList(ColorStateList.valueOf(0xFFFF2D95)); k.setThumbTintList(ColorStateList.valueOf(0xFFFFFFFF));
    k.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
      public void onProgressChanged(SeekBar x,int p,boolean user){ if(speed)E.speed=p; else E.bright=p; }
      public void onStartTrackingTouch(SeekBar x){}
      public void onStopTrackingTouch(SeekBar x){ if(E.mode!=7){ E.I.h.removeCallbacks(E.I); E.I.run(); } }
    });
  }
  /** Auswahl hervorheben; zeichnet nur neu, wenn sich etwas geändert hat. */
  void mark(Context c){
    if(shownMode!=E.mode){ shownMode=E.mode; for(int i=0;i<8;i++) modes[i].setBackground(i==E.mode?accent(c,16):box(c,TILE,16)); }
    if(shownColor!=E.color){ shownColor=E.color; for(int i=0;i<swatches.length;i++){
      GradientDrawable g=box(c,E.COLORS[i],20); if(E.COLORS[i]==E.color) g.setStroke(dp(c,3),0xFFFFFFFF); else g.setStroke(dp(c,3),0x22FFFFFF); swatches[i].setBackground(g); } }
  }
}
