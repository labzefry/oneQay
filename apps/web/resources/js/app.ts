import '../css/app.css'
import '../css/website.css'
import './platform-invitation'
import { installSessionExpiryNavigation } from './session-expiry'

import { createInertiaApp } from '@inertiajs/vue3'
import { createApp, h, type DefineComponent } from 'vue'
import MerchantShell from './layouts/MerchantShell.vue'
import LocalizedShell from './layouts/LocalizedShell.vue'
import { initializeLocale } from './i18n'

initializeLocale()
installSessionExpiryNavigation()

createInertiaApp({
  layout: (name) => (name.startsWith('Website/') || name === 'Platform/Control') ? undefined : (name.startsWith('Pos/') || name.startsWith('Business/')) ? MerchantShell : LocalizedShell,
  resolve: (name) => {
    const pages = import.meta.glob<{ default: DefineComponent }>('./pages/**/*.vue', { eager: true })
    const page = pages[`./pages/${name}.vue`]

    if (!page) {
      throw new Error(`Unknown Inertia page: ${name}`)
    }

    return page
  },
  setup({ el, App, props, plugin }) {
    createApp({ render: () => h(App, props) }).use(plugin).mount(el)
  },
})

import '../../../../packages/ui-theme/workspace.css'
