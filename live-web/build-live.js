// Builds ./swim-live (upload this folder's contents) and ./swim-live-config.json (stays on your PC/phone, never upload).
const fs=require('fs'), path=require('path'), crypto=require('crypto');
const root=__dirname, src=root, out=path.join(root,'swim-live');
const siteUrl=process.argv[2]||'https://example.org/swim/';
const cfgPath=path.join(root,'swim-live-config.json');
let cfg; if(fs.existsSync(cfgPath)){ cfg=JSON.parse(fs.readFileSync(cfgPath,'utf8')); cfg.url=siteUrl; }
else cfg={url:siteUrl,key:crypto.randomBytes(24).toString('base64url')};
fs.writeFileSync(cfgPath,JSON.stringify(cfg));
fs.rmSync(out,{recursive:true,force:true}); fs.mkdirSync(path.join(out,'data'),{recursive:true});
fs.writeFileSync(path.join(out,'index.html'),fs.readFileSync(path.join(src,'viewer.html'),'utf8'));
fs.copyFileSync(path.join(src,'update.php'),path.join(out,'update.php'));
fs.copyFileSync(path.join(src,'htaccess.txt'),path.join(out,'.htaccess'));
fs.writeFileSync(path.join(out,'update-config.php'),"<?php define('LIVE_KEY_SHA256', '"+crypto.createHash('sha256').update(cfg.key).digest('hex')+"');\n");
fs.writeFileSync(path.join(out,'data','index.html'),'');
console.log('built swim-live/ for',cfg.url);
