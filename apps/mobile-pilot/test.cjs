const http = require('node:http')
const fs = require('node:fs')
const path = require('node:path')
const assert = require('node:assert/strict')
const {chromium} = require('../pos-desktop/node_modules/playwright')
const types = {'index.html':'text/html','style.css':'text/css','pilot.js':'text/javascript','sw.js':'text/javascript','icon.svg':'image/svg+xml','manifest.webmanifest':'application/manifest+json'}
const server=http.createServer((req,res)=>{
  const file=req.url.slice(1)||'index.html'
  if(!Object.hasOwn(types,file)){res.writeHead(404);res.end();return}
  res.writeHead(200,{'Content-Type':types[file]+'; charset=utf-8'})
  res.end(fs.readFileSync(path.join(__dirname,file)))
})
async function run(){
  const browser=await chromium.launch({channel:'chrome'})
  try{
    const url='http://127.0.0.1:'+server.address().port
    const page=await browser.newPage({viewport:{width:360,height:800},hasTouch:true})
    const errors=[]
    page.on('pageerror',error=>errors.push(error.message))
    await page.goto(url)
    await page.waitForFunction(()=>navigator.serviceWorker.controller!==null)
    await page.locator('#query').fill('123')
    await page.locator('#query').press('Enter')
    await page.locator('[data-code="125"]').click()
    await page.locator('#open').click()
    assert.equal(await page.locator('#sum').innerText(),'Rp33.000')
    await page.locator('[data-mode="away"]').click()
    await page.context().setOffline(true)
    await page.reload()
    await page.locator('#open').click()
    assert.equal(await page.locator('[data-mode="away"]').getAttribute('aria-pressed'),'true')
    assert.equal(await page.locator('#sum').innerText(),'Rp33.000')
    await page.locator('.back').click()
    for(const width of [320,360,390,768,820,1024]){
      await page.setViewportSize({width,height:850})
      assert.equal(await page.evaluate(()=>document.documentElement.scrollWidth),width)
      assert.equal(await page.locator('#cart').isVisible(),width>=820)
      if([360,1024].includes(width))await page.screenshot({path:path.join(__dirname,'../../docs/evidence/mobile-pilot-'+width+'.png')})
    }
    await page.locator('[data-code="123"]').click()
    await page.locator('[data-code="123"]').click()
    assert.ok(await page.locator('[data-code="123"]').isDisabled())
    assert.ok(await page.locator('[data-code="128"]').isDisabled())
    await page.getByRole('button',{name:'Kurangi Kopi Susu'}).click()
    assert.equal(await page.locator('#sum').innerText(),'Rp48.000')
    await page.getByRole('button',{name:'Makanan'}).click()
    assert.equal(await page.locator('.product').count(),2)
    await page.evaluate(()=>localStorage.setItem('oneqay.pilot.demo.v1','bad json'))
    await page.reload()
    assert.equal(await page.locator('#sum').innerText(),'Rp0')
    assert.deepEqual(errors,[])
    console.log('MOBILE_PASS offline restore, barcode, mode, stock, filters, storage recovery, 6 widths')
  }finally{await browser.close()}
}
server.listen(0,'127.0.0.1',()=>run().catch(e=>{console.error(e);process.exitCode=1}).finally(()=>server.close()))
