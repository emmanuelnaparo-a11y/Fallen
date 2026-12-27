// Fallen online no Cloudflare Workers (plano gratis) com banco D1.
// O token da conta Minecraft NUNCA chega aqui. O jogo avisa a Mojang ("join") e o servidor
// so pergunta a Mojang se aquele nome fez isso ("hasJoined"). Depois entrega uma chave propria.
const TTL=720000; // 12 min sem sinal = offline
const J=(o,s=200)=>new Response(JSON.stringify(o),{status:s,headers:{'content-type':'application/json'}});
const hex=/^[0-9a-f]{32}$/;
async function sign(txt,secret){
 const k=await crypto.subtle.importKey('raw',new TextEncoder().encode(secret),{name:'HMAC',hash:'SHA-256'},false,['sign']);
 return [...new Uint8Array(await crypto.subtle.sign('HMAC',k,new TextEncoder().encode(txt)))].map(x=>x.toString(16).padStart(2,'0')).join('');
}
async function dono(k,secret){
 const [id,exp,s]=String(k||'').split('.');
 return hex.test(id||'')&&+exp>Date.now()&&s===await sign(id+'.'+exp,secret)?id:null;
}
let cache={n:0,at:0};
async function contar(env,now){
 if(now-cache.at<120000)return cache.n;
 const r=await env.DB.prepare('SELECT COUNT(*) n FROM u WHERE t>?').bind(now-TTL).first();
 cache={n:r.n,at:now};
 if(Math.random()<.05)await env.DB.prepare('DELETE FROM u WHERE t<?').bind(now-86400000).run();
 return cache.n;
}
// uma sala por servidor de Minecraft: repassa na hora o emote de cada um (WebSocket que hiberna)
export class Sala{
 constructor(ctx){this.ctx=ctx}
 fetch(req){
  const id=req.headers.get('x-id'),par=new WebSocketPair(),[cliente,ws]=Object.values(par);
  // a mesma conta so fica com uma conexao
  for(const velho of this.ctx.getWebSockets(id))try{velho.close(4000,'outra conexao')}catch{}
  if(this.ctx.getWebSockets().length>=200)return J({e:'cheia'},503);
  this.ctx.acceptWebSocket(ws,[id]);ws.serializeAttachment({id,e:-1,t:0,u:0});
  for(const o of this.ctx.getWebSockets()){const a=o.deserializeAttachment();
   if(a.id!==id&&a.e>=0)ws.send(a.id+' '+a.e+' '+(Date.now()-a.t))}
  return new Response(null,{status:101,webSocket:cliente});
 }
 avisa(de,txt){for(const o of this.ctx.getWebSockets())if(o.deserializeAttachment().id!==de)try{o.send(txt)}catch{}}
 webSocketMessage(ws,msg){
  if(typeof msg!=='string'||!/^(-1|\d{1,2})$/.test(msg))return;
  const a=ws.deserializeAttachment(),now=Date.now();
  if(now-a.u<150&&msg!=='-1')return; // contra enxurrada
  a.e=+msg;a.t=a.u=now;ws.serializeAttachment(a);this.avisa(a.id,a.id+' '+a.e+' 0');
 }
 webSocketClose(ws){const a=ws.deserializeAttachment();
  if(!this.ctx.getWebSockets(a.id).some(o=>o!==ws&&o.readyState===1))this.avisa(a.id,a.id+' -1 0')}
 webSocketError(ws){this.webSocketClose(ws)}
}
export default{async fetch(req,env){
 const url=new URL(req.url),path=url.pathname;
 if(path==='/sala'){
  const s=url.searchParams.get('s')||'';
  if(!env.SECRET||req.headers.get('upgrade')!=='websocket'||!/^[0-9a-f]{64}$/.test(s))return J({e:'dados'},400);
  const id=await dono(req.headers.get('authorization'),env.SECRET);
  if(!id)return J({e:'chave'},401);
  const h=new Headers(req.headers);h.set('x-id',id);h.delete('authorization');
  return env.SALA.get(env.SALA.idFromName(s)).fetch(new Request(req,{headers:h}));
 }
 if(req.method!=='POST'||!env.SECRET)return J({e:'nao'},404);
 const b=await req.json().catch(()=>null);
 if(!b)return J({e:'dados'},400);
 const now=Date.now();
 if(path==='/auth'){
  // o prefixo "fallen" impede que um servidor de Minecraft reaproveite o login de um jogador aqui
  if(!/^\w{1,16}$/.test(b.name||'')||!/^fallen[0-9a-f]{32}$/.test(b.serverId||''))return J({e:'dados'},400);
  const r=await fetch('https://sessionserver.mojang.com/session/minecraft/hasJoined?username='+b.name+'&serverId='+b.serverId);
  if(r.status!==200)return J({e:'conta',mojang:r.status},401);
  const id=(await r.json()).id,exp=now+43200000;
  return J({k:id+'.'+exp+'.'+await sign(id+'.'+exp,env.SECRET)});
 }
 if(path!=='/ping')return J({e:'nao'},404);
 const id=await dono(b.k,env.SECRET);
 if(!id)return J({e:'chave'},401);
 const c=(Array.isArray(b.c)?b.c:[]).filter(x=>typeof x==='string'&&/^[a-z_]{1,16}$/.test(x)).slice(0,20).join(',');
 await env.DB.prepare('INSERT INTO u(id,c,t) VALUES(?,?,?) ON CONFLICT(id) DO UPDATE SET c=excluded.c,t=excluded.t').bind(id,c,now).run();
 const hasPc=typeof b.pc==='string'&&b.pc.length<=10000;
 const hasPf=typeof b.pf==='string'&&b.pf.length<=10000;
 if(hasPc||hasPf){
  const row=await env.DB.prepare('SELECT pc,pf FROM p WHERE id=?').bind(id).first().catch(()=>null);
  const pc=hasPc?b.pc:(row?.pc||'');
  const pf=hasPf?b.pf:(row?.pf||'');
  await env.DB.prepare('INSERT INTO p(id,pc,pf,t) VALUES(?,?,?,?) ON CONFLICT(id) DO UPDATE SET pc=excluded.pc,pf=excluded.pf,t=excluded.t').bind(id,pc,pf,now).run();
 }
 const ids=(Array.isArray(b.w)?b.w:[]).filter(x=>hex.test(x)).slice(0,90);
 const who={};const photo={};
 if(ids.length){const r=await env.DB.prepare('SELECT id,c FROM u WHERE t>? AND id IN ('+ids.map(()=>'?').join(',')+')').bind(now-TTL,...ids).all();
  for(const x of r.results)who[x.id]=x.c?x.c.split(','):[];  const pr=await env.DB.prepare('SELECT id,pc,pf FROM p WHERE id NOT IN (SELECT id FROM ban) AND id IN ('+ids.map(()=>'?').join(',')+')').bind(...ids).all();
  const pmap=new Map(pr.results.map(x=>[x.id,x]));
  for(const x of ids){const row=pmap.get(x);photo[x]={pc:row?.pc||'',pf:row?.pf||''};}
 }
 return J({online:await contar(env,now),who,photo});
}};
