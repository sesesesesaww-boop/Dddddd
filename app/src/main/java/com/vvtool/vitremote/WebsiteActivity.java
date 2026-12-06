package com.vvtool.vitremote;
import android.os.Build;
import android.app.Activity;import android.os.Bundle;import android.view.View;import android.webkit.*;import android.net.Uri;import android.widget.Toast;
public class WebsiteActivity extends Activity {
    private WebView web;
    @Override protected void onCreate(Bundle b){super.onCreate(b);hideBars();String url=ConfigStore.website(this);if(url.isEmpty()){Toast.makeText(this,"No enabled HTTPS website is configured.",Toast.LENGTH_LONG).show();finish();return;}
        web=new WebView(this);web.setBackgroundColor(-1);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setLoadWithOverviewMode(true);s.setUseWideViewPort(true);s.setSupportZoom(false);s.setBuiltInZoomControls(false);s.setDisplayZoomControls(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if("https".equalsIgnoreCase(r.getUrl().getScheme()))return false;Toast.makeText(WebsiteActivity.this,"Only HTTPS links are allowed.",Toast.LENGTH_SHORT).show();return true;}});web.setWebChromeClient(new WebChromeClient());setContentView(web);if(b==null)web.loadUrl(url);hideBars();
        if(Build.VERSION.SDK_INT>=23){android.app.NotificationManager nm=getSystemService(android.app.NotificationManager.class);if(nm!=null)nm.cancel(2107);}
    }
    private void hideBars(){getWindow().setFlags(1024,1024);if(android.os.Build.VERSION.SDK_INT>=30){android.view.WindowInsetsController c=getWindow().getInsetsController();if(c!=null){c.hide( android.view.WindowInsets.Type.statusBars()|android.view.WindowInsets.Type.navigationBars());c.setSystemBarsBehavior(2);}}getWindow().getDecorView().setSystemUiVisibility(5894|1024|512|256);}
    @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)hideBars();}
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){if(web!=null){web.stopLoading();web.destroy();web=null;}super.onDestroy();}
}
