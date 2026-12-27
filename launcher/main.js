const {app,BrowserWindow,ipcMain,shell,safeStorage,clipboard}=require('electron');
const fs=require('fs'),path=require('path');
const {Client:MC}=require('minecraft-launcher-core'),{Client:RPC}=require('@xhayper/discord-rpc');
const cfg=require('./config.json');
let win,session,rpc,prefs={rpc:true},running=false,proc=null,parar=false;
const dir=(...p)=>path.join(app.getPath('userData'),...p);
const save=(file,data)=>{fs.mkdirSync(path.dirname(file),{recursive:true});fs.writeFileSync(file,data)};
const send=(c,v)=>win&&!win.isDestroyed()&&win.webContents.send(c,v);
async function j(url,opt){const r=await fetch(url,opt),b=await r.json().catch(()=>({}));
 if(!r.ok){const e=new Error(b.error_description||b.errorMessage||b.error||`Erro ${r.status} em ${new URL(url).host}`);e.code=b.error;throw e}return b}
const post=(u,body,form)=>j(u,{method:'POST',headers:{'Content-Type':form?'application/x-www-form-urlencoded':'application/json',Accept:'application/json'},body:form?new URLSearchParams(body):JSON.stringify(body)});
const MS='https://login.microsoftonline.com/consumers/oauth2/v2.0/',client_id=cfg.azureClientId,scope='XboxLive.signin offline_access';
/* ---- jogadores online no Fallen (servidor no Cloudflare; endereço em config.json: onlineUrl) ---- */
const OURL=/^https:\/\//.test(cfg.onlineUrl||'')?cfg.onlineUrl.replace(/\/$/,''):'';let online=-1,tPing;
let chaveOnline='';
const jpost=(u,o)=>fetch(u,{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify(o)});
async function pingOnline(){if(!OURL||!session||running)return;
 try{if(!chaveOnline){const serverId='fallen'+require('crypto').randomBytes(16).toString('hex');
   // o token vai só para a Mojang; o nosso servidor recebe apenas o nome e o código
   await jpost('https://sessionserver.mojang.com/session/minecraft/join',{accessToken:session.access_token,selectedProfile:session.uuid,serverId});
   const a=await jpost(OURL+'/auth',{name:session.name,serverId});if(!a.ok)return;chaveOnline=(await a.json()).k}
  const r=await jpost(OURL+'/ping',{k:chaveOnline,c:[],w:[]});
  if(r.ok){online=(await r.json()).online;send('online',online)}else if(r.status==401)chaveOnline=''}catch{}}
ipcMain.handle('online',()=>online);
let ultimoLog='';
ipcMain.handle('discord',()=>shell.openExternal('https://discord.gg/gKCuTuwNNN'));
ipcMain.handle('copylog',()=>{clipboard.writeText(ultimoLog.replace(/eyJ[\w.-]+/g,'***')||'Sem log: abra o jogo primeiro.')});
/* ---- atualização do launcher: avisa, e só baixa quando a pessoa clica ---- */
let upd={s:'nada',v:'',p:0},updater=null;
const setUpd=x=>{upd={...upd,...x};send('upd',upd)};
ipcMain.handle('upd',()=>upd);
ipcMain.handle('atualizar',async()=>{if(!updater||!['nova','erro'].includes(upd.s))return;
 if(running)return send('status','Feche o jogo para atualizar');
 setUpd({s:'baixando',p:0});try{await updater.downloadUpdate()}catch{setUpd({s:'erro'})}});
const instalar_upd=()=>{if(running)return setTimeout(instalar_upd,5000);updater.quitAndInstall(true,true)};
app.whenReady().then(()=>{if(!app.isPackaged)return;
 updater=require('electron-updater').autoUpdater;updater.autoDownload=false;
 updater.on('update-available',i=>{if(!['baixando','instalando'].includes(upd.s))setUpd({s:'nova',v:i.version})});
 updater.on('download-progress',d=>setUpd({s:'baixando',p:Math.round(d.percent)}));
 updater.on('update-downloaded',()=>{setUpd({s:'instalando',p:100});setTimeout(instalar_upd,1500)});
 updater.on('error',()=>{if(upd.s=='baixando')setUpd({s:'erro'})});
 const ver=()=>{if(upd.s=='nada')updater.checkForUpdates().catch(()=>{})};ver();setInterval(ver,30*60e3)});
