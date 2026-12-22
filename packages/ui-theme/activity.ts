// Lab | zefry. One indicator per foreground task, including concurrent operations.
import { computed, shallowRef } from 'vue'

type Label = readonly [string, string]
type Notice = { id: number; label: Label; state: 'waiting' | 'success' | 'error'; slow?: boolean }

export function createActivity() {
  const tasks = shallowRef<Notice[]>([])
  const result = shallowRef<Notice>()
  let sequence = 0
  let expiry: ReturnType<typeof setTimeout> | undefined
  const current = computed(() => result.value ?? tasks.value[tasks.value.length - 1])
  function dismiss() {
    const id = current.value?.id
    if (result.value) result.value = undefined
    else tasks.value = tasks.value.filter(item => item.id !== id)
  }
  function notify(state: 'success' | 'error', label: Label) {
    clearTimeout(expiry)
    result.value = { id: ++sequence, label, state }
    expiry = setTimeout(() => { result.value = undefined }, 7500)
  }
  function begin(label: Label, delay = 280) {
    const id = ++sequence
    if (!delay) result.value = undefined
    const show = () => {
      tasks.value = [...tasks.value, { id, label, state: 'waiting' }]
    }
    const timer = delay ? setTimeout(show, delay) : undefined
    if (!delay) show()
    const slow = setTimeout(() => {
      tasks.value = tasks.value.map(item => item.id === id ? { ...item, slow: true } : item)
    }, 6500)
    return () => {
      clearTimeout(timer)
      clearTimeout(slow)
      tasks.value = tasks.value.filter(item => item.id !== id)
    }
  }
  return { current, begin, notify, dismiss }
}
export const activity = createActivity()

// No query strings, form fields or account details in labels.
export function activityLabel(path: string, method = 'GET'): Label {
  if (/resend/.test(path)) return ['Kirim ulang tautan…', 'Resending link…']
  if (path === '/register') return ['Lagi daftarin bisnis…', 'Registering your business…']
  if (/activate-business/.test(path)) return ['Lagi aktifkan akun…', 'Activating your account…']
  if (/mfa|totp|security/.test(path)) return ['Lagi cek keamanan…', 'Checking security…']
  if (/mail|campaign/.test(path)) return ['Lagi proses email…', 'Processing email…']
  if (/business-access\/google/.test(path)) return ['Buka Google dulu…', 'Opening Google…']
  if (/business-access\/apple/.test(path)) return ['Buka Apple dulu…', 'Opening Apple…']
  if (/logout/.test(path)) return ['Sebentar, lagi keluar…', 'Signing out…']
  if (/login|unlock_pos|business-entry|reauthenticate/.test(path)) return ['Lagi cek akun…', 'Checking your account…']
  if (/print_receipt/.test(path)) return ['Lagi cetak struk…', 'Printing receipt…']
  if (/print_kitchen/.test(path)) return ['Kirim ke dapur…', 'Sending to kitchen…']
  if (/test_printer|^printers$/.test(path)) return ['Lagi cek printer…', 'Checking printers…']
  if (/install_update/.test(path)) return ['Pasang pembaruan…', 'Installing update…']
  if (/sync/.test(path)) return ['Lagi sinkronkan data…', 'Syncing data…']
  if (/import|media|upload/.test(path)) return ['Lagi proses berkas…', 'Processing file…']
  if (/report|sales-trend/.test(path)) return ['Siapkan laporan…', 'Preparing report…']
  if (method === 'GET' || method === 'HEAD') return ['Lagi ambil data…', 'Loading data…']
  if (/order/.test(path)) return ['Lagi proses pesanan…', 'Processing order…']
  if (/sale|checkout|payment/.test(path)) return ['Lagi proses pembayaran…', 'Processing payment…']
  if (/shift/.test(path)) return ['Lagi simpan sif…', 'Saving shift…']
  if (method === 'DELETE') return ['Lagi hapus data…', 'Deleting data…']
  if (/product|inventory|stock|catalog/.test(path)) return ['Lagi simpan stok…', 'Saving inventory…']
  if (/save_|settings|branding|preferences/.test(path)) return ['Simpan pengaturan…', 'Saving settings…']
  return ['Lagi proses data…', 'Processing data…']
}
