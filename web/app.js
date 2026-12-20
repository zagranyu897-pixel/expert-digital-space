(() => {
const colors=["#6e4c68","#677b5b","#44697d","#af7052","#66638f"];
const key="expert-digital-space-web-v1";
const seed=[
{id:"natalia",brand:"Тиха хвиля",expert:"Наталія",product:"Вечірня практика",format:"Аудіо",price:390,color:colors[0],published:true,sales:12,plays:31},
{id:"olena",brand:"Світло всередині",expert:"Олена",product:"Медитація на ранок",format:"Аудіо",price:450,color:colors[1],published:true,sales:8,plays:19}
];
let state;
try{state=JSON.parse(localStorage.getItem(key))}catch{}
if(!state||!Array.isArray(state.spaces))state={spaces:seed,active:seed[0].id,bought:[],page:"agency"};
if(!state.active)state.active=state.spaces[0]?.id;
const app=document.querySelector("#app"),dlg=document.querySelector("#dialog");
const save=()=>localStorage.setItem(key,JSON.stringify(state));
const space=()=>state.spaces.find(x=>x.id===state.active)||state.spaces[0];
const esc=s=>String(s??"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const owned=c=>state.bought.includes(c.id);
const fmtIcon=f=>f==="Аудіо"?"♫":f==="Відео"?"▷":f==="Текст"?"▤":"✦";
function shell(body,mode="studio"){
 app.innerHTML='<main class="layout"><header class="brandbar"><div class="brandmark">✦</div><div><div class="brandname">Expert Digital Space</div><div class="brandcaption">'+(mode==="studio"?"АГЕНТСТВО":"КЛІЄНТСЬКИЙ ПРОСТІР")+'</div></div><div class="topright"><button class="pill" id="switch">'+(mode==="studio"?"Перегляд клієнта ↗":"← Панель агентства")+'</button></div></header>'+body+'<footer class="footer">Демо-прототип · дані зберігаються в цьому браузері</footer></main>';
 document.querySelector("#switch")?.addEventListener("click",()=>{if(mode==="studio"){state.page="store"}else state.page="agency";save();render()});
}
function metric(value,name){return '<div class="metric"><strong>'+esc(value)+'</strong><span>'+name+'</span></div>'}
function projectCard(c){return '<article class="project"><div class="projecthead"><div class="clientmark" style="background:'+c.color+'">✦</div><div><div class="projectname">'+esc(c.brand)+'</div><div class="projectsub">'+esc(c.expert)+' · '+(c.published?"Опубліковано":"Чернетка")+'</div></div><button class="dots" data-edit="'+c.id+'">•••</button></div><div class="productname">'+esc(c.product)+'</div><div class="productmeta">'+esc(c.format)+' · '+c.price+' грн</div><div class="badges"><span class="badge">'+c.sales+' замовлень</span><span class="badge">'+c.plays+' відтворень</span></div><div class="actions"><button class="button small ghost" data-edit="'+c.id+'">Налаштувати</button><button class="button small" style="background:'+c.color+'" data-preview="'+c.id+'">Перегляд ↗</button></div></article>'}
function dashboard(){
 const n=state.spaces.reduce((a,x)=>a+x.sales,0),p=state.spaces.reduce((a,x)=>a+x.plays,0);
 shell('<h1 class="page-title">Панель агентства</h1><p class="lead">Бренди, продукти й клієнтський шлях експертів</p><section class="hero"><div class="eyebrow">ВАША СТУДІЯ</div><h2>Окремий цифровий простір<br>для кожного експерта</h2><p>Налаштуйте бренд і продукт, а потім покажіть клієнтський перегляд.</p><div class="hero-actions"><button class="button light" id="add">＋ Додати експерта</button><span class="counter">'+state.spaces.length+' клієнтські проєкти</span></div></section><div class="sectionhead"><h2>Огляд</h2><span class="sectionmeta">ДЕМО ДАНІ</span></div><div class="metrics">'+metric(state.spaces.length,"експерти")+metric(n,"замовлення")+metric(p,"відтворення")+'</div><div class="sectionhead"><h2>Клієнтські проєкти</h2><span class="sectionmeta">'+state.spaces.length+' ПРОЄКТИ</span></div><section class="projects">'+state.spaces.map(projectCard).join("")+'</section><aside class="info"><strong>Прототип без сервера</strong>Налаштування та демо-замовлення зберігаються лише в цьому браузері. Окремі APK-клієнти ще не збираються автоматично.</aside>',"studio");
 document.querySelector("#add").onclick=addDialog;
 document.querySelectorAll("[data-edit]").forEach(b=>b.onclick=()=>{state.active=b.dataset.edit;state.page="edit";save();render()});
 document.querySelectorAll("[data-preview]").forEach(b=>b.onclick=()=>{state.active=b.dataset.preview;state.page="store";save();render()});
}
function addDialog(){
 dlg.innerHTML='<h3>Створити клієнтський простір</h3><p>Додайте експерта й перший продукт для перегляду.</p><label class="fieldlabel">Назва бренду</label><input class="field" id="brand" placeholder="Наприклад, М’яка сила"><label class="fieldlabel">Ім’я експерта</label><input class="field" id="expert" placeholder="Ім’я"><label class="fieldlabel">Перший продукт</label><input class="field" id="product" placeholder="Назва продукту"><label class="fieldlabel">Формат</label><select class="field" id="format"><option>Аудіо</option><option>Відео</option><option>Текст</option><option>Курс</option></select><div class="dlgactions"><button class="button ghost" id="cancel">Скасувати</button><button class="button" id="create">Створити простір</button></div>';
 dlg.showModal();document.querySelector("#cancel").onclick=()=>dlg.close();document.querySelector("#create").onclick=()=>{
 const brand=document.querySelector("#brand").value.trim(),expert=document.querySelector("#expert").value.trim(),product=document.querySelector("#product").value.trim();
 if(!brand||!expert||!product){alert("Заповніть назву бренду, експерта й продукту.");return}
 const c={id:crypto.randomUUID(),brand,expert,product,format:document.querySelector("#format").value,price:390,color:colors[state.spaces.length%colors.length],published:true,sales:0,plays:0};
 state.spaces.unshift(c);state.active=c.id;state.page="edit";save();dlg.close();render()
 };
}
function editor(){
 const c=space();
 shell('<button class="back" id="back">← До панелі агентства</button><h1 class="page-title">Налаштування клієнта</h1><p class="lead">Зміни одразу видно у перегляді.</p><div class="editor-grid"><section class="panel"><h3>Бренд і продукт</h3>'+field("Назва застосунку","brand",c.brand)+field("Ім’я експерта","expert",c.expert)+field("Назва продукту","product",c.product)+'<label class="fieldlabel">Формат продукту</label><select class="field" id="format">'+["Аудіо","Відео","Текст","Курс"].map(x=>'<option '+(x===c.format?"selected":"")+'>'+x+'</option>').join("")+'</select>'+field("Ціна, грн","price",c.price,"number")+'<label class="fieldlabel">Колір бренду</label><div class="swatches">'+colors.map(x=>'<button class="swatch '+(x===c.color?"active":"")+'" style="background:'+x+'" data-color="'+x+'"></button>').join("")+'</div><label class="fieldlabel">Публікація</label><button class="button '+(c.published?"":"ghost")+'" id="publish">'+(c.published?"Опубліковано · натисніть, щоб приховати":"Приховано · натисніть, щоб опублікувати")+'</button><div class="sectionhead"><h2>Активність покупців · демо</h2></div><div class="metrics">'+metric(c.sales,"замовлення")+metric(c.plays,"відтворення")+'</div></section><aside><div class="sectionhead"><h2>Попередній перегляд</h2></div>'+previewCard(c)+'</aside></div>',"studio");
 document.querySelector("#back").onclick=()=>{state.page="agency";save();render()};
 ["brand","expert","product","format","price"].forEach(id=>document.querySelector("#"+id).addEventListener("change",e=>{c[id]=id==="price"?Math.max(0,Number(e.target.value)||0):e.target.value;save();render()}));
 document.querySelectorAll("[data-color]").forEach(b=>b.onclick=()=>{c.color=b.dataset.color;save();render()});
 document.querySelector("#try").onclick=()=>{state.page="store";save();render()};
 document.querySelector("#publish").onclick=()=>{c.published=!c.published;save();render()};
}
function field(title,id,value,type="text"){return '<label class="fieldlabel">'+title+'</label><input class="field" id="'+id+'" value="'+esc(value)+'" type="'+type+'">'}
function previewCard(c){return '<article class="preview" style="--accent:'+c.color+'"><div class="eyebrow">✦ '+esc(c.brand).toUpperCase()+'</div><div class="pretitle">'+esc(c.product)+'</div><div class="presub">'+esc(c.expert)+' · '+esc(c.format)+'</div><div class="preprice"><span>'+c.price+' грн</span><span class="button light small">Відкрити →</span></div></article><button class="button" style="margin-top:12px;width:100%;background:'+c.color+'" id="try">Відкрити клієнтський перегляд</button>'}
function customerHeader(c){return '<div class="storehead"><div class="brandmark" style="background:'+c.color+'">✦</div><div class="brandname">'+esc(c.brand)+'</div><span style="margin-left:auto;font-size:11px;color:var(--muted)">'+esc(c.expert)+'</span></div>'}
function store(){
 const c=space(),owned=state.bought.includes(c.id);
 shell(customerHeader(c)+'<h1 class="page-title">Вітаємо у просторі</h1><p class="lead">Практики від '+esc(c.expert)+'</p>'+(c.published?'<section class="storehero" style="--accent:'+c.color+'"><div class="eyebrow">ПРОДУКТ ЕКСПЕРТА</div><h2>'+esc(c.product)+'</h2><p>'+esc(c.expert)+' · '+esc(c.format)+'</p><div class="storefoot"><strong>'+c.price+' грн</strong><button class="button light" id="details">'+(owned?"Слухати →":"Детальніше →")+'</button></div></section>':'<div class="empty"><strong>Вітрина оновлюється</strong>Завітайте трохи пізніше.</div>')+'<nav class="tabs">'+tab("Головна","store")+tab("Каталог","catalog")+tab("Бібліотека","library")+tab("Профіль","profile")+'</nav><div class="sectionhead"><h2>Добірка для вас</h2></div>'+productRow(c,owned),"client");
 document.querySelector("#details")?.addEventListener("click",()=>owned?openPlayer():purchase(c));
 document.querySelector("[data-row]")?.addEventListener("click",()=>owned?openPlayer():purchase(c));
 bindTabs();
}
function tab(name,target){return '<button class="tab '+(state.page===target?"active":"")+'" data-tab="'+target+'">'+name+'</button>'}
function catalog(){const c=space(),owned=state.bought.includes(c.id);shell(customerHeader(c)+'<h1 class="page-title">Каталог</h1><p class="lead">Матеріали від '+esc(c.expert)+'</p>'+(c.published?productRow(c,owned):'<div class="empty"><strong>Каталог порожній</strong>Нові матеріали з’являться тут.</div>')+'<nav class="tabs">'+tab("Головна","store")+tab("Каталог","catalog")+tab("Бібліотека","library")+tab("Профіль","profile")+'</nav>',"client");document.querySelector("[data-row]")?.addEventListener("click",()=>owned?openPlayer():purchase(c));bindTabs()}
function library(){const c=space(),owned=state.bought.includes(c.id);shell(customerHeader(c)+'<h1 class="page-title">Бібліотека</h1><p class="lead">Ваші покупки та прогрес</p>'+(owned?productRow(c,true):'<div class="empty"><strong>Тут поки порожньо</strong>Придбані продукти з’являться тут.</div>')+'<nav class="tabs">'+tab("Головна","store")+tab("Каталог","catalog")+tab("Бібліотека","library")+tab("Профіль","profile")+'</nav>',"client");document.querySelector("[data-row]")?.addEventListener("click",openPlayer);bindTabs()}
function profile(){const c=space();shell(customerHeader(c)+'<h1 class="page-title">Профіль</h1><p class="lead">Ваш локальний демо-профіль</p><div class="metrics">'+metric(c.brand,"простір")+metric(state.bought.includes(c.id)?"1":"0","замовлення")+metric("Локально","збереження")+'</div><nav class="tabs">'+tab("Головна","store")+tab("Каталог","catalog")+tab("Бібліотека","library")+tab("Профіль","profile")+'</nav>',"client");bindTabs()}
function productRow(c,owned){return '<div class="productrow" data-row><div class="producticon">'+(c.format==="Аудіо"?"♫":"✦")+'</div><div><strong>'+esc(c.product)+'</strong><div class="rowmeta">'+(owned?"У вашій бібліотеці":esc(c.format)+" · "+c.price+" грн")+'</div></div><span class="arrow">'+(owned?"▶":"›")+'</span></div>'}
function bindTabs(){document.querySelectorAll("[data-tab]").forEach(b=>b.onclick=()=>{state.page=b.dataset.tab;save();render()})}
function purchase(c){dlg.innerHTML='<h3>'+esc(c.product)+'</h3><p>'+esc(c.expert)+' · '+esc(c.format)+'<br>'+c.price+' грн<br><br>Демо-покупка. Кошти не списуються.</p><div class="dlgactions"><button class="button ghost" id="cancel">Назад</button><button class="button" id="confirm">Спробувати демо</button></div>';dlg.showModal();document.querySelector("#cancel").onclick=()=>dlg.close();document.querySelector("#confirm").onclick=()=>{state.bought.push(c.id);c.sales++;state.page="library";save();dlg.close();render()}}
function openPlayer(){
 const c=space();c.plays++;save();state.page="player";shell(customerHeader(c)+'<button class="back" id="back">← До бібліотеки</button><h1 class="page-title">'+esc(c.product)+'</h1><p class="lead">Демо-плеєр · вбудований атмосферний звук</p><div class="preview" style="--accent:'+c.color+';min-height:300px;display:grid;place-content:center;text-align:center"><div style="font-size:72px">☾</div><div class="eyebrow">'+esc(c.brand).toUpperCase()+'</div></div><div class="sectionhead"><h2>Ваш прогрес</h2><span id="pct">0%</span></div><div class="bar"><i id="progress" style="width:0%"></i></div><button class="button" id="play" style="margin-top:18px">▶ Відтворити демозвук</button>',"client");document.querySelector("#back").onclick=()=>{state.page="library";save();render()};document.querySelector("#play").onclick=()=>{const b=document.querySelector("#play");b.textContent=b.textContent.startsWith("▶")?"Ⅱ Пауза":"▶ Відтворити демозвук";let val=Number(localStorage.getItem("progress-"+c.id)||0);if(b.textContent.startsWith("Ⅱ")){window.__tick=setInterval(()=>{val=Math.min(100,val+.15);localStorage.setItem("progress-"+c.id,String(val));const bar=document.querySelector("#progress"),pct=document.querySelector("#pct");if(bar)bar.style.width=val+"%";if(pct)pct.textContent=Math.floor(val)+"%";if(val>=100){clearInterval(window.__tick);b.textContent="▶ Відтворити демозвук"}},800)}else clearInterval(window.__tick)}
}
function render(){if(!state.spaces.length){state.spaces=seed;state.active=seed[0].id}if(state.page==="agency")dashboard();else if(state.page==="edit")editor();else if(state.page==="store")store();else if(state.page==="catalog")catalog();else if(state.page==="library")library();else if(state.page==="profile")profile();else if(state.page==="player")openPlayer()}
render();
})();