async function entrar(ms){
 if(ms.refresh_token&&safeStorage.isEncryptionAvailable())save(dir('auth.bin'),safeStorage.encryptString(ms.refresh_token));
 const x=await post('https://user.auth.xboxlive.com/user/authenticate',{Properties:{AuthMethod:'RPS',SiteName:'user.auth.xboxlive.com',RpsTicket:'d='+ms.access_token},RelyingParty:'http://auth.xboxlive.com',TokenType:'JWT'});
 const s=await post('https://xsts.auth.xboxlive.com/xsts/authorize',{Properties:{SandboxId:'RETAIL',UserTokens:[x.Token]},RelyingParty:'rp://api.minecraftservices.com/',TokenType:'JWT'});
 const m=await post('https://api.minecraftservices.com/authentication/login_with_xbox',{identityToken:`XBL3.0 x=${s.DisplayClaims.xui[0].uhs};${s.Token}`});
 const p=await j('https://api.minecraftservices.com/minecraft/profile',{headers:{Authorization:'Bearer '+m.access_token}});
 const sk=(p.skins||[]).find(x=>x.state=='ACTIVE')?.url;
 session={skin:sk,access_token:m.access_token,client_token:p.id,uuid:p.id,name:p.name,user_properties:'{}',meta:{type:'msa'}};chaveOnline='';setTimeout(pingOnline,800);clearInterval(tPing);tPing=setInterval(pingOnline,300000);return p.name}
ipcMain.handle('login',async()=>{
 const d=await post(MS+'devicecode',{client_id,scope},true);clipboard.writeText(d.user_code);shell.openExternal(d.verification_uri);send('code',d.user_code);
 let wait=d.interval||5;const end=Date.now()+d.expires_in*1000;
 while(Date.now()<end){await new Promise(r=>setTimeout(r,wait*1000));
  try{return await entrar(await post(MS+'token',{client_id,device_code:d.device_code,grant_type:'urn:ietf:params:oauth:grant-type:device_code'},true))}
  catch(e){if(e.code=='slow_down')wait+=5;else if(e.code!='authorization_pending')throw e}}
 throw new Error('O código expirou')});
ipcMain.handle('restore',async()=>{const t=safeStorage.decryptString(fs.readFileSync(dir('auth.bin')));
 return entrar(await post(MS+'token',{client_id,scope,refresh_token:t,grant_type:'refresh_token'},true))});
ipcMain.handle('skin',async()=>{const u=session?.skin?.replace(/^http:/,'https:');if(!u)return null;
 const r=await fetch(u);if(!r.ok)return null;return'data:image/png;base64,'+Buffer.from(await r.arrayBuffer()).toString('base64')});
/* apaga downloads cortados: a biblioteca não baixa de novo um arquivo que já existe */
function reparar(root){const Zip=require('adm-zip');let n=0;
 const andar=d=>{if(!fs.existsSync(d))return;for(const e of fs.readdirSync(d,{withFileTypes:true})){const f=path.join(d,e.name);
  if(e.isDirectory())andar(f);else try{if(f.endsWith('.jar')){if(!new Zip(f).getEntries().length)throw 0}else if(f.endsWith('.json'))JSON.parse(fs.readFileSync(f,'utf8'))}catch{fs.rmSync(f,{force:true});n++}}};
 for(const d of ['libraries','versions',path.join('assets','indexes')])andar(path.join(root,d));return n}
function relatorio(game,inicio,saida){const d=path.join(game,'crash-reports');let t='';
 if(fs.existsSync(d)){const f=fs.readdirSync(d).map(n=>path.join(d,n)).filter(f=>fs.statSync(f).mtimeMs>=inicio).sort().pop();if(f)t=fs.readFileSync(f,'utf8').split('\n').slice(0,60).join('\n')+'\n\n'}
 t+=saida.slice(-12000);if(session)t=t.split(session.access_token).join('[oculto]');return t||'O jogo não escreveu nenhuma mensagem.'}
const check=i=>{if(!i||!/^\w+$/.test(i.id)||!/^[\w.-]+$/.test(i.version))throw new Error('Instância ou versão inválida')};
function presence(details='No launcher',state='Fallen Client'){if(!rpc?.user)return;
 (prefs.rpc?rpc.user.setActivity({details,state,startTimestamp:new Date()}):rpc.user.clearActivity()).catch(()=>{})}
