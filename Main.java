package kr.aa.d;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.*;
import android.widget.*;
import android.view.*;
import android.text.*;
import android.text.style.*;
import java.io.*;
public class Main extends Activity implements View.OnClickListener {
 static final int WHITE=0xfff1f6fc,MUTED=0xffa4b4c7,ACCENT=0xff79e6d2,DARK=0xff0b1019,TILE=0xff1e2939,PANEL=0xff141d2a;
 int[] stored={240,100},draft={240,100};int tab=0;float scale;
 TextView aa,cp,reset,value,status,note,apply,mode;
 TextView[] preset=new TextView[4],delta=new TextView[6];
 static final int[] increments={-10,-5,-1,1,5,10};
 boolean kr;
 String tr(String ko,String en){return kr?ko:en;}
 static boolean korean(String ver,String model){
  String v=ver.toUpperCase(java.util.Locale.US);
  if(v.contains(".KOR.")||v.contains(".KOR_")||v.endsWith(".KOR"))return true;
  if(v.matches(".*[.][A-Z]{3}[.].*"))return false;
  return model.toUpperCase(java.util.Locale.US).endsWith("_KR");
 }
 static boolean firmware(){
  java.util.Properties props=new java.util.Properties();
  try{FileInputStream f=new FileInputStream("/system/build.prop");try{props.load(f);}finally{f.close();}}catch(Exception ignored){}
  String[] keys={"ro.build.product","ro.build.display.id","ro.build.version.incremental","ro.build.product2","ro.build.product3","ro.build.branch","ro.product.ota","ro.product.model","ro.product.name"};
  String model="";
  for(String key:keys){
   String v=props.getProperty(key,"");
   try{String prop=(String)Class.forName("android.os.SystemProperties").getMethod("get",String.class).invoke(null,key);if(prop!=null&&prop.length()>0)v=prop;}catch(Exception ignored){}
   if(korean(v,""))return true;
   if(v.toUpperCase(java.util.Locale.US).matches(".*[.](EUR|USA|CAN|AUS|GEN|IND|CHN|RUS|MEA|MEX|BRA|JPN|TUR|ISR|SEA|TWN|GCC|SAM|NAM)[.].*"))return false;
   if(korean("",v))model=v;
  }
  return korean("",model);
 }
 FrameLayout card;
 int px(int x){return Math.round(scale*x);}
 void place(View v,int x,int y,int w,int h){
  FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(px(w),Math.max(1,px(h)),Gravity.LEFT|Gravity.TOP);
  p.leftMargin=px(x);p.topMargin=px(y);card.addView(v,p);
 }
 TextView label(String text,int x,int y,int w,int h,int size,int ink,int id){
  TextView t=new TextView(this);t.setText(text);t.setTextSize(0,px(size));t.setGravity(Gravity.CENTER);t.setTextColor(ink);
  t.setIncludeFontPadding(false);t.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
  if(id!=0){t.setId(id);t.setOnClickListener(this);t.setFocusable(true);paint(t,TILE,ink,0);}
  place(t,x,y,w,h);return t;
 }
 GradientDrawable bg(int c,int line,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(px(radius));if(line!=0)d.setStroke(Math.max(1,px(1)),line);return d;
 }
 void paint(TextView t,int color,int ink,int line){
  StateListDrawable d=new StateListDrawable();
  d.addState(new int[]{android.R.attr.state_pressed},bg(0xff438480,ACCENT,12));
  d.addState(new int[]{android.R.attr.state_focused},bg(color,WHITE,12));
  d.addState(new int[]{},bg(color,line,12));t.setBackground(d);t.setTextColor(ink);
 }
 void rule(int y){View v=new View(this);v.setBackgroundColor(0xff2a3545);place(v,32,y,992,1);}
 protected void onCreate(Bundle b){
  super.onCreate(b);kr=firmware();
  Point sz=new Point();getWindowManager().getDefaultDisplay().getSize(sz);
  scale=Math.min(sz.x/1440f,sz.y/540f);
  FrameLayout root=new FrameLayout(this);
  root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff101c2a,DARK,0xff0b141c}));
  card=new FrameLayout(this);card.setBackground(bg(PANEL,0xff293648,24));
  root.addView(card,new FrameLayout.LayoutParams(px(1056),px(424),Gravity.CENTER));
  aa=label("Android Auto",32,20,172,48,20,WHITE,13);
  cp=label("CarPlay",210,20,130,48,20,WHITE,14);
  status=label("",516,20,374,48,18,MUTED,0);status.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
  TextView close=label(tr("닫기","Close"),922,20,102,48,18,WHITE,10);paint(close,0,MUTED,0xff364558);
  rule(86);
  int[] left={72,186,300,652,766,880};
  for(int j=0;j<6;j++){
   int a=increments[j];delta[j]=label((a>0?"+":"−")+Math.abs(a),left[j],117,104,60,23,WHITE,20+j);
  }
  value=label("",408,102,240,65,40,WHITE,0);
  mode=label("",410,165,236,28,16,ACCENT,0);
  for(int j=0;j<4;j++)preset[j]=label("",72+231*j,212,219,78,21,WHITE,j+1);
  rule(318);
  note=label("",32,334,600,66,18,MUTED,0);note.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
  reset=label("Reset",654,340,158,54,19,WHITE,11);
  apply=label(tr("적용","Apply"),828,340,196,54,20,DARK,12);paint(apply,ACCENT,DARK,0);apply.setTypeface(Typeface.DEFAULT_BOLD);
  setContentView(root);
  boolean err=false;
  for(int i=0;i<2;i++){
   try{stored[i]=load(i);}catch(FileNotFoundException empty){}catch(Exception bad){err=true;}
   draft[i]=stored[i];
  }
  update(err?tr("저장값을 확인할 수 없습니다. 다시 적용하세요.","Could not read a saved setting. Select a value and apply."):"");
 }
 String file(int i){return i==0?"d":"c";}
 int load(int i)throws Exception{
  BufferedReader r=new BufferedReader(new InputStreamReader(openFileInput(file(i)),"UTF-8"));
  String key=i==0?"aa_scale=":"carplay_scalf=";
  try{String s;while((s=r.readLine())!=null)if(s.startsWith(key)&&s.length()==key.length()+1){
   int n=s.charAt(key.length());if(i==0?n>=168&&n<=312:n>=70&&n<=130)return n;
  }throw new IOException();}finally{r.close();}
 }
 static String encode(int i,int val){
  if(i==0)return "aa_scale="+(char)val+"\n";
  // Native CarPlay uses the standard index to enable a custom view area.
  // DiPO reads the exact percentage independently.
  int index=val<100?(val-70)/10:(val-61)/10;
  return "scale_mode=1\ncarplay_scale="+index+"\ncarplay_scalf="+(char)val+"\n";
 }
 void save()throws Exception{
  int val=draft[tab];
  File dir=getFilesDir();if(!dir.setExecutable(true,false))throw new IOException();
  FileOutputStream o=openFileOutput("pending",MODE_WORLD_READABLE);
  try{o.write(encode(tab,val).getBytes("UTF-8"));o.getFD().sync();}finally{o.close();}
  File tmp=new File(dir,"pending");if(!tmp.setReadable(true,false)||!tmp.renameTo(new File(dir,file(tab)))||load(tab)!=val)throw new IOException();
  stored[tab]=val;
 }
 static int step(int i,int n,int dir){
  int size=Math.abs(dir);
  int next=dir<0?(n-1)/size*size:(n/size+1)*size;
  return next<(i==0?168:70)||next>(i==0?312:130)?n:next;
 }
 void update(String msg){
  boolean car=tab==1;int val=draft[tab];String unit=car?"%":" DPI";
  aa.setText(draft[0]==stored[0]?"Android Auto":"Android Auto  •");
  cp.setText(draft[1]==stored[1]?"CarPlay":"CarPlay  •");
  paint(aa,car?0:0xff1c383c,car?MUTED:ACCENT,0);
  paint(cp,car?0xff1c383c:0,car?ACCENT:MUTED,0);
  status.setText(tr("저장값   ","Saved   ")+stored[tab]+unit);value.setText(val+unit);
  reset.setText(tr("기본값  ","Reset  ")+(car?"100%":"240"));
  boolean custom=true;
  for(int j=0;j<4;j++){
   boolean on=val==(car?70+10*j:168+24*j);if(on)custom=false;
   String pct=(70+10*j)+"%";
   SpannableString txt=new SpannableString(pct+(car?"":"\n"+(168+24*j)+" DPI"));
   if(!car){txt.setSpan(new RelativeSizeSpan(0.76f),pct.length()+1,txt.length(),33);
    txt.setSpan(new ForegroundColorSpan(on?ACCENT:MUTED),pct.length()+1,txt.length(),33);}
   preset[j].setText(txt);paint(preset[j],on?0xff19363b:TILE,on?ACCENT:WHITE,on?ACCENT:0);
  }
  mode.setText(custom?tr("사용자 설정","Custom"):val==(car?100:240)?tr("기본값","Default"):tr("프리셋","Preset"));
  for(int j=0;j<6;j++){
   boolean ok=step(tab,val,increments[j])!=val;
   delta[j].setEnabled(ok);delta[j].setAlpha(ok?1f:0.28f);
  }
  if(msg.length()==0)msg=val!=stored[tab]?tr("적용을 누르면 현재 탭의 값만 저장됩니다.","Apply to save this tab only."):car?tr("적용 후 내비를 재부팅하세요.","Restart the head unit after applying changes."):tr("적용 후 Android Auto를 다시 연결하세요.","Reconnect Android Auto after applying changes.");
  note.setText(msg);
 }
 public void onClick(View t){
  int n=t.getId();
  if(n==10){finish();return;}
  if(n==13||n==14){tab=n-13;update("");return;}
  if(n==12){try{save();update(tab==1?tr("저장했습니다. 내비를 재부팅하세요.","Saved. Restart the head unit to update CarPlay."):tr("저장했습니다. Android Auto를 다시 연결하세요.","Saved. Reconnect Android Auto."));}
   catch(Exception e){update(tr("저장 실패. 파일 권한을 확인하세요.","Could not save. Check file permissions."));}return;}
  if(n>=1&&n<=4)draft[tab]=tab==1?70+10*(n-1):168+24*(n-1);
  else if(n>=20&&n<=25)draft[tab]=step(tab,draft[tab],increments[n-20]);
  else draft[tab]=tab==1?100:240;
  update("");
 }
}
