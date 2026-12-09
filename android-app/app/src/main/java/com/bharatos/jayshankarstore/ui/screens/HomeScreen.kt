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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bharatos.jayshankarstore.ui.components.ErrorState
import com.bharatos.jayshankarstore.ui.components.LoadingState
import com.bharatos.jayshankarstore.ui.components.ProductCard
import com.bharatos.jayshankarstore.ui.theme.Graphite
import com.bharatos.jayshankarstore.ui.theme.MidnightCharcoal
import com.bharatos.jayshankarstore.ui.theme.MutedCopper
import com.bharatos.jayshankarstore.ui.theme.SoftBeige
import com.bharatos.jayshankarstore.ui.theme.WarmAmberCopper
import com.bharatos.jayshankarstore.ui.theme.WarmBorder
import com.bharatos.jayshankarstore.ui.theme.WarmIvory
import com.bharatos.jayshankarstore.ui.theme.WarmSurfaceCard
import com.bharatos.jayshankarstore.ui.theme.WhatsAppGreen
import com.bharatos.jayshankarstore.ui.viewmodel.StoreViewModel
import com.bharatos.jayshankarstore.util.WhatsAppHelper

@Composable
fun HomeScreen(
    viewModel: StoreViewModel,
    onSearchSubmit: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onBrandClick: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onOpenCatalog: () -> Unit
) {
    val context = LocalContext.current
    var searchText by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.ensureHomeLoaded()
    }

    if (viewModel.isHomeLoading && viewModel.featuredProducts.isEmpty() && viewModel.categories.isEmpty()) {
        LoadingState()
        return
    }

    if (viewModel.homeError != null && viewModel.featuredProducts.isEmpty() && viewModel.categories.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            ErrorState(message = viewModel.homeError!!, onRetry = { viewModel.loadHome() })
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Store Header Hero Banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightCharcoal)
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Surface(
                    color = Graphite,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, MutedCopper.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "WHOLESALE • SHAHDOL (MP)",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmAmberCopper,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Jay Shankar Readymade Store",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "थोक रेडीमेड और होजरी व्यापार केंद्र • Hosiery, Sarees, Rainwear & Seasonal",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftBeige
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Search bar
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("उत्पाद या ब्रांड खोजें... / Search products") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = MutedCopper) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = WarmSurfaceCard,
                        unfocusedContainerColor = WarmSurfaceCard,
                        focusedBorderColor = MutedCopper,
                        unfocusedBorderColor = WarmBorder
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (searchText.isNotBlank()) onSearchSubmit(searchText.trim())
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { WhatsAppHelper.openGeneralEnquiry(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp पूछताछ", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenCatalog,
                        border = BorderStroke(1.dp, MutedCopper),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("कैटलॉग देखें", color = WarmIvory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = WarmAmberCopper,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Popular Categories
        if (viewModel.categories.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(top = 18.dp)) {
                    Text(
                        text = "प्रमुख श्रेणियाँ • Categories",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(viewModel.categories, key = { it.id }) { category ->
                            Surface(
                                color = WarmSurfaceCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WarmBorder),
                                modifier = Modifier.clickable { onCategoryClick(category.slug) }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = category.nameHindi?.takeIf { it.isNotBlank() } ?: category.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Brand Shortcuts
        if (viewModel.brands.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(top = 18.dp)) {
                    Text(
                        text = "ब्रांड संग्रह • Brands",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(viewModel.brands, key = { it.id }) { brand ->
                            Surface(
                                color = MidnightCharcoal,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.clickable { onBrandClick(brand.slug) }
                            ) {
                                Text(
                                    text = brand.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmIvory,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Products (2-column pairs)
        if (viewModel.featuredProducts.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "मुख्य उत्पाद • Featured",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "सभी देखें →",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedCopper,
                        modifier = Modifier
                            .clickable(onClick = onOpenCatalog)
                            .padding(4.dp)
                    )
                }
            }

            val rows = viewModel.featuredProducts.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProductCard(
                        product = pair[0],
                        onClick = { onProductClick(pair[0].slug) },
                        modifier = Modifier.weight(1f)
                    )
                    if (pair.size > 1) {
                        ProductCard(
                            product = pair[1],
                            onClick = { onProductClick(pair[1].slug) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
