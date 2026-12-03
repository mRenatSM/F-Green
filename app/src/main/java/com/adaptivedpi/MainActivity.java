package com.adaptivedpi;
import android.app.*;import android.os.*;import android.content.*;import android.net.VpnService;import android.widget.*;import android.view.ViewGroup;
public class MainActivity extends Activity {
 private EditText host; private TextView log; private Spinner mode; private final Handler handler=new Handler();
 private final Runnable refresh=new Runnable(){public void run(){log.setText(TunnelService.status());handler.postDelayed(this,1000);}};
 @Override public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(28,32,28,28);setContentView(root);
 TextView title=new TextView(this);title.setText("AdaptiveDPI 0.1");title.setTextSize(28);root.addView(title);
 mode=new Spinner(this);mode.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"VPN (экспериментальный)","SOCKS5 — 127.0.0.1:1080"}));root.addView(mode);
 host=new EditText(this);host.setSingleLine(true);host.setHint("HTTPS-адрес для проверки");host.setText("https://example.com/");root.addView(host);
 Button start=new Button(this);start.setText("Подобрать профиль и запустить");root.addView(start);start.setOnClickListener(v->{if(mode.getSelectedItemPosition()==0){Intent i=VpnService.prepare(this);if(i!=null){startActivityForResult(i,1);return;}}launch();});
 Button stop=new Button(this);stop.setText("Остановить");root.addView(stop);stop.setOnClickListener(v->stopService(new Intent(this,TunnelService.class)));
 Button copy=new Button(this);copy.setText("Копировать журнал");root.addView(copy);copy.setOnClickListener(v->((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("AdaptiveDPI",TunnelService.status())));
 log=new TextView(this);log.setTextIsSelectable(true);ScrollView scroll=new ScrollView(this);scroll.addView(log);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));}
 private void launch(){Intent i=new Intent(this,TunnelService.class).putExtra("vpn",mode.getSelectedItemPosition()==0).putExtra("url",host.getText().toString());startForegroundService(i);}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==1&&c==RESULT_OK)launch();}
 @Override protected void onResume(){super.onResume();handler.post(refresh);}
 @Override protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
}