ipcMain.handle('prefs',(_,p)=>{prefs=p;if(app.isPackaged)app.setLoginItemSettings({openAtLogin:!!p.boot,path:process.env.PORTABLE_EXECUTABLE_FILE||process.execPath});presence()});
async function java(mc){
 if(process.platform!='win32')return cfg.javaPath;
 const [,a,b=0]=mc.split('.').map(Number),v=a>20||(a==20&&b>=5)?21:17,base=dir('java'+v);
 const find=()=>fs.existsSync(base)&&fs.readdirSync(base).map(f=>path.join(base,f,'bin','java.exe')).find(fs.existsSync);
 if(!find()){send('status','Baixando Java '+v+'…');const r=await fetch(`https://api.adoptium.net/v3/binary/latest/${v}/ga/windows/x64/jre/hotspot/normal/eclipse`);
  if(!r.ok)throw new Error('Não consegui baixar o Java');const zip=dir(`java${v}.zip`);save(zip,Buffer.from(await r.arrayBuffer()));fs.mkdirSync(base,{recursive:true});
  require('child_process').execFileSync('tar',['-xf',zip,'-C',base]);fs.rmSync(zip)}
 return find()}
async function embutir(i){
 const mods=dir('instances',i.id,'mods');
 const apis=fs.existsSync(mods)?fs.readdirSync(mods).filter(f=>/^fabric-api-.*\.jar(\.disabled)?$/i.test(f)):[];
 if(!(apis.length==1&&apis[0].endsWith('+'+i.version+'.jar'))){for(const f of apis)fs.rmSync(path.join(mods,f),{force:true});await instalar('fabric-api','mod',i,new Set())}
 const jar=path.join(app.isPackaged?process.resourcesPath:__dirname,'mods-fallen',`fallen-${i.version}.jar`),dest=dir('instances',i.id,'mods','fallen.jar');
 fs.mkdirSync(mods,{recursive:true});fs.rmSync(dest,{force:true});fs.rmSync(dest+'.disabled',{force:true});
 if(fs.existsSync(jar))fs.copyFileSync(jar,dest);else send('status','Sem ClickGUI: falta mods-fallen/fallen-'+i.version+'.jar')}
/* nunca reserva mais que metade da RAM do PC */
function memoria(ram){const total=require('os').totalmem()/2**20;return Math.floor(Math.max(1024,Math.min((Number(ram)||2)*1024,total/2)))}
/* mods de desempenho: instala uma vez por versão; desativar ou remover depois é respeitado */
async function desempenho(i){
 const marca=dir('instances',i.id,`desempenho-${i.version}.txt`),mods=dir('instances',i.id,'mods');if(fs.existsSync(marca))return;
 send('status','Instalando mods de desempenho…');
 for(const f of fs.existsSync(mods)?fs.readdirSync(mods):[])if(/^(sodium|lithium|ferritecore|entityculling|immediatelyfast)[-_]/i.test(f))fs.rmSync(path.join(mods,f),{force:true});
 let ok=true;const seen=new Set(['P7dR8mSH','fabric-api']);
 for(const id of['sodium','lithium','ferrite-core','entityculling','immediatelyfast'])try{await instalar(id,'mod',i,seen)}catch(e){if(!e.message.startsWith('Sem arquivo'))ok=false}
 if(ok)save(marca,'ok')}
const VIDEO=['renderDistance','simulationDistance','maxFps','enableVsync','guiScale','fullscreen','entityShadows','particles'];
function video(game,v={}){const f=path.join(game,'options.txt');let l=fs.existsSync(f)?fs.readFileSync(f,'utf8').split(/\r?\n/).filter(Boolean):[];
 for(const k of VIDEO)if(k in v&&/^(true|false|\d+)$/.test(String(v[k])))l=[...l.filter(s=>!s.startsWith(k+':')),k+':'+v[k]];
 if(l.length)fs.writeFileSync(f,l.join('\n')+'\n')}
ipcMain.handle('info',(_,i)=>{if(i)check(i);const os=require('os'),[,a,b=0]=(i?i.version:'1.21').split('.').map(Number),v=a>20||(a==20&&b>=5)?21:17;
 return{cpu:os.cpus()[0].model,cores:os.cpus().length,ram:Math.round(os.totalmem()/2**30),free:(os.freemem()/2**30).toFixed(1),os:os.type()+' '+os.release(),java:v,ready:fs.existsSync(dir('java'+v)),folder:i?dir('instances',i.id):dir('instances')}});
