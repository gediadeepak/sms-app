package com.gediadeepak.smsapp.checks

import android.app.Activity
import android.content.ContentValues
import android.content.ContentUris
import android.os.Build
import android.os.Bundle
import android.provider.Telephony
import android.util.Log
import com.gediadeepak.smsapp.core.BulkSms
import com.gediadeepak.smsapp.telephony.BulkSmsRepository
import com.gediadeepak.smsapp.telephony.SmsAccess
import com.gediadeepak.smsapp.data.SandeshDatabase

/** Emulator-only fixture. Exact IDs created here are the only rows queried/deleted. No SmsManager. */
class BulkSmsCheckActivity:Activity() {
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        if(Build.HARDWARE!="ranchu" || !intent.getBooleanExtra("fixture",false)){finish();return}
        Thread {
            val owned=mutableListOf<String>()
            try {
                check(SmsAccess.ready(this)) {"Fixture requires the emulator SMS role and permissions."}
                val nonce=(System.nanoTime()%1_000_000).toString().padStart(6,'0')
                val address="+1555$nonce"
                val siblingAddress="+1666$nonce"
                val thread=Telephony.Threads.getOrCreateThreadId(this,address).toString()
                val sibling=Telephony.Threads.getOrCreateThreadId(this,siblingAddress).toString()
                val defaultSub=SmsAccess.subscriptions(this).firstOrNull()?.subscriptionId ?: android.telephony.SubscriptionManager.getDefaultSmsSubscriptionId()
                fun insert(t:String,number:String,type:Int=1):String {
                    val uri=contentResolver.insert(if(type==3)Telephony.Sms.Draft.CONTENT_URI else Telephony.Sms.Inbox.CONTENT_URI,ContentValues().apply {
                        put("thread_id",t.toLong());put("address",number);put("body","DirectMessage isolated bulk fixture")
                        put("date",System.currentTimeMillis());put("type",type);put("read",0);put("seen",0)
                        if(defaultSub>=0)put("sub_id",defaultSub)
                    }) ?: error("Fixture insert failed at ${owned.size}, type $type")
                    return ContentUris.parseId(uri).toString().also {owned+=it}
                }
                fun field(id:String,column:String):Int?=contentResolver.query(Telephony.Sms.CONTENT_URI,arrayOf(column),"_id=?",arrayOf(id),null)?.use {if(it.moveToFirst())it.getInt(0) else null}
                repeat(205){insert(thread,address)}
                val other=insert(sibling,siblingAddress)
                val draft=insert(thread,address,type=3)
                val repo=BulkSmsRepository(this)
                val targets=repo.snapshot(listOf(thread),threads=true)
                check(targets.size==205) {"Snapshot did not span all 205 fixture SMS"}
                val database=SandeshDatabase.get(this)
                database.prepareParts(targets.first().id,1);database.prepareParts(other,1)
                val late=insert(thread,address)
                check(repo.apply(targets,delete=true)==205) {"Delete did not cross the 200-row batch boundary"}
                check(database.parts(targets.first().id).isEmpty() && database.parts(other).size==1) {"Receipt cleanup affected the wrong SMS IDs"}
                check(field(late,"read")==0 && field(other,"read")==0 && field(draft,"type")==3) {"Delete affected a late/sibling/draft row"}
                check(repo.snapshot(listOf(late),threads=false,thread=sibling).isEmpty()) {"Thread anchoring failed"}
                val readTargets=repo.snapshot(listOf(thread),threads=true,unreadOnly=true)
                val newLine=insert(thread,address)
                check(repo.apply(readTargets,delete=false)==1 && field(late,"read")==1 && field(late,"seen")==1) {"Read/seen update failed"}
                check(field(newLine,"read")==0 && field(other,"read")==0) {"Read action affected an unselected SMS"}
                val storedSub=field(late,"sub_id") ?: -1
                val sim=repo.snapshot(listOf(thread),threads=true,subscriptions=listOf(storedSub)).filter {it.id==late}
                check(sim.size==1) {"SIM-scoped snapshot missed the selected SIM"}
                check(repo.snapshot(listOf(thread),threads=true,subscriptions=listOf(Int.MAX_VALUE)).isEmpty()) {"SIM scope selected an unrelated subscription"}
                check(repo.snapshot(listOf(thread),threads=true,subscriptions=emptyList()).isEmpty()) {"Missing SIM fell back to all lines"}
                check(repo.apply(sim,delete=true)==1 && field(newLine,"read")==0) {"SIM-scoped delete affected another line"}
                Log.i("DirectMessageBulkCheck","PASS: 205-row delete, late arrivals, read/seen, thread/SIM scopes and draft exclusion; zero carrier calls")
            } catch(e:Exception) {Log.e("DirectMessageBulkCheck","FAIL: "+e.javaClass.simpleName+" / "+e.message)}
            finally {
                runCatching {BulkSms.batches(owned).forEach {ids->contentResolver.delete(Telephony.Sms.CONTENT_URI,"_id IN (${ids.joinToString(","){"?"}})",ids.toTypedArray())}}
                runCatching {SandeshDatabase.get(this).forgetMessageParts(owned)}
                runOnUiThread {finish()}
            }
        }.start()
    }
}
