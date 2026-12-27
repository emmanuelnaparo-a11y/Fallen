(()=>{const api=window.api;if(!api)return;
const css=document.createElement('style');
css.textContent=`#upd{position:fixed;top:76px;right:20px;z-index:20;width:290px;padding:16px;background:#0b0b0df2;border:1px solid var(--l);border-radius:14px;box-shadow:0 12px 40px #000a;animation:updin .45s cubic-bezier(.16,1,.3,1)}
#upd[hidden]{display:none}#upd b{display:block;font-size:15px}#upd small{display:block;margin:2px 0 12px}
#upd button{width:100%}#upd button[hidden]{display:none}#upd .barra{height:6px;border-radius:99px;background:#ffffff1c;overflow:hidden}#upd .barra i{display:block;height:100%;background:var(--a);transition:width .3s}
@keyframes updin{from{opacity:0;transform:translateY(-10px)}}`;
const box=document.createElement('div');box.id='upd';box.hidden=true;box.setAttribute('role','status');
box.innerHTML='<b></b><small></small><div class="barra"><i></i></div><button class="go"></button>';
document.head.append(css);document.body.append(box);
const [titulo,texto,barra,btn]=box.children;
const T={nova:[['Update available','Atualização disponível','Actualización disponible'],['Version','Versão','Versión'],['Update now','Atualizar agora','Actualizar ahora']],
baixando:[['Downloading…','Baixando…','Descargando…']],
instalando:[['Installing…','Instalando…','Instalando…'],['The launcher will restart','O launcher vai reiniciar','El launcher se reiniciará']],
erro:[['Update failed','Não deu para atualizar','No se pudo actualizar'],['Check your internet','Confira sua internet','Revisa tu internet'],['Try again','Tentar de novo','Reintentar']]};
let u={s:'nada'};
function pintar(){const t=T[u.s];box.hidden=!t;if(!t)return;
 const l=Math.max(0,['en','pt','es'].indexOf(document.documentElement.lang)),tx=a=>a?a[l]:'';
 titulo.textContent=tx(t[0]);
 texto.textContent=u.s=='nova'?tx(t[1])+' '+u.v:u.s=='baixando'?u.p+'%':tx(t[1]);
 barra.hidden=!['baixando','instalando'].includes(u.s);barra.firstChild.style.width=u.p+'%';
 btn.hidden=!t[2];btn.textContent=tx(t[2])}
const receber=v=>{u=v;pintar()};
btn.onclick=()=>api.call('atualizar');
api.on('upd',receber);api.call('upd').then(receber);
new MutationObserver(pintar).observe(document.documentElement,{attributeFilter:['lang']});
})();
