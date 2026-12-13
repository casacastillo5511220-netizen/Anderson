package pe.saborpizza.pedidos;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.*;
import android.widget.*;
public class MainActivity extends Activity {
 private static final String HOME="https://sabor-pizza-menu.vercel.app/";
 private WebView web; private LinearLayout splash; private ProgressBar progress; private boolean fallback=false;
 @Override public void onCreate(Bundle state){
 super.onCreate(state);
 getWindow().setStatusBarColor(Color.parseColor("#731810"));getWindow().setNavigationBarColor(Color.parseColor("#731810"));
 FrameLayout root=new FrameLayout(this);web=new WebView(this);root.addView(web,new FrameLayout.LayoutParams(-1,-1));
 progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);root.addView(progress,new FrameLayout.LayoutParams(-1,dp(3),Gravity.TOP));
 splash=new LinearLayout(this);splash.setOrientation(LinearLayout.VERTICAL);splash.setGravity(Gravity.CENTER);splash.setPadding(dp(24),dp(24),dp(24),dp(24));splash.setBackgroundColor(Color.parseColor("#36150E"));
 ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.brand_logo);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);logo.setContentDescription("Logo de Sabor Pizza");splash.addView(logo,new LinearLayout.LayoutParams(dp(240),dp(220)));
 TextView title=new TextView(this);title.setText("¡Bienvenido a Sabor Pizza!");title.setTextSize(22);title.setGravity(Gravity.CENTER);title.setTextColor(Color.parseColor("#FFD42A"));splash.addView(title);splash.addView(new ProgressBar(this));root.addView(splash,new FrameLayout.LayoutParams(-1,-1));setContentView(root);
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(true);s.setAllowContentAccess(false);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setSupportMultipleWindows(true);
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return route(req.getUrl());}
 @Override public void onPageFinished(WebView v,String url){splash.setVisibility(View.GONE);}
 @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError err){if(req.isForMainFrame()&&!fallback){fallback=true;v.loadUrl("file:///android_asset/index.html");Toast.makeText(MainActivity.this,"Carta guardada: confirma precios y disponibilidad por WhatsApp.",Toast.LENGTH_LONG).show();}}
 @Override public void onReceivedHttpError(WebView v,WebResourceRequest req,WebResourceResponse resp){if(req.isForMainFrame()&&!fallback&&resp.getStatusCode()>=400){fallback=true;v.loadUrl("file:///android_asset/index.html");}}
 });
 web.setWebChromeClient(new WebChromeClient(){
 @Override public void onProgressChanged(WebView v,int n){progress.setProgress(n);progress.setVisibility(n>=100?View.GONE:View.VISIBLE);}
 @Override public boolean onCreateWindow(WebView v,boolean dialog,boolean gesture,android.os.Message result){WebView temp=new WebView(MainActivity.this);temp.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest req){external(req.getUrl());w.destroy();return true;}});((WebView.WebViewTransport)result.obj).setWebView(temp);result.sendToTarget();return true;}
 });if(state==null||web.restoreState(state)==null)web.loadUrl(HOME);
 }
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private boolean route(Uri u){if("https".equals(u.getScheme())&&"sabor-pizza-menu.vercel.app".equals(u.getHost()))return false;if("file".equals(u.getScheme())&&"/android_asset/index.html".equals(u.getPath()))return false;external(u);return true;}
 private void external(Uri u){String s=u.getScheme();if(!"https".equals(s)&&!"tel".equals(s)&&!"whatsapp".equals(s))return;try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){new AlertDialog.Builder(this).setMessage("No se pudo abrir el enlace. Contacta al 949 446 986.").setPositiveButton("Aceptar",null).show();}}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else new AlertDialog.Builder(this).setTitle("Sabor Pizza").setMessage("¿Deseas salir?").setNegativeButton("Continuar",null).setPositiveButton("Salir",(d,w)->finish()).show();}
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}