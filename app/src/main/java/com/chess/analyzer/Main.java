package com.chess.analyzer;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;
import java.util.concurrent.*;
public class Main extends Activity {
 WebView web; ExecutorService worker=Executors.newSingleThreadExecutor();
 public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);setContentView(web);web.getSettings().setJavaScriptEnabled(true);web.addJavascriptInterface(new Bridge(),"Engine");web.loadUrl("file:///android_asset/index.html");}
 class Bridge {
 @JavascriptInterface public void analyze(String fen){worker.execute(()->{
 String result="";try{
 if(!fen.matches("[a-zA-Z0-9 /-]+"))throw new IOException("Invalid FEN");
 Process p=new ProcessBuilder(getApplicationInfo().nativeLibraryDir+"/libstockfish.so").redirectErrorStream(true).start();
 BufferedWriter w=new BufferedWriter(new OutputStreamWriter(p.getOutputStream()));
 BufferedReader rd=new BufferedReader(new InputStreamReader(p.getInputStream()));
 w.write("uci\n");w.flush();String l;while((l=rd.readLine())!=null&&!l.equals("uciok")){}
 w.write("isready\n");w.flush();while((l=rd.readLine())!=null&&!l.equals("readyok")){}
 w.write("position fen "+fen+"\ngo depth 15\n");w.flush();
 String score="";while((l=rd.readLine())!=null){if(l.contains(" score "))score=l;if(l.startsWith("bestmove ")){result=l.split(" ")[1]+"|"+score;break;}}
 w.write("quit\n");w.flush();p.destroy();
 }catch(Exception e){result="error|"+e.getMessage();}
 final String out=result;runOnUiThread(()->web.evaluateJavascript("engineResult("+org.json.JSONObject.quote(fen)+","+org.json.JSONObject.quote(out)+")",null));
 });}
 }
}
