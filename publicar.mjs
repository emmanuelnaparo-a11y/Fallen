// envia o projeto para o GitHub; o GitHub gera o launcher e publica a atualizacao
import {spawnSync} from 'node:child_process';
import {readFileSync,writeFileSync,existsSync,appendFileSync} from 'node:fs';
import {createInterface} from 'node:readline/promises';
import {fileURLToPath} from 'node:url';
import {join} from 'node:path';
const raiz=fileURLToPath(new URL('.',import.meta.url));
process.chdir(raiz);
const git=(...a)=>{const r=spawnSync('git',a,{encoding:'utf8'});return {ok:r.status===0,out:(r.stdout||'')+(r.stderr||'')}};
const fim=(m,o='')=>{console.error('\nPAROU: '+m+'\n'+o);process.exit(1)};
const deve=(m,...a)=>{const r=git(...a);if(!r.ok)fim(m,r.out);return r.out};
if(!git('--version').ok)fim('instale o Git em git-scm.com e abra este arquivo de novo');
if(!existsSync('launcher/package.json')||!existsSync('.github/workflows/build.yml'))fim('extraia o zip inteiro antes de publicar');

// o endereco do repositorio fica guardado fora da pasta, para valer nos proximos zips
const memo=join(process.env.APPDATA||process.env.HOME,'fallen-repositorio.txt');
let url=existsSync(memo)?readFileSync(memo,'utf8').trim():'';
if(!url){
 const rl=createInterface({input:process.stdin,output:process.stdout});
 url=(await rl.question('Cole o endereco do seu repositorio (ex: https://github.com/voce/fallen): ')).trim().replace(/\/+$/,'');
 rl.close();
}
if(!/^(https:\/\/github\.com\/[\w.-]+\/[\w.-]+|file:.+)$/.test(url))fim('endereco invalido');

if(!existsSync('.git'))deve('git init falhou','init');
deve('nao consegui preparar o ramo','symbolic-ref','HEAD','refs/heads/main');
git('remote','remove','origin');
deve('nao consegui ligar ao repositorio','remote','add','origin',url);
if(!git('config','user.name').ok)git('config','user.name','Fallen');
if(!git('config','user.email').ok)git('config','user.email','fallen@users.noreply.github.com');

console.log('1/3 Conferindo o GitHub (pode abrir o navegador para entrar)...');
const ls=git('ls-remote','--heads','origin','main');
if(!ls.ok)fim('nao consegui acessar o repositorio; confira o endereco e o login',ls.out);
writeFileSync(memo,url);
if(ls.out.includes('refs/heads/main')){
 deve('nao consegui baixar o historico','fetch','origin','main');
 deve('nao consegui juntar o historico','reset','origin/main');
 // zip novo vem sem o servidor configurado: recupera o que ja estava publicado
 const antes=f=>{const r=git('show','origin/main:'+f);return r.ok?r.out:''};
 const guarda=(f,re)=>{const v=antes(f).match(re)?.[1];if(!v||v.startsWith('COLE'))return;
  const s=readFileSync(f,'utf8'),a=s.match(re);
  if(a&&(!a[1]||a[1].startsWith('COLE')))writeFileSync(f,s.replace(a[0],()=>a[0].replace(`"${a[1]}"`,`"${v}"`)))};
 guarda('launcher/config.json',/"onlineUrl":\s*"([^"]*)"/);
 guarda('online/wrangler.toml',/database_id = "([^"]*)"/);
}
if(!readFileSync('launcher/config.json','utf8').includes('https://'))console.log('AVISO: o servidor online ainda nao esta no config.json (rode online/CRIAR-SERVIDOR.bat)');

console.log('2/3 Preparando os arquivos...');
deve('nao consegui adicionar os arquivos','add','-A');
const msg='Atualizacao '+new Date().toLocaleString('pt-BR');
// sem mudancas, o commit vazio faz o GitHub gerar uma versao nova mesmo assim
deve('nao consegui salvar a versao','commit','--allow-empty','-m',msg);
console.log('3/3 Enviando...');
deve('o envio falhou','push','-u','origin','main');
console.log('\nENVIADO. Acompanhe em '+url+'/actions\nQuando ficar verde, a versao nova aparece em '+url+'/releases');
