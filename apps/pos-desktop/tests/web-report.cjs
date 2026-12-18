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
    // Synthetic render fixtures only. No network or production data.
    const translation = {title:'Demo',description:'Demo',blocks:[]}
    const site = {id:translation,en:translation}
    const pages = [
      ['Business/DesktopSettings',{version:1,settings:{show_logo:false,logo:null,footer:'',auto_lock_seconds:300,report_recipients:[],kitchens:[]},cashiers:[],closures:[]},'.desktop-settings'],
      ['Business/ServicePos',{initial:{business_type:'laundry',orders:[],resources:[],summary:{},currency:'IDR',scale:0,closing_history:[],pagination:{page:1},shift:null}},'.service-workspace'],
      ['Pos/ShiftClose',{delivery:{production_ready:false},workspace:{permissions:{},shift:null,reconciliation_available:false}},'.sc-page'],
      ['Platform/BusinessEntry',{},'.entry'],
      ['Website/Page',{document:site,navigation:site,preview:false},'.oneqay-site'],
      ['Website/Register',{navigation:site,domainRoot:'example.test'},'.oneqay-site'],
      ['Website/Editor',{page:{slug:'demo',version:1,document:site},pages:[],revisions:[]},'.site-editor'],
      ['Preview/Receipt',{profile:{},receipt:{lines:[],total_atomic:0,currency:'IDR',adjustment:{status:'COMPLETED'}},previewLabel:'Demo'},'.receipt-card'],
      ['Preview/Reconciliation',{profile:{},reconciliation:{},previewLabel:'Demo'},'.reconciliation-card'],
      ['System/UpdateDeployment',{ui:{mode:'READ_ONLY'},status:{release_check:{}},installation_preflight:{checks:{},evidence:{}},development_updater:{enabled:false},development_update_feedback:{}},'.update-page'],
      ['Business/MenuBook',{products:{data:[],page:1,total:0,has_more:false},categories:[],items:{},filters:{q:''},preferences:{currency:'IDR'},media:{items:[],used_bytes:0,quota_bytes:1000},publication:{title:'Menu',description:'Demo',published:false,version:1}},'.merch-page'],
      ['Business/MenuGuestOrders',{directory_only:true,settlement_enabled:false,membership_enabled:true},'.member-page'],
      ['Business/OwnerSecurity',{security:{required:false,version:1}},'.security-card'],
      ['Business/Workspace',{module:'customers',title:'Customers',records:{data:[],page:1,total:0},actions:[],modules:[],search:''},'.biz'],
      ['Pos/Cashier',{catalog:[],active_shift_id:'TEST'},'.cashier-shell'],
      ['Pos/InventoryReplenishment',{items:[],recent_replenishments:[]},'.page-shell'],
      ['Pos/CatalogInventorySetup',{items:[],endpoints:{}},'.setup-shell'],
      ['Pos/SaleCorrections',{sales:[],permissions:{can_void:false,can_cash_refund:false}},'.shell'],
      ['Pos/CashVarianceReconciliation',{permissions:{},cases:[],selected:null},'.shell'],
      ['Pos/OperationsHub',{capabilities:[],readiness:{},security:{},intelligence:{status:'restricted',counters:null,gross_totals:[],recent_sales:[]}},'.operations-shell'],
      ['Preview/Context',{profile:{},previewLabel:'Preview'},'.preview-shell'],
      ['Preview/Pos',{profile:{},previewLabel:'Preview',catalog:[],shift:null},'.preview-shell'],
      ['Website/PublicMenuBook',{title:'Demo',description:'Demo',items:[],preferences:{currency:'IDR'}},'.public-menu'],
      ['Platform/Control',{control:{},businesses:{rows:[],audit:[],total:0},mail:{total:0,counts:{},messages:[],events:[]},settings:{version:1,host:'',port:587,username:'',from:'',from_name:'',dkim_selector:'',enabled:false,per_minute:5},page:1,mail_page:1},'.platform'],
      ['Platform/Activate',{},'.activation'],
      ['Platform/MarketingPreferences',{},'.preferences'],
      ['Foundation',{headline:'oneQay'},'main'],
      ['Business/Settings',{preferences:{currency:'IDR',business_name:'Demo'},currencies:{IDR:['Rp',0]}},'.merch-page'],
      ['Business/Products',{products:{data:[],page:1,total:0,brands:[],categories:[],has_more:false},filters:{},preferences:{currency:'IDR'}},'.merch-page'],
      ['Business/Access',{identity_id:'demo',outlet_id:'outlet',templates:{},step_up_url:null},'.access-page'],
      ['Pos/SalesSummary',{counters:{completed_sales:0,voided_sales:0,cash_refunded_sales:0},gross_totals:[],recent_sales:[]},'.report-shell'],
      ['Pos/ProductSalesPerformance',{rows:[],truncated:false},'.page-shell'],
      ['Pos/SaleHistory',{recent_sales:[],selected_sale_id:null,selected_found:false,selected_receipt:null,history_base_url:'/pos/history'},'.history-shell'],
      ['Pos/ShiftStart',{active_shift:null,ready_for_cashier:false},'.shell'],
      ['Pos/ActiveShiftPerformance',{},'.oq-ledger table'],
      ['Pos/InventoryAccountability',{items:[],recent_movements:[]},'.oq-ledger'],
      ['Pos/ShiftHistoryPerformance',{closed_shifts:[],selected_shift:null},'.oq-ledger'],
      ['Business/Reports',{preferences:{currency:'IDR'},reports:[{key:'sales',title:'Sales'}]},'.merch-page'],
      ['Platform/Login',{},'.login'],
      ['Preview/SignIn',{profiles:[],previewLabel:'Preview',productionReady:false},'.preview-shell'],
      ['ErrorPage',{status:404,locale:'id',login:'/login',code:'404',correlation:'test'},'.friendly-error'],
    ]
    const pageRoot = path.join(root,'../../resources/js/pages')
    const files = require('node:fs').readdirSync(pageRoot,{recursive:true})
      .filter(name=>name.endsWith('.vue')).map(name=>name.replaceAll('\\','/').slice(0,-4))
    assert.deepEqual(pages.map(([name])=>name).sort(),files.sort())
    const context = await browser.newContext()
    for (const [component,extra,selector] of pages) for (const width of [1366, 360]) {
      const page = await context.newPage()
      await page.setViewportSize({width,height:820})
      page.setDefaultTimeout(8000)
      page.on('pageerror', e => { console.error(component,e.message); process.exitCode = 1 })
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
      try {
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
        } else if (component === 'Platform/Control' && width > 800) {
          const toggle = page.locator('.oq-nav-toggle')
          await toggle.click()
          assert.equal(await page.locator('.control-sidebar').isVisible(),false)
          await toggle.click()
          assert.equal(await page.locator('.control-sidebar').isVisible(),true)
        }
        await require('./assert-surface-colors.cjs')(page)
        assert.equal(await page.evaluate(()=>document.documentElement.scrollWidth),width)
        if(component==='Pos/ActiveShiftPerformance') await page.screenshot({path:path.resolve(__dirname,'../test-results/report-'+width+'.png')})
        console.log('LAYOUT_PASS',component,width)
      } catch (error) {
        console.error('LAYOUT_FAIL',component,width,error.message)
        process.exitCode = 1
      } finally { await page.close() }
    }
  } finally {await browser.close()}
}
run().catch(error=>{console.error(error);process.exitCode=1})
