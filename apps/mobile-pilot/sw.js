const cacheName='oneqay-training-v1'
const urls=['./','./index.html','./style.css','./pilot.js','./manifest.webmanifest','./icon.svg'].map(path=>new URL(path,self.registration.scope).href)
self.addEventListener('install',event=>event.waitUntil(caches.open(cacheName).then(cache=>cache.addAll(urls))))
self.addEventListener('activate',event=>event.waitUntil(self.clients.claim()))
self.addEventListener('fetch',event=>{
  if(event.request.method==='GET'&&urls.includes(event.request.url)){
    event.respondWith(caches.open(cacheName).then(cache=>cache.match(event.request)).then(hit=>hit||fetch(event.request)))
  }
})
