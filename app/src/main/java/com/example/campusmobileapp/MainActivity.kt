
package com.example.campusmobileapp

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.campusmobileapp.ui.theme.CampusMobileAppTheme

data class Event(
    val id: Int,
    val title: String,
    val category: String,
    val location: String?,
    val capacity: Int,
    val description: String
)

val events = listOf(
    Event(1, "Conférence Kotlin", "TECH", "Salle 204", 30,
        "Une conférence pour découvrir le langage Kotlin et son utilisation dans les applications Android."),
    Event(2, "Atelier Android", "TECH", "Salle 105", 15,
        "Un atelier pour apprendre à créer une application Android avec Kotlin."),
    Event(3, "Tournoi de football", "SPORT", "Gymnase", 20,
        "Un tournoi de football organisé pour les étudiants du campus."),
    Event(4, "Rencontre étudiants", "CAMPUS", null, 40,
        "Une rencontre entre étudiants pour discuter et faire connaissance."),
    Event(5, "Atelier Compose", "TECH", "Salle 301", 0,
        "Un atelier pour découvrir Jetpack Compose et créer des interfaces Android.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusMobileAppTheme {
                EventListScreen(events)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.hello, name),
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CampusMobileAppTheme {
        Greeting("Android")
    }
}

@Composable
fun EventCard(
    event: Event,
    onClick: () -> Unit,
    onBook: () -> Unit,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(event.category)
            }

            Text(event.location ?: stringResource(R.string.location_unknown))

            if (event.capacity == 0) {
                Text(stringResource(R.string.full))
            } else {
                Text(
                    pluralStringResource(
                        R.plurals.available_places,
                        event.capacity,
                        event.capacity
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onFavoriteClick) {
                    Text(
                        if (isFavorite) "★ Favori"
                        else "☆ Ajouter aux favoris"
                    )
                }

                TextButton(
                    onClick = onBook,
                    enabled = event.capacity > 0
                ) {
                    Text(stringResource(R.string.book))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EventCardCompletPreview() {
    CampusMobileAppTheme {
        EventCard(
            event = events[4],
            onClick = {},
            onBook = {},
            isFavorite = false,
            onFavoriteClick = {}
        )
    }
}

@Composable
fun SearchField(
    state: TextFieldState,
    modifier: Modifier = Modifier
) {
    TextField(
        value = state.text.toString(),
        onValueChange = { state.setTextAndPlaceCursorAtEnd(it) },
        modifier = modifier,
        label = { Text("Rechercher") }
    )
}

@Composable
fun CategoryRow(
    categories: List<String>,
    selected: String?,
    onCategorySelect: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onCategorySelect(category) },
                label = { Text(category) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(events: List<Event>) {
    val queryState = rememberTextFieldState()

    var selectedCategory by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var favoriteIds by rememberSaveable {
        mutableStateOf(listOf<Int>())
    }

    val categories = events.map { it.category }.distinct()

    val visibleEvents = events.filter {
        it.title.contains(queryState.text, ignoreCase = true) &&
                (selectedCategory == null || it.category == selectedCategory)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = innerPadding
        ) {
            item {
                Text("Mes favoris : ${favoriteIds.size}")
            }

            item {
                SearchField(
                    state = queryState,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Résultats : ${visibleEvents.size}")
            }

            item {
                CategoryRow(
                    categories = categories,
                    selected = selectedCategory,
                    onCategorySelect = { category ->
                        selectedCategory =
                            if (selectedCategory == category) null else category
                    }
                )
            }

            items(visibleEvents, key = { it.id }) { event ->
                val isFavorite = event.id in favoriteIds

                EventCard(
                    event = event,
                    onClick = {
                        Log.d("Campus", "Clic sur ${event.title}")
                    },
                    onBook = {
                        Log.d("Campus", "Réservation ${event.title}")
                    },
                    isFavorite = isFavorite,
                    onFavoriteClick = {
                        favoriteIds =
                            if (isFavorite) favoriteIds - event.id
                            else favoriteIds + event.id
                    }
                )
            }
        }
    }
}

@Composable
fun EventDetailScreen(
    event: Event,
    onBook: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = stringResource(R.string.event_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )

        Text(
            text = event.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(event.category)
        Text(event.location ?: stringResource(R.string.location_unknown))

        Text(
            text = event.description,
            modifier = Modifier.padding(top = 16.dp)
        )

        TextButton(
            onClick = onBook,
            enabled = event.capacity > 0
        ) {
            Text(stringResource(R.string.book))
        }
    }
}

@Preview(
    name = "Liste - Clair",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_NO
)
@Composable
fun EventListLightPreview() {
    CampusMobileAppTheme(darkTheme = false) {
        EventListScreen(events)
    }
}

@Preview(
    name = "Liste - Sombre",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_YES
)
@Composable
fun EventListDarkPreview() {
    CampusMobileAppTheme(darkTheme = true) {
        EventListScreen(events)
    }
}

@Preview(
    name = "Detail - Clair",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_NO
)
@Composable
fun EventDetailLightPreview() {
    CampusMobileAppTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            EventDetailScreen(event = events[0])
        }
    }
}

@Preview(
    name = "Detail - Sombre",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_YES
)
@Composable
fun EventDetailDarkPreview() {
    CampusMobileAppTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            EventDetailScreen(event = events[0])
        }
    }
}
