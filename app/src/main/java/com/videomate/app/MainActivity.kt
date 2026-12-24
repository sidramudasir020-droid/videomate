
package com.videomate.app
import android.app.*
import android.content.*
import android.database.Cursor
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.*
import java.io.File
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.ffmpeg.FFmpeg

data class Item(val name:String,val sub:String,val progress:Int=-1,val uri:Uri?=null)
class Adapter(val items:List<Item>,val click:(Item)->Unit):RecyclerView.Adapter<Adapter.VH>(){
 class VH(v:View):RecyclerView.ViewHolder(v){val n=v.findViewById<TextView>(R.id.tvName);val s=v.findViewById<TextView>(R.id.tvSub);val p=v.findViewById<ProgressBar>(R.id.progress)}
 override fun onCreateViewHolder(p:ViewGroup,t:Int)=VH(LayoutInflater.from(p.context).inflate(R.layout.item_video,p,false))
 override fun getItemCount()=items.size
 override fun onBindViewHolder(h:VH,i:Int){val item=items[i];h.n.text=item.name;h.s.text=item.sub
  h.p.visibility=if(item.progress>=0)View.VISIBLE else View.GONE;h.p.progress=item.progress.coerceIn(0,100)
  h.itemView.setOnClickListener{click(item)}}
}
class MainActivity:AppCompatActivity(){
 lateinit var web:WebView; lateinit var rv:RecyclerView; lateinit var status:TextView
 val handler=Handler(Looper.getMainLooper()); var downloadId=-1L
 override fun onCreate(b:Bundle?){super.onCreate(b);setContentView(R.layout.activity_main)
  web=findViewById(R.id.webView);rv=findViewById(R.id.rvList);status=findViewById(R.id.tvStatus)
  rv.layoutManager=LinearLayoutManager(this)
  web.settings.javaScriptEnabled=true;web.settings.domStorageEnabled=true;web.settings.mediaPlaybackRequiresUserGesture=false
  web.webViewClient=WebViewClient();web.webChromeClient=WebChromeClient()
  load("https://m.youtube.com")
  Thread{try{YoutubeDL.getInstance().init(this);FFmpeg.getInstance().init(this)
    try{YoutubeDL.getInstance().updateYoutubeDL(this,YoutubeDL.UpdateChannel.STABLE)}catch(e:Exception){}
    runOnUiThread{status.text="Download tayyar hai. Link paste karein ya video khol kar Download dabayein."}
   }catch(e:Exception){runOnUiThread{status.text="Download engine load nahi hua: "+e.message}}}.start()
  val cats=listOf("All","Moral Kahani","Pakistani Drama","Funny","Gaming","Kids","Shorts")
  val chips=findViewById<LinearLayout>(R.id.chips)
  cats.forEach{c->val btn=Button(this);btn.text=c;btn.setOnClickListener{search(c)};chips.addView(btn)}
  findViewById<Button>(R.id.btnSearch).setOnClickListener{search(findViewById<EditText>(R.id.etSearch).text.toString())}
  findViewById<Button>(R.id.btnYouTube).setOnClickListener{showWeb();load("https://m.youtube.com")}
  findViewById<Button>(R.id.btnInsta).setOnClickListener{showWeb();load("https://www.instagram.com")}
  findViewById<Button>(R.id.btnTikTok).setOnClickListener{showWeb();load("https://www.tiktok.com")}
  findViewById<Button>(R.id.btnFacebook).setOnClickListener{showWeb();load("https://www.facebook.com")}
  findViewById<Button>(R.id.tabHome).setOnClickListener{showWeb();load("https://m.youtube.com")}
  findViewById<Button>(R.id.tabShorts).setOnClickListener{showWeb();load("https://m.youtube.com/shorts")}
  findViewById<Button>(R.id.tabDownloads).setOnClickListener{showDownloads()}
  findViewById<Button>(R.id.tabLibrary).setOnClickListener{showLibrary()}
  findViewById<Button>(R.id.btnDownload).setOnClickListener{
    val link=findViewById<EditText>(R.id.etLink).text.toString().trim()
    startDownload(if(link.isNotEmpty())link else (web.url?:""))}
  findViewById<Button>(R.id.btnTheme).setOnClickListener{
    val prefs=getSharedPreferences("vm",MODE_PRIVATE);val dark=!prefs.getBoolean("dark",true)
    prefs.edit().putBoolean("dark",dark).apply()
    AppCompatDelegate.setDefaultNightMode(if(dark)AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)}
 }
 fun showWeb(){web.visibility=View.VISIBLE;rv.visibility=View.GONE}
 fun showList(){web.visibility=View.GONE;rv.visibility=View.VISIBLE}
 fun load(u:String){status.text="Loading...";web.loadUrl(u)}
 fun search(q:String){if(q.isBlank())return;showWeb();load("https://m.youtube.com/results?search_query="+Uri.encode(q))}
 fun startDownload(url:String){
  if(!url.lowercase().startsWith("http")){
   Toast.makeText(this,"Pehle video ka link paste karein, ya video khol kar Download dabayein.",Toast.LENGTH_LONG).show();return}
  val dir=File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),"VideoMate")
  dir.mkdirs()
  status.text="Download shuru ho raha hai... thora wait karein"
  Toast.makeText(this,"Download shuru ho gaya",Toast.LENGTH_SHORT).show()
  Thread{
   try{
    try{YoutubeDL.getInstance().init(this);FFmpeg.getInstance().init(this)}catch(e:Exception){}
    val req=YoutubeDLRequest(url)
    req.addOption("-o",dir.absolutePath+"/%(title).80s.%(ext)s")
    req.addOption("-f","bv*[height<=720][ext=mp4]+ba[ext=m4a]/b[height<=720][ext=mp4]/bv*[height<=720]+ba/b[height<=720]/best")
    req.addOption("--merge-output-format","mp4")
    req.addOption("--no-playlist")
    req.addOption("--no-mtime")
    req.addOption("--windows-filenames")
    req.addOption("--no-warnings")
    YoutubeDL.getInstance().execute(req,"vm"+System.currentTimeMillis()){progress,eta,line->
     runOnUiThread{status.text="Downloading... "+progress.toInt()+"%"+if(eta>0)"  (baaki takreeban "+eta+" second)" else ""}}
    MediaScannerConnection.scanFile(this,arrayOf(dir.absolutePath),null,null)
    runOnUiThread{status.text="Download mukammal! Downloads/VideoMate mein save ho gayi."
     Toast.makeText(this,"Download mukammal ho gaya",Toast.LENGTH_LONG).show();showDownloads()}
   }catch(e:Exception){
    runOnUiThread{status.text="Download fail ho gaya. Link check karke dobara try karein. ("+(e.message?:"error").take(120)+")"
     Toast.makeText(this,"Download fail ho gaya, dobara try karein",Toast.LENGTH_LONG).show()}
   }
  }.start()}
 fun pollProgress(){handler.postDelayed({
   if(downloadId<0)return@postDelayed
   val dm=getSystemService(DOWNLOAD_SERVICE) as DownloadManager
   val c:Cursor=dm.query(DownloadManager.Query().setFilterById(downloadId))
   if(c.moveToFirst()){val st=c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
    val done=c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
    val total=c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
    val pct=if(total>0)(done*100/total).toInt() else 0
    status.text=when(st){DownloadManager.STATUS_SUCCESSFUL->"Download mukammal! Downloads/VideoMate mein hai."
      DownloadManager.STATUS_FAILED->"Download fail ho gaya. Link check karein."
      else->"Downloading... $pct%"}
    if(st==DownloadManager.STATUS_RUNNING||st==DownloadManager.STATUS_PENDING||st==DownloadManager.STATUS_PAUSED)pollProgress()}
   c.close()},800)}
 fun showDownloads(){showList();status.text="Downloads"
  val dir=File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),"VideoMate")
  val files=dir.listFiles()?.sortedByDescending{it.lastModified()}?:emptyList()
  val items=if(files.isEmpty())listOf(Item("Abhi koi download nahi","Video ka link paste karke Download dabayein"))
   else files.map{Item(it.name,"${it.length()/1024} KB • tap to play",-1,Uri.fromFile(it))}
  rv.adapter=Adapter(items){play(it)}}
 fun showLibrary(){showDownloads();status.text="Saved Videos Library"}
 fun play(it:Item){if(it.uri==null)return
  startActivity(Intent(this,PlayerActivity::class.java).putExtra("uri",it.uri.toString()).putExtra("title",it.name))}
 override fun onBackPressed(){if(web.visibility==View.VISIBLE&&web.canGoBack())web.goBack() else super.onBackPressed()}
}