ipcMain.handle('folder',(_,i)=>{if(i)check(i);const p=i?dir('instances',i.id):dir('instances');fs.mkdirSync(p,{recursive:true});return shell.openPath(p)});
ipcMain.handle('play',async(_,i,ram,x={})=>{check(i);
 if(!session)throw new Error('Entre com a Microsoft primeiro');if(running)throw new Error('O jogo já está abrindo');running=true;parar=false;
 let vivo=true,aberto=false,limite;
 const fase=(n,pct=0,det='')=>send('fase',{id:i.id,n,pct,det}),abriu=()=>{if(vivo&&!aberto){aberto=true;clearTimeout(limite);fase(3,1)}},cancelado=()=>{if(parar)throw new Error('Cancelado')};
 fase(0,.1);
 try{const root=dir('minecraft'),game=dir('instances',i.id);fs.mkdirSync(game,{recursive:true});
  const opts={authorization:session,root,javaPath:await java(i.version),version:{number:i.version,type:'release'},memory:{max:memoria(ram)+'M',min:'512M'},customArgs:['-XX:+UnlockExperimentalVMOptions','-XX:+UseG1GC','-XX:G1NewSizePercent=20','-XX:G1ReservePercent=20','-XX:MaxGCPauseMillis=50','-XX:G1HeapRegionSize=8M','-XX:+DisableExplicitGC','-XX:+PerfDisableSharedMem',...(OURL?['-Dfallen.online='+OURL,'-Dfallen.uuid='+session.uuid]:[])],overrides:{gameDirectory:game}};
  if(/^\d+x\d+$/.test(x.res)){const[width,height]=x.res.split('x').map(Number);opts.window={width,height}}
  video(game,x.video);
  cancelado();fase(1,0,'Conferindo arquivos');reparar(root);
  if(typeof x.server=='string'&&/^[\w.-]+(:\d+)?$/.test(x.server)){const[,a]=i.version.split('.').map(Number);opts.quickPlay={type:a>=20?'multiplayer':'legacy',identifier:x.server}}
  if(i.loader=='Fallen'){const base='https://meta.fabricmc.net/v2/versions/loader/'+i.version,l=(await j(base))[0];
   if(!l)throw new Error('O Fabric não suporta essa versão');
   const p=await j(`${base}/${l.loader.version}/profile/json`);save(path.join(root,'versions',p.id,p.id+'.json'),JSON.stringify(p));opts.version.custom=p.id;if(x.safe)fs.rmSync(path.join(game,'mods','fallen.jar'),{force:true});else{await embutir(i);await desempenho(i)}}
  const mc=new MC();let log='',saida='';const inicio=Date.now();mc.on('debug',t=>log=String(t));
  mc.on('data',t=>{ultimoLog=(ultimoLog+t).slice(-20000);saida=(saida+t).slice(-40000);if(/Sound engine started|textures\/atlas\/blocks/.test(saida))abriu()});
  mc.on('progress',p=>fase(1,p.total?p.task/p.total:0,`${p.type}: ${p.task}/${p.total}`));mc.on('arguments',()=>fase(2,.3));
  mc.on('close',c=>{vivo=false;clearTimeout(limite);running=false;proc=null;fase(null);win.show();presence();send('status',c&&!parar?'O jogo fechou com erro '+c:'Jogo fechado');
   if(!parar&&(c||Date.now()-inicio<60000)){const texto=relatorio(game,inicio,saida);save(dir('ultimo-erro.txt'),texto);send('crash',{code:c,texto,podeSemGui:i.loader=='Fallen'&&!x.safe})}});
  cancelado();proc=await mc.launch(opts);
  try{const os=require('os');os.setPriority(proc.pid,os.constants.priority.PRIORITY_ABOVE_NORMAL)}catch{}
  if(!proc)throw new Error('O jogo não abriu. Confira o Java. '+log);
  if(parar)proc.kill();else if(vivo&&!aberto){fase(2,.6);limite=setTimeout(abriu,60000)}
  presence('Jogando Minecraft '+i.version,i.name);if(prefs.hide)win.hide()}
 catch(e){vivo=false;clearTimeout(limite);running=false;proc=null;fase(null);if(!parar)throw e}});
