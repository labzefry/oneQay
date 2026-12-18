// Run after building Web and installing the POS Playwright dependency.
const { chromium } = require('playwright')
const path = require('node:path')
const assert = require('node:assert/strict')
const root = path.resolve(__dirname, '../../web/public/build')
const entry = require(path.join(root, 'manifest.json'))['resources/js/app.ts']
const props = {
  destinations: [],
  scope: { tenant_id:'Demo', organization_id:'Nusantara', outlet_id:'Jakarta', device_id:'POS-01' },
  active_shift: { shift_id:'Shift 01', opener_actor_identity_id:'Maya', opened_at_unix:1797598800 },
  correlation_id:'test',
  buckets:[{tender_category:'CASH', currency:'IDR', scale:0, completed_sales:'32', voided_sales:'1',
    active_sales:'31', refunded_sales:'0', gross_atomic:'745000', voided_atomic:'22000',
    active_net_atomic:'723000', refunded_cash_atomic:'0'}],
}
async function run() {
  const browser = await chromium.launch({headless:true, channel:process.env.CHROME_CHANNEL || undefined})
  try {
    const pages = [
      ['Pos/ActiveShiftPerformance',{},'.oq-ledger table'],
      ['Pos/InventoryAccountability',{items:[],recent_movements:[]},'.oq-ledger'],
      ['Pos/ShiftHistoryPerformance',{closed_shifts:[],selected_shift:null},'.oq-ledger'],
      ['Business/Reports',{preferences:{currency:'IDR'},reports:[{key:'sales',title:'Sales'}]},'.merch-page'],
      ['Platform/Login',{},'.login'],
      ['Preview/SignIn',{profiles:[],previewLabel:'Preview',productionReady:false},'.preview-shell'],
      ['ErrorPage',{status:404,locale:'id',login:'/login',code:'404',correlation:'test'},'.friendly-error'],
    ]
    for (const [component,extra,selector] of pages) for (const width of [1366, 360]) {
      const page = await browser.newPage({viewport:{width,height:820}})
      page.setDefaultTimeout(8000)
      page.on('pageerror', e => console.error(e.message))
      const payload = JSON.stringify({component,props:{...props,...extra},url:'/pos/report',version:'test'})
      await page.route('**/*', route => {
        const file = new URL(route.request().url()).pathname.slice(1)
        if ([entry.file,...entry.css].includes(file)) return route.fulfill({path:path.join(root,file)})
        if (file !== 'pos/report') return route.abort()
        return route.fulfill({contentType:'text/html',body:`<!doctype html><html><head>
          <meta name="viewport" content="width=device-width,initial-scale=1">
          ${entry.css.map(css=>'<link rel="stylesheet" href="/'+css+'">').join('')}
          <script type="module" src="/${entry.file}"></script></head>
          <body><script type="application/json" data-page="app">${payload}</script><div id="app"></div></body></html>`})
      })
      await page.goto('http://localhost/pos/report')
      console.log(component,width)
      await page.locator(selector).first().waitFor()
      if(await page.locator('.oq-app').count()) {
      const toggle = page.locator('.oq-nav-toggle')
      assert.equal(await toggle.isVisible(),width>800)
      if(width>800) {
        await toggle.press('Enter')
        assert.equal(await page.locator('.oq-sidebar').isVisible(),false)
        await toggle.press('Space')
        assert.equal(await page.locator('.oq-sidebar').isVisible(),true)
      }
      if (width <= 800) {
        await page.locator('.oq-menu-button').click()
        await page.locator('.oq-sidebar.is-open').waitFor()
        await page.keyboard.press('Escape')
        await page.locator('.oq-sidebar.is-open').waitFor({state:'detached'})
      }
      }
      await require('./assert-surface-colors.cjs')(page)
      assert.equal(await page.evaluate(()=>document.documentElement.scrollWidth),width)
      if(component==='Pos/ActiveShiftPerformance') await page.screenshot({path:path.resolve(__dirname,'../test-results/report-'+width+'.png')})
      await page.close()
      console.log('LAYOUT_PASS',component,width)
    }
  } finally {await browser.close()}
}
run().catch(error=>{console.error(error);process.exitCode=1})
