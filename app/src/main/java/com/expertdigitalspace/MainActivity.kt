package com.expertdigitalspace

import android.app.*
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(249, 246, 242)
    private val plum = Color.rgb(91, 48, 82)
    private val lavender = Color.rgb(226, 216, 239)
    private val prefs by lazy { getSharedPreferences("local_demo", Context.MODE_PRIVATE) }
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

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); show() }

    private fun show() {
        val root = LinearLayout(this).apply { orientation = 1; setPadding(22, 26, 22, 14); setBackgroundColor(bg) }
        val title = TextView(this).apply { text = "Тиха хвиля"; textSize = 28f; setTextColor(plum); gravity = Gravity.CENTER; setPadding(0,8,0,18) }
        root.addView(title)
        val content = LinearLayout(this).apply { orientation = 1; setPadding(4, 8, 4, 8) }
        root.addView(content, LinearLayout.LayoutParams(-1,0,1f))
        when(page) {
            "Головна" -> {
                heading(content, "Практики для спокійного вечора")
                card(content, "Вечірня практика", "Аудіозапис · 12 хвилин · $price грн")
                button(content, if(purchased) "Слухати" else "Спробувати демопокупку", lavender) {
                    if(purchased) { page="Плеєр"; show() } else AlertDialog.Builder(this).setTitle("Демо-покупка").setMessage("Це демонстрація. Кошти не списуються.").setNegativeButton("Скасувати", null).setPositiveButton("Підтвердити") { _,_ -> purchased=true; page="Бібліотека"; show() }.show()
                }
                if (!published) note(content, "Запись скрыта из каталога владельцем.")
            }
            "Каталог" -> {
                heading(content,"Каталог")
                if(published) { card(content,"Вечірня практика","Для завершення дня · 12 хвилин · $price грн"); button(content,"Переглянути",lavender){ page="Головна"; show() } }
                else note(content,"Поки що немає опублікованих матеріалів.")
                card(content,"Безкоштовне знайомство","Демо-фрагмент аудіозапису · 2 хвилини")
            }
            "Бібліотека" -> {
                heading(content,"Ваша бібліотека")
                if(purchased) { card(content,"Вечірня практика","Доступна на цьому пристрої"); button(content,"Слухати",lavender){page="Плеєр";show()} }
                else note(content,"Тут з’являться придбані матеріали.")
            }
            "Профіль" -> {
                heading(content,"Профіль та демо-керування")
                note(content,"Дані зберігаються лише на цьому телефоні. Вхід і сервер не потрібні.")
                button(content,"Змінити ціну: $price грн",lavender){ val input=EditText(this).apply{inputType=2;setText(price.toString())}; AlertDialog.Builder(this).setTitle("Ціна, грн").setView(input).setNegativeButton("Скасувати",null).setPositiveButton("Зберегти"){_,_->price=input.text.toString().toIntOrNull()?.coerceAtLeast(0)?:price;show()}.show() }
                button(content,if(published) "Зняти з каталогу" else "Опублікувати",lavender){published=!published;show()}
                button(content,"Скинути демо",lavender){ AlertDialog.Builder(this).setMessage("Очистити покупки й повернути початкові налаштування?").setNegativeButton("Скасувати",null).setPositiveButton("Скинути"){_,_->prefs.edit().clear().apply();page="Головна";show()}.show() }
                if(purchased) note(content,"Демо-замовлення: Вечірня практика · $price грн")
            }
            "Плеєр" -> {
                heading(content,"Вечірня практика")
                note(content,"Демонстраційний плеєр. Ваш прогрес збережено на цьому пристрої.")
                val seek=SeekBar(this).apply{max=100;progress=prefs.getInt("progress",0);setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){if(u)prefs.edit().putInt("progress",p).apply()};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?) {}})}
                content.addView(seek)
                button(content,"▶  Відтворити демофрагмент",lavender){Toast.makeText(this,"Для відтворення добавьте аудиофайл проекта",Toast.LENGTH_LONG).show()}
                button(content,"← До бібліотеки",lavender){page="Бібліотека";show()}
            }
        }
        val nav=LinearLayout(this).apply { gravity=Gravity.CENTER; orientation=0 }
        listOf("Головна","Каталог","Бібліотека","Профіль").forEach { item ->
            val b=TextView(this).apply { text=item; textSize=12f; gravity=Gravity.CENTER; setTextColor(if(page==item)plum else Color.DKGRAY); setPadding(7,14,7,14); setOnClickListener{page=item;show()} }
            nav.addView(b,LinearLayout.LayoutParams(0,-2,1f))
        }
        root.addView(nav); setContentView(root)
    }
    private fun heading(parent:LinearLayout,s:String){ parent.addView(TextView(this).apply{text=s;textSize=22f;setTextColor(plum);setPadding(4,12,4,18)}) }
    private fun note(parent:LinearLayout,s:String){parent.addView(TextView(this).apply{text=s;textSize=15f;setTextColor(Color.DKGRAY);setPadding(12,16,12,16)})}
    private fun card(parent:LinearLayout,h:String,sub:String){ val box=LinearLayout(this).apply{orientation=1;setPadding(18,18,18,18);setBackgroundColor(Color.WHITE)}; box.addView(TextView(this).apply{text=h;textSize=19f;setTextColor(plum)});box.addView(TextView(this).apply{text=sub;textSize=14f;setTextColor(Color.DKGRAY);setPadding(0,8,0,0)});val lp=LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=12;parent.addView(box,lp)}
    private fun button(parent:LinearLayout,label:String,color:Int,click:()->Unit){val b=Button(this).apply{text=label;setTextColor(plum);setBackgroundColor(color);setOnClickListener{click()}};val lp=LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=8;parent.addView(b,lp)}
}
