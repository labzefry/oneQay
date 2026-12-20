// Local, synthetic training data only. No account, credentials or payment API.
const catalog = [
  ['123','Kopi Susu','Minuman',15000,3,'#f6e7d2','#92603c'],
  ['124','Matcha Latte','Minuman',23000,8,'#d8eedf','#56905b'],
  ['125','Roti Panggang','Makanan',18000,5,'#fae2cf','#de9238'],
  ['126','Teh Lemon','Minuman',14000,9,'#fff0be','#ed9c23'],
  ['127','Roti Cokelat','Makanan',21000,2,'#e5e8fd','#955039'],
  ['128','Kopi Hitam','Minuman',12000,0,'#dae9fa','#4a2d23']
].map(([barcode,name,category,price,stock,bg,color])=>({barcode,name,category,price,stock,bg,color}))
const $ = s=>document.querySelector(s)
const key='oneqay.pilot.demo.v1'
const money=n=>'Rp'+n.toLocaleString('id-ID')
let filter='Semua',mode='dine',cart={},timer
function notify(message){
  clearTimeout(timer)
  $('#status').textContent=message
  timer=setTimeout(()=>$('#status').textContent='',2300)
}
try{
  const saved=JSON.parse(localStorage.getItem(key))
  if(saved?.mode==='away')mode='away'
  for(const p of catalog){
    const qty=saved?.cart?.[p.barcode]
    if(Number.isInteger(qty)&&qty>0&&qty<=p.stock)cart[p.barcode]=qty
  }
}catch{notify('Keranjang latihan tidak bisa dipulihkan')}
function save(){
  try{localStorage.setItem(key,JSON.stringify({cart,mode}))}
  catch{notify('Penyimpanan tidak tersedia. Keranjang hanya untuk sesi ini.')}
}
function art(p){
  const shape=p.category==='Makanan'
    ? '<path fill="#fff6d9" d="M22 40C4 10 93 10 78 40L73 77H27Z"/><path d="M34 44L66 37M34 56L66 49M34 68L66 61" stroke="'+p.color+'" stroke-width="7"/>'
    : '<path fill="#fff" d="M66 40Q100 37 87 58Q82 67 66 65"/><path fill="#fff" d="M18 35H72V55Q72 80 46 80Q18 80 18 55Z"/><ellipse cx="45" cy="35" rx="27" ry="8" fill="'+p.color+'"/><path d="M14 81H78M35 22Q29 18 35 12M49 22Q43 18 49 12"/>'
  return '<span class="art" style="background:'+p.bg+'"><svg aria-hidden="true" viewBox="0 0 100 100">'+shape+'</svg></span>'
}
for(const text of ['Semua','Minuman','Makanan']){
  const button=document.createElement('button')
  button.textContent=text
  button.onclick=()=>{filter=text;renderCatalog()}
  $('nav').append(button)
}
function renderCatalog(){
  for(const b of $('nav').children)b.setAttribute('aria-pressed',String(b.textContent===filter))
  const query=$('#query').value.trim().toLowerCase()
  const list=catalog.filter(p=>(filter==='Semua'||filter===p.category)&&(p.barcode.includes(query)||p.name.toLowerCase().includes(query)))
  $('#products').replaceChildren()
  for(const p of list){
    const button=document.createElement('button')
    button.className='product'
    button.dataset.code=p.barcode
    button.innerHTML=art(p)+'<strong>'+p.name+'</strong><small></small><span class="price">'+money(p.price)+'<b aria-hidden="true">+</b></span>'
    button.onclick=()=>add(p,1)
    $('#products').append(button)
  }
  if(!list.length)$('#products').textContent='Menu tidak ditemukan'
  updateStock()
}
function updateStock(){
  for(const button of $('#products').children){
    const p=catalog.find(p=>p.barcode===button.dataset.code)
    const left=p.stock-(cart[p.barcode]||0)
    button.disabled=!left
    button.querySelector('small').textContent=!p.stock?'Habis':left?'Tersedia '+left:'Semua di keranjang'
  }
}
function add(p,delta){
  const next=(cart[p.barcode]||0)+delta
  if(next>p.stock||next<0){notify('Stok tidak cukup');return}
  if(next)cart[p.barcode]=next
  else delete cart[p.barcode]
  notify(p.name+' • '+next+' di keranjang')
  save()
  renderCart()
}
function renderCart(){
  const focus=document.activeElement?.getAttribute('aria-label')
  let count=0,total=0
  $('#lines').replaceChildren()
  for(const p of catalog){
    const n=cart[p.barcode]
    if(!n)continue
    count+=n
    total+=n*p.price
    const row=document.createElement('div')
    row.className='item'
    row.innerHTML='<div><b>'+p.name+'</b><small>'+money(p.price*n)+'</small></div>'
    for(const direction of [-1,1]){
      if(direction===1)row.append(String(n))
      const b=document.createElement('button')
      b.textContent=direction===1?'+':'−'
      b.setAttribute('aria-label',(direction===1?'Tambah ':'Kurangi ')+p.name)
      b.disabled=direction===1&&n===p.stock
      b.onclick=()=>add(p,direction)
      row.append(b)
    }
    $('#lines').append(row)
  }
  if(!count)$('#lines').textContent='Keranjang masih kosong'
  for(const b of $('#lines').querySelectorAll('button'))if(b.getAttribute('aria-label')===focus)b.focus()
  $('#reset').disabled=!count
  $('#sum').textContent=$('#open strong').textContent=money(total)
  $('#open span').textContent='Keranjang · '+count
  for(const b of $('#mode').children)b.setAttribute('aria-pressed',String(mode===b.dataset.mode))
  updateStock()
}
for(const b of $('#mode').children)b.onclick=()=>{mode=b.dataset.mode;save();renderCart()}
$('#search').onsubmit=e=>{
  e.preventDefault()
  const p=catalog.find(p=>p.barcode===$('#query').value.trim())
  if(p){$('#query').value='';filter='Semua';add(p,1)}
  renderCatalog()
  $('#query').focus()
}
$('#query').oninput=renderCatalog
$('#reset').onclick=()=>{if(confirm('Kosongkan keranjang latihan?')){cart={};mode='dine';save();renderCart()}}
$('#open').onclick=()=>{document.body.classList.add('review');$('.back').focus()}
$('.back').onclick=()=>{document.body.classList.remove('review');$('#open').focus()}
renderCatalog()
renderCart()
if('serviceWorker' in navigator && location.protocol!=='file:'){
  navigator.serviceWorker.register('./sw.js').catch(()=>notify('Cache offline tidak tersedia'))
}
