package com.example.exam.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.exam.ui.viewmodel.AppViewModelProvider
import com.example.exam.ui.viewmodel.TrainerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailsScreen(
    workoutId: Int,
    onBack: () -> Unit,
    viewModel: TrainerViewModel = viewModel(factory = AppViewModelProvider .Factory)
) {
    val workout by viewModel.currentWorkout.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var showEditScreen by remember { mutableStateOf(false) }
    LaunchedEffect(workoutId) {
        viewModel.fetchWorkoutDetails(workoutId)
    }

    if (showEditScreen) {
        EditWorkoutScreen(
            workoutId = workoutId,
            existingWorkout = workout!!,
            onBack = { showEditScreen = false }
        )
    }
    else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Workout Details") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    },
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (error != null) {
                    Column(modifier = Modifier.align(Alignment.Center)) {
                        Text(
                            "Error: You are offline. Please retry.",
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.fetchWorkoutDetails(workoutId) }) {
                            Text("Retry")
                        }
                    }
                } else if (workout != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = workout!!.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("ID: ${workout!!.id}", color = Color.Gray)

                        HorizontalDivider()

                        DetailRow("Name", workout!!.name)
                        DetailRow("Trainer", workout!!.trainer)
                        DetailRow("Description", workout!!.description)
                        DetailRow("Status", workout!!.status)
                        DetailRow("Participants", workout!!.participants.toString())
                        DetailRow("Type", workout!!.type)
                        DetailRow("Duration", workout!!.duration.toString())


                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = { showEditScreen = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Workout")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}