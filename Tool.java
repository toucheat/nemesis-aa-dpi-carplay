import java.io.*;
import java.security.MessageDigest;
import java.util.zip.Adler32;
public class Tool {
 static byte[] b; static int d,cur;
 static String stage="input";
 static void check(boolean ok)throws IOException{if(!ok)throw new IOException(stage);}
 static boolean fits(int key,String path)throws Exception{
  return s(key).length()==path.length()&&(key==0||s(key-1).compareTo(path)<0)
    &&(key+1==i(d+56)||path.compareTo(s(key+1))<0);
 }
 static String descriptor(int type)throws Exception{
  check(type>=0&&type<i(d+64));return s(i(d+i(d+68)+type*4));
 }
 static boolean signature(int method,String result)throws Exception{
  int proto=w(d+i(d+92)+method*8+2);check(proto<i(d+72));
  int at=d+i(d+76)+12*proto,params=i(at+8);
  return params!=0&&i(d+params)==1&&descriptor(w(d+params+4)).equals("Ljava/lang/String;")
   &&descriptor(i(at+4)).equals(result);
 }
 static int w(int p){return (b[p]&255)|((b[p+1]&255)<<8);}
 static int i(int p){return w(p)|(w(p+2)<<16);}
 static void put(int p,int n){b[p]=(byte)n;b[p+1]=(byte)(n>>8);}
 static int u()throws Exception{int a=0;for(int n=0;n<35;n+=7){int x=b[cur++]&255;a|=(x&127)<<n;if(x<128)return a;}throw new IOException();}
 static int pos(int n)throws Exception{check(n>=0&&n<i(d+56));cur=d+i(d+i(d+60)+4*n);u();return cur;}
 static String s(int n)throws Exception{int p=pos(n),e=p;while(b[e]!=0)e++;return new String(b,p,e-p,"UTF-8");}
 static void sum(int p,int start,int end){Adler32 a=new Adler32();a.update(b,start,end-start);int h=(int)a.getValue();put(p,h);put(p+2,h>>>16);}
 static void run(String[] a)throws Exception{
  boolean cp=a.length>2&&a[2].equals("cp");
  stage="invalid input length";
  File f=new File(a[0]);check(f.length()>112&&f.length()<24000000);
  b=new byte[(int)f.length()];DataInputStream in=new DataInputStream(new FileInputStream(f));in.readFully(b);in.close();
  if(a.length>2&&a[2].equals("core")){
   stage="expected 32-bit ARM library";
   check(i(0)==0x464c457f&&w(18)==40&&b[4]==1);
   byte[] old="/data/nemesis/epp/settings".getBytes("UTF-8");
   stage="multiple settings paths in CarPlayCore";
   int at=-1;
   scan:for(int j=0;j<b.length-old.length;j++){if(b[j]!=47)continue;for(int k=0;k<old.length;k++)if(b[j+k]!=old[k])continue scan;
    if(b[j+old.length]!=0)continue;check(at<0);at=j;}
   stage="Improved view-area path missing";check(at>0);
   String near=new String(b,Math.max(0,at-1024),Math.min(b.length,at+1024)-Math.max(0,at-1024),"ISO-8859-1");
   stage="CarPlayCore scale markers missing";check(near.contains("carplay_scale")&&near.contains("scale_mode"));
   System.arraycopy("/data/data/kr.aa.d/files/c".getBytes("UTF-8"),0,b,at,old.length);
   stage="cannot write library";FileOutputStream stream=new FileOutputStream(a[1]);stream.write(b);stream.close();return;
  }
  stage="invalid DEX or ODEX header";
  boolean od=i(0)==0x0a796564;d=od?i(8):0;check(i(d)==0x0a786564&&i(d+36)==112);
  int len=i(d+32);check(len>112&&len<=b.length-d);
  String cls=cp?"Lepp/CarPlayScale;":"Lepp/AaScale;";
  stage="missing "+cls+" - check Improved installation and patch order";
  int cd=0;
  for(int j=0;j<i(d+96);j++){int x=d+i(d+100)+32*j;
   if(descriptor(i(x)).equals(cls)){cd=d+i(x+24);break;}}
  check(cd>d);
  stage="invalid scale class metadata";cur=cd;
  int nf=u()+u(),nm=u(),nv=u();
  check(nf>=0&&nf<=i(d+80)&&nm>0&&nv>=0&&nm<=i(d+88)-nv);
  for(int j=0;j<nf;j++){u();u();}
  int idx=0,p=0,q=0,r=0,pi=-1;
  for(int j=0;j<nm;j++){
   idx+=u();int flags=u(),off=u(),save=cur;
   check(idx>=0&&idx<i(d+88));
   if((flags&8)==0||off==0)continue;
   int x=d+off+16;String name=s(i(d+i(d+92)+idx*8+4));
   if(name.equals("percent")&&signature(idx,"I")){p=x;pi=idx;}
   if(name.equals("from")&&signature(idx,"D"))q=x;
   if(name.equals("read")&&signature(idx,"Ljava/lang/String;"))r=x;
   cur=save;
  }
  stage="missing percent(String), read(String) or from(String)";check(p>0&&r>0&&(cp||q>0));
  stage="unsupported percent() layout";check(i(p-4)==29&&w(p-16)==3&&w(p-14)==1&&w(p-10)==0);
  stage="unsupported read() length";check(i(r-4)>0&&i(r-4)<=(d+len-r)/2);
  stage="unsupported percent() instructions";
  int[] shape={0x238,26,-1,-1,2,10,0x1112,0x1033,19,0x12,-1,-1,2,10,0xd8,0xd000,0x3a,10,0x7112,0x1035,7,-1,-1,0x44,1,15,19,100,15};
  if(cp)shape=new int[]{0x238,26,-1,-1,2,10,0x1112,0x1033,19,0x12,-1,-1,2,0x20a,0x2d8,0xd002,0x23a,10,-1,-1,0x121,0x1235,5,0x244,0x200,0x20f,0x213,100,0x20f};
  for(int j=0;j<shape.length;j++)check(shape[j]<0||w(p+j*2)==shape[j]);
  stage="unsupported from() instructions";
  if(!cp)check(i(q-4)==13&&w(q)==0x1071&&w(q+2)==pi&&w(q+10)==0x218&&w(q+18)==0x4059);
  stage="Improved settings path missing in read()";
  int key=-1;
  for(int j=r;j<r+i(r-4)*2-4;j+=2)if(w(j)==0x31a&&w(j+2)<i(d+56)&&s(w(j+2)).equals("/data/nemesis/epp/settings"))key=w(j+2);
  check(key>=0);
  String path=cp?"/data/data/kr.aa.d/files/c":"/data/data/kr.aa.d/files/d";
  stage="no sorted settings path fits this DEX";
  if(!fits(key,path))path=cp?"/data/nemesis/epp/settingC":"/data/nemesis/epp/settingA";
  check(fits(key,path));
  System.out.println("AA DPI: "+cls+" reads "+path);
  System.arraycopy(path.getBytes("UTF-8"),0,b,pos(key),path.length());
  // charAt(0) represents the requested DPI. Invalid or missing input defaults to 240.
  int[] code={0x113,90,0x1034,10,0x113,312,0x1036,6,0,0,0,15,19,240,15};
  for(int j=0;j<code.length;j++)put(p+28+j*2,code[j]);
  if(cp){
   stage="CarPlay scale key missing or out of order";
   int k=-1;for(int j=1;j<i(d+56)-1;j++)if(s(j).equals("carplay_scale")){k=j;break;}
   check(k>0&&s(k+1).compareTo("carplay_scalf")>0);
   b[pos(k)+12]='f';
   put(p+26,10);put(p+30,70);put(p+38,130);put(p+54,100);
  }else put(q+18,0x406e);
  MessageDigest md=MessageDigest.getInstance("SHA-1");md.update(b,d+32,len-32);System.arraycopy(md.digest(),0,b,d+12,20);
  sum(d+8,d+12,d+len);
  stage="invalid ODEX dependency offsets";
  if(od){int start=i(16),end=i(24)+i(28);check(start>=d+len&&end>=start&&end<=b.length);sum(36,start,end);}
  stage="cannot write patched DEX";FileOutputStream out=new FileOutputStream(a[1]);out.write(b);out.close();
 }
 public static void main(String[] a){
  String part=a.length<3?"aa":a[2];
  try{check(part.equals("aa")||part.equals("cp")||part.equals("core"));run(a);}
  catch(Exception e){e.printStackTrace();System.out.println("AA DPI ["+part+"]: "+stage+" ("+e.getClass().getSimpleName()+")");System.exit(1);}
 }
}
