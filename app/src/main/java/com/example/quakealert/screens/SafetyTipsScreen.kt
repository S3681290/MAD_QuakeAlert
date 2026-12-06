package com.example.quakealert.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun SafetyTipsScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        ScreenHeader(
            title = "Safety Tips",
            subtitle = "What to do before, during and after an earthquake"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TipCard(
            icon = Icons.Default.Home,
            title = "Before an earthquake",
            tips = listOf(
                "Keep a small emergency bag with water, food, a torch, a first aid kit and a phone charger.",
                "Fix heavy furniture, such as shelves, to the wall.",
                "Choose a safe meeting place for your family.",
                "Learn how to turn off the gas, water and electricity in your home."
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        TipCard(
            icon = Icons.Default.Warning,
            title = "During an earthquake",
            tips = listOf(
                "Drop down on your hands and knees.",
                "Cover your head and neck with your arms. Get under a strong table if there is one.",
                "Hold on until the shaking stops.",
                "Stay away from windows, mirrors and heavy things that can fall.",
                "If you are outside, move to an open place away from buildings, trees and power lines.",
                "If you are driving, stop in a safe place and stay in the car.",
                "Do not use the lift."
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        TipCard(
            icon = Icons.Default.CheckCircle,
            title = "After an earthquake",
            tips = listOf(
                "Expect more shaking, called aftershocks. Drop, cover and hold on again.",
                "Check yourself and other people for injuries and give first aid.",
                "If you smell gas, leave the building and do not use matches or switches.",
                "Use text messages instead of calls, so the phone lines stay free for emergencies.",
                "If you are near the coast and the shaking is strong or long, move to high ground because of a possible tsunami.",
                "Listen to the news and to your local authorities."
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp)) {
                SectionTitle(Icons.Default.Info, "Please remember")
            }
            Text(
                text = "QuakeAlert is an information app. It is not an official early warning system. " +
                        "Always follow the advice of your local emergency services.",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun TipCard(icon: ImageVector, title: String, tips: List<String>) {

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {

            SectionTitle(icon, title)

            Spacer(modifier = Modifier.height(10.dp))

            for (tip in tips) {
                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = tip)
                }
            }
        }
    }
}