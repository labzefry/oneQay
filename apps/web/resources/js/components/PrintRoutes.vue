<script setup lang="ts">
import { onBeforeUnmount, ref, shallowReactive } from 'vue'
import WorkspaceIcon from './WorkspaceIcon.vue'
import type { Kitchen, PaidOrder } from '../paid-order'
import { documents, encodeTickets } from '../paid-order'

type Port = {
  open(options:{baudRate:number}):Promise<void>
  writable: WritableStream<Uint8Array>
  close():Promise<void>
}
const props = defineProps<{ kitchens: Kitchen[]; language: string }>()
const serial = (navigator as Navigator & { serial?: {requestPort():Promise<Port>} }).serial
const ports = shallowReactive(new Map<string,Port>())
const widths = ref<Record<string,number>>({})
const cutters = ref<Record<string,boolean>>({})
const status = ref('')
const busy = ref(false)
const issued = new Set<string>()
const tr = (id:string,en:string) => props.language==='id'?id:en
let frame: HTMLIFrameElement | undefined
onBeforeUnmount(()=>frame?.remove())

async function connect(key:string) {
  if (ports.has(key)) { ports.delete(key); delete cutters.value[key]; return }
  try {
    const port = await serial!.requestPort()
    if ([...ports.values()].includes(port)) {
      status.value=tr('Port sudah digunakan.','Port already assigned.')
      return
    }
    ports.set(key,port)
    status.value=''
  } catch { status.value=tr('Printer belum dipilih.','No printer selected.') }
}

function browserPrint(pages: {lines:string[];mm:number}[]) {
  frame?.remove()
  frame=document.createElement('iframe')
  frame.title='oneQay POS'
  frame.style.cssText='position:fixed;width:1px;height:1px;bottom:0;right:0;border:0;pointer-events:none'
  document.body.appendChild(frame)
  const win=frame.contentWindow
  if (!win) throw Error('PRINT_WINDOW')
  const doc=win.document
  const style=doc.createElement('style')
  style.textContent='@page{margin:3mm}body{margin:0}pre{white-space:pre-wrap;overflow-wrap:anywhere;font:11px/1.5 monospace}pre+pre{break-before:page}'
  doc.head.appendChild(style)
  for(const page of pages) {
    const block=doc.createElement('pre')
    block.style.width=(page.mm-8)+'mm'
    block.textContent=page.lines.join('\n')
    doc.body.appendChild(block)
  }
  win.print()
}

let printing=Promise.resolve()
let pending=0
function issue(order:PaidOrder, copy=false) {
  if(!copy && issued.has(order.id)) return
  issued.add(order.id)
  // A manual copy never reissues a kitchen preparation ticket.
  const jobs=documents(order,copy?[]:props.kitchens,copy)
  const destinations=new Map(ports)
  const sizes={...widths.value}
  const cuts={...cutters.value}
  pending++
  busy.value=true
  printing=printing.then(()=>dispatch(jobs,destinations,cuts,sizes))
  return printing
}
async function dispatch(jobs:ReturnType<typeof documents>,destinations:Map<string,Port>,cuts:Record<string,boolean>,sizes:Record<string,number>) {
  const failures:string[]=[]
  try {
    const fallback:{lines:string[];mm:number}[]=[]
    for(const job of jobs) {
      const mm=sizes[job.key]??58
      const port=destinations.get(job.key)
      if(!port) { fallback.push(...job.pages.map(lines=>({lines,mm}))); continue }
      try {
        await port.open({baudRate:9600})
        try {
          const writer=port.writable.getWriter()
          try { await writer.write(encodeTickets(job.pages,!!cuts[job.key],mm)) }
          finally { writer.releaseLock() }
        } finally { await port.close() }
      } catch { failures.push(job.name) }
    }
    if(fallback.length) browserPrint(fallback)
    status.value=failures.length
      ? tr('Periksa hasil cetak sebelum menyalin. ','Check output before copying. ')+failures.join(', ')
      : fallback.length ? tr('Konfirmasi cetak di dialog perangkat.','Confirm printing in the device dialog.')
                        : tr('Perintah dikirim. Periksa hasil cetak.','Sent. Check printed output.')
  } catch { status.value=tr('Periksa printer sebelum mencetak salinan.','Check the printer before printing a copy.') }
  finally { busy.value=--pending>0 }
}
defineExpose({issue, hasRegister:()=>ports.has('')})
</script>

<template>
  <details class="print-routes">
    <summary><WorkspaceIcon name="printer" :size="18"/>{{ tr('Cetak otomatis','Automatic printing') }}
      <span>{{ ports.size ? ports.size+' ESC/POS' : tr('Sistem','System') }}</span>
    </summary>
    <p>{{tr('Struk dan checklist setelah pembayaran. Tujuan tanpa port memakai dialog cetak perangkat.','Receipt and checklist after payment. Unpaired destinations use the device print dialog.')}}</p>
    <p>{{tr('USB, Bluetooth atau LAN melalui driver sistem. Pilih ukuran yang sama di dialog cetak.','USB, Bluetooth or LAN via system driver. Match paper size in the print dialog.')}}</p>
    <template v-if="serial">
      <p>ESC/POS · 9600 baud · {{tr('sesi ini','this session')}}</p>
    </template>
      <div v-for="target in [{id:'',name:tr('Kasir','Register')},...kitchens]" :key="target.id">
        <strong>{{target.name}}</strong>
        <select :aria-label="target.name+' '+tr('Lebar kertas','Paper width')" :value="widths[target.id]??58" @change="widths[target.id]=Number(($event.target as HTMLSelectElement).value)">
          <option value="58">58 mm</option><option value="80">80 mm</option>
        </select>
        <button v-if="serial" type="button" class="secondary" :disabled="busy" @click="connect(target.id)">
          {{ports.has(target.id)?tr('Lepaskan','Disconnect'):tr('Hubungkan','Connect')}}
        </button>
        <label v-if="ports.has(target.id)"><input type="checkbox" v-model="cutters[target.id]"/> {{ tr('Potong otomatis','Auto cut') }}</label>
      </div>
  </details>
  <p v-if="status" role="status" class="printer-status">{{status}}</p>
</template>

<style scoped>
.print-routes{border:1px solid #E9EBFF;border-radius:12px;padding:10px 12px;margin:10px 0;font-size:14px}
.print-routes summary,.print-routes div{display:flex;align-items:center;gap:8px;flex-wrap:wrap}
.print-routes summary{font-weight:650;cursor:pointer;min-height:28px}
.print-routes summary span{margin-left:auto;border-radius:18px;background:#1B1B39;padding:4px 10px;color:#FFFFFF}
.print-routes div{padding:8px 0;border-top:1px solid #E9EBFF}
.print-routes select{background:#FFFFFF;color:#1B1B39;min-height:44px;border:1px solid #1B1B39;border-radius:9px;padding:0 4px}
.print-routes button{border:1px solid #1B1B39;background:#1B1B39;color:#FFFFFF;padding:0 10px;font-weight:650;margin-left:auto;min-height:44px;cursor:pointer;border-radius:9px}
.print-routes button:hover{background:#3965FA}
.print-routes button:focus-visible{outline:2px solid #3965FA;outline-offset:2px}
.print-routes label{display:flex;align-items:center;gap:6px}
.print-routes label input{width:18px;height:18px}
.printer-status{font-size:14px;border-left:3px solid #3965FA;padding:8px}
@media print{.print-routes,.printer-status{display:none}}
</style>
