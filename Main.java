package dev.vix.pressure;
import android.app.Activity;
import android.hardware.*;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.io.*;
import java.util.*;
public class Main extends Activity implements SensorEventListener {
 SensorManager sm; LinearLayout box; int w,h,bpm; long stamp; boolean home,active; TextView pulse;
 int mint=0xff62eed4;
 public void onCreate(android.os.Bundle b){
 super.onCreate(b);sm=(SensorManager)getSystemService(SENSOR_SERVICE);
 w=getResources().getDisplayMetrics().widthPixels;h=getResources().getDisplayMetrics().heightPixels;menu();}
 void page(String title){
 stop();home=false; ScrollView s=new ScrollView(this);s.setBackgroundColor(0xff000000);
 box=new LinearLayout(this);box.setOrientation(1);box.setGravity(1);box.setPadding(w/7,h/6,w/7,h/6);s.addView(box);setContentView(s);label(title,7,mint);}
 TextView label(String t,int size,int c){
 TextView v=new TextView(this);v.setGravity(17);v.setTextColor(c);v.setTextSize(0,w*size/100f);v.setText(t);v.setPadding(0,h/80,0,h/80);box.addView(v,-1,-2);return v;}
 void button(String t,View.OnClickListener action){
 TextView v=label(t,6,-1);v.setMinHeight(h/6);GradientDrawable g=new GradientDrawable();g.setColor(0xff163437);g.setCornerRadius(w/9);v.setBackground(g);v.setOnClickListener(action);((LinearLayout.LayoutParams)v.getLayoutParams()).topMargin=h/60;}
 void menu(){page("VixPressure");home=true;button("Log cuff reading",v->entry());button("Watch pulse",v->start());button("History / CSV",v->history());button("Sensors",v->sensors());label("Blood pressure comes from your cuff only.",5,-1);}
 public void onBackPressed(){if(home)finish();else menu();}
 void entry(){
 page("Cuff · mmHg"); label("SYS           DIA",5,-1);
 LinearLayout row=new LinearLayout(this);row.setGravity(17);box.addView(row,-1,h*4/10);
 NumberPicker a=picker(row,350),b=picker(row,250);
 long time=stamp;int hr=bpm;
 TextView status=label("Set both values",5,mint);
 button("Review",v->{int x=a.getValue(),y=b.getValue();if(y==0||x<=y){status.setText("Check SYS and DIA");return;}
 page("Confirm cuff");label(x+" / "+y,10,-1);label("mmHg",5,mint);
 boolean paired=time>0&&System.currentTimeMillis()-time>=0&&System.currentTimeMillis()-time<300000;
 label(paired?"Watch "+hr+" bpm at "+date(time):"No watch pulse",5,-1);
 button("Save",z->{try(FileOutputStream f=openFileOutput("log",MODE_APPEND)){
 f.write((System.currentTimeMillis()+","+x+","+y+","+(paired?hr:"")+","+(paired?time:"")+"\n").getBytes("UTF-8"));stamp=0;history();
 }catch(IOException e){toast("Save failed");}});button("Cancel",z->menu());});}
 NumberPicker picker(LinearLayout row,int max){
 NumberPicker p=new NumberPicker(this);p.setMaxValue(max);p.setOnLongPressUpdateInterval(65);p.setWrapSelectorWheel(true);p.setFormatter(i->i==0?"—":""+i);
 p.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);row.addView(p,w/3,-1);return p;}
 String date(long t){return new java.text.SimpleDateFormat("dd MMM HH:mm",Locale.US).format(new Date(t));}
 void toast(String t){Toast.makeText(this,t,Toast.LENGTH_LONG).show();}
 void history(){
 page("Cuff history");ArrayList<String> lines=new ArrayList<>();
 if(getFileStreamPath("log").exists())try(BufferedReader r=new BufferedReader(new InputStreamReader(openFileInput("log")))){
 String l;while((l=r.readLine())!=null)lines.add(l);}catch(IOException e){toast("Read failed");return;}
 if(lines.isEmpty()){label("No readings yet",6,-1);return;}
 button("Export CSV",v->{File dir=getExternalFilesDir(null);if(dir==null){toast("Storage unavailable");return;}
 try(PrintWriter p=new PrintWriter(new File(dir,"pressure.csv"))){p.println("saved_epoch_ms,cuff_sys_mmHg,cuff_dia_mmHg,watch_bpm,pulse_epoch_ms");for(String l:lines)p.println(l);toast(p.checkError()?"Export failed":"Saved pressure.csv");}catch(IOException e){toast("Export failed");}});
 Collections.reverse(lines);for(String l:lines){String[] a=l.split(",",-1);if(a.length!=5)continue;label(date(Long.parseLong(a[0])),5,mint);label(a[1]+" / "+a[2]+(a[3].isEmpty()?"":"\n"+a[3]+" bpm"),7,-1);}}
 void sensors(){page("Sensors");for(Sensor s:sm.getSensorList(-1)){label(s.getName(),6,-1);label(s.getType()+" · "+s.getStringType(),5,mint);}}
 void start(){if(checkSelfPermission("android.permission.BODY_SENSORS")!=0){requestPermissions(new String[]{"android.permission.BODY_SENSORS"},7);return;}
 page("Watch pulse");stamp=0;pulse=label("Waiting…",8,-1);Sensor s=sm.getDefaultSensor(21);
 active=s!=null&&sm.registerListener(this,s,SensorManager.SENSOR_DELAY_NORMAL);
 if(!active)pulse.setText("Unavailable");
 button("Log cuff reading",v->entry());label("Latest pulse attaches for 5 minutes. Hold still.",5,mint);}
 public void onRequestPermissionsResult(int code,String[] p,int[] r){if(r.length>0&&r[0]==0)start();else toast("Pulse permission denied");}
 public void onSensorChanged(SensorEvent e){if(active&&e.accuracy>0&&e.values[0]>0){bpm=Math.round(e.values[0]);stamp=System.currentTimeMillis();pulse.setText(bpm+" bpm");}}
 public void onAccuracyChanged(Sensor s,int a){}
 void stop(){if(active){sm.unregisterListener(this);active=false;}}
 protected void onPause(){super.onPause();if(active){stop();pulse.setText("Paused");button("Restart",v->start());}}
}
