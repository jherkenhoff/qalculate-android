package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.jherkenhoff.qalculate.R
import com.jherkenhoff.qalculate.ui.theme.QalculateTheme

/**
 * Searchable catalog of everything the calculator knows: functions, units, constants etc.
 *
 * Favorites are not persisted yet, they are forgotten when the sheet closes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogBottomSheet(
    items: List<CatalogItem>,
    onDismissRequest: () -> Unit,
    initialCategory: CatalogCategory = CatalogCategory.ALL,
    onItemClick: (CatalogItem) -> Unit = {},
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = state,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        CatalogContent(
            items = items,
            initialCategory = initialCategory,
            onItemClick = onItemClick,
            onSearchFocus = { scope.launch { state.expand() } },
        )
    }
}

@Composable
private fun CatalogContent(
    items: List<CatalogItem>,
    modifier: Modifier = Modifier,
    initialCategory: CatalogCategory = CatalogCategory.ALL,
    onItemClick: (CatalogItem) -> Unit = {},
    onSearchFocus: () -> Unit = {},
) {
    var query by rememberSaveable { mutableStateOf("") }
    // null means "All"
    var category by rememberSaveable { mutableStateOf(initialCategory) }
    var favoriteNames by remember { mutableStateOf(listOf("sqrt", "m", "c")) }

    val matches = remember(items, query, category) {
        items.filter { item ->
            (category == CatalogCategory.ALL || item.category == category) &&
                (item.title.contains(query, ignoreCase = true) ||
                    item.names.any { it.contains(query, ignoreCase = true) })
        }
    }
    val (favorites, others) = matches.partition { it.name in favoriteNames }

    Column(modifier.fillMaxWidth()) {
        SearchField(
            query,
            onQueryChange = { query = it },
            onFocusChanged = {
                if (it.isFocused) onSearchFocus()
            }
        )
        CategoryChips(category, onCategoryChange = { category = it })

        if (matches.isEmpty()) {
            Text(
                text = stringResource(R.string.catalog_no_results),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(32.dp),
            )
        }

        LazyColumn(Modifier.weight(1f)) {
            listOf(
                R.string.catalog_favorites to favorites,
                R.string.catalog_results to others,
            ).forEach { (header, sectionItems) ->
                if (sectionItems.isNotEmpty()) {
                    item(key = header) { SectionHeader(stringResource(header)) }
                    items(sectionItems, key = { "${it.category}/${it.name}" }) { item ->
                        val favorite = item.name in favoriteNames
                        CatalogRow(
                            item = item,
                            favorite = favorite,
                            onClick = { onItemClick(item) },
                            onFavoriteClick = {
                                favoriteNames = if (favorite) favoriteNames - item.name else favoriteNames + item.name
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onFocusChanged: (FocusState) -> Unit = {},
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.catalog_search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.catalog_clear_search))
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).onFocusChanged(onFocusChanged),
    )
}

@Composable
private fun CategoryChips(selected: CatalogCategory, onCategoryChange: (CatalogCategory) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CatalogCategory.entries.forEach { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onCategoryChange(category) },
                label = { Text(stringResource(category.label)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun CatalogRow(
    item: CatalogItem,
    favorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(item.symbol, fontFamily = FontFamily.Monospace, maxLines = 1)
            }
        },
        headlineContent = { Text(item.title) },
        supportingContent = { Text(item.description, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingContent = {
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (favorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = stringResource(
                        if (favorite) R.string.catalog_remove_favorite else R.string.catalog_add_favorite
                    ),
                    tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

// The content is previewed on its own, because previews do not render the modal sheet
@Preview(name = "Catalog – dark", widthDp = 390, heightDp = 700)
@Composable
private fun CatalogDarkPreview() = QalculateTheme(darkTheme = true) { Surface { CatalogContent(SampleCatalogItems) } }

@Preview(name = "Catalog – light", widthDp = 390, heightDp = 700)
@Composable
private fun CatalogLightPreview() = QalculateTheme(darkTheme = false) { Surface { CatalogContent(SampleCatalogItems) } }
