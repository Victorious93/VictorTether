package com.victorious.tether

import com.victorious.tether.hotspot.WifiDirectBackend
import com.victorious.tether.service.DirectSessionPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectSessionTest {
    @Test fun confirmationRequiresAnActiveSessionAndAMissingGroup() {
        val confirm = WifiDirectBackend.Companion::isConfirmedLoss
        assertTrue(confirm(true, true))
        assertFalse(confirm(true, false))  // groupInfo still present after the settle delay
        assertFalse(confirm(false, true))  // Stop or teardown already ran
        assertFalse(confirm(false, false))
    }

    @Test fun twoMissingPollsConfirmLossButASingleMissDoesNot() {
        assertFalse(DirectSessionPolicy.pollConfirmsLoss(0))
        assertFalse(DirectSessionPolicy.pollConfirmsLoss(1))
        assertTrue(DirectSessionPolicy.pollConfirmsLoss(2))
        assertTrue(DirectSessionPolicy.pollConfirmsLoss(3))
    }

    @Test fun confirmedLossStartsBoundedRecoveryUntilTheBudgetIsSpent() {
        assertTrue(DirectSessionPolicy.shouldRecover(groupLost = true, sessionActive = true, timeLeftMs = 60_000L, attempt = 0))
        assertTrue(DirectSessionPolicy.shouldRecover(groupLost = true, sessionActive = true, timeLeftMs = 60_000L, attempt = 2))
        assertFalse(DirectSessionPolicy.shouldRecover(groupLost = true, sessionActive = true, timeLeftMs = 60_000L, attempt = 3))
        assertFalse(DirectSessionPolicy.shouldRecover(groupLost = false, sessionActive = true, timeLeftMs = 60_000L, attempt = 0))
    }

    @Test fun manualStopCancelsRecoveryEvenIfTheGroupWasLost() {
        assertFalse(DirectSessionPolicy.shouldRecover(groupLost = true, sessionActive = false, timeLeftMs = 60_000L, attempt = 0))
    }

    @Test fun expiredAutoStopDeadlineEndsTheSessionInsteadOfRecovering() {
        assertTrue(DirectSessionPolicy.shouldEndForDeadline(0L))
        assertTrue(DirectSessionPolicy.shouldEndForDeadline(-1L))
        assertFalse(DirectSessionPolicy.shouldEndForDeadline(1L))
        assertFalse(DirectSessionPolicy.shouldRecover(groupLost = true, sessionActive = true, timeLeftMs = 0L, attempt = 0))
    }

    @Test fun onlyAMatchingOwnedGroupMayBeAdoptedOrRemoved() {
        assertTrue(DirectSessionPolicy.mayAdoptExistingGroup("key", "key", isOwner = true))
        assertFalse(DirectSessionPolicy.mayAdoptExistingGroup("key", "other", isOwner = true))
        assertFalse(DirectSessionPolicy.mayAdoptExistingGroup(null, "key", isOwner = true))
        assertFalse(DirectSessionPolicy.mayAdoptExistingGroup("key", "key", isOwner = false))

        assertTrue(
            DirectSessionPolicy.shouldRemoveGroupOnStop(
                ownsGroup = true,
                groupName = "DIRECT-vt-Home",
                existingName = "DIRECT-vt-Home",
                existingIsOwner = true,
                matchesRecoveredGroup = false,
            ),
        )
        assertFalse(
            DirectSessionPolicy.shouldRemoveGroupOnStop(
                ownsGroup = true,
                groupName = "DIRECT-vt-Home",
                existingName = "DIRECT-foreign",
                existingIsOwner = true,
                matchesRecoveredGroup = false,
            ),
        )
        assertFalse(
            DirectSessionPolicy.shouldRemoveGroupOnStop(
                ownsGroup = false,
                groupName = null,
                existingName = "DIRECT-foreign",
                existingIsOwner = true,
                matchesRecoveredGroup = false,
            ),
        )
        assertTrue(
            DirectSessionPolicy.shouldRemoveGroupOnStop(
                ownsGroup = false,
                groupName = null,
                existingName = "DIRECT-vt-Home",
                existingIsOwner = true,
                matchesRecoveredGroup = true,
            ),
        )
    }
}
