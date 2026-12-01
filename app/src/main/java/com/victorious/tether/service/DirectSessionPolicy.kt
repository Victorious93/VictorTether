package com.victorious.tether.service

/**
 * Pure decision rules for Wi-Fi Direct group loss, confirmation, recovery and teardown.
 * Kept off Android types so JVM tests can cover the policy without a device.
 */
object DirectSessionPolicy {
    const val CONFIRM_DELAY_MS = 1_500L
    const val GROUP_CHECK_INTERVAL = 3_000L
    const val MAX_DIRECT_RESTARTS = 3
    const val MISSING_REPORTS_TO_CONFIRM = 2

    /** A loss is only suspected while the session is running and the system says the group is not formed. */
    fun shouldCheckForLoss(active: Boolean, groupFormed: Boolean?): Boolean =
        active && groupFormed == false

    /** After the settle delay, confirm only if Stop has not run and the group is still gone. */
    fun isConfirmedLoss(active: Boolean, groupInfoMissing: Boolean): Boolean =
        active && groupInfoMissing

    /** Polling is a fallback when the connection-changed broadcast is missed. */
    fun pollConfirmsLoss(missingGroupReports: Int): Boolean =
        missingGroupReports >= MISSING_REPORTS_TO_CONFIRM

    /**
     * A confirmed loss starts bounded recovery unless the user already pressed Stop
     * or the original auto-stop deadline has run out.
     */
    fun shouldRecover(
        groupLost: Boolean,
        sessionActive: Boolean,
        timeLeftMs: Long,
        attempt: Int,
        maxRestarts: Int = MAX_DIRECT_RESTARTS,
    ): Boolean = groupLost && sessionActive && timeLeftMs > 0L && attempt < maxRestarts

    fun shouldEndForDeadline(timeLeftMs: Long): Boolean = timeLeftMs <= 0L

    /** Adopt an existing group only when it is ours from a restored session, never a foreign group. */
    fun mayAdoptExistingGroup(previousGroupKey: String?, existingKey: String?, isOwner: Boolean): Boolean =
        isOwner && previousGroupKey != null && previousGroupKey == existingKey

    /** Tear down only a group this session owns, or one that matches a restored identity hash. */
    fun shouldRemoveGroupOnStop(
        ownsGroup: Boolean,
        groupName: String?,
        existingName: String?,
        existingIsOwner: Boolean?,
        matchesRecoveredGroup: Boolean,
    ): Boolean {
        if (ownsGroup) {
            return (groupName == null && existingName == null) ||
                (existingIsOwner == true && (groupName == null || existingName == groupName))
        }
        return matchesRecoveredGroup
    }
}
