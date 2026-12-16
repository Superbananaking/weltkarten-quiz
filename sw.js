// Offline-Cache für das Weltkarten-Quiz. Bei Änderungen VERSION erhöhen.
const VERSION='weltquiz-v1';
const FILES=["./","index.html","world.json","flags.json","manifest.webmanifest","icon-32.png","icon-192.png","icon-512.png","apple-touch-icon.png","fonts/overpass-latin-400-normal.woff2","fonts/overpass-latin-ext-400-normal.woff2","fonts/overpass-latin-600-normal.woff2","fonts/overpass-latin-ext-600-normal.woff2","fonts/overpass-latin-800-normal.woff2","fonts/overpass-latin-ext-800-normal.woff2"];
self.addEventListener('install',e=>{e.waitUntil(caches.open(VERSION).then(c=>c.addAll(FILES)).then(()=>self.skipWaiting()))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==VERSION).map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{
  if(e.request.method!=='GET')return;
  const u=new URL(e.request.url);if(u.origin!==location.origin)return;
  e.respondWith(caches.open(VERSION).then(async c=>{
    const hit=await c.match(e.request,{ignoreSearch:true});
    const net=fetch(e.request).then(r=>{if(r.ok)c.put(e.request,r.clone());return r}).catch(()=>hit);
    if(hit){e.waitUntil(net);return hit}
    return net;
  }));
});
