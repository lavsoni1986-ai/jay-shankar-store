package com.bharatos.jayshankarstore.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.bharatos.jayshankarstore.ui.components.EmptyState
import com.bharatos.jayshankarstore.ui.components.ErrorState
import com.bharatos.jayshankarstore.ui.components.LoadingState
import com.bharatos.jayshankarstore.ui.theme.MidnightCharcoal
import com.bharatos.jayshankarstore.ui.theme.MutedCopper
import com.bharatos.jayshankarstore.ui.theme.WarmBorder
import com.bharatos.jayshankarstore.ui.theme.WarmIvory
import com.bharatos.jayshankarstore.ui.theme.WarmSurfaceCard
import com.bharatos.jayshankarstore.ui.viewmodel.StoreViewModel

@Composable
fun CategoriesBrandsScreen(
    viewModel: StoreViewModel,
    onCategorySelected: (String) -> Unit,
    onBrandSelected: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.ensureHomeLoaded()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WarmSurfaceCard)
                .padding(16.dp)
        ) {
            Text(
                text = "श्रेणियाँ और ब्रांड • Browse",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    label = { Text("श्रेणियाँ (${viewModel.categories.size})") }
                )
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    label = { Text("ब्रांड (${viewModel.brands.size})") }
                )
            }
        }

        if (viewModel.isHomeLoading && viewModel.categories.isEmpty() && viewModel.brands.isEmpty()) {
            LoadingState()
            return
        }

        if (viewModel.homeError != null && viewModel.categories.isEmpty() && viewModel.brands.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ErrorState(message = viewModel.homeError!!, onRetry = { viewModel.loadHome() })
            }
            return
        }

        if (selectedTab == 0) {
            if (viewModel.categories.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(title = "कोई श्रेणी उपलब्ध नहीं है")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(viewModel.categories, key = { it.id }) { cat ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCategorySelected(cat.slug) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmSurfaceCard),
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = cat.nameHindi?.takeIf { it.isNotBlank() } ?: cat.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (cat.isCore) {
                                        Surface(
                                            color = WarmIvory,
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = "प्रमुख श्रेणी",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MutedCopper,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (!cat.description.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = cat.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (viewModel.brands.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(title = "कोई ब्रांड उपलब्ध नहीं है")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(viewModel.brands, key = { it.id }) { brand ->
                        val logoUrl = brand.httpsLogoUrl()
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBrandSelected(brand.slug) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmSurfaceCard),
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MidnightCharcoal,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (logoUrl != null) {
                                            SubcomposeAsyncImage(
                                                model = logoUrl,
                                                contentDescription = brand.name,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(12.dp)),
                                                error = {
                                                    Text(
                                                        text = brand.logoPlaceholder ?: brand.name.take(3).uppercase(),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = WarmIvory
                                                    )
                                                }
                                            )
                                        } else {
                                            Text(
                                                text = brand.logoPlaceholder ?: brand.name.take(3).uppercase(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = WarmIvory
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = brand.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!brand.description.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = brand.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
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
