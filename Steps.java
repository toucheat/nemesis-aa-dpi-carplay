package kr.aa.d;
public class Steps{
 public static void main(String[] args){
 int count=0;
 for(int t=0;t<=1;t++){
 int lo=t==0?168:70,hi=t==0?312:130;
 for(int n=lo;n<=hi;n++)for(int dir:Main.increments){
 int delta=dir>0?1:-1,w=n+delta;while(w%Math.abs(dir)!=0)w+=delta;
 if(w<lo||w>hi)w=n;
 if(Main.step(t,n,dir)!=w)throw new Error();count++;
 }}
 if(!Main.korean("GL3.KOR.S5W_M.V123","")||Main.korean("GL3.EUR.S5W_M.V123","gl3_kr")||Main.korean("","")||!Main.korean("","gl3_kr"))throw new Error();
 System.out.println(count+" step cases and 4 region cases passed.");
 }}
