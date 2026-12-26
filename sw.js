const C='poteto-v14';
const APP=['./','index.html','manifest.webmanifest','icon-192.png'];
self.addEventListener('install',e=>{self.skipWaiting();e.waitUntil(caches.open(C).then(c=>c.addAll(APP.map(u=>new Request(u,{cache:'reload'})))))});
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==C).map(x=>caches.delete(x)))).then(()=>self.clients.claim())));
// Mở bản đã lưu ngay (kể cả khi mất mạng hay máy chủ báo lỗi), rồi tải bản mới ở phía sau.
self.addEventListener('fetch',e=>{const u=new URL(e.request.url);
  if(e.request.method!=='GET'||u.origin!==self.location.origin||u.searchParams.has('check'))return;
  const c=caches.open(C), hit=c.then(x=>x.match(u.pathname));
  const net=c.then(async x=>{const r=await fetch(e.request,{cache:'no-cache'});if(r.ok)await x.put(u.pathname,r.clone());return r});
  e.waitUntil(net.catch(()=>{}));
  e.respondWith(hit.then(h=>h||net));
});