ipcMain.handle('stop',()=>{parar=true;proc?.kill()});
/* ---- servidores: ícone pelo ping do próprio servidor, banner pelo Modrinth ou pelo site ---- */
const net=require('net'),dns=require('dns').promises;
const varint=n=>{const b=[];do{let x=n&127;n>>>=7;if(n)x|=128;b.push(x)}while(n);return Buffer.from(b)};
function lerVar(b,o){let n=0,s=0,x;do{if(o>=b.length||s>28)return null;x=b[o++];n|=(x&127)<<s;s+=7}while(x&128);return[n,o]}
async function ping(end){let[host,port]=end.split(':');
 if(!port)try{const[r]=await dns.resolveSrv('_minecraft._tcp.'+host);host=r.name;port=r.port}catch{}
 port=Number(port)||25565;
 return new Promise((ok,no)=>{let buf=Buffer.alloc(0);const s=net.connect(port,host),h=Buffer.from(host),p=Buffer.alloc(2);p.writeUInt16BE(port);
  const t=setTimeout(()=>fim(Error('tempo esgotado')),5000),fim=(e,v)=>{clearTimeout(t);s.destroy();e?no(e):ok(v)};
  s.on('error',fim);s.on('close',()=>fim(Error('conexão fechada')));
  s.on('connect',()=>{const d=Buffer.concat([varint(0),varint(767),varint(h.length),h,p,varint(1)]);s.write(Buffer.concat([varint(d.length),d,Buffer.from([1,0])]))});
  s.on('data',c=>{buf=Buffer.concat([buf,c]);if(buf.length>1<<20)return fim(Error('resposta grande demais'));
   const a=lerVar(buf,0);if(!a||buf.length<a[1]+a[0])return;const id=lerVar(buf,a[1]),n=id&&lerVar(buf,id[1]);
   try{fim(null,JSON.parse(buf.subarray(n[1],n[1]+n[0]).toString()))}catch(e){fim(e)}})})}
const baixar=(u,ms=8000)=>fetch(u,{signal:AbortSignal.timeout(ms),headers:{'User-Agent':'FallenClient/1.0'}});
async function imagem(u){const r=await baixar(u),t=r.headers.get('content-type')||'';if(!r.ok||!t.startsWith('image/'))return null;
 const b=Buffer.from(await r.arrayBuffer());return b.length<6e6?`data:${t};base64,${b.toString('base64')}`:null}
const chave=x=>String(x).toLowerCase().replace(/[^a-z0-9]/g,'');
async function acharBanner(nome,ip){
 try{const r=await(await baixar(`https://api.modrinth.com/v3/search?limit=5&query=${encodeURIComponent(nome)}&facets=${encodeURIComponent('[["project_types:minecraft_java_server"]]')}`)).json();
  const h=r.hits.find(h=>chave(h.name||h.title)==chave(nome)),u=h&&(h.featured_gallery||h.gallery?.[0]),i=u&&await imagem(u);if(i)return i}catch{}
 try{const site='https://'+ip.split(':')[0].split('.').slice(-2).join('.'),html=await(await baixar(site)).text();
  const tag=html.match(/<meta[^>]+(?:og:image|twitter:image)["'][^>]*>/i)?.[0],u=tag?.match(/content=["']([^"']+)/i)?.[1];
  if(u)return await imagem(new URL(u.replace(/&amp;/g,'&'),site).href)}catch{}
 return null}
ipcMain.handle('server',async(_,nome,ip)=>{if(!/^[\w.-]+(:\d+)?$/.test(ip))return{};
 const f=dir('servers',chave(ip)+'.json');let c={};try{c=JSON.parse(fs.readFileSync(f))}catch{}
 if(!c.icon)try{const i=(await ping(ip)).favicon;if(/^data:image\/png;base64,[\w+/=\s]+$/.test(i))c.icon=i.replace(/\s/g,'')}catch{}
 if(!c.banner)c.banner=await acharBanner(nome,ip);
 save(f,JSON.stringify(c));return c});
