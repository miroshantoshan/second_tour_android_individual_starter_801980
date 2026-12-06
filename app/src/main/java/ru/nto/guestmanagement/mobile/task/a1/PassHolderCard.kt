package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter

private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
private val dateTimeFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

private fun entryWordResource(count: Int): Int {
    val lastTwo = count % 100
    return when {
        lastTwo in 11..14 -> R.string.pass_entries_limit_many
        count % 10 == 1 -> R.string.pass_entries_limit_one
        count % 10 in 2..4 -> R.string.pass_entries_limit_few
        else -> R.string.pass_entries_limit_many
    }
}

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val period = if (pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()) {
        stringResource(
            R.string.pass_valid_same_day,
            pass.validFrom.format(dateFormat),
            pass.validFrom.format(timeFormat),
            pass.validTo.format(timeFormat),
        )
    } else {
        stringResource(
            R.string.pass_valid_range,
            pass.validFrom.format(dateTimeFormat),
            pass.validTo.format(dateTimeFormat),
        )
    }
    val limit = if (pass.maxEntries == 1) {
        stringResource(R.string.pass_single_entry)
    } else {
        stringResource(entryWordResource(pass.maxEntries), pass.maxEntries)
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(pass.visitor.fullName, modifier = Modifier.testTag(TestIds.PASS_HOLDER))
        pass.visitor.organization?.takeIf { it.isNotBlank() }?.let {
            Text(it, modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION))
        }
        Text(period, modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD))
        Text(limit, modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT))
    }
}
