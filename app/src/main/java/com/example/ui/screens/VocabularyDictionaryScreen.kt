package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.VocabularyCurriculum
import com.example.data.model.VocabCategory
import com.example.data.model.VocabWord
import com.example.ui.components.SpeakAudioButton
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.ToriiRed
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun VocabularyDictionaryScreen(viewModel: MainViewModel) {
    val savedWordsState by viewModel.savedWordsState.collectAsStateWithLifecycle()
    val savedMap = ((savedWordsState as? DataState.Success)?.data ?: emptyList()).associateBy { it.wordId }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<VocabCategory?>(null) }
    var onlyFavorites by remember { mutableStateOf(false) }

    val filteredWords = remember(searchQuery, selectedCategory, onlyFavorites, savedMap) {
        VocabularyCurriculum.allWords.filter { w ->
            val matchesCat = selectedCategory == null || w.category == selectedCategory
            val matchesFav = !onlyFavorites || savedMap[w.id]?.favorite == true
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                w.japanese.lowercase().contains(q) ||
                w.hiragana.lowercase().contains(q) ||
                w.romaji.lowercase().contains(q) ||
                w.hindiMeaning.lowercase().contains(q) ||
                w.englishMeaning.lowercase().contains(q)
            matchesCat && matchesFav && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Japanese Vocabulary Dictionary (शब्दकोश)", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "Expandable curated dictionary (${VocabularyCurriculum.allWords.size} verified JLPT N5–N1 words across 16 categories with audio & Spaced Repetition).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Japanese, Romaji, Hindi, English...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search dictionary") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("vocab_search_input")
            )
        }

        // Category + Favorites filters
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites },
                        label = { Text("Favorites ♥") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All 16 Categories") }
                    )
                }
                items(VocabCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text("${cat.title} (${cat.hindiTitle})") }
                    )
                }
            }
        }

        if (filteredWords.isEmpty()) {
            item {
                Text(
                    "No words matched your filter. Try clearing search or selecting another category.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(filteredWords, key = { it.id }) { word ->
                val saved = savedMap[word.id]
                VocabWordCard(
                    word = word,
                    isFavorite = saved?.favorite == true,
                    mastery = saved?.masteryLevel ?: 0,
                    onSpeak = { viewModel.speechEngine.speakJapanese(it) },
                    onToggleFavorite = { viewModel.toggleFavoriteWord(word.id, saved?.favorite == true) },
                    onMarkRemembered = { viewModel.recordWordReview(word.id, true) },
                    onMarkForgot = { viewModel.recordWordReview(word.id, false) }
                )
            }
        }
    }
}

@Composable
private fun VocabWordCard(
    word: VocabWord,
    isFavorite: Boolean,
    mastery: Int,
    onSpeak: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onMarkRemembered: () -> Unit,
    onMarkForgot: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().testTag("vocab_card_${word.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(word.japanese, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(word.jlptLevel.label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Text("${word.hiragana}  •  ${word.romaji}", style = MaterialTheme.typography.bodySmall, color = ToriiRed)
                    Text("हिंदी: ${word.hindiMeaning}  |  EN: ${word.englishMeaning}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("fav_${word.id}")) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite word",
                            tint = if (isFavorite) SakuraPink else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SpeakAudioButton(word.japanese, onSpeak)
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(word.exampleJp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("${word.exampleRomaji} — ${word.exampleHindi}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SRS Mastery: $mastery/5", style = MaterialTheme.typography.labelSmall, color = MatchaGreen)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onMarkForgot, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                        Text("Need Review", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(onClick = onMarkRemembered, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                        Text("I Know This ✓", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