const PASTA={mod:'mods',shader:'shaderpacks',resourcepack:'resourcepacks'};
async function instalar(id,type,i,seen){if(seen.has(id))return;seen.add(id);
 let u=`https://api.modrinth.com/v2/project/${encodeURIComponent(id)}/version?game_versions=${encodeURIComponent(JSON.stringify([i.version]))}`;
 if(type=='mod')u+='&loaders=%5B%22fabric%22%5D';
 const v=(await j(u))[0];if(!v)throw new Error('Sem arquivo para '+i.version);
 const f=v.files.find(x=>x.primary)||v.files[0],r=await fetch(f.url);if(!r.ok)throw new Error('Falha no download');
 const destino=dir('instances',i.id,PASTA[type],path.basename(f.filename));save(destino,Buffer.from(await r.arrayBuffer()));fs.rmSync(destino+'.disabled',{force:true});
 if(type=='mod')for(const d of v.dependencies)if(d.dependency_type=='required'&&d.project_id)await instalar(d.project_id,type,i,seen)}
ipcMain.handle('install',async(_,id,type,i)=>{check(i);if(!PASTA[type])throw new Error('Tipo inválido');
 if(type!='resourcepack'&&i.loader!='Fallen')throw new Error('Use uma instância Fallen para mods e shaders');
 const seen=new Set();await instalar(id,type,i,seen);if(type=='shader')await instalar('iris','mod',i,seen)});
/* ---- mods da instância ---- */
const fixo=f=>/^(fallen|fabric-api-.*)\.jar$/i.test(f);
function arquivoMod(i,f){check(i);if(typeof f!='string'||f!=path.basename(f)||!/\.jar(\.disabled)?$/i.test(f))throw new Error('Arquivo inválido');
 if(fixo(f.replace(/\.disabled$/,'')))throw new Error('Esse mod é necessário para o ClickGUI');return dir('instances',i.id,'mods',f)}
ipcMain.handle('mods',(_,i)=>{check(i);const d=dir('instances',i.id,'mods'),Zip=require('adm-zip');if(!fs.existsSync(d))return[];
 return fs.readdirSync(d).filter(f=>/\.jar(\.disabled)?$/i.test(f)).map(f=>{const m={file:f,name:f.replace(/\.jar(\.disabled)?$/i,''),version:'',desc:'',icon:'',on:!/\.disabled$/i.test(f),fixed:fixo(f)};
  try{const z=new Zip(path.join(d,f)),x=JSON.parse(z.readAsText('fabric.mod.json').replace(/[\x00-\x1f]/g,' '));
   m.name=String(x.name||x.id||m.name);m.version=String(x.version||'');m.desc=String(x.description||'');
   const ic=typeof x.icon=='string'?x.icon:x.icon&&Object.values(x.icon).pop(),b=ic&&z.readFile(ic);if(b&&b.length<3e5)m.icon='data:image/png;base64,'+b.toString('base64')}catch{}
  return m}).sort((a,b)=>a.name.localeCompare(b.name))});
const semTrava=fn=>{try{fn()}catch(e){if(['EBUSY','EPERM','EACCES'].includes(e.code))throw new Error('Feche o jogo antes de mexer nos mods');throw e}};
ipcMain.handle('modToggle',(_,i,f)=>{const p=arquivoMod(i,f),novo=/\.disabled$/i.test(p)?p.replace(/\.disabled$/i,''):p+'.disabled';semTrava(()=>fs.renameSync(p,novo))});
ipcMain.handle('modRemove',(_,i,f)=>{const p=arquivoMod(i,f);semTrava(()=>fs.rmSync(p))});
ipcMain.handle('prepare',async(_,i)=>{check(i);if(i.loader=='Fallen')await embutir(i)});
app.whenReady().then(()=>{
 win=new BrowserWindow({icon:path.join(__dirname,'src','icon.png'),width:1280,height:760,minWidth:900,minHeight:600,backgroundColor:'#000000',autoHideMenuBar:true,titleBarStyle:'hidden',titleBarOverlay:{color:'#000000',symbolColor:'#e9edf6',height:63},webPreferences:{preload:path.join(__dirname,'preload.js')}});
 win.loadFile('src/index.html');
 win.webContents.on('before-input-event',(e,k)=>{if(k.type=='keyDown'&&k.key=='F11'){e.preventDefault();win.setFullScreen(!win.isFullScreen())}});
 rpc=new RPC({clientId:cfg.discordClientId});rpc.on('ready',()=>presence());rpc.login().catch(()=>{})});
app.on('window-all-closed',()=>app.quit());
