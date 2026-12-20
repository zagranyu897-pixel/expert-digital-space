package com.expertdigitalspace

import android.app.*
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(249, 247, 244)
    private val plum = Color.rgb(83, 48, 74)
    private val muted = Color.rgb(132, 119, 128)
    private val lavender = Color.rgb(231, 222, 239)
    private val prefs by lazy { getSharedPreferences("local_demo", Context.MODE_PRIVATE) }
    private var audioTrack: AudioTrack? = null
    private var audioPlaying = false
    private val audioSamples = 16000 * 8
    private val progressHandler = Handler(Looper.getMainLooper())
    private var page = "Головна"
    private var purchased: Boolean
        get() = prefs.getBoolean("purchased", false)
        set(v) { prefs.edit().putBoolean("purchased", v).apply() }
    private var published: Boolean
        get() = prefs.getBoolean("published", true)
        set(v) { prefs.edit().putBoolean("published", v).apply() }
    private var price: Int
        get() = prefs.getInt("price", 390)
        set(v) { prefs.edit().putInt("price", v).apply() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        show()
    }

    private fun show() {
        val root = LinearLayout(this).apply { orientation = 1; setBackgroundColor(bg) }
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        val content = LinearLayout(this).apply { orientation = 1; setPadding(dp(22), dp(14), dp(22), dp(20)) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        when (page) {
            "Головна" -> home(content)
            "Каталог" -> catalog(content)
            "Бібліотека" -> library(content)
            "Профіль" -> profile(content)
            "Плеєр" -> player(content)
        }
        root.addView(bottomNav())
        setContentView(root)
    }

    private fun home(parent: LinearLayout) {
        val brand = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = 0 }
        val mark = label("✦", 20f, plum, true).apply { gravity = Gravity.CENTER; background = shape(Color.rgb(237, 229, 239), 18); setPadding(dp(12),dp(9),dp(12),dp(9)) }
        brand.addView(mark)
        val brandText = LinearLayout(this).apply { orientation=1; setPadding(dp(10),0,0,0) }
        brandText.addView(label("Тиха хвиля", 19f, plum, true))
        brandText.addView(label("ПРОСТІР ПРАКТИК", 9f, muted, true).apply { letterSpacing=.16f; setPadding(0,dp(2),0,0) })
        brand.addView(brandText, LinearLayout.LayoutParams(0,-2,1f))
        brand.addView(label("⋯", 25f, plum, true).apply { gravity=Gravity.CENTER; background=shape(Color.WHITE,18); setPadding(dp(13),0,dp(13),dp(3)); setOnClickListener{page="Профіль";show()} })
        parent.addView(brand)
        val intro=label("Доброго вечора",25f,plum,true)
        intro.setPadding(0,dp(28),0,dp(4)); parent.addView(intro)
        parent.addView(label("Знайдіть хвилину для себе",14f,muted,false).apply{setPadding(0,0,0,dp(20))})
        if(published) hero(parent)
        sectionHeader(parent,"Для вашого настрою","Усі")
        val chips=LinearLayout(this).apply { orientation=0 }
        listOf("Розслаблення","Сон","Фокус").forEachIndexed { i,s ->
            val c=label(s,12f,if(i==0) Color.WHITE else plum,true).apply { gravity=Gravity.CENTER; background=shape(if(i==0)plum else Color.WHITE,22); setPadding(dp(14),dp(10),dp(14),dp(10)) }
            val lp=LinearLayout.LayoutParams(-2,-2); lp.rightMargin=dp(8); chips.addView(c,lp)
        }
        parent.addView(chips)
        sectionHeader(parent,"Популярне","Дивитися все")
        smallCard(parent,"☾","Тиха пауза","Безкоштовно · 3 хв")
        if(purchased) smallCard(parent,"♫","Вечірня практика","У вашій бібліотеці · 12 хв")
    }

    private fun hero(parent: LinearLayout) {
        val card=LinearLayout(this).apply { orientation=1; setPadding(dp(22),dp(20),dp(22),dp(20)); background=gradient(intArrayOf(Color.rgb(103,73,101),Color.rgb(75,53,78)),26) }
        val top=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        val badge=label("ПРАКТИКА ДНЯ",10f,Color.WHITE,true).apply { letterSpacing=.12f; background=shape(Color.argb(45,255,255,255),18); setPadding(dp(10),dp(7),dp(10),dp(7)) }
        top.addView(badge); top.addView(Space(this),LinearLayout.LayoutParams(0,1,1f))
        top.addView(label("♫",23f,Color.WHITE,true))
        card.addView(top)
        card.addView(label("Вечірня практика",28f,Color.WHITE,true).apply { setLineSpacing(dp(1).toFloat(),1f); setPadding(0,dp(23),0,dp(7)) })
        card.addView(label("Відпустіть напругу й поверніться до себе.",13f,Color.rgb(239,230,238),false))
        val bottom=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(0,dp(20),0,0) }
        bottom.addView(label("12 хв  ·  $price грн",12f,Color.WHITE,true),LinearLayout.LayoutParams(0,-2,1f))
        val cta=label(if(purchased)"Слухати  →" else "Відкрити  →",12f,plum,true).apply { gravity=Gravity.CENTER; background=shape(Color.rgb(247,241,246),22); setPadding(dp(15),dp(12),dp(15),dp(12)); setOnClickListener { if(purchased){page="Плеєр";show()}else demoPurchase() } }
        bottom.addView(cta); card.addView(bottom)
        val lp=LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(8); parent.addView(card,lp)
    }

    private fun catalog(parent:LinearLayout) {
        pageTitle(parent,"Каталог","Оберіть практику для себе")
        if(published) { hero(parent); smallCard(parent,"♫","Вечірня практика","Аудіо · 12 хв · $price грн") }
        else empty(parent,"Каталог тимчасово порожній","Завітайте трохи пізніше.")
        smallCard(parent,"☾","Тиха пауза","Безкоштовно · 3 хв")
    }
    private fun library(parent:LinearLayout) {
        pageTitle(parent,"Бібліотека","Усе, що ви придбали")
        if(purchased) smallCard(parent,"♫","Вечірня практика","Готова до прослуховування · 12 хв",true)
        else empty(parent,"Тут буде ваша перша практика","Знайдіть щось для себе в каталозі.") {
            page="Каталог";show()
        }
    }
    private fun profile(parent:LinearLayout) {
        pageTitle(parent,"Ваш простір","Налаштування демо")
        smallCard(parent,"♡","Локальний профіль","Дані зберігаються на цьому пристрої")
        sectionHeader(parent,"Керування вітриною",null)
        setting(parent,"Ціна практики","$price грн") {
            val input=EditText(this).apply{inputType=2;setText(price.toString())}
            AlertDialog.Builder(this).setTitle("Ціна, грн").setView(input).setNegativeButton("Скасувати",null).setPositiveButton("Зберегти"){_,_->price=input.text.toString().toIntOrNull()?.coerceAtLeast(0)?:price;show()}.show()
        }
        setting(parent,if(published)"Практика опублікована" else "Практика прихована",if(published)"Показується в каталозі" else "Не показується в каталозі"){published=!published;show()}
        sectionHeader(parent,"Демо",null)
        setting(parent,"Історія замовлень",if(purchased)"1 демо-замовлення" else "Поки немає замовлень"){}
        setting(parent,"Скинути демо","Повернути початковий стан"){AlertDialog.Builder(this).setMessage("Очистити покупку й налаштування демо?").setNegativeButton("Скасувати",null).setPositiveButton("Скинути"){_,_->prefs.edit().clear().apply();page="Головна";show()}.show()}
    }
    private fun player(parent:LinearLayout) {
        pageTitle(parent,"Зараз звучить","ВЕЧІРНЯ ПРАКТИКА")
        val art=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;background=gradient(intArrayOf(Color.rgb(214,195,220),Color.rgb(157,129,163)),30);layoutParams=LinearLayout.LayoutParams(-1,dp(300))}
        art.addView(label("☾",68f,Color.WHITE,true).apply{gravity=Gravity.CENTER})
        parent.addView(art)
        parent.addView(label("Вечірня практика",23f,plum,true).apply{setPadding(dp(3),dp(22),0,dp(4))})
        parent.addView(label("М’яке повернення до спокою",14f,muted,false))
        val seek=SeekBar(this).apply{
            max=100; progress=prefs.getInt("progress",0)
            progressTintList=android.content.res.ColorStateList.valueOf(plum)
            thumbTintList=android.content.res.ColorStateList.valueOf(plum)
            setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){if(u){prefs.edit().putInt("progress",p).apply();audioTrack?.let{t->val resume=audioPlaying;if(resume)t.pause();t.setPlaybackHeadPosition((audioSamples.toLong()*p/100L).toInt().coerceIn(0,audioSamples-1));if(resume)t.play()}}}
                override fun onStartTrackingTouch(s:SeekBar?){}
                override fun onStopTrackingTouch(s:SeekBar?){}
            })
        }
        parent.addView(seek)
        val times=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        times.addView(label("Демо-аудіо",11f,muted,false),LinearLayout.LayoutParams(0,-2,1f))
        times.addView(label("М’який синтезований звук · офлайн",11f,muted,false))
        parent.addView(times)
        val play=label(if(audioPlaying)"Ⅱ" else "▶",20f,Color.WHITE,true).apply{
            gravity=Gravity.CENTER;background=shape(plum,40);setPadding(dp(23),dp(16),dp(23),dp(16))
            setOnClickListener{toggleAudio();text=if(audioPlaying)"Ⅱ" else "▶"}
        }
        val lp=LinearLayout.LayoutParams(-1,dp(62));lp.topMargin=dp(20);parent.addView(play,lp)
        progressHandler.post(object:Runnable{
            override fun run(){
                if(page!="Плеєр")return
                val t=audioTrack
                if(audioPlaying&&t!=null){val pos=(t.playbackHeadPosition.toLong()%audioSamples).toInt();val p=(pos*100L/audioSamples).toInt();seek.progress=p;prefs.edit().putInt("progress",p).apply()}
                progressHandler.postDelayed(this,500)
            }
        })
    }

    private fun toggleAudio(){
        val track=audioTrack?:createAudioTrack().also{audioTrack=it}
        if(audioPlaying){track.pause();audioPlaying=false}
        else{if(track.playState==AudioTrack.PLAYSTATE_STOPPED){val p=prefs.getInt("progress",0);track.setPlaybackHeadPosition((audioSamples.toLong()*p/100L).toInt().coerceIn(0,audioSamples-1))};track.play();audioPlaying=true}
    }
    private fun createAudioTrack():AudioTrack{
        val sampleRate=16000
        val samples=ShortArray(audioSamples)
        for(i in samples.indices){
            val t=i.toDouble()/sampleRate
            val swell=0.72+0.28*kotlin.math.sin(2*Math.PI*t/8.0)
            val chord=kotlin.math.sin(2*Math.PI*110*t)+0.62*kotlin.math.sin(2*Math.PI*164.81*t)+0.48*kotlin.math.sin(2*Math.PI*220*t)+0.28*kotlin.math.sin(2*Math.PI*261.63*t)+0.18*kotlin.math.sin(2*Math.PI*329.63*t)
            samples[i]=(chord*0.075*swell*Short.MAX_VALUE).toInt().toShort()
        }
        val format=AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
        val attrs=AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        val track=AudioTrack(attrs,format,samples.size*2,AudioTrack.MODE_STATIC,AudioManager.AUDIO_SESSION_ID_GENERATE)
        track.write(samples,0,samples.size,AudioTrack.WRITE_BLOCKING)
        track.setLoopPoints(0,samples.size,-1)
        track.setPlaybackHeadPosition((audioSamples.toLong()*prefs.getInt("progress",0)/100L).toInt().coerceIn(0,audioSamples-1))
        return track
    }

    override fun onPause(){super.onPause();audioTrack?.let{if(audioPlaying)it.pause()};audioPlaying=false}
    override fun onDestroy(){progressHandler.removeCallbacksAndMessages(null);audioTrack?.release();audioTrack=null;super.onDestroy()}

    private fun bottomNav():LinearLayout {
        val bar=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;background=shape(Color.WHITE,24);setPadding(dp(7),dp(7),dp(7),dp(7));elevation=dp(8).toFloat()}
        listOf("Головна" to "⌂","Каталог" to "⌕","Бібліотека" to "▤","Профіль" to "♡").forEach { (name,icon) ->
            val active=page==name
            val cell=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;background=if(active)shape(Color.rgb(241,235,243),18)else null;setPadding(dp(5),dp(6),dp(5),dp(6));setOnClickListener{page=name;show()}}
            cell.addView(label(icon,20f,if(active)plum else muted,true).apply{gravity=Gravity.CENTER})
            cell.addView(label(name,9f,if(active)plum else muted,active).apply{gravity=Gravity.CENTER;setPadding(0,dp(2),0,0)})
            bar.addView(cell,LinearLayout.LayoutParams(0,-2,1f))
        }
        return LinearLayout(this).apply{setPadding(dp(20),dp(8),dp(20),dp(12));setBackgroundColor(bg);addView(bar,LinearLayout.LayoutParams(-1,-2))}
    }
    private fun pageTitle(parent:LinearLayout,title:String,sub:String) {
        parent.addView(label("✦  Тиха хвиля",14f,plum,true).apply{setPadding(0,dp(10),0,dp(22))})
        parent.addView(label(title,27f,plum,true))
        parent.addView(label(sub,13f,muted,false).apply{setPadding(0,dp(5),0,dp(22))})
    }
    private fun sectionHeader(parent:LinearLayout,title:String,action:String?) {
        val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(0,dp(24),0,dp(12))}
        row.addView(label(title,18f,plum,true),LinearLayout.LayoutParams(0,-2,1f))
        if(action!=null)row.addView(label(action,12f,muted,true))
        parent.addView(row)
    }
    private fun smallCard(parent:LinearLayout,icon:String,title:String,sub:String,play:Boolean=false) {
        val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;background=shape(Color.WHITE,20);setPadding(dp(14),dp(14),dp(14),dp(14))}
        row.addView(label(icon,19f,plum,true).apply{gravity=Gravity.CENTER;background=shape(Color.rgb(242,237,242),16);setPadding(dp(12),dp(10),dp(12),dp(10))})
        val texts=LinearLayout(this).apply{orientation=1;setPadding(dp(12),0,0,0)}
        texts.addView(label(title,14f,plum,true));texts.addView(label(sub,11f,muted,false).apply{setPadding(0,dp(4),0,0)})
        row.addView(texts,LinearLayout.LayoutParams(0,-2,1f));row.addView(label(if(play)"▶" else "›",18f,plum,true))
        row.setOnClickListener{if(title=="Вечірня практика"&&purchased){page="Плеєр";show()}else if(title=="Тиха пауза")Toast.makeText(this,"Безкоштовний демо-матеріал",Toast.LENGTH_SHORT).show()}
        val lp=LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);parent.addView(row,lp)
    }
    private fun setting(parent:LinearLayout,title:String,sub:String,click:()->Unit) {
        val row=LinearLayout(this).apply{orientation=1;background=shape(Color.WHITE,18);setPadding(dp(15),dp(14),dp(15),dp(14));setOnClickListener{click()}}
        row.addView(label(title,14f,plum,true));row.addView(label(sub,11f,muted,false).apply{setPadding(0,dp(4),0,0)})
        val lp=LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);parent.addView(row,lp)
    }
    private fun empty(parent:LinearLayout,title:String,sub:String,action:(()->Unit)?=null) {
        val box=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;background=shape(Color.WHITE,24);setPadding(dp(24),dp(34),dp(24),dp(34))}
        box.addView(label("☾",38f,plum,true).apply{gravity=Gravity.CENTER})
        box.addView(label(title,17f,plum,true).apply{gravity=Gravity.CENTER;setPadding(0,dp(12),0,dp(5))})
        box.addView(label(sub,12f,muted,false).apply{gravity=Gravity.CENTER})
        if(action!=null)box.addView(label("Відкрити каталог  →",12f,plum,true).apply{gravity=Gravity.CENTER;background=shape(lavender,20);setPadding(dp(16),dp(11),dp(16),dp(11));setOnClickListener{action()}},LinearLayout.LayoutParams(-1,-2))
        parent.addView(box)
    }
    private fun demoPurchase() {
        AlertDialog.Builder(this).setTitle("Демо-покупка").setMessage("Це демонстрація. Кошти не списуються.").setNegativeButton("Скасувати",null).setPositiveButton("Підтвердити"){_,_->purchased=true;page="Бібліотека";show()}.show()
    }
    private fun label(text:String,size:Float,color:Int,bold:Boolean)=TextView(this).apply{textSize=size;setTextColor(color);typeface=if(bold)Typeface.create("sans-serif-medium",Typeface.NORMAL)else Typeface.create("sans-serif",Typeface.NORMAL);this.text=text}
    private fun shape(color:Int,radius:Int)=GradientDrawable().apply{setColor(color);cornerRadius=dp(radius).toFloat()}
    private fun gradient(colors:IntArray,radius:Int)=GradientDrawable(GradientDrawable.Orientation.TL_BR,colors).apply{cornerRadius=dp(radius).toFloat()}
    private fun dp(value:Int)=(value*resources.displayMetrics.density).toInt()
}
