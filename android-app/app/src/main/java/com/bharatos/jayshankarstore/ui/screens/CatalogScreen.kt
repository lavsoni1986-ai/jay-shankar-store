package com.bharatos.jayshankarstore.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.bharatos.jayshankarstore.ui.components.EmptyState
import com.bharatos.jayshankarstore.ui.components.ErrorState
import com.bharatos.jayshankarstore.ui.components.LoadingState
import com.bharatos.jayshankarstore.ui.components.ProductCard
import com.bharatos.jayshankarstore.ui.theme.MidnightCharcoal
import com.bharatos.jayshankarstore.ui.theme.MutedCopper
import com.bharatos.jayshankarstore.ui.theme.MutedText
import com.bharatos.jayshankarstore.ui.theme.WarmBorder
import com.bharatos.jayshankarstore.ui.theme.WarmIvory
import com.bharatos.jayshankarstore.ui.theme.WarmSurfaceCard
import com.bharatos.jayshankarstore.ui.viewmodel.StoreViewModel

@Composable
fun CatalogScreen(
    viewModel: StoreViewModel,
    onProductClick: (String) -> Unit
) {
    var localQuery by rememberSaveable(viewModel.searchQuery) { mutableStateOf(viewModel.searchQuery) }

    LaunchedEffect(Unit) {
        viewModel.ensureHomeLoaded()
        viewModel.ensureCatalogLoaded()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory)
    ) {
        // Top Search & Filter Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WarmSurfaceCard)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "उत्पाद कैटलॉग • Catalogue",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = localQuery,
                onValueChange = { localQuery = it },
                placeholder = { Text("खोजें... / Search products") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = MutedCopper) },
                trailingIcon = {
                    if (localQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            localQuery = ""
                            viewModel.applyCatalogFilters(query = "")
                        }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MutedCopper,
                    unfocusedBorderColor = WarmBorder
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { viewModel.applyCatalogFilters(query = localQuery.trim()) }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Category chips
            if (viewModel.categories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = viewModel.selectedCategory == null,
                            onClick = { viewModel.applyCatalogFilters(category = null) },
                            label = { Text("All Categories") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MidnightCharcoal,
                                selectedLabelColor = WarmIvory
                            )
                        )
                    }
                    items(viewModel.categories, key = { it.id }) { cat ->
                        val selected = viewModel.selectedCategory == cat.slug
                        FilterChip(
                            selected = selected,
                            onClick = {
                                viewModel.applyCatalogFilters(category = if (selected) null else cat.slug)
                            },
                            label = { Text(cat.nameHindi?.takeIf { it.isNotBlank() } ?: cat.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MidnightCharcoal,
                                selectedLabelColor = WarmIvory
                            )
                        )
                    }
                }
            }

            // Brand chips
            if (viewModel.brands.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewModel.brands, key = { it.id }) { brand ->
                        val selected = viewModel.selectedBrand == brand.slug
                        FilterChip(
                            selected = selected,
                            onClick = {
                                viewModel.applyCatalogFilters(brand = if (selected) null else brand.slug)
                            },
                            label = { Text(brand.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MutedCopper,
                                selectedLabelColor = WarmSurfaceCard
                            )
                        )
                    }
                }
            }

            if (viewModel.catalogTotal > 0 || viewModel.selectedCategory != null || viewModel.selectedBrand != null || viewModel.searchQuery.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "कुल ${viewModel.catalogTotal} उत्पाद",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    if (viewModel.selectedCategory != null || viewModel.selectedBrand != null || viewModel.searchQuery.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                localQuery = ""
                                viewModel.resetCatalogFilters()
                            },
                            border = BorderStroke(1.dp, WarmBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("साफ़ करें / Reset", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Grid Content
        when {
            viewModel.isCatalogLoading && viewModel.catalogProducts.isEmpty() -> {
                LoadingState()
            }
            viewModel.catalogError != null && viewModel.catalogProducts.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ErrorState(
                        message = viewModel.catalogError!!,
                        onRetry = { viewModel.loadCatalog(reset = true) }
                    )
                }
            }
            viewModel.catalogProducts.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(onAction = {
                        localQuery = ""
                        viewModel.resetCatalogFilters()
                    })
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(viewModel.catalogProducts, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onProductClick(product.slug) }
                        )
                    }

                    if (viewModel.catalogPage < viewModel.catalogTotalPages) {
                        item(span = { GridItemSpan(2) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (viewModel.isCatalogLoadingMore) {
                                    CircularProgressIndicator(
                                        color = MutedCopper,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else {
                                    OutlinedButton(
                                        onClick = { viewModel.loadCatalog(reset = false) },
                                        border = BorderStroke(1.dp, MidnightCharcoal),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("और उत्पाद लोड करें / Load More")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
