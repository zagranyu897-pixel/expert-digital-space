package com.expertdigitalspace

import android.app.*
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.PI
import kotlin.math.sin

private data class ExpertSpace(
    val id:String,
    var brand:String,
    var expert:String,
    var product:String,
    var format:String,
    var price:Int,
    var accent:Int,
    var published:Boolean=true,
    var sales:Int=0,
    var plays:Int=0
)

class MainActivity:Activity(){
    private val bg=Color.rgb(249,247,244)
    private val plum=Color.rgb(83,48,74)
    private val ink=Color.rgb(50,42,49)
    private val muted=Color.rgb(132,119,128)
    private val pale=Color.rgb(241,235,243)
    private val palette=listOf(Color.rgb(110,76,104),Color.rgb(103,123,91),Color.rgb(68,105,125),Color.rgb(175,112,82),Color.rgb(102,99,143))
    private val prefs by lazy{getSharedPreferences("studio_demo",Context.MODE_PRIVATE)}
    private val spaces=mutableListOf<ExpertSpace>()
    private val bought=mutableSetOf<String>()
    private var activeId=""
    private var page="agency"
    private var player:AudioTrack?=null
    private var playing=false
    private val sampleRate=16000
    private val sampleCount=sampleRate*8

    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;window.decorView.systemUiVisibility=android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;load();render()}
    private fun load(){
        val raw=prefs.getString("spaces",null)
        if(raw!=null)try{val a=JSONArray(raw);for(i in 0 until a.length()){val o=a.getJSONObject(i);spaces.add(ExpertSpace(o.getString("id"),o.getString("brand"),o.getString("expert"),o.getString("product"),o.optString("format","Аудіо"),o.optInt("price",390),o.optInt("accent",palette[0]),o.optBoolean("published",true),o.optInt("sales",0),o.optInt("plays",0)))}}catch(_:Exception){}
        if(spaces.isEmpty()){spaces.add(ExpertSpace("demo-1","Тиха хвиля","Наталія","Вечірня практика","Аудіо",390,palette[0],true,12,31));spaces.add(ExpertSpace("demo-2","Світло всередині","Олена","Медитація на ранок","Аудіо",450,palette[1],true,8,19));save()}
        activeId=prefs.getString("active",spaces.first().id)?:spaces.first().id
        bought.addAll(prefs.getStringSet("bought",emptySet())?:emptySet())
    }
    private fun save(){
        val a=JSONArray()
        spaces.forEach{c->a.put(JSONObject().put("id",c.id).put("brand",c.brand).put("expert",c.expert).put("product",c.product).put("format",c.format).put("price",c.price).put("accent",c.accent).put("published",c.published).put("sales",c.sales).put("plays",c.plays))}
        prefs.edit().putString("spaces",a.toString()).putString("active",activeId).putStringSet("bought",bought).apply()
    }
    private fun current()=spaces.firstOrNull{it.id==activeId}?:spaces.first()
    private fun render(){
        val root=LinearLayout(this).apply{orientation=1;setBackgroundColor(bg)}
        val scroll=ScrollView(this).apply{isFillViewport=true}
        val body=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(14),dp(20),dp(20))}
        scroll.addView(body);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        when(page){
            "agency"->agency(body)
            "edit"->editor(body)
            "store"->storefront(body)
            "catalog"->catalog(body)
            "library"->library(body)
            "profile"->profile(body)
            "player"->playerScreen(body)
        }
        setContentView(root)
    }

    private fun agency(p:LinearLayout){
        p.addView(label("✦  EXPERT DIGITAL SPACE",10f,plum,true).apply{letterSpacing=.13f})
        p.addView(label("Панель агентства",27f,ink,true).apply{setPadding(0,dp(15),0,dp(4))})
        p.addView(label("Бренды, продукты й путь покупця",13f,muted,false).apply{setPadding(0,0,0,dp(17))})
        val banner=LinearLayout(this).apply{orientation=1;background=gradient(intArrayOf(plum,Color.rgb(123,93,121)),24);setPadding(dp(18),dp(18),dp(18),dp(18))}
        banner.addView(label("ВАША СТУДІЯ",9f,Color.rgb(235,221,235),true))
        banner.addView(label("Окремий простір\nдля кожного експерта",22f,Color.WHITE,true).apply{setPadding(0,dp(12),0,dp(7))})
        banner.addView(label("Налаштуйте бренд і продукти, а потім покажіть клієнтський перегляд.",12f,Color.rgb(245,235,244),false))
        banner.addView(button("＋  Додати експерта",Color.WHITE,plum){addDialog()},margin(15,0))
        p.addView(banner)
        p.addView(label("Ваші проєкти",18f,ink,true).apply{setPadding(0,dp(22),0,dp(10))})
        spaces.forEach{c->spaceCard(p,c)}
        p.addView(infoCard("Прототип без сервера","Налаштування та демо-замовлення зберігаються лише на цьому пристрої. Окремий APK для клієнта ще не збирається автоматично."),margin(7,8))
    }
    private fun spaceCard(p:LinearLayout,c:ExpertSpace){
        val box=LinearLayout(this).apply{orientation=1;background=shape(Color.WHITE,21);setPadding(dp(14),dp(14),dp(14),dp(14))}
        val head=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        head.addView(label("✦",19f,Color.WHITE,true).apply{gravity=Gravity.CENTER;background=shape(c.accent,15);setPadding(dp(10),dp(8),dp(10),dp(8))})
        val text=LinearLayout(this).apply{orientation=1;setPadding(dp(10),0,0,0)}
        text.addView(label(c.brand,16f,ink,true));text.addView(label(c.expert+" · "+if(c.published)"Опубліковано" else "Чернетка",10f,muted,false).apply{setPadding(0,dp(3),0,0)})
        head.addView(text,LinearLayout.LayoutParams(0,-2,1f))
        head.addView(label("···",20f,muted,true).apply{setPadding(dp(8),0,dp(3),0);setOnClickListener{activeId=c.id;page="edit";render()}})
        box.addView(head)
        box.addView(label(c.product,14f,ink,true).apply{setPadding(0,dp(14),0,dp(3))})
        box.addView(label(c.format+" · "+c.price+" грн",11f,muted,false))
        val stats=LinearLayout(this).apply{setPadding(0,dp(12),0,dp(12))}
        stats.addView(statPill(c.sales.toString()+" замовлень"));stats.addView(statPill(c.plays.toString()+" відтворень"));box.addView(stats)
        val actions=LinearLayout(this)
        actions.addView(button("Налаштувати",pale,plum){activeId=c.id;page="edit";render()},LinearLayout.LayoutParams(0,-2,1f))
        actions.addView(Space(this),LinearLayout.LayoutParams(dp(7),1))
        actions.addView(button("Перегляд ↗",c.accent,Color.WHITE){activeId=c.id;page="store";render()},LinearLayout.LayoutParams(0,-2,1f))
        box.addView(actions);p.addView(box,margin(0,10))
    }
    private fun editor(p:LinearLayout){
        val c=current()
        p.addView(button("←  До панелі",Color.WHITE,plum){page="agency";render()},margin(0,12))
        p.addView(label("Налаштування клієнта",25f,ink,true))
        p.addView(label("Зміни одразу видно у перегляді.",12f,muted,false).apply{setPadding(0,dp(5),0,dp(16))})
        val cover=LinearLayout(this).apply{orientation=1;background=gradient(intArrayOf(c.accent,shade(c.accent,0.20f)),22);setPadding(dp(16),dp(14),dp(16),dp(14))}
        cover.addView(label("✦  "+c.brand,17f,Color.WHITE,true));cover.addView(label(c.expert+" · клієнтський простір",11f,Color.WHITE,false).apply{setPadding(0,dp(4),0,0)})
        p.addView(cover,margin(0,12))
        section(p,"БРЕНД")
        setting(p,"Назва застосунку",c.brand){textDialog("Назва застосунку",c.brand){c.brand=it;save();render()}}
        setting(p,"Ім’я експерта",c.expert){textDialog("Ім’я експерта",c.expert){c.expert=it;save();render()}}
        section(p,"КОЛІР БРЕНДУ")
        val swatches=LinearLayout(this).apply{background=shape(Color.WHITE,18);setPadding(dp(11),dp(11),dp(11),dp(11))}
        palette.forEach{color->swatches.addView(label(if(c.accent==color)"✓" else "",17f,Color.WHITE,true).apply{gravity=Gravity.CENTER;background=shape(color,30);setOnClickListener{c.accent=color;save();render()}},LinearLayout.LayoutParams(dp(39),dp(39)).apply{rightMargin=dp(8)})}
        p.addView(swatches,margin(0,8))
        section(p,"ПЕРШИЙ ПРОДУКТ")
        setting(p,"Назва",c.product){textDialog("Назва продукту",c.product){c.product=it;save();render()}}
        setting(p,"Формат",c.format){AlertDialog.Builder(this).setTitle("Формат продукту").setItems(arrayOf("Аудіо","Відео","Текст","Курс")){_,i->c.format=arrayOf("Аудіо","Відео","Текст","Курс")[i];save();render()}.show()}
        setting(p,"Ціна",c.price.toString()+" грн"){textDialog("Ціна у гривнях",c.price.toString(),true){c.price=it.toIntOrNull()?.coerceAtLeast(0)?:c.price;save();render()}}
        setting(p,"Статус",if(c.published)"Опубліковано у вітрині" else "Приховано"){c.published=!c.published;save();render()}
        section(p,"ДЕМО-АКТИВНІСТЬ")
        val stats=LinearLayout(this);stats.addView(metric(c.sales.toString(),"замовлення"));stats.addView(metric(c.plays.toString(),"відтворення"));p.addView(stats,margin(0,12))
        p.addView(button("Відкрити клієнтський перегляд",c.accent,Color.WHITE){page="store";render()},margin(0,8))
        p.addView(button("Повернутися до панелі",Color.WHITE,plum){page="agency";render()})
    }
    private fun storefront(p:LinearLayout){
        val c=current();customerHeader(p,c)
        p.addView(label("Вітаємо у просторі",25f,plum,true))
        p.addView(label("Практики від "+c.expert,13f,muted,false).apply{setPadding(0,dp(5),0,dp(18))})
        if(c.published)productHero(p,c) else empty(p,"Вітрина оновлюється","Завітайте пізніше.",null)
        p.addView(label("Для вашого настрою",17f,ink,true).apply{setPadding(0,dp(19),0,dp(9))})
        productTile(p,c)
        customerNav(p)
    }
    private fun catalog(p:LinearLayout){
        val c=current();customerHeader(p,c)
        p.addView(label("Каталог",26f,plum,true));p.addView(label("Матеріали від "+c.expert,13f,muted,false).apply{setPadding(0,dp(5),0,dp(16))})
        if(c.published)productTile(p,c) else empty(p,"Каталог порожній","Нові матеріали з’являться тут.",null)
        customerNav(p)
    }
    private fun library(p:LinearLayout){
        val c=current();customerHeader(p,c)
        p.addView(label("Бібліотека",26f,plum,true));p.addView(label("Ваші покупки та прогрес",13f,muted,false).apply{setPadding(0,dp(5),0,dp(16))})
        if(bought.contains(c.id))productTile(p,c,true) else empty(p,"Тут поки порожньо","Придбані продукти з’являтимуться тут.",{page="catalog";render()})
        customerNav(p)
    }
    private fun profile(p:LinearLayout){
        val c=current();customerHeader(p,c)
        p.addView(label("Профіль",26f,plum,true).apply{setPadding(0,0,0,dp(14))})
        setting(p,"Простір",c.brand){}
        setting(p,"Замовлення",if(bought.contains(c.id))"1 демо-замовлення" else "Поки немає замовлень"){}
        setting(p,"Прогрес","Збережено на цьому телефоні"){}
        p.addView(button("←  Повернутися до панелі",Color.WHITE,plum){page="agency";render()})
        customerNav(p)
    }
    private fun customerHeader(p:LinearLayout,c:ExpertSpace){
        val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        row.addView(label("✦",19f,Color.WHITE,true).apply{gravity=Gravity.CENTER;background=shape(c.accent,15);setPadding(dp(10),dp(8),dp(10),dp(8))})
        row.addView(label(c.brand,17f,plum,true).apply{setPadding(dp(9),0,0,0)},LinearLayout.LayoutParams(0,-2,1f))
        row.addView(button("Студія",pale,plum){page="agency";render()})
        p.addView(row,margin(0,20))
    }
    private fun customerNav(p:LinearLayout){
        val nav=LinearLayout(this).apply{background=shape(Color.WHITE,20);setPadding(dp(5),dp(5),dp(5),dp(5))}
        listOf("Головна" to "store" to "⌂","Каталог" to "catalog" to "⌕","Бібліотека" to "library" to "▤","Профіль" to "profile" to "♡").forEach{item->
            val name=item.first.first;val target=item.first.second;val icon=item.second;val active=page==target
            val cell=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;background=if(active)shape(pale,14)else null;setPadding(dp(2),dp(6),dp(2),dp(6));setOnClickListener{page=target;render()}}
            cell.addView(label(icon,18f,if(active)current().accent else muted,true).apply{gravity=Gravity.CENTER})
            cell.addView(label(name,9f,if(active)current().accent else muted,active).apply{gravity=Gravity.CENTER;setPadding(0,dp(2),0,0)})
            nav.addView(cell,LinearLayout.LayoutParams(0,-2,1f))
        }
        p.addView(nav,margin(18,8))
    }
    private fun productHero(p:LinearLayout,c:ExpertSpace){
        val box=LinearLayout(this).apply{orientation=1;background=gradient(intArrayOf(c.accent,shade(c.accent,.22f)),26);setPadding(dp(19),dp(18),dp(19),dp(18))}
        val top=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        top.addView(label("ПРОДУКТ ЕКСПЕРТА",9f,Color.WHITE,true).apply{background=shape(Color.argb(45,255,255,255),16);setPadding(dp(9),dp(6),dp(9),dp(6))})
        top.addView(Space(this),LinearLayout.LayoutParams(0,1,1f));top.addView(label(icon(c.format),22f,Color.WHITE,true));box.addView(top)
        box.addView(label(c.product,26f,Color.WHITE,true).apply{setPadding(0,dp(23),0,dp(6))})
        box.addView(label(c.expert+" · "+c.format,12f,Color.rgb(246,235,245),false))
        val bottom=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(0,dp(20),0,0)}
        bottom.addView(label(c.price.toString()+" грн",12f,Color.WHITE,true),LinearLayout.LayoutParams(0,-2,1f))
        bottom.addView(button(if(bought.contains(c.id))"Слухати →" else "Детальніше →",Color.WHITE,c.accent){if(bought.contains(c.id))openPlayer(c)else purchaseDialog(c)})
        box.addView(bottom);p.addView(box,margin(0,10))
    }
    private fun productTile(p:LinearLayout,c:ExpertSpace,owned:Boolean=false){
        val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;background=shape(Color.WHITE,19);setPadding(dp(13),dp(13),dp(13),dp(13))}
        row.addView(label(icon(c.format),20f,c.accent,true).apply{gravity=Gravity.CENTER;background=shape(pale,15);setPadding(dp(11),dp(9),dp(11),dp(9))})
        val text=LinearLayout(this).apply{orientation=1;setPadding(dp(10),0,0,0)}
        text.addView(label(c.product,14f,ink,true));text.addView(label(if(owned)"У бібліотеці" else c.format+" · "+c.price+" грн",11f,muted,false).apply{setPadding(0,dp(3),0,0)})
        row.addView(text,LinearLayout.LayoutParams(0,-2,1f));row.addView(label(if(owned)"▶" else "›",19f,c.accent,true))
        row.setOnClickListener{if(owned)openPlayer(c)else purchaseDialog(c)};p.addView(row,margin(0,8))
    }
    private fun purchaseDialog(c:ExpertSpace){
        AlertDialog.Builder(this).setTitle(c.product).setMessage(c.expert+" · "+c.format+"\n"+c.price+" грн\n\nДемонстрація: кошти не списуються.").setNegativeButton("Назад",null).setPositiveButton("Спробувати демопокупку"){_,_->bought.add(c.id);c.sales++;save();page="library";render()}.show()
    }
    private fun openPlayer(c:ExpertSpace){c.plays++;save();page="player";render()}
    private fun playerScreen(p:LinearLayout){
        val c=current();customerHeader(p,c)
        p.addView(label("Зараз звучить",12f,muted,true));p.addView(label(c.product,25f,plum,true).apply{setPadding(0,dp(5),0,dp(15))})
        val cover=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;background=gradient(intArrayOf(shade(c.accent,.28f),c.accent),28)}
        cover.addView(label(icon(c.format),65f,Color.WHITE,true).apply{gravity=Gravity.CENTER})
        cover.addView(label(c.brand.uppercase(),10f,Color.WHITE,true).apply{gravity=Gravity.CENTER;setPadding(0,dp(14),0,0)})
        p.addView(cover,LinearLayout.LayoutParams(-1,dp(255)))
        p.addView(label("Ваш прогрес зберігається на пристрої",12f,muted,false).apply{gravity=Gravity.CENTER;setPadding(0,dp(15),0,dp(4))})
        val seek=SeekBar(this).apply{max=100;progress=prefs.getInt("progress_"+c.id,0);progressTintList=android.content.res.ColorStateList.valueOf(c.accent);thumbTintList=android.content.res.ColorStateList.valueOf(c.accent)}
        p.addView(seek)
        p.addView(button(if(playing)"Ⅱ  Пауза" else "▶  Відтворити",c.accent,Color.WHITE){toggleAudio();render()},margin(10,8))
        p.addView(button("←  До бібліотеки",Color.WHITE,plum){stopAudio();page="library";render()})
    }
    private fun toggleAudio(){
        val t=player?:makeAudio().also{player=it}
        if(playing){t.pause();playing=false}else{t.play();playing=true}
    }
    private fun stopAudio(){if(playing)player?.pause();playing=false}
    private fun makeAudio():AudioTrack{
        val samples=ShortArray(sampleCount)
        for(i in samples.indices){val t=i.toDouble()/sampleRate;val amp=.72+.28*sin(2*PI*t/8);val x=sin(2*PI*110*t)+.62*sin(2*PI*164.81*t)+.48*sin(2*PI*220*t)+.28*sin(2*PI*261.63*t)+.18*sin(2*PI*329.63*t);samples[i]=(x*.07*amp*Short.MAX_VALUE).toInt().toShort()}
        val format=AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
        val attrs=AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        return AudioTrack(attrs,format,samples.size*2,AudioTrack.MODE_STATIC,AudioManager.AUDIO_SESSION_ID_GENERATE).also{it.write(samples,0,samples.size,AudioTrack.WRITE_BLOCKING);it.setLoopPoints(0,samples.size,-1)}
    }

    private fun addDialog(){
        val form=LinearLayout(this).apply{orientation=1;setPadding(dp(18),dp(5),dp(18),0)}
        val brand=field("Назва бренду");val expert=field("Ім’я експерта");val product=field("Назва першого продукту")
        val fmt=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,listOf("Аудіо","Відео","Текст","Курс"))}
        form.addView(brand);form.addView(expert);form.addView(product);form.addView(label("Формат продукту",11f,muted,true).apply{setPadding(0,dp(8),0,dp(3))});form.addView(fmt)
        val dialog=AlertDialog.Builder(this).setTitle("Створити простір").setView(form).setNegativeButton("Скасувати",null).setPositiveButton("Створити",null).create()
        dialog.setOnShowListener{dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener{
            if(brand.text.isBlank()||expert.text.isBlank()||product.text.isBlank()){Toast.makeText(this,"Заповніть три поля",Toast.LENGTH_SHORT).show();return@setOnClickListener}
            val c=ExpertSpace(UUID.randomUUID().toString(),brand.text.toString().trim(),expert.text.toString().trim(),product.text.toString().trim(),fmt.selectedItem.toString(),390,palette[spaces.size%palette.size])
            spaces.add(0,c);activeId=c.id;save();dialog.dismiss();page="edit";render()
        }}
        dialog.show()
    }
    private fun textDialog(title:String,value:String,numeric:Boolean=false,done:(String)->Unit){
        val input=EditText(this).apply{setText(value);setSingleLine();if(numeric)inputType=2}
        AlertDialog.Builder(this).setTitle(title).setView(input).setNegativeButton("Скасувати",null).setPositiveButton("Зберегти"){_,_->val v=input.text.toString().trim();if(v.isNotEmpty())done(v)}.show()
    }

    private fun empty(p:LinearLayout,title:String,sub:String,action:(()->Unit)?){
        val box=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;background=shape(Color.WHITE,22);setPadding(dp(20),dp(28),dp(20),dp(28))}
        box.addView(label("☾",36f,plum,true).apply{gravity=Gravity.CENTER});box.addView(label(title,16f,plum,true).apply{gravity=Gravity.CENTER;setPadding(0,dp(9),0,dp(4))});box.addView(label(sub,11f,muted,false).apply{gravity=Gravity.CENTER})
        if(action!=null)box.addView(button("Відкрити каталог",pale,plum,action),margin(12,0))
        p.addView(box)
    }
    private fun section(p:LinearLayout,title:String){p.addView(label(title,10f,muted,true).apply{letterSpacing=.13f;setPadding(dp(2),dp(12),0,dp(7))})}
    private fun setting(p:LinearLayout,title:String,value:String,click:()->Unit){
        val box=LinearLayout(this).apply{orientation=1;background=shape(Color.WHITE,16);setPadding(dp(13),dp(11),dp(13),dp(11));setOnClickListener{click()}}
        box.addView(label(title,10f,muted,false));box.addView(label(value,14f,ink,true).apply{setPadding(0,dp(3),0,0)});p.addView(box,margin(0,7))
    }
    private fun infoCard(title:String,body:String)=LinearLayout(this).apply{orientation=1;background=shape(Color.rgb(243,240,239),17);setPadding(dp(13),dp(12),dp(13),dp(12));addView(label(title,12f,plum,true));addView(label(body,10f,muted,false).apply{setPadding(0,dp(4),0,0)})}
    private fun statPill(text:String)=label(text,10f,muted,false).apply{background=shape(bg,14);setPadding(dp(8),dp(6),dp(8),dp(6))}
    private fun metric(value:String,name:String)=LinearLayout(this).apply{orientation=1;background=shape(Color.WHITE,16);setPadding(dp(12),dp(11),dp(12),dp(11));addView(label(value,20f,plum,true));addView(label(name,9f,muted,false).apply{setPadding(0,dp(3),0,0)});layoutParams=LinearLayout.LayoutParams(0,-2,1f).apply{rightMargin=dp(7)}}
    private fun button(text:String,color:Int,fg:Int,click:()->Unit)=label(text,11f,fg,true).apply{gravity=Gravity.CENTER;background=shape(color,20);setPadding(dp(12),dp(10),dp(12),dp(10));setOnClickListener{click()}}
    private fun field(h:String)=EditText(this).apply{hint=h;setSingleLine();textSize=14f}
    private fun label(t:String,s:Float,c:Int,b:Boolean)=TextView(this).apply{text=t;textSize=s;setTextColor(c);typeface=Typeface.create(if(b)"sans-serif-medium" else "sans-serif",Typeface.NORMAL)}
    private fun icon(f:String)=when(f){"Аудіо"->"♫";"Відео"->"▷";"Текст"->"▤";else->"✦"}
    private fun shade(c:Int,t:Float)=Color.rgb((Color.red(c)*(1-t)).toInt(),(Color.green(c)*(1-t)).toInt(),(Color.blue(c)*(1-t)).toInt())
    private fun shape(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
    private fun gradient(cs:IntArray,r:Int)=GradientDrawable(GradientDrawable.Orientation.TL_BR,cs).apply{cornerRadius=dp(r).toFloat()}
    private fun margin(top:Int=0,bottom:Int=0)=LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(top);bottomMargin=dp(bottom)}
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    override fun onPause(){super.onPause();if(playing){player?.pause();playing=false}}
    override fun onDestroy(){player?.release();player=null;super.onDestroy()}
}