package com.khelendra.swipeapply;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.graphics.pdf.PdfRenderer;
import android.net.Uri;import android.os.*;import android.speech.RecognizerIntent;import android.view.*;import android.widget.*;
import org.json.*;import java.io.*;import java.net.*;import java.util.*;

public class MainActivity extends Activity{
 LinearLayout root,content;TextView status;EditText command;SharedPreferences p;int idx=0;String tab="swipe";
 ArrayList<String[]> jobs=new ArrayList<String[]>();boolean loading=false;String loadMsg="Live jobs load ho rahe hain…";
 String[][] seed={
  {"QUASYSAI","AI/ML Intern","Internshala","₹10–15k/mo • Apply by 3 Jan 2027","RAG • Python • ML","94% match","https://internshala.com/internships/artificial-intelligence-internship/"},
  {"Sudh Desi","AI Intern","Internshala","₹15–25k/mo • Apply by 1 Jan 2027","AI Agents • LLM","92% match","https://internshala.com/internships/artificial-intelligence-internship/"},
  {"NAVIGLOBAL","AI Agent Intern","Internshala","₹10–12k/mo • Apply by 2 Jan 2027","AI Agents • APIs","91% match","https://internshala.com/internships/artificial-intelligence-internship/"},
  {"Shortcastle","AI Agents Developer","Cutshort","₹7–10k/mo • Remote","Agents • LLM","90% match","https://cutshort.io/jobs/ai-engineer-jobs"},
  {"SonicAI","Software Engineer Intern","Wellfound","Remote • AI product","Full-stack • AI","89% match","https://wellfound.com/jobs"}};
 String defaultResume="Khelendra Meena\nB.Tech CSE, JECRC Jaipur (2024–2028) • CGPA 8.65\n\nSKILLS\nPython, JavaScript, React, Django, FastAPI, Node.js, PostgreSQL, Redis, Socket.IO, pgvector, RAG, AI Agents, Ollama, Docker\n\nPROJECTS\n• SupportIQ — Multi-tenant AI support agent; hybrid RAG (pgvector + BM25 + rerank), faithfulness 0.91\n• TaskForge — Distributed task queue on Redis\n• SyncDoc — Real-time collaborative editor, Socket.IO/Yjs\n• Hybrid Shorts Generator — Local Whisper + Laya + Ollama pipeline\n\nGitHub: github.com/Khelendrameena";
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("swipe",0);idx=p.getInt("idx",0);
  for(String[] s:seed)jobs.add(s);build();fetchLive();}
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 TextView tv(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);t.setPadding(dp(4),dp(3),dp(4),dp(3));return t;}
 Button btn(String s,int bg){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setBackgroundColor(bg);b.setAllCaps(false);b.setTextSize(13);
  LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,dp(50),1);l.setMargins(dp(3),dp(4),dp(3),dp(4));b.setLayoutParams(l);return b;}
 LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setBackgroundColor(Color.rgb(24,28,52));c.setPadding(dp(18),dp(16),dp(18),dp(16));
  LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.setMargins(0,dp(7),0,dp(7));c.setLayoutParams(l);return c;}
 void build(){
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(10,12,24));root.setPadding(dp(12),dp(12),dp(12),dp(8));
  root.addView(tv("SwipeApply AI  •  Live Jobs",24,Color.WHITE,true));
  root.addView(tv(loading?"⏳ "+loadMsg:"Right = Apply Queue + pack + cold DM  •  Left = Reject",12,Color.rgb(170,180,220),false));
  LinearLayout tabs=new LinearLayout(this);String[] names={"swipe","queue","resume","chat","sources"};
  for(final String n:names){Button b=btn(n.substring(0,1).toUpperCase()+n.substring(1),tab.equals(n)?Color.rgb(99,70,255):Color.rgb(35,40,70));
   b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){tab=n;build();}});tabs.addView(b);}
  root.addView(tabs);
  status=tv(p.getString("status","Ready."),13,Color.rgb(120,255,190),false);root.addView(status);
  ScrollView sv=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);sv.addView(content);
  root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout row=new LinearLayout(this);command=new EditText(this);
  command.setHint(tab.equals("chat")?"Muse ko bolo: resume me LangGraph add karo…":"Command: apply / reject / improve resume");
  command.setTextColor(Color.WHITE);command.setHintTextColor(Color.GRAY);command.setBackgroundColor(Color.rgb(28,32,58));command.setPadding(dp(10),dp(8),dp(10),dp(8));
  row.addView(command,new LinearLayout.LayoutParams(0,dp(54),1));
  Button mic=btn("🎤",Color.rgb(220,70,120));mic.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(54)));
  mic.setOnClickListener(new View.OnClickListener(){public void onClick(View v){voice();}});row.addView(mic);
  Button go=btn(tab.equals("chat")?"Send":"Run",Color.rgb(99,70,255));go.setLayoutParams(new LinearLayout.LayoutParams(dp(72),dp(54)));
  go.setOnClickListener(new View.OnClickListener(){public void onClick(View v){run(command.getText().toString());command.setText("");}});row.addView(go);
  root.addView(row);setContentView(root);
  if(tab.equals("swipe"))showSwipe();else if(tab.equals("queue"))showQueue();else if(tab.equals("resume"))showResume();
  else if(tab.equals("chat"))showChat();else showSources();
 }
 void showSwipe(){
  LinearLayout top=new LinearLayout(this);Button rf=btn(loading?"⏳ Loading live jobs…":"↻ Refresh live jobs (all sources)",Color.rgb(35,90,160));
  rf.setOnClickListener(new View.OnClickListener(){public void onClick(View v){fetchLive();}});top.addView(rf);content.addView(top);
  if(idx>=jobs.size()){LinearLayout c=card();c.addView(tv("Deck khatm 🎉",24,Color.WHITE,true));
   c.addView(tv("Refresh dabao — naye live jobs aayenge. Queue me packs ready hain.",15,Color.LTGRAY,false));
   Button r=btn("Deck restart",Color.rgb(99,70,255));r.setOnClickListener(new View.OnClickListener(){public void onClick(View v){idx=0;p.edit().putInt("idx",0).apply();build();}});c.addView(r);content.addView(c);return;}
  final String[] j=jobs.get(idx);LinearLayout c=card();
  c.addView(tv(j[5]+"  •  "+j[2],13,Color.rgb(120,255,190),true));
  c.addView(tv(j[0],28,Color.WHITE,true));c.addView(tv(j[1],20,Color.rgb(190,200,255),true));
  c.addView(tv("\n"+j[3]+"\n\nSkills: "+j[4]+"\n\nWhy you: SupportIQ RAG + AI agents + Redis/Socket.IO real projects.",15,Color.LTGRAY,false));
  c.addView(tv("\n← REJECT            APPLY →",14,Color.GRAY,true));
  final float[] sx={0};
  c.setOnTouchListener(new View.OnTouchListener(){public boolean onTouch(View v,MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_DOWN)sx[0]=e.getX();
   if(e.getAction()==MotionEvent.ACTION_MOVE)v.setTranslationX(e.getX()-sx[0]);
   if(e.getAction()==MotionEvent.ACTION_UP){float d=e.getX()-sx[0];v.setTranslationX(0);if(d>140)decide(true);else if(d<-140)decide(false);}return true;}});
  content.addView(c);
  LinearLayout row=new LinearLayout(this);
  Button no=btn("✕ Reject",Color.rgb(190,45,70));no.setOnClickListener(new View.OnClickListener(){public void onClick(View v){decide(false);}});row.addView(no);
  Button open=btn("Open job",Color.rgb(35,90,160));open.setOnClickListener(new View.OnClickListener(){public void onClick(View v){open(j[6]);}});row.addView(open);
  Button yes=btn("✓ Apply",Color.rgb(20,160,95));yes.setOnClickListener(new View.OnClickListener(){public void onClick(View v){decide(true);}});row.addView(yes);
  content.addView(row);
  content.addView(tv("Card "+(idx+1)+" / "+jobs.size()+" • Live sources: Remotive + RemoteOK + Arbeitnow (public APIs). LinkedIn/Internshala ka public API nahi hai — wo Sources tab se khulte hain, aur Muse watch unhe scan karta hai.",11,Color.GRAY,false));
 }
 void decide(boolean yes){
  if(idx>=jobs.size())return;String[] j=jobs.get(idx);String key=yes?"queue":"rejected";String old=p.getString(key,"");
  String entry=j[0]+" — "+j[1]+" ("+j[2]+")";
  if(!old.contains(entry))p.edit().putString(key,old+entry+"\n").apply();
  if(yes){String pack="APPLY PACK: "+entry+"\nJob: "+j[6]+"\nResume: Khelendra_Meena_Resume.pdf\nPitch: I built SupportIQ, a multi-tenant AI support agent with hybrid RAG (pgvector+BM25+rerank, faithfulness 0.91), plus TaskForge (Redis) and SyncDoc (Socket.IO).\nCold DM: Hi, I saw the "+j[1]+" opening at "+j[0]+". I am a 3rd-year B.Tech CSE student at JECRC Jaipur and built SupportIQ (hybrid RAG + AI agents). GitHub: github.com/Khelendrameena. Would you be open to a quick look at my resume?\n---\n";
   if(!p.getString("packs","").contains(entry))p.edit().putString("packs",p.getString("packs","")+pack).apply();
   reply("✓ Apply Queue: "+j[0]+" — resume pack + cold DM draft ready. Queue se Share karke Muse ko bhej do, main portal apply/DM aage badha dunga (login step tumhara).");}
  else reply("✕ Rejected: "+j[0]);
  idx++;p.edit().putInt("idx",idx).apply();build();
 }
 void showQueue(){
  LinearLayout c=card();c.addView(tv("Apply Queue",23,Color.WHITE,true));
  String q=p.getString("queue","");c.addView(tv(q.isEmpty()?"Queue khaali hai — right swipe karo.":q,15,Color.LTGRAY,false));content.addView(c);
  LinearLayout d=card();d.addView(tv("Resume packs + Cold DM drafts",19,Color.WHITE,true));
  final String packs=p.getString("packs","");d.addView(tv(packs.isEmpty()?"Right swipe par pack banega.":packs,13,Color.LTGRAY,false));content.addView(d);
  LinearLayout row=new LinearLayout(this);
  Button copy=btn("Copy packs",Color.rgb(99,70,255));copy.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
   ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("packs",packs));reply("Packs copy ho gaye.");build();}});row.addView(copy);
  Button share=btn("Send to Muse",Color.rgb(20,160,95));share.setOnClickListener(new View.OnClickListener(){public void onClick(View v){shareText("SwipeApply queue — inpar apply karo / cold DM bhejo:\n\n"+packs);}});row.addView(share);
  content.addView(row);
  LinearLayout e=card();e.addView(tv("Rejected",19,Color.WHITE,true));e.addView(tv(p.getString("rejected","—"),14,Color.GRAY,false));content.addView(e);
 }
 void showResume(){
  LinearLayout c=card();c.addView(tv("Resume PDF",22,Color.WHITE,true));
  c.addView(tv("Apna resume PDF chuno — yahin app me dikhega. Chat tab se bolo 'resume me X add karo', text resume + packs auto-update honge.",13,Color.rgb(170,180,220),false));
  Button pick=btn("📄 Resume PDF chuno / badlo",Color.rgb(99,70,255));
  pick.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
   Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/pdf");i.addCategory(Intent.CATEGORY_OPENABLE);
   i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
   try{startActivityForResult(i,9);}catch(Exception e){reply("File picker nahi khula.");build();}}});c.addView(pick);
  String uri=p.getString("pdfUri","");if(!uri.isEmpty())renderPdf(c,uri);
  content.addView(c);
  LinearLayout d=card();d.addView(tv("Resume text (chat se auto-update)",19,Color.WHITE,true));
  final EditText ed=new EditText(this);ed.setText(p.getString("resume",defaultResume));ed.setTextColor(Color.WHITE);
  ed.setBackgroundColor(Color.rgb(16,19,38));ed.setMinLines(14);ed.setGravity(Gravity.TOP);d.addView(ed);
  Button save=btn("Save resume text",Color.rgb(20,160,95));save.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
   p.edit().putString("resume",ed.getText().toString()).apply();reply("Resume save ho gaya.");build();}});d.addView(save);content.addView(d);
  String sug=p.getString("suggestions","");if(!sug.isEmpty()){LinearLayout e=card();e.addView(tv("Muse suggestions",19,Color.WHITE,true));e.addView(tv(sug,14,Color.LTGRAY,false));content.addView(e);}
 }
 void renderPdf(LinearLayout parent,String uriStr){
  try{ParcelFileDescriptor fd=getContentResolver().openFileDescriptor(Uri.parse(uriStr),"r");if(fd==null)return;
   PdfRenderer r=new PdfRenderer(fd);int pages=Math.min(r.getPageCount(),3);
   parent.addView(tv("PDF pages: "+r.getPageCount()+" (pehle "+pages+" dikh rahe hain)",12,Color.GRAY,false));
   for(int i=0;i<pages;i++){PdfRenderer.Page pg=r.openPage(i);int w=900,h=(int)(900f*pg.getHeight()/pg.getWidth());
    Bitmap bm=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);bm.eraseColor(Color.WHITE);
    pg.render(bm,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);pg.close();
    ImageView iv=new ImageView(this);iv.setImageBitmap(bm);iv.setAdjustViewBounds(true);parent.addView(iv);}
   r.close();fd.close();
  }catch(Exception e){parent.addView(tv("PDF nahi khula — dobara chuno. ("+e.getMessage()+")",13,Color.rgb(255,170,120),false));}
 }
 void showChat(){
  String chat=p.getString("chat","Muse: Namaste Khelendra. Yahan bolo — 'resume me LangGraph add karo', 'improve resume', 'cold dm banao', 'apply', 'reject'. Jo update yahan hoga wo app me turant lagega. Badi baat ho to 'Send to Muse' dabao, message seedha mere WhatsApp chat me aayega.\n");
  for(String line:chat.split("\n")){if(line.trim().isEmpty())continue;boolean me=line.startsWith("Tum:");
   LinearLayout c=card();c.setBackgroundColor(me?Color.rgb(35,60,110):Color.rgb(24,28,52));c.addView(tv(line,15,Color.WHITE,false));content.addView(c);}
  Button send=btn("📨 Ye chat Muse ko bhejo (WhatsApp)",Color.rgb(20,160,95));
  send.setOnClickListener(new View.OnClickListener(){public void onClick(View v){shareText("SwipeApply chat se:\n"+p.getString("chat","")+"\nResume abhi:\n"+p.getString("resume",defaultResume));}});content.addView(send);
  content.addView(tv("Sach: Muse ki koi personal API key app me daalne ko nahi hai, isliye chat app ke andar update karta hai + ek tap me asal Muse (WhatsApp) ko bhejta hai. Fake 'connected' nahi dikha raha.",11,Color.GRAY,false));
 }
 void showSources(){
  String[][] s={{"LinkedIn","AI intern RAG remote India — newest","https://www.linkedin.com/jobs/search/?keywords=AI%20intern%20RAG%20remote%20India&sortBy=DD"},
  {"Internshala","WFH AI internships","https://internshala.com/internships/work-from-home-artificial-intelligence-internships/"},
  {"Cutshort","AI Engineer jobs","https://cutshort.io/jobs/ai-engineer-jobs"},
  {"Wellfound","Startup jobs","https://wellfound.com/jobs"},
  {"Remotive","Live API — deck me auto aata hai","https://remotive.com/remote-jobs"},
  {"RemoteOK","Live API — deck me auto aata hai","https://remoteok.com/"},
  {"Arbeitnow","Live API — deck me auto aata hai","https://www.arbeitnow.com/"},
  {"Unstop","Hackathons","https://unstop.com/hackathons"}};
  for(final String[] x:s){LinearLayout c=card();c.addView(tv(x[0],20,Color.WHITE,true));c.addView(tv(x[1],14,Color.LTGRAY,false));
   Button b=btn("Open "+x[0],Color.rgb(99,70,255));b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){open(x[2]);}});c.addView(b);content.addView(c);}
 }
 void fetchLive(){
  if(loading)return;loading=true;loadMsg="Remotive + RemoteOK + Arbeitnow se live jobs aa rahe hain…";build();
  new Thread(new Runnable(){public void run(){
   ArrayList<String[]> found=new ArrayList<String[]>();StringBuilder log=new StringBuilder();
   try{JSONObject o=new JSONObject(http("https://remotive.com/api/remote-jobs?search=ai%20intern&limit=30"));JSONArray a=o.optJSONArray("jobs");
    int n=0;if(a!=null)for(int i=0;i<a.length()&&n<15;i++){JSONObject j=a.getJSONObject(i);
     if(match(j.optString("title")+" "+j.optString("category"))){found.add(new String[]{j.optString("company_name"),j.optString("title"),"Remotive • LIVE",
      j.optString("candidate_required_location","Remote")+" • "+j.optString("job_type")+" • "+j.optString("publication_date").substring(0,Math.min(10,j.optString("publication_date").length())),
      "AI / Remote","LIVE",j.optString("url")});n++;}}
    log.append("Remotive ").append(n).append("  ");
   }catch(Exception e){log.append("Remotive fail  ");}
   try{JSONArray a=new JSONArray(http("https://remoteok.com/api"));int n=0;
    for(int i=1;i<a.length()&&n<15;i++){JSONObject j=a.optJSONObject(i);if(j==null)continue;
     String tags=j.optJSONArray("tags")!=null?j.optJSONArray("tags").toString():"";
     if(match(j.optString("position")+" "+tags)){found.add(new String[]{j.optString("company"),j.optString("position"),"RemoteOK • LIVE",
      "Remote • "+j.optString("date").substring(0,Math.min(10,j.optString("date").length())),tags.replaceAll("[\\[\\]\"]",""),"LIVE",j.optString("url")});n++;}}
    log.append("RemoteOK ").append(n).append("  ");
   }catch(Exception e){log.append("RemoteOK fail  ");}
   try{JSONObject o=new JSONObject(http("https://www.arbeitnow.com/api/job-board-api"));JSONArray a=o.optJSONArray("data");int n=0;
    if(a!=null)for(int i=0;i<a.length()&&n<15;i++){JSONObject j=a.getJSONObject(i);
     if(match(j.optString("title")+" "+j.optString("tags"))){found.add(new String[]{j.optString("company_name"),j.optString("title"),"Arbeitnow • LIVE",
      (j.optBoolean("remote")?"Remote":"")+" • "+j.optString("location"),j.optJSONArray("tags")!=null?j.optJSONArray("tags").toString().replaceAll("[\\[\\]\"]",""):"","LIVE",j.optString("url")});n++;}}
    log.append("Arbeitnow ").append(n);
   }catch(Exception e){log.append("Arbeitnow fail");}
   final ArrayList<String[]> f=found;final String lg=log.toString();
   runOnUiThread(new Runnable(){public void run(){loading=false;
    if(!f.isEmpty()){ArrayList<String[]> merged=new ArrayList<String[]>();HashSet<String> seen=new HashSet<String>();
     for(String[] j:f)if(seen.add(j[0]+j[1]))merged.add(j);
     for(String[] s:seed)merged.add(s);jobs=merged;idx=0;p.edit().putInt("idx",0).apply();
     reply("✓ Live jobs aa gaye: "+lg+" — deck refresh ho gaya.");}
    else reply("Live fetch nahi hua ("+lg+") — backlog deck dikh raha hai, Refresh phir dabao.");
    build();}});
  }}).start();
 }
 boolean match(String s){s=s.toLowerCase(Locale.US);
  return s.contains("intern")||s.contains("ai ")||s.contains("machine learning")||s.contains("llm")||s.contains("rag")||s.contains("python")||s.contains("data scien")||s.contains("ml ")||s.contains("artificial");}
 String http(String u)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();
  c.setConnectTimeout(12000);c.setReadTimeout(15000);c.setRequestProperty("User-Agent","SwipeApply/2.0 (personal job deck)");
  BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"));StringBuilder sb=new StringBuilder();String l;
  while((l=r.readLine())!=null)sb.append(l);r.close();return sb.toString();}
 void open(String u){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception e){reply("Link nahi khula.");build();}}
 void shareText(String t){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,t);
  startActivity(Intent.createChooser(i,"Muse ko bhejo"));}
 void reply(String s){p.edit().putString("status",s).apply();if(status!=null)status.setText(s);}
 void voice(){Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-IN");i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Bolo: apply, reject, resume me skill add karo…");
  try{startActivityForResult(i,7);}catch(Exception e){reply("Voice recognizer nahi mila — type karo.");build();}}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
  if(req==7&&res==RESULT_OK&&data!=null){ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
   if(r!=null&&!r.isEmpty())run(r.get(0));}
  if(req==9&&res==RESULT_OK&&data!=null&&data.getData()!=null){Uri u=data.getData();
   try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception e){}
   p.edit().putString("pdfUri",u.toString()).apply();tab="resume";reply("Resume PDF set ho gaya.");build();}}
 void chatAdd(String who,String msg){p.edit().putString("chat",p.getString("chat","")+who+": "+msg+"\n").apply();}
 void run(String raw){
  if(raw==null)return;String s=raw.trim();if(s.isEmpty())return;String low=s.toLowerCase(Locale.US);
  chatAdd("Tum",s);
  if(low.contains("apply")||low.contains("accept")||low.contains("right swipe")){tab="swipe";decide(true);chatAdd("Muse","Apply Queue me daal diya, pack + cold DM ready hai.");return;}
  if(low.contains("reject")||low.contains("skip")||low.contains("left swipe")){tab="swipe";decide(false);chatAdd("Muse","Reject kar diya, agla card.");return;}
  if(low.contains("queue")){tab="queue";reply("Apply Queue.");chatAdd("Muse","Queue khol diya.");build();return;}
  if(low.contains("refresh")||low.contains("live job")||low.contains("naye job")){tab="swipe";chatAdd("Muse","Live jobs refresh kar raha hu.");fetchLive();return;}
  String skill=null;
  if(low.contains("add skill"))skill=s.substring(low.indexOf("add skill")+9).trim();
  else if(low.contains("skill add"))skill=s.replaceAll("(?i)resume me|skill add karo|skill add kar|add karo","").trim();
  else if(low.contains("resume me")&&low.contains("add"))skill=s.replaceAll("(?i)resume me|add karo|add kar do|add","").trim();
  if(skill!=null&&!skill.isEmpty()){String r=p.getString("resume",defaultResume);
   if(!r.toLowerCase().contains(skill.toLowerCase()))r=r.replace("Docker","Docker, "+skill);
   p.edit().putString("resume",r).apply();tab="resume";reply("Skill add: "+skill);
   chatAdd("Muse","Ho gaya — '"+skill+"' resume text me add kar diya. PDF dobara banana ho to chat 'Send to Muse' se bhejo, main naya PDF bana dunga.");build();return;}
  if(low.contains("remove skill")||low.contains("skill hata")){String sk=s.replaceAll("(?i)remove skill|skill hatao|skill hata do","").trim();
   String r=p.getString("resume",defaultResume).replace(", "+sk,"").replace(sk+", ","").replace(sk,"");
   p.edit().putString("resume",r).apply();tab="resume";reply("Skill removed: "+sk);chatAdd("Muse","'"+sk+"' hata diya.");build();return;}
  if(low.contains("add project")||low.contains("project add")){String pr=s.replaceAll("(?i)add project|project add karo|resume me","").trim();
   p.edit().putString("resume",p.getString("resume",defaultResume)+"\n• "+pr).apply();tab="resume";reply("Project add ho gaya.");
   chatAdd("Muse","Project resume me add kar diya: "+pr);build();return;}
  if(low.contains("cold")||low.contains("dm banao")||low.contains("dm bhejo")){tab="queue";reply("Cold DM drafts Queue me hain.");
   chatAdd("Muse","Cold DM drafts Queue tab me ready hain. Bhejna ho to 'Send to Muse' dabao — login ke baad main bhejunga, bina login auto-send nahi hota.");build();return;}
  if(low.contains("improve")||low.contains("resume")){
   String sug="1. SupportIQ faithfulness 0.91 pehle rakho — sabse strong number hai.\n2. Role ke hisaab se order badlo: RAG role = SupportIQ, backend = TaskForge.\n3. Har project me impact number: users/latency/accuracy.\n4. Dead demo link mat bhejo — Render January me wapas aayega, tab check karke lagao.\n5. LangChain claim mat karo, RAG hand-built hai wahi strength hai.";
   p.edit().putString("suggestions",sug).apply();tab="resume";reply("Suggestions ready.");
   chatAdd("Muse","Resume suggestions Resume tab me de diye. Koi specific change bolo, turant kar dunga.");build();return;}
  if(low.contains("restart")){idx=0;p.edit().putInt("idx",0).apply();tab="swipe";chatAdd("Muse","Deck restart.");build();return;}
  tab="chat";reply("Chat me jawab diya hai.");
  chatAdd("Muse","Samajh gaya: '"+s+"'. Ye app ke andar ka command nahi hai, isliye 'Send to Muse' dabao — asal Muse ko WhatsApp par jayega aur wahi se update hoga. App commands: apply, reject, refresh, resume me X add karo, improve resume, cold dm.");
  build();
 }
}
