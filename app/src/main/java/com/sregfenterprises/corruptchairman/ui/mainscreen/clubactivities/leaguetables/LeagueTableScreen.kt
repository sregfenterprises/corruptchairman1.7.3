package com.sregfenterprises.corruptchairman.ui.mainscreen.clubactivities.leaguetables

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sregfenterprises.corruptchairman.data.FixtureRepository
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Fixture

private const val TAG = "LEAGUE_TABLE_SCREEN"

@Composable
fun LeagueTableScreen(
    leagueName: String,
    fixtureRepository: FixtureRepository,
    onBack: () -> Unit
) {
    val trimmedLeague = leagueName.trim()

    var fixtures by remember { mutableStateOf<List<Fixture>>(emptyList()) }
    var leagueTable by remember { mutableStateOf<List<Club>>(emptyList()) }

    // Load only THIS league's fixtures
    LaunchedEffect(trimmedLeague) {
        fixtureRepository.getFixturesByLeague(trimmedLeague).collect { list ->
            fixtures = list
            Log.d(TAG, "Loaded fixtures (${list.size})")

            if (list.isNotEmpty()) {
                val clubsFromFixtures = list
                    .flatMap { listOf(it.homeTeam, it.awayTeam) }
                    .distinct()
                    .map { name -> Club(name = name) }

                val table = LeagueTableGenerator.updateLeagueTable(
                    fixtures = list,
                    clubs = clubsFromFixtures
                )

                Log.d(TAG, "League table generated (${table.size}) entries.")
                leagueTable = table
            } else {
                leagueTable = emptyList()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
        Spacer(Modifier.height(16.dp))

        Text(
            text = leagueName,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(16.dp))

        if (leagueTable.isEmpty()) {
            Text("No fixtures found.")
        } else {
            // Header row
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Pos", modifier = Modifier.width(32.dp))
                Text("Club", modifier = Modifier.weight(1f))
                Text("P", modifier = Modifier.width(24.dp))
                Text("W", modifier = Modifier.width(24.dp))
                Text("D", modifier = Modifier.width(24.dp))
                Text("L", modifier = Modifier.width(24.dp))
                Text("GF", modifier = Modifier.width(32.dp))
                Text("GA", modifier = Modifier.width(32.dp))
                Text("GD", modifier = Modifier.width(32.dp))
                Text("Pts", modifier = Modifier.width(40.dp))
            }
            Spacer(Modifier.height(8.dp))

            LazyColumn {
                itemsIndexed(leagueTable) { index, club ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}.", modifier = Modifier.width(32.dp))
                        Text(club.name, modifier = Modifier.weight(1f))
                        Text("${club.played}", modifier = Modifier.width(24.dp))
                        Text("${club.won}", modifier = Modifier.width(24.dp))
                        Text("${club.drawn}", modifier = Modifier.width(24.dp))
                        Text("${club.lost}", modifier = Modifier.width(24.dp))
                        Text("${club.goalsFor}", modifier = Modifier.width(32.dp))
                        Text("${club.goalsAgainst}", modifier = Modifier.width(32.dp))
                        Text("${club.goalsFor - club.goalsAgainst}", modifier = Modifier.width(32.dp))
                        Text("${club.points}", modifier = Modifier.width(40.dp))
                    }
                }
            }
        }
    }
}
