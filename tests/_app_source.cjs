// 1.0.106: الكود مقسّم على عدة ملفات في الحزمة نفسها. الاختبارات تقرأها كلها كنص واحد.
// تُعاد «internal» إلى «private» في تعريفات المستوى الأعلى حتى تبقى أنماط الاختبارات القديمة صالحة.
const fs=require('node:fs'),path=require('node:path');
const dir=path.resolve(__dirname,'..','app/src/main/java/com/athir/androidplus');
const ORDER=['AppNetwork','AppModels','OfflineSync','Notifications','MainActivity','Theme','Components','ErrorReporter','AppUpdates','HomeUi','InventoryUi','MaintenanceUi','Images','Reports','SettingsUi','BarcodeScanner','HandoverUi'];
module.exports=function appSource(){
  const files=fs.readdirSync(dir).filter(f=>f.endsWith('.kt')).map(f=>f.slice(0,-3));
  const ordered=[...ORDER.filter(f=>files.includes(f)),...files.filter(f=>!ORDER.includes(f)).sort()];
  return ordered.map(f=>fs.readFileSync(path.join(dir,f+'.kt'),'utf8')).join('\n')
    .replace(/^((?:@[\w.]+(?:\([^)\n]*\))?\s+)*)internal\b/gm,'$1private');
};
