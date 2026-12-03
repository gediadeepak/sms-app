package com.gediadeepak.smsapp.core

/** IDs only: confirmation never retains SMS bodies or broad delete predicates. */
data class SmsTarget(val id: String, val thread: String)

object BulkSms {
    const val BATCH_SIZE = 200
    const val MAX_TARGETS = 100_000
    // Drafts, queued messages and carrier submissions remain under their existing owners.
    const val ELIGIBLE = "type NOT IN (3,4,6)"
    fun validId(id: String) = id.toLongOrNull()?.let { it > 0 && it.toString() == id } == true
    fun batches(ids: Collection<String>): List<List<String>> {
        require(ids.all(::validId)) { "Invalid SMS selection." }
        require(ids.size <= MAX_TARGETS) { "Select fewer than 100,000 items at a time." }
        return ids.distinct().chunked(BATCH_SIZE)
    }
    fun idsWhere(count: Int, column: String = "_id"): String {
        require(count in 1..BATCH_SIZE && column in setOf("_id", "thread_id"))
        return "$column IN (${List(count) { "?" }.joinToString(",")}) AND $ELIGIBLE"
    }
}
