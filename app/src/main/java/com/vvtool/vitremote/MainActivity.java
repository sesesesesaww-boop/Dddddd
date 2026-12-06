package com.vvtool.vitremote;
import android.app.Activity;import android.os.Bundle;import android.os.Build;import android.provider.Settings;import android.content.Intent;import android.widget.*;import android.view.View;
public class MainActivity extends Activity {
    private TextView status; private boolean opened=false;
    @Override protected void onCreate(Bundle b){super.onCreate(b);show("Connecting to Firebase…");if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=0)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},9);
        if(!ConfigStore.website(this).isEmpty())openPage();
        FirebaseConfig.refresh(this,(ok,msg)->runOnUiThread(()->{if(isFinishing())return;if(ok&&!ConfigStore.website(this).isEmpty())openPage();else if(status!=null)status.setText(msg+"\nConfigure an HTTPS URL in the admin dashboard.");}));
    }
    private void openPage(){if(opened)return;opened=true;startActivity(new Intent(this,WebsiteActivity.class));finish();}
    private void show(String message){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(28,36,28,24);l.setBackgroundColor(0xfff4f6fa);
        TextView h=new TextView(this);h.setText("WebsiteControl");h.setTextSize(27);h.setTextColor(0xff172033);l.addView(h);
        status=new TextView(this);status.setText(message);status.setTextSize(14);status.setTextColor(0xff344054);status.setPadding(0,22,0,16);l.addView(status);
        Button refresh=new Button(this);refresh.setText("Refresh Firebase settings");refresh.setOnClickListener(v->{status.setText("Refreshing…");FirebaseConfig.refresh(this,(ok,m)->runOnUiThread(()->{if(ok&&!ConfigStore.website(this).isEmpty())openPage();else if(status!=null)status.setText(m);}));});l.addView(refresh);
        Button access=new Button(this);access.setText("Enable Accessibility detection");access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));l.addView(access);
        Button admin=new Button(this);admin.setText("Open admin dashboard");admin.setOnClickListener(v->startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://fdhddhsh-f929b.web.app"))));l.addView(admin);
        TextView note=new TextView(this);note.setText("Only packages added and enabled by the administrator are monitored. Android may block background launches; a notification is provided as a fallback.");note.setTextSize(12);note.setTextColor(0xff667085);note.setPadding(0,20,0,0);l.addView(note);setContentView(l);
    }
}
