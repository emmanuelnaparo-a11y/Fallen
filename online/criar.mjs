// cria o servidor na SUA conta Cloudflare e grava o endereco no launcher
import {spawnSync} from 'node:child_process';
import {readFileSync,writeFileSync,rmSync} from 'node:fs';
import {randomBytes} from 'node:crypto';
process.chdir(new URL('.',import.meta.url).pathname.replace(/^\/([A-Za-z]:)/,'$1').replace(/%20/g,' '));
const W='npx --yes wrangler@4.171.0';
function run(args,{input,show}={}){
 const r=spawnSync(W+' '+args,{shell:true,encoding:'utf8',input,stdio:show?'inherit':['pipe','pipe','pipe']});
 return {ok:r.status===0,out:(r.stdout||'')+(r.stderr||'')};
}
const fim=(m,o='')=>{console.error('\nPAROU: '+m+'\n'+o);process.exit(1)};
console.log('0/5 Preparando o wrangler...');
let v=run('--version');
if(!v.ok){
 // cache do npx quebrado (download interrompido): apaga so essa pasta e baixa de novo
 const d=v.out.match(/[A-Za-z]:\\[^\r\n'"]*?_npx\\[0-9a-f]+/)?.[0];
 if(d){rmSync(d,{recursive:true,force:true});v=run('--version')}
 if(!v.ok)fim('o wrangler não abriu',v.out);
}
console.log('1/5 Entrando na Cloudflare (vai abrir o navegador)...');
if(!run('login',{show:true}).ok)fim('o login não terminou');
console.log('2/5 Criando o banco...');
let c=run('d1 create fallen'),id=c.out.match(/[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}/)?.[0];
if(!id){const l=run('d1 list --json');try{id=JSON.parse(l.out.slice(l.out.indexOf('['))).find(d=>d.name==='fallen')?.uuid}catch{}}
if(!id)fim('não achei o ID do banco',c.out);
writeFileSync('wrangler.toml',readFileSync('wrangler.toml','utf8').replace(/database_id = ".*"/,`database_id = "${id}"`));
console.log('3/5 Criando a tabela...');
let r=run('d1 execute fallen --remote --yes --file=schema.sql');if(!r.ok)fim('a tabela falhou',r.out);
console.log('4/5 Publicando o servidor (responda se ele perguntar algo)...');
if(!run('deploy',{show:true}).ok)fim('a publicação falhou');
r=run('secret put SECRET',{input:randomBytes(32).toString('hex')});if(!r.ok)fim('a chave secreta falhou',r.out);
console.log('5/5 Gravando o endereço no launcher...');
r=run('deploy');const url=r.out.match(/https:\/\/[\w.-]+\.workers\.dev/)?.[0];
if(!url)fim('não achei o endereço; copie do painel da Cloudflare para launcher/config.json (onlineUrl)',r.out);
const f='../launcher/config.json',cfg=JSON.parse(readFileSync(f,'utf8'));cfg.onlineUrl=url;writeFileSync(f,JSON.stringify(cfg,null,1));
console.log('\nPRONTO: '+url+'\nAgora gere o launcher de novo (suba o projeto no GitHub).');
