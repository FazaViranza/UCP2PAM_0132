package com.example.ucp2pam_0132.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.ucp2pam_0132.R

@Composable
fun DashboardScreen(
    username: String,
    totalHewan: Int,
    onManageHewan: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding)),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = stringResource(R.string.dashboard_greeting, username),
            style = MaterialTheme.typography.headlineMedium,
            color = colorResource(R.color.ternakku_primary)
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_small)
            )
        )

        Text(
            text = stringResource(R.string.dashboard_subtitle),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_extra_large)
            )
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.ternakku_primary)
            )
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.card_padding)
                )
            ) {
                Text(
                    text = stringResource(R.string.total_hewan_label),
                    color = colorResource(R.color.ternakku_on_primary),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.spacing_small)
                    )
                )

                Text(
                    text = totalHewan.toString(),
                    color = colorResource(R.color.ternakku_on_primary),
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        Button(
            onClick = onManageHewan,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            Text(stringResource(R.string.manage_hewan_button))
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            Text(stringResource(R.string.logout_button))
        }
    }
}
