const fs=require('node:fs'),assert=require('node:assert/strict');
const {DatabaseSync}=require('node:sqlite');
const source=fs.readFileSync('core/src/main/kotlin/com/gediadeepak/smsapp/core/BulkSms.kt','utf8');
const eligible=source.match(/const val ELIGIBLE = "([^"]+)"/)[1];
const batchSize=Number(source.match(/const val BATCH_SIZE = (\d+)/)[1]);
const db=new DatabaseSync(':memory:');
db.exec('CREATE TABLE sms (_id INTEGER PRIMARY KEY, thread_id INTEGER, type INTEGER, read INTEGER, seen INTEGER, date INTEGER)');
const insert=db.prepare('INSERT INTO sms VALUES (?,?,?,?,?,?)');
for(let id=1;id<=450;id++)insert.run(id,id<=420?1:2,id%10===0?4:id%11===0?6:id%13===0?3:1,0,0,id);
const snapshot=db.prepare(`SELECT _id,thread_id FROM sms WHERE thread_id=? AND ${eligible} ORDER BY _id`).all(1);
assert(snapshot.length>batchSize);
insert.run(451,1,1,0,0,451); // Arrived after the delete confirmation snapshot.
let deleted=0;
for(let start=0;start<snapshot.length;start+=batchSize){
 const ids=snapshot.slice(start,start+batchSize).map(row=>row._id);
 deleted+=db.prepare(`DELETE FROM sms WHERE _id IN (${ids.map(()=>'?')}) AND ${eligible} AND thread_id=?`).run(...ids,1).changes;
}
assert.equal(deleted,snapshot.length);
assert.equal(db.prepare('SELECT COUNT(*) n FROM sms WHERE thread_id=2').get().n,30);
assert.equal(db.prepare('SELECT COUNT(*) n FROM sms WHERE _id=451 AND read=0').get().n,1);
assert(db.prepare('SELECT COUNT(*) n FROM sms WHERE thread_id=1 AND type IN (3,4,6)').get().n>0);
// A wrong/stale thread anchor cannot delete the selected SMS from another thread.
assert.equal(db.prepare(`DELETE FROM sms WHERE _id IN (?) AND ${eligible} AND thread_id=?`).run(451,2).changes,0);
const unread=db.prepare(`SELECT _id FROM sms WHERE thread_id=? AND ${eligible} AND type=1 AND read=0`).all(2).map(r=>r._id);
insert.run(452,2,1,0,0,452);
const marked=db.prepare(`UPDATE sms SET read=1,seen=1 WHERE _id IN (${unread.map(()=>'?')}) AND ${eligible} AND thread_id=? AND type=1 AND read=0`).run(...unread,2).changes;
assert.equal(marked,unread.length);
assert.equal(db.prepare('SELECT read FROM sms WHERE _id=452').get().read,0);
assert.equal(db.prepare('SELECT read FROM sms WHERE _id=451').get().read,0);
assert.equal(db.prepare('SELECT COUNT(*) n FROM sms WHERE read=1 AND seen=0').get().n,0);
db.exec('ALTER TABLE sms ADD COLUMN sub_id INTEGER DEFAULT 1');
const simInsert=db.prepare('INSERT INTO sms (_id,thread_id,type,read,seen,date,sub_id) VALUES (?,?,1,0,0,?,?)');
simInsert.run(600,3,600,11);simInsert.run(601,3,601,22);simInsert.run(602,3,602,null);
const simIds=db.prepare(`SELECT _id FROM sms WHERE thread_id=? AND ${eligible} AND sub_id IN (?)`).all(3,11).map(r=>r._id);
assert.deepEqual(simIds,[600]);
simInsert.run(603,3,603,11);
assert.equal(db.prepare(`DELETE FROM sms WHERE _id IN (?) AND ${eligible} AND thread_id=?`).run(600,3).changes,1);
assert.equal(db.prepare('SELECT COUNT(*) n FROM sms WHERE thread_id=3').get().n,3);
db.close();
console.log('SMS bulk SQL passed: >200-ID batches, frozen deletion/read snapshots, late arrivals, thread/SIM scopes and draft/queued/sending exclusions. No device SMS accessed.');
