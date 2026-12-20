// Test the built web cashier with isolated Inertia data and memory-only serial ports.
const { chromium }=require('playwright')
const path=require('node:path')
const assert=require('node:assert/strict')
const root=path.resolve(__dirname,'../../web/public/build')
const entry=require(path.join(root,'manifest.json'))['resources/js/app.ts']
const money=n=>({currency:'IDR',scale:0,atomic_units:n})
const catalog=['Kopi','Roti'].map((display_name,i)=>({
  product_id:'p'+i,display_name,available_quantity:10,unit_price:money(10000)
}))
const props={destinations:[],scope:{tenant_id:'test',organization_id:'demo',outlet_id:'test',device_id:'device'},
  active_shift_id:'test',catalog,sale_endpoint:'/sale',csrf_token:'test',correlation_id:'test',
  printing:{kitchens:[{id:'bar',name:'Bar',categories:['Drink']},{id:'kitchen',name:'Dapur',categories:['Food']}],
  categories:{p0:'Drink',p1:'Food'}}}

async function test(){
  const browser=await chromium.launch({channel:process.env.CHROME_CHANNEL||undefined})
  try {
    for(const status of [200,202,422]){
      const page=await browser.newPage({viewport:{width:360,height:800}})
      page.setDefaultTimeout(7000)
      await page.addInitScript(()=>{
        window.jobs=[]
        let index=0
        Object.defineProperty(navigator,'serial',{value:{async requestPort(){
          const destination=index++
          return {async open(){},async close(){},writable:new WritableStream({
            write(bytes){window.jobs.push([destination,new TextDecoder().decode(bytes)])}
          })}
        }}})
      })
      let sales=0
      await page.route('**/*',route=>{
        const file=new URL(route.request().url()).pathname.slice(1)
        if([entry.file,...entry.css].includes(file))return route.fulfill({path:path.join(root,file)})
        if(file==='sale'){
          sales++
          return route.fulfill({status,json:status===200?{status:'completed',sale_id:'test-paid',
            lines:catalog.map(p=>({product_id:p.product_id,quantity:1,unit_price:money(10000),line_total:money(10000)})),
            total:money(20000),change:money(0),tender_category:'CASH',register_context:{device_id:'test'}}:{}})
        }
        if(file!=='pos')return route.abort()
        const data=JSON.stringify({component:'Pos/Cashier',props,url:'/pos',version:'test'})
        return route.fulfill({contentType:'text/html',body:`<!doctype html><html><head>
          <meta name="viewport" content="width=device-width,initial-scale=1">
          ${entry.css.map(css=>'<link rel="stylesheet" href="/'+css+'">').join('')}
          <script type="module" src="/${entry.file}"></script></head>
          <body><script type="application/json" data-page="app">${data}</script><div id="app"></div></body></html>`})
      })
      await page.goto('http://localhost/pos')
      await page.locator('.print-routes summary').click()
      for(let i=0;i<3;i++)await page.locator('.print-routes button').nth(i).click()
      await page.locator('.print-routes select').first().selectOption('80')
      await page.locator('.print-routes input').first().check()
      await page.getByRole('button',{name:'Take Away'}).click()
      for(let i=0;i<2;i++) await page.locator('.product-card button').nth(i).click()
      await page.locator('.tender-row button').click()
      await page.locator('.oq-fulfilment').evaluate(el=>el.scrollIntoView({block:'start'}))
      await page.screenshot({path:path.resolve(__dirname,'../test-results/print-mobile.png')})
      assert.equal(await page.evaluate(()=>document.documentElement.scrollWidth),360)
      await page.locator('.checkout').click()
      await page.locator('.result').waitFor()
      assert.equal(sales,1)
      const jobs=await page.evaluate(()=>window.jobs)
      if(status===200){
        assert.equal(jobs.length,3)
        const [[,bill],[,bar],[,food]]=jobs
        assert.match(bill,/CHECKLIST ORDER/)
        assert.equal(bill.split('\x1d\x56\x42\x00').length,3)
        assert.match(bar,/TAKE AWAY/)
        assert.match(bar,/Kopi/)
        assert.doesNotMatch(bar,/Roti|TOTAL|\x1d/)
        await page.locator('.receipt-actions button').first().click()
        await page.waitForFunction(()=>window.jobs.length===4)
        const copy=await page.evaluate(()=>window.jobs[3])
        assert.equal(copy[0],0)
        assert.match(copy[1],/SALINAN/)
        assert.match(food,/Roti/)
        assert.doesNotMatch(food,/Kopi|TOTAL|\x1d/)
      }else assert.deepEqual(jobs,[])
      console.log('WEB_DISPATCH_PASS',status,jobs.length)
      await page.close()
    }
  }finally{await browser.close()}
}
test().catch(error=>{console.error(error);process.exitCode=1})