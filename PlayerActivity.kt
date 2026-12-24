
package com.videomate.app
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
class PlayerActivity:AppCompatActivity(){
 override fun onCreate(b:Bundle?){super.onCreate(b);setContentView(R.layout.activity_player)
  findViewById<TextView>(R.id.tvTitle).text=intent.getStringExtra("title")?:"VideoMate Player"
  val vv=findViewById<VideoView>(R.id.videoView)
  vv.setVideoURI(Uri.parse(intent.getStringExtra("uri")))
  vv.setMediaController(MediaController(this));vv.requestFocus();vv.start()}
}
