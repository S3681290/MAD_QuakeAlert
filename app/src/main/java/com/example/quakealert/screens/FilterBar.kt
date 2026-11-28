package com.example.quakealert.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quakealert.data.SizeFilter
import com.example.quakealert.data.TimeFilter
import com.example.quakealert.viewmodel.QuakeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBar(viewModel: QuakeViewModel) {

    Column {

        // first row, the size filter
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (option in SizeFilter.entries) {
                FilterChip(
                    selected = viewModel.selectedSize == option,
                    onClick = { viewModel.changeSizeFilter(option) },
                    label = { Text(option.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // second row, the time filter
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (option in TimeFilter.entries) {
                FilterChip(
                    selected = viewModel.selectedTime == option,
                    onClick = { viewModel.changeTimeFilter(option) },
                    label = { Text(option.label) }
                )
            }
        }
    }
}