package com.khelendra.swipeapply;
import android.app.Activity;import android.content.*;import android.graphics.Color;import android.graphics.Typeface;
import android.net.Uri;import android.os.Bundle;import android.speech.RecognizerIntent;import android.view.*;
import android.widget.*;import java.util.*;

public class MainActivity extends Activity{
 LinearLayout root,content;TextView status;EditText command;SharedPreferences p;int idx=0;String tab="swipe";
 String[][] jobs={
  {"QUASYSAI","AI/ML Intern","Internshala","₹10–15k/mo • 6 months • Apply by 3 Jan 2027","RAG • Python • ML","94% match","https://internshala.com/internships/artificial-intelligence-internship/"},
  {"Sudh Desi","AI Intern","Internshala","₹15–25k/mo • Apply by 1 Jan 2027","AI Agents • LLM • Python","92% match","https://internshala.com/internships/artificial-intelligence-internship/"},
  {"NAVIGLOBAL","AI Agent Intern","Internshala","₹10–12k/mo • Apply by 2 Jan 2027","AI Agents • APIs • Python","91% match","https://internshala.com/internships/artificial-intelligence-internship/"},
  {"Shortcastle","AI Agents Developer","Cutshort","₹7–10k/mo • 20–30 hrs/week • Remote","Agents • LLM • Backend","90% match","https://cutshort.io/jobs/ai-engineer-jobs"},
  {"SonicAI","Software Engineer Intern","Wellfound","Remote • AI product","Full-stack • AI • APIs","89% match","https://wellfound.com/jobs"},
  {"PGAGI","AI Intern","Cutshort","Remote • Check latest stipend on portal","GenAI • Python • RAG","87% match","https://cutshort.io/jobs/ai-engineer-jobs"},
  {"LinkedIn Search","AI / RAG Intern — India Remote","LinkedIn","Live search • newest first","RAG • pgvector • Agents","Source","https://www.linkedin.com/jobs/search/?keywords=AI%20intern%20RAG%20remote%20India&sortBy=DD"},
  {"Wellfound Search","AI Engineer Intern","Wellfound","Live startup jobs","Agents • LLM • Full-stack","Source","https://wellfound.com/jobs"},
  {"Internshala Search","Artificial Intelligence Intern","Internshala","Live internships • WFH filter inside","Python • ML • GenAI","Source","https://internshala.com/internships/work-from-home-artificial-intelligence-internships/"},
  {"Cutshort Search","AI Engineer Jobs","Cutshort","Live jobs • remote filter inside","LLM • RAG • Backend","Source","https://cutshort.io/jobs/ai-engineer-jobs"}
 };
 String defaultResume="Khelendra Meena\nB.Tech CSE, JECRC Jaipur (2024–2028) • CGPA 8.65\n\nSKILLS\nPython, JavaScript, React, Django, FastAPI, Node.js, PostgreSQL, Redis, Socket.IO, pgvector, RAG, AI Agents, Ollama, Docker\n\nPROJECTS\n• SupportIQ — Multi-tenant AI support agent; hybrid RAG (pgvector + BM25 + rerank), faithfulness 0.91\n• TaskForge — Distributed task queue on Redis\n• SyncDoc — Real-time collaborative editor, Socket.IO/Yjs\n• Hybrid Shorts Generator — Local Whisper + Laya + Ollama pipeline\n\nGitHub: github.com/Khelendrameena\nLinkedIn: linkedin.com/in/khelendra-meena";
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("swipe",0);idx=p.getInt("idx",0);build();}
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 TextView tv(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);t.setPadding(dp(4),dp(3),dp(4),dp(3));return t;}
 Button btn(String s,int bg){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setBackgroundColor(bg);b.setAllCaps(false);LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,dp(52),1);l.setMargins(dp(4),dp(4),dp(4),dp(4));b.setLayoutParams(l);return b;}
 void build(){
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(10,12,24));root.setPadding(dp(14),dp(14),dp(14),dp(10));
  root.addView(tv("SwipeApply AI",28,Color.WHITE,true));
  root.addView(tv("Right swipe = Apply Queue + resume pack + cold DM draft  •  Left = Reject",13,Color.rgb(170,180,220),false));
  LinearLayout tabs=new LinearLayout(this);
  String[] names={"swipe","queue","resume","sources"};
  for(String n:names){Button b=btn(n.substring(0,1).toUpperCase()+n.substring(1),tab.equals(n)?Color.rgb(99,70,255):Color.rgb(35,40,70));b.setOnClickListener(v->{tab=n;build();});tabs.addView(b);}
  root.addView(tabs);
  status=tv(p.getString("status","Ready. Swipe, tap, type, ya voice command do."),14,Color.rgb(120,255,190),false);root.addView(status);
  ScrollView sv=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);sv.addView(content);
  root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout row=new LinearLayout(this);command=new EditText(this);command.setHint("Command: apply / reject / add skill LangGraph / improve resume");command.setTextColor(Color.WHITE);command.setHintTextColor(Color.GRAY);command.setBackgroundColor(Color.rgb(28,32,58));command.setPadding(dp(10),dp(8),dp(10),dp(8));
  row.addView(command,new LinearLayout.LayoutParams(0,dp(54),1));
  Button mic=btn("🎤 Voice",Color.rgb(220,70,120));mic.setLayoutParams(new LinearLayout.LayoutParams(dp(92),dp(54)));mic.setOnClickListener(v->voice());row.addView(mic);
  Button go=btn("Run",Color.rgb(99,70,255));go.setLayoutParams(new LinearLayout.LayoutParams(dp(70),dp(54)));go.setOnClickListener(v->{run(command.getText().toString());command.setText("");});row.addView(go);
  root.addView(row);setContentView(root);
  if(tab.equals("swipe"))showSwipe();else if(tab.equals("queue"))showQueue();else if(tab.equals("resume"))showResume();else showSources();
 }
 LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setBackgroundColor(Color.rgb(24,28,52));c.setPadding(dp(18),dp(18),dp(18),dp(18));LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.setMargins(0,dp(8),0,dp(8));c.setLayoutParams(l);return c;}
 void showSwipe(){
  if(idx>=jobs.length){LinearLayout c=card();c.addView(tv("Deck khatm 🎉",24,Color.WHITE,true));c.addView(tv("Queue tab me apply-ready packs dekho. Sources tab se LinkedIn / Internshala / Wellfound / Cutshort live search kholo.",16,Color.LTGRAY,false));
   Button r=btn("Deck restart karo",Color.rgb(99,70,255));r.setOnClickListener(v->{idx=0;p.edit().putInt("idx",0).apply();build();});c.addView(r);content.addView(c);return;}
  String[] j=jobs[idx];LinearLayout c=card();
  c.addView(tv(j[5]+"  •  "+j[2],14,Color.rgb(120,255,190),true));
  c.addView(tv(j[0],30,Color.WHITE,true));c.addView(tv(j[1],21,Color.rgb(190,200,255),true));
  c.addView(tv("\n"+j[3]+"\n\nSkills: "+j[4]+"\n\nWhy you: SupportIQ RAG + AI agents + Redis/Socket.IO real projects. Rare-skill match, isliye chance better.",16,Color.LTGRAY,false));
  c.addView(tv("\n← REJECT        APPLY →\nCard ko drag karke swipe bhi kar sakte ho.",14,Color.GRAY,true));
  final float[] sx={0};
  c.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN)sx[0]=e.getX();if(e.getAction()==MotionEvent.ACTION_MOVE)v.setTranslationX(e.getX()-sx[0]);
   if(e.getAction()==MotionEvent.ACTION_UP){float d=e.getX()-sx[0];v.setTranslationX(0);if(d>140)decide(true);else if(d<-140)decide(false);}return true;});
  content.addView(c);
  LinearLayout row=new LinearLayout(this);Button no=btn("✕ Reject",Color.rgb(190,45,70));no.setOnClickListener(v->decide(false));row.addView(no);
  Button open=btn("Open source",Color.rgb(35,90,160));open.setOnClickListener(v->open(j[6]));row.addView(open);
  Button yes=btn("✓ Apply",Color.rgb(20,160,95));yes.setOnClickListener(v->decide(true));row.addView(yes);content.addView(row);
  content.addView(tv("Card "+(idx+1)+" / "+jobs.length+"  •  Note: swipe se pack + cold DM ready hota hai. Portal par final submit login/OTP ke baad hota hai — app jhootha 'applied' nahi bolega.",12,Color.GRAY,false));
 }
 void decide(boolean yes){
  if(idx>=jobs.length)return;String[] j=jobs[idx];String key=yes?"queue":"rejected";String old=p.getString(key,"");
  String entry=j[0]+" — "+j[1]+" ("+j[2]+")";
  if(!old.contains(entry))p.edit().putString(key,old+entry+"\n").apply();
  if(yes){String pack="APPLY PACK: "+entry+"\nResume: Khelendra_Meena_Resume.pdf\nPitch: I built SupportIQ, a multi-tenant AI support agent with hybrid RAG (pgvector+BM25+rerank, faithfulness 0.91), plus TaskForge (Redis) and SyncDoc (Socket.IO). I can contribute to "+j[1]+" from day one.\nCold DM: Hi, I saw the "+j[1]+" opening at "+j[0]+". I am a 3rd-year B.Tech CSE student at JECRC Jaipur and built SupportIQ (hybrid RAG + AI agents). My resume and GitHub (github.com/Khelendrameena) are ready to share. Would you be open to a quick look?\nSource: "+j[6]+"\n---\n";
   p.edit().putString("packs",p.getString("packs","")+pack).apply();setStatus("✓ Apply Queue me gaya: "+j[0]+". Resume pack + cold DM draft ready hai Queue tab me.");}
  else setStatus("✕ Rejected: "+j[0]);
  idx++;p.edit().putInt("idx",idx).apply();build();
 }
 void showQueue(){
  LinearLayout c=card();c.addView(tv("Apply Queue",24,Color.WHITE,true));
  String q=p.getString("queue","");c.addView(tv(q.isEmpty()?"Abhi queue khaali hai. Swipe tab me right swipe karo.":q,16,Color.LTGRAY,false));content.addView(c);
  LinearLayout d=card();d.addView(tv("Resume packs + Cold DM drafts",20,Color.WHITE,true));
  String packs=p.getString("packs","");d.addView(tv(packs.isEmpty()?"Right swipe karte hi yahan pack banega.":packs,14,Color.LTGRAY,false));content.addView(d);
  LinearLayout row=new LinearLayout(this);Button copy=btn("Copy all packs",Color.rgb(99,70,255));copy.setOnClickListener(v->{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("packs",packs));setStatus("Packs copy ho gaye.");build();});row.addView(copy);
  Button share=btn("Share to Muse / WhatsApp",Color.rgb(20,160,95));share.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,"SwipeApply queue — inpar apply / cold DM bhejo:\n\n"+packs);startActivity(Intent.createChooser(i,"Share queue"));});row.addView(share);content.addView(row);
  LinearLayout e=card();e.addView(tv("Rejected",20,Color.WHITE,true));e.addView(tv(p.getString("rejected","—"),15,Color.GRAY,false));content.addView(e);
 }
 void showResume(){
  LinearLayout c=card();c.addView(tv("Resume — voice/text se edit karo",22,Color.WHITE,true));
  c.addView(tv("Commands: 'add skill LangGraph', 'add project MyApp — description', 'improve resume', 'remove skill Docker'",13,Color.rgb(170,180,220),false));
  EditText ed=new EditText(this);ed.setText(p.getString("resume",defaultResume));ed.setTextColor(Color.WHITE);ed.setBackgroundColor(Color.rgb(16,19,38));ed.setMinLines(16);ed.setGravity(Gravity.TOP);c.addView(ed);
  Button save=btn("Save resume",Color.rgb(20,160,95));save.setOnClickListener(v->{p.edit().putString("resume",ed.getText().toString()).apply();setStatus("Resume save ho gaya.");build();});c.addView(save);content.addView(c);
  String sug=p.getString("suggestions","");if(!sug.isEmpty()){LinearLayout d=card();d.addView(tv("Improvement suggestions",20,Color.WHITE,true));d.addView(tv(sug,15,Color.LTGRAY,false));content.addView(d);}
 }
 void showSources(){
  String[][] s={{"LinkedIn","AI intern RAG remote India — newest","https://www.linkedin.com/jobs/search/?keywords=AI%20intern%20RAG%20remote%20India&sortBy=DD"},
  {"Internshala","WFH Artificial Intelligence internships","https://internshala.com/internships/work-from-home-artificial-intelligence-internships/"},
  {"Cutshort","AI Engineer jobs","https://cutshort.io/jobs/ai-engineer-jobs"},
  {"Wellfound","Startup jobs","https://wellfound.com/jobs"},
  {"Unstop","Hackathons + internships","https://unstop.com/hackathons"},
  {"Devfolio","Hackathons","https://devfolio.co/hackathons"}};
  for(String[] x:s){LinearLayout c=card();c.addView(tv(x[0],22,Color.WHITE,true));c.addView(tv(x[1],15,Color.LTGRAY,false));
   Button b=btn("Open "+x[0],Color.rgb(99,70,255));b.setOnClickListener(v->open(x[2]));c.addView(b);content.addView(c);}
  content.addView(tv("Sach baat: LinkedIn/portal auto-apply aur cold DM auto-send bina tumhare login ke nahi hota, aur spam automation se account ban bhi ho sakta hai. Isliye app queue + pack + DM draft ready karta hai; final submit/send login ke baad Muse/tum karte ho.",13,Color.rgb(255,200,120),false));
 }
 void open(String u){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception e){setStatus("Link nahi khula: "+u);build();}}
 void setStatus(String s){p.edit().putString("status",s).apply();if(status!=null)status.setText(s);}
 void voice(){Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-IN");i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Bolo: apply, reject, add skill..., improve resume");
  try{startActivityForResult(i,7);}catch(Exception e){setStatus("Voice recognizer nahi mila — text command use karo.");build();}}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
  if(req==7&&res==RESULT_OK&&data!=null){ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(r!=null&&!r.isEmpty())run(r.get(0));}}
 void run(String raw){
  if(raw==null)return;String s=raw.trim();String low=s.toLowerCase(Locale.US);if(s.isEmpty())return;
  if(low.contains("apply")||low.contains("accept")||low.contains("right")||low.contains("haan")){tab="swipe";decide(true);return;}
  if(low.contains("reject")||low.contains("skip")||low.contains("left")||low.contains("nahi")){tab="swipe";decide(false);return;}
  if(low.contains("queue")){tab="queue";setStatus("Apply Queue khul gaya.");build();return;}
  if(low.contains("source")||low.contains("linkedin")){tab="sources";setStatus("Sources khul gaye.");build();return;}
  if(low.startsWith("add skill")){String skill=s.substring(9).trim();String r=p.getString("resume",defaultResume);
   if(!r.toLowerCase().contains(skill.toLowerCase()))r=r.replace("Docker","Docker, "+skill);p.edit().putString("resume",r).apply();tab="resume";setStatus("Skill add ho gaya: "+skill);build();return;}
  if(low.startsWith("remove skill")){String skill=s.substring(12).trim();String r=p.getString("resume",defaultResume).replace(", "+skill,"").replace(skill+", ","").replace(skill,"");
   p.edit().putString("resume",r).apply();tab="resume";setStatus("Skill remove ho gaya: "+skill);build();return;}
  if(low.startsWith("add project")){String pr=s.substring(11).trim();String r=p.getString("resume",defaultResume)+"\n• "+pr;p.edit().putString("resume",r).apply();tab="resume";setStatus("Project add ho gaya.");build();return;}
  if(low.contains("improve")||low.contains("resume")){
   String sug="1. Har project me number rakho — SupportIQ faithfulness 0.91 already strong hai.\n2. Target role ke hisaab se pehli 2 lines badlo: RAG role = SupportIQ pehle, backend role = TaskForge pehle.\n3. 'Built' ki jagah impact likho: users, latency, accuracy, scale.\n4. Live demo links January me Render wapas aate hi phir check karke lagao — dead link mat bhejo.\n5. Ek skill wahi likho jo interview me defend kar sako. LangChain claim mat karo — RAG hand-built hai, wahi strength hai.";
   p.edit().putString("suggestions",sug).apply();tab="resume";setStatus("Resume improvement suggestions ready hain.");build();return;}
  if(low.contains("cold")||low.contains("dm")){tab="queue";setStatus("Cold DM drafts Queue tab me ready hain — copy/share karke bhejo.");build();return;}
  if(low.contains("restart")||low.contains("reset deck")){idx=0;p.edit().putInt("idx",0).apply();tab="swipe";setStatus("Deck restart ho gaya.");build();return;}
  setStatus("Samajh nahi aaya: '"+s+"' — try: apply, reject, add skill X, improve resume, show queue.");build();
 }
}
