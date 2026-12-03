package com.gediadeepak.smsapp.core

import org.junit.Assert.*
import org.junit.Test

class BulkSmsTest {
    @Test fun batchesStayBelowProviderBindLimitAndDeduplicate() {
        val ids=(1..401).map(Int::toString)
        val batches=BulkSms.batches(ids+"1")
        assertEquals(listOf(200,200,1),batches.map {it.size})
        assertEquals(ids,batches.flatten())
        assertTrue(BulkSms.batches(emptyList()).isEmpty())
    }
    @Test fun idsAreCanonicalPositiveProviderIds() {
        listOf("","0","-1","01","1 OR 1=1","9223372036854775808").forEach {id ->
            assertFalse(BulkSms.validId(id))
            assertThrows(IllegalArgumentException::class.java) {BulkSms.batches(listOf(id))}
        }
        assertTrue(BulkSms.validId(Long.MAX_VALUE.toString()))
    }
    @Test fun predicatesCannotBecomeUnscopedOrAffectSendingMessages() {
        assertEquals("_id IN (?,?) AND type NOT IN (3,4,6)",BulkSms.idsWhere(2))
        assertEquals("thread_id IN (?) AND type NOT IN (3,4,6)",BulkSms.idsWhere(1,"thread_id"))
        assertThrows(IllegalArgumentException::class.java) {BulkSms.idsWhere(0)}
        assertThrows(IllegalArgumentException::class.java) {BulkSms.idsWhere(201)}
        assertThrows(IllegalArgumentException::class.java) {BulkSms.idsWhere(1,"body")}
    }
}
