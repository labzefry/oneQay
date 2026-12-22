// Lab | zefry. Run the real registration handlers with a synthetic network and clock.
import test from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync, writeFileSync, unlinkSync } from 'node:fs'
import ts from 'typescript'

const load = path => readFileSync(new URL(path, import.meta.url), 'utf8')
const page = load('../resources/js/pages/Website/Register.vue').split('</script>')[0]
const handlers = page.slice(page.indexOf('const form='))
const source = load('../../../packages/ui-theme/activity.ts') + `
import { ref, watch, nextTick } from 'vue'
const props = {}, locale = {value:'id'}, tr = text => text
const security = ref(null), resendSecurity = ref(null), onBeforeUnmount = () => {}
` + handlers + `
export { busy, submit, resend, resendDone, error, done, domainState, form, resendEmail, security }
`
const tmp = new URL('./.activity-' + process.pid + '.mjs', import.meta.url)
writeFileSync(tmp, ts.transpileModule(source, { compilerOptions: {
  module: ts.ModuleKind.ESNext, target: ts.ScriptTarget.ES2022
}}).outputText)
let ui
try { ui = await import(tmp.href) } finally { unlinkSync(tmp) }

test('concurrent tasks, delay, dismissal, slow connection and reduced data exposure', t => {
  t.mock.timers.enable({apis:['setTimeout']})
  const a = ui.createActivity()
  const first = a.begin(['A','A'])
  t.mock.timers.tick(279)
  assert.equal(a.current.value, undefined)
  t.mock.timers.tick(1)
  const second = a.begin(['B','B'], 0)
  assert.equal(a.current.value.label[0], 'B')
  second()
  assert.equal(a.current.value.label[0], 'A')
  t.mock.timers.tick(6500)
  assert.ok(a.current.value.slow)
  a.dismiss()
  first()
  assert.equal(a.current.value, undefined)
  const quick = a.begin(['C','C'])
  quick()
  t.mock.timers.tick(9999)
  assert.equal(a.current.value, undefined)
  assert.ok(!ui.activityLabel('/orders/secret', 'POST').join('').includes('secret'))
})

test('manual registration handles duplicate, timeout, rejection, success and resend', async t => {
  t.mock.timers.enable({apis:['setTimeout']})
  globalThis.document = {querySelector: () => null}
  ui.domainState.value = 'available'
  ui.form.value.email = 'fixture@example.test'
  let writes = 0
  globalThis.fetch = (_, {signal}) => new Promise((_,reject) => {
    writes++
    signal.addEventListener('abort', () => reject(new Error('timeout')))
  })
  const pending = ui.submit()
  await ui.submit()
  assert.equal(writes, 1)
  assert.equal(ui.activity.current.value.state,'waiting')
  t.mock.timers.tick(25000)
  await pending
  assert.equal(ui.busy.value,false)
  assert.equal(ui.done.value,false)
  assert.equal(ui.activity.current.value.state,'error')
  assert.match(ui.error.value,/konfirmasi/)
  globalThis.fetch = async () => ({ ok:false, status:409, json:async () => ({error:{code:'EMAIL_ALREADY_REGISTERED'}}) })
  await ui.submit()
  assert.equal(ui.resendEmail.value,ui.form.value.email)
  assert.match(ui.activity.current.value.label[0],/terdaftar/)
  globalThis.fetch = async () => ({ ok:true, status:200, json:async () => ({status:'received'}) })
  await ui.resend()
  assert.equal(ui.resendDone.value,true)
  await ui.submit()
  assert.equal(ui.done.value,true)
  assert.equal(ui.busy.value,false)
  assert.equal(ui.activity.current.value.state,'success')
  t.mock.timers.tick(7500)
  assert.equal(ui.activity.current.value,undefined)
})
