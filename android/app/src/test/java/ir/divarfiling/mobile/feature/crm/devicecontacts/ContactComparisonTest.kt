package ir.divarfiling.mobile.feature.crm.devicecontacts

import org.junit.Assert.*
import org.junit.Test

class ContactComparisonTest {
    private fun row(id: Long, name: String, vararg phones: String) =
        TransferCandidate(id, name, phones.toList(), ContactMatchState.New)

    @Test fun duplicateSourceRowsAreAllBlocked() {
        val source = listOf(row(1, "A", "09121234567"), row(2, "B", "+989121234567"))
        assertTrue(compareContacts(source, emptyList()).all { it.state == ContactMatchState.Conflict })
    }

    @Test fun missingPhoneCanBeAddedWithoutReplacingName() {
        val phone = row(1, "A phone", "09121234567", "09351234567")
        val crm = row(2, "A crm", "+989121234567")
        val conflict = requireNotNull(conflictFor(phone, true, listOf(phone), listOf(crm)))
        assertEquals(listOf("09351234567"), conflict.toCrm)
        assertTrue(conflict.toPhone.isEmpty())
    }

    @Test fun ambiguousMatchCannotBeCompleted() {
        val phone = row(1, "A", "09121234567")
        val crm = listOf(row(2, "A", "09121234567"), row(3, "B", "09121234567"))
        assertNull(conflictFor(phone, true, listOf(phone), crm))
    }

    @Test fun fullCrmDoesNotOfferReplacement() {
        val phone = row(1, "A", "09121234567", "09351234567")
        val crm = row(2, "A", "09121234567", "09191234567")
        assertTrue(requireNotNull(conflictFor(phone, true, listOf(phone), listOf(crm))).toCrm.isEmpty())
    }
}
