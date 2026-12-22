import axios from 'axios'
import { router } from '@inertiajs/vue3'
import { activity, activityLabel } from '../../../../packages/ui-theme/activity'

function track(url: string, method = 'GET') {
  const { origin, pathname } = new URL(url, location.href)
  if (origin !== location.origin) return
  // Registration tracks the full response body. Polling and typeahead already have inline feedback.
  if (/^\/register(?:\/resend|\/subdomain)?$|^\/platform\/mail\/report$|^\/pos\/business\/options\//.test(pathname)) return
  return activity.begin(activityLabel(pathname, method.toUpperCase()))
}

export function installActivity() {
  const original = window.fetch.bind(window)
  window.fetch = async (input, init) => {
    const finish = track(input instanceof Request ? input.url : String(input),
      init?.method ?? (input instanceof Request ? input.method : 'GET'))
    try { return await original(input, init) }
    finally { finish?.() }
  }

  const requests = new WeakMap<object, () => void>()
  function finish(key?: object) {
    if (!key) return
    requests.get(key)?.()
    requests.delete(key)
  }
  axios.interceptors.request.use(config => {
    const end = track(axios.getUri(config), config.method)
    if (end) requests.set(config, end)
    return config
  })
  axios.interceptors.response.use(response => {
    finish(response.config)
    return response
  }, error => {
    finish(error?.config)
    return Promise.reject(error)
  })
  router.on('start', ({ detail: { visit } }) => {
    if (!visit.prefetch && !visit.async) requests.set(visit, activity.begin(['Buka halaman…', 'Opening page…']))
  })
  router.on('finish', ({ detail }) => finish(detail.visit))
}
