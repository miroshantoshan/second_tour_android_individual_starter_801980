package ru.nto.guestmanagement.mobile.task.a2

import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.model.Scan
import ru.nto.guestmanagement.mobile.model.ScanDirection
import java.time.LocalDateTime

fun calculatePassStatus(pass: PassDetails, scans: List<Scan>, now: LocalDateTime): PassStatus = when {
    pass.revokedAt != null -> PassStatus.BLOCKED
    now.isBefore(pass.validFrom) -> PassStatus.NOT_STARTED
    now.isAfter(pass.validTo) -> PassStatus.EXPIRED
    scans.count { it.direction == ScanDirection.ENTRY && !it.scannedAt.isAfter(now) } >= pass.maxEntries -> PassStatus.EXHAUSTED
    else -> PassStatus.ACTIVE
}
