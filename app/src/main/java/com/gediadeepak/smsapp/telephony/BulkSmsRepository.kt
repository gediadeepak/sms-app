package com.gediadeepak.smsapp.telephony

import android.content.ContentValues
import android.content.Context
import android.provider.Telephony
import com.gediadeepak.smsapp.core.BulkSms
import com.gediadeepak.smsapp.core.SmsTarget
import com.gediadeepak.smsapp.data.SandeshDatabase

class BulkSmsRepository(private val context: Context) {
    private val resolver get() = context.contentResolver
    private fun requireAccess() = check(SmsAccess.ready(context)) { "Make DirectMessage the default SMS app and grant SMS permissions first." }

    /** Freeze exact IDs before confirmation; SMS arriving later cannot enter this operation. */
    fun snapshot(ids: Collection<String>, threads: Boolean, unreadOnly: Boolean = false, thread: String? = null, subscriptions: List<Int>? = null): List<SmsTarget> {
        requireAccess()
        if(subscriptions!=null && subscriptions.isEmpty())return emptyList()
        val result = linkedMapOf<String,SmsTarget>()
        for (batch in BulkSms.batches(ids)) {
            var where = BulkSms.idsWhere(batch.size, if (threads) "thread_id" else "_id")
            val args = batch.toMutableList()
            if (unreadOnly) where += " AND type=1 AND read=0"
            if (thread != null) { require(BulkSms.validId(thread)); where += " AND thread_id=?"; args += thread }
            if(subscriptions!=null) {where+=" AND sub_id IN (${subscriptions.joinToString(",") {"?"}})";args+=subscriptions.map(Int::toString)}
            val cursor = resolver.query(Telephony.Sms.CONTENT_URI, arrayOf("_id","thread_id"), where, args.toTypedArray(), "_id ASC")
                ?: error("Android did not return the SMS selection.")
            cursor.use { c -> while(c.moveToNext()) {
                val target=SmsTarget(c.getString(0),c.getString(1))
                require(BulkSms.validId(target.id) && BulkSms.validId(target.thread)) { "Android returned an invalid SMS ID." }
                result[target.id]=target
                require(result.size<=BulkSms.MAX_TARGETS) { "Too many messages. Select fewer conversations." }
            } }
        }
        return result.values.toList()
    }

    fun apply(targets: List<SmsTarget>, delete: Boolean): Int {
        var changed=0
        try {
            val byThread=targets.groupBy { it.thread }
            for((thread,items) in byThread) for(batch in BulkSms.batches(items.map {it.id})) {
                requireAccess()
                val where=BulkSms.idsWhere(batch.size)+" AND thread_id=?"+(if(delete) "" else " AND type=1 AND read=0")
                val args=(batch+thread).toTypedArray()
                // Remove stale receipts before freeing IDs that the provider might reuse.
                // If deletion fails, the SMS/provider delivery status itself remains intact.
                if(delete)SandeshDatabase.get(context).forgetMessageParts(snapshot(batch,threads=false,thread=thread).map {it.id})
                changed += if(delete) resolver.delete(Telephony.Sms.CONTENT_URI,where,args)
                else resolver.update(Telephony.Sms.CONTENT_URI,ContentValues().apply {put("read",1);put("seen",1)},where,args)
            }
            return changed
        } catch(e:Exception) {
            throw IllegalStateException("$changed SMS ${if(delete) "deleted" else "marked as read"} before the operation stopped. ${e.message ?: "Check SMS access and retry."}",e)
        } finally {
            // Keep notification state consistent even after an OEM/provider partial failure.
            targets.map {it.thread}.distinct().forEach {thread -> runCatching {
                DeviceSmsRepository.withIncomingLock {
                    val db=SandeshDatabase.get(context)
                    val unread=resolver.query(Telephony.Sms.Inbox.CONTENT_URI,arrayOf("_id","address"),"thread_id=? AND read=0",arrayOf(thread),"date DESC, _id DESC")
                        ?: error("Cannot reconcile SMS notifications.")
                    val latest=unread.use {if(it.moveToFirst()) it.getString(0) to it.getString(1).orEmpty() else null}
                    if(latest==null || db.threadMetadata(thread)?.spam==true || db.isSenderBlocked(latest.second)) SmsNotifications.cancel(context,thread)
                    else SmsNotifications.incoming(context,thread,latest.second,latest.first,silent=true)
                }
            } }
        }
    }
}
