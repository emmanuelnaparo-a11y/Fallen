const {contextBridge,ipcRenderer}=require('electron');
contextBridge.exposeInMainWorld('api',{call:(c,...a)=>ipcRenderer.invoke(c,...a),on:(c,f)=>ipcRenderer.on(c,(_,v)=>f(v))});
