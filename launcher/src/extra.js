(()=>{const f=document.createElement('footer');
f.style.cssText='position:fixed;right:10px;bottom:6px;z-index:5;display:flex;gap:8px;align-items:center;font:11px sans-serif;color:#aaa';
f.innerHTML='<span>Login oficial Microsoft · Não é um produto oficial do Minecraft, nem aprovado ou associado à Mojang ou Microsoft</span>';
for(const [t,c] of [['Discord','discord'],['Copiar log','copylog']]){const b=document.createElement('button');b.textContent=t;b.style.cssText='background:#222;color:#fff;border:1px solid #555;border-radius:6px;padding:4px 10px;cursor:pointer';b.onclick=()=>window.api.call(c);f.append(b)}
document.body.append(f)})();
