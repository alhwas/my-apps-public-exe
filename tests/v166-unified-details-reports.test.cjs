// 1.0.166: إطار تفاصيل واحد مزخرف لكل أقسام الصيانة بنفس ترتيب السجل، وتقارير بأقسام SVG ملونة.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const kt=(f)=>fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus',f),'utf8');
const mu=kt('MaintenanceUi.kt'),wo=kt('WorkOrdersUi.kt'),rp=kt('Reports.kt'),th=kt('Theme.kt'),ho=kt('HandoverUi.kt');
test('one decorated header drawn in one place and used by frame + handover',()=>{assert.match(th,/@Composable internal fun DetailHeaderDecor\(modifier:Modifier=Modifier\)/);assert.match(wo,/DetailHeaderDecor\(Modifier\.matchParentSize\(\)\)/);assert.match(ho,/DetailHeaderDecor\(Modifier\.matchParentSize\(\)\)/);assert.doesNotMatch(wo,/fun OrderDialogFrame/)});
test('record, work order and asset details share DetailDialogFrame',()=>{for(const [src,fn] of [[mu,'fun MaintenanceDetailsDialog('],[wo,'fun WorkOrderDetailsDialog('],[mu,'fun AssetDetailsDialog(']]){const i=src.indexOf(fn);const body=src.slice(i,i+3000);assert.ok(body.includes('DetailDialogFrame('),fn);assert.ok(!body.includes('AlertDialog('),fn)}});
test('work order details follow the record order with numbered sections',()=>{const i=wo.indexOf('fun WorkOrderDetailsDialog(');const d=wo.slice(i,wo.indexOf('\n}\n',i));
  const idx=['"تفاصيل العمل", "Work details"','"المعدة", "Equipment"','"فريق العمل", "Work team"','"الحالة", "Status"','"قطع الغيار المصروفة (','"ملاحظات العمل ('].map(k=>d.indexOf(k));
  idx.forEach((v,k)=>assert.ok(v>0,'missing '+k));for(let k=1;k<idx.length;k++)assert.ok(idx[k]>idx[k-1],'order '+k);
  assert.equal((d.match(/number = no\+\+/g)||[]).length,7);assert.match(wo,/if \(number > 0\) \{/);assert.match(d,/TeamMemberRow\(order\.assigned/)});
test('record photos and parts are numbered sections too',()=>{assert.match(mu,/DetailSectionHeader\(detailNo\+\+,text\("صور العمل/);assert.match(mu,/DetailSectionHeader\(detailNo\+\+,text\("القطع المستخدمة من المخزون/)});
test('reports use flat SVG sections, rank bars and a formatted preview',()=>{for(const f of ['fun ReportSection(','fun ReportRankRow(','fun ReportPeriodSelector(','fun ReportPreviewSheet(','fun ReportEmptyLine('])assert.ok(rp.includes(f),f);
  assert.doesNotMatch(rp,/Text\(reportText,Modifier\.padding\(top=8\.dp\)/);assert.doesNotMatch(rp,/FilterChip\(selected=period==key/);assert.match(rp,/onShare\(reportText\)/);
  assert.match(rp,/fun ReportStat\(label:String,value:String,color:Color,modifier:Modifier=Modifier,icon:ImageVector=SvgIcons\.Chart\)/)});
