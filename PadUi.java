package dev.konraditurbe.osmosis.ui;
import android.app.*;import android.content.*;import android.net.Uri;import android.view.*;import android.webkit.*;import android.widget.*;
public class PadUi {
public final LinearLayout root;final MainActivity c;final View cam;final LinearLayout tools;final WebView w;TextView status;
String a="",k="";final String site="https://channels.weixin.qq.com/";
LinearLayout col(){LinearLayout l=new LinearLayout(c);l.setOrientation(1);return l;}
void btn(LinearLayout l,String s,Runnable r){Button b=new Button(c);b.setText(s);b.setAllCaps(false);l.addView(b);b.setOnClickListener(v->r.run());}
void msg(String s){Toast.makeText(c,s,1).show();}
TextView text(LinearLayout l,String s){TextView t=new TextView(c);t.setText(s);t.setTextSize(16);l.addView(t);return t;}
public PadUi(MainActivity c,View cam){this.c=c;this.cam=cam;root=col();
LinearLayout top=new LinearLayout(c);root.addView(top);text(top,"Easy Live Pad 2.3");btn(top,"工作台",()->mode(0));btn(top,"网页/评论全屏",()->mode(1));btn(top,"相机全屏",()->mode(2));btn(top,"网页返回",()->wBack());btn(top,"刷新",()->wReload());
LinearLayout row=new LinearLayout(c);root.addView(row,new LinearLayout.LayoutParams(-1,0,1));
tools=col();row.addView(tools,new LinearLayout.LayoutParams(0,-1,22));
ScrollView scroll=new ScrollView(c);tools.addView(scroll);LinearLayout l=col();scroll.addView(l);l.setPadding(8,8,8,8);
text(l,"推流工作台");status=text(l,"");btn(l,"收地址",()->capture(true));btn(l,"收密钥",()->capture(false));btn(l,"核对/手填",()->form());btn(l,"清除参数",()->{if(c.padActive()){msg("先停止推流");return;}a=k="";prefs().edit().remove("rtmp_url").apply();refresh();});
btn(l,"停止相机推流",()->new AlertDialog.Builder(c).setMessage("请先在视频号结束直播。确定停止相机推流？").setNegativeButton("取消",null).setPositiveButton("停止",(d,x)->c.padStop()).show());
text(l,"在中间左滑相机选择 Stream，填写 Wi-Fi/热点。推流后在官方网页确认预览并开播。右侧看评论。背景暂未支持。");
row.addView(cam,new LinearLayout.LayoutParams(0,-1,30));
w=new WebView(c);row.addView(w,new LinearLayout.LayoutParams(0,-1,48));
WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
java.util.regex.Matcher m=java.util.regex.Pattern.compile("Chrome/([0-9.]+)").matcher(s.getUserAgentString());s.setUserAgentString("Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/"+(m.find()?m.group(1):"131.0.0.0")+" Safari/537.36");
CookieManager.getInstance().setAcceptCookie(true);
w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();String h=u.getHost();return !("https".equals(u.getScheme())&&h!=null&&(h.equals("qq.com")||h.endsWith(".qq.com")||h.equals("wechat.com")||h.endsWith(".wechat.com")));}});w.setWebChromeClient(new WebChromeClient());c.setContentView(root);w.loadUrl(site);refresh();}
void mode(int n){tools.setVisibility(n==0?0:8);cam.setVisibility(n==1?8:0);w.setVisibility(n==2?8:0);}
void wReload(){w.reload();} void wBack(){if(w.canGoBack())w.goBack();}
SharedPreferences prefs(){return c.getSharedPreferences("osmosis",0);}
public void refresh(){status.setText(c.padState()+"\n地址: "+(a.isEmpty()?"未收取":"已收取")+" / 密钥: "+(k.isEmpty()?"未收取":"已收取"));}
boolean url(String s){Uri u=Uri.parse(s);return ("rtmp".equals(u.getScheme())||"rtmps".equals(u.getScheme()))&&u.getHost()!=null&&!s.matches("(?s).*\\s.*");}
void capture(boolean addr){try{ClipData d=((ClipboardManager)c.getSystemService(Context.CLIPBOARD_SERVICE)).getPrimaryClip();String s=d.getItemAt(0).coerceToText(c).toString().trim();if(s.isEmpty()||(addr?!url(s):url(s))){msg("剪贴板内容不匹配");return;}if(addr)a=s;else k=s;refresh();}catch(Exception e){msg("请复制网页参数或手填");}}
void form(){LinearLayout l=col();EditText e=new EditText(c),f=new EditText(c);e.setHint("RTMP 地址");e.setText(a);e.setSaveEnabled(false);l.addView(e);f.setHint("密钥(完整地址可留空)");f.setInputType(129);f.setText(k);f.setSaveEnabled(false);f.setImportantForAutofill(2);l.addView(f);
AlertDialog d=new AlertDialog.Builder(c).setTitle("本场参数").setView(l).setNegativeButton("取消",null).setPositiveButton("保存",null).create();d.setOnShowListener(x->d.getButton(-1).setOnClickListener(v->{String u=e.getText().toString().trim(),q=f.getText().toString().trim();if(c.padActive()||!url(u)||q.matches("(?s).*\\s.*")||(!q.isEmpty()&&(u.contains("?")||url(q)))){msg("请停止推流或核对参数");return;}a=u;k=q;if(!q.isEmpty())u=u.replaceAll("/+$","")+"/"+q.replaceAll("^/+","");prefs().edit().putString("rtmp_url",u).apply();CookieManager.getInstance().flush();refresh();d.dismiss();msg("已保存，左滑相机选择 Stream");}));d.show();}
public void close(){CookieManager.getInstance().flush();w.stopLoading();if(w.getParent() instanceof ViewGroup)((ViewGroup)w.getParent()).removeView(w);w.destroy();}
}
