package com.finsight.tracker.presentation.add

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finsight.tracker.R
import com.finsight.tracker.navigation.AddForm
import com.finsight.tracker.ui.components.ConnectedChoiceRow
import com.finsight.tracker.ui.components.discardChangesGuard
import com.finsight.tracker.ui.theme.Dimensions
import com.finsight.tracker.ui.theme.Spacing

/** The full Add form: Transaction or Subscription, one switch, one form, one Save. */
@Composable
fun AddScreen(
    viewModel: AddViewModel = hiltViewModel(),
    initialForm: AddForm = AddForm.TRANSACTION,
    onNavigateBack: () -> Unit = {},
    onAddAccount: () -> Unit = {}
) {
    var form by rememberSaveable { mutableStateOf(initialForm) }
    val hasUnsavedChanges by viewModel.hasUnsavedChanges.collectAsStateWithLifecycle()
    // Saving leaves through onSave below, so only Back and the arrow ask.
    val back = discardChangesGuard(hasUnsavedChanges, onNavigateBack)
    FinSightScaffoldForAdd(back) { modifier ->
        Column(modifier) {
            ConnectedChoiceRow(
                options = AddForm.entries,
                selected = form,
                onSelect = { form = it },
                label = {
                    stringResource(if (it == AddForm.TRANSACTION) R.string.add_tab_transaction else R.string.add_tab_subscription)
                },
                modifier = Modifier
                    .padding(horizontal = Dimensions.Padding.content)
                    .padding(top = Spacing.sm)
            )
            when (form) {
                AddForm.TRANSACTION -> TransactionTabContent(viewModel = viewModel, onSave = onNavigateBack, onAddAccount = onAddAccount)
                AddForm.SUBSCRIPTION -> SubscriptionTabContent(viewModel = viewModel, onSave = onNavigateBack)
            }
        }
    }
}

@Composable
private fun FinSightScaffoldForAdd(onNavigateBack: () -> Unit, content: @Composable (Modifier) -> Unit) {
    com.finsight.tracker.ui.components.FinSightScaffold(
        title = stringResource(R.string.add_title),
        navigationIcon = {
            IconButton(onClick = onNavigateBack, shapes = IconButtonDefaults.shapes()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.add_back))
            }
        }
    ) { padding -> content(Modifier.fillMaxSize().padding(padding)) }
}
