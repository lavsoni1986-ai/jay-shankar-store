package com.bharatos.jayshankarstore.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.bharatos.jayshankarstore.data.local.BasketItemEntity
import com.bharatos.jayshankarstore.ui.components.EmptyState
import com.bharatos.jayshankarstore.ui.theme.DeepCopper
import com.bharatos.jayshankarstore.ui.theme.ErrorRed
import com.bharatos.jayshankarstore.ui.theme.MidnightCharcoal
import com.bharatos.jayshankarstore.ui.theme.MutedCopper
import com.bharatos.jayshankarstore.ui.theme.MutedText
import com.bharatos.jayshankarstore.ui.theme.WarmBorder
import com.bharatos.jayshankarstore.ui.theme.WarmIvory
import com.bharatos.jayshankarstore.ui.theme.WarmSurfaceCard
import com.bharatos.jayshankarstore.ui.theme.WarmSurfaceMuted
import com.bharatos.jayshankarstore.ui.theme.WhatsAppGreen
import com.bharatos.jayshankarstore.ui.viewmodel.StoreViewModel
import com.bharatos.jayshankarstore.util.WhatsAppHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SavedBasketScreen(
    viewModel: StoreViewModel,
    onProductClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val basketItems by viewModel.basketItems.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var editingItem by remember { mutableStateOf<BasketItemEntity?>(null) }
    var editingNote by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = WarmIvory,
        topBar = {
            TopAppBar(
                title = { Text("Saved & Enquiry Basket") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WarmSurfaceCard,
                    titleContentColor = MidnightCharcoal
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(color = WarmSurfaceCard, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            label = { Text("Enquiry Basket (${basketItems.size})", maxLines = 1) }
                        )
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            label = { Text("Favorites (${favorites.size})", maxLines = 1) }
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (basketItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                title = "आपकी Enquiry Basket खाली है।",
                                subtitle = "कैटलॉग से उत्पाद चुनें और थोक पूछताछ के लिए बास्केट में जोड़ें।\nYour Enquiry Basket is empty."
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(basketItems, key = { it.productId }) { item ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onProductClick(item.slug) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = WarmSurfaceCard),
                                    border = BorderStroke(1.dp, WarmBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(WarmSurfaceMuted),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (!item.imageUrl.isNullOrBlank()) {
                                                SubcomposeAsyncImage(
                                                    model = item.imageUrl,
                                                    contentDescription = item.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(
                                                    Icons.Outlined.Image,
                                                    contentDescription = null,
                                                    tint = MutedCopper.copy(alpha = 0.6f)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Surface(
                                                color = WarmIvory,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "मात्रा / Qty: ${item.quantityNote}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = DeepCopper,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        IconButton(onClick = {
                                            editingItem = item
                                            editingNote = item.quantityNote
                                        }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Edit quantity note", tint = MidnightCharcoal)
                                        }

                                        IconButton(onClick = { viewModel.removeFromBasket(item.productId) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove item", tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Combined WhatsApp Enquiry Bar
                    Surface(
                        color = WarmSurfaceCard,
                        border = BorderStroke(1.dp, WarmBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Button(
                                onClick = { WhatsAppHelper.openCombinedEnquiry(context, basketItems) },
                                enabled = basketItems.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Chat, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("संयुक्त WhatsApp पूछताछ भेजें (${basketItems.size})")
                            }

                            if (basketItems.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { showClearConfirm = true },
                                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("बास्केट साफ़ करें / Clear Basket", color = ErrorRed)
                                }
                            }
                        }
                    }
                }
            } else {
                if (favorites.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            title = "अभी कोई पसंदीदा उत्पाद सेव नहीं है।",
                            subtitle = "उत्पाद विवरण स्क्रीन पर ❤ बटन दबाकर पसंदीदा उत्पाद सेव करें।\nNo favorite products saved yet."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(favorites, key = { it.productId }) { fav ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onProductClick(fav.slug) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = WarmSurfaceCard),
                                border = BorderStroke(1.dp, WarmBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(WarmSurfaceMuted),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!fav.imageUrl.isNullOrBlank()) {
                                            SubcomposeAsyncImage(
                                                model = fav.imageUrl,
                                                contentDescription = fav.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                Icons.Outlined.Image,
                                                contentDescription = null,
                                                tint = MutedCopper.copy(alpha = 0.6f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = fav.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (fav.category.isNotBlank()) {
                                            Text(
                                                text = fav.category,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = DeepCopper
                                            )
                                        }
                                        if (fav.shortDescription.isNotBlank()) {
                                            Text(
                                                text = fav.shortDescription,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedText,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    IconButton(onClick = { viewModel.removeFavorite(fav.productId) }) {
                                        Icon(
                                            Icons.Outlined.Favorite,
                                            contentDescription = "Remove from favorites",
                                            tint = MutedCopper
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

    editingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("मात्रा संपादित करें / Edit Quantity") },
            text = {
                Column {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editingNote,
                        onValueChange = { editingNote = it },
                        label = { Text("Quantity Note") },
                        placeholder = { Text("e.g., 2 Dozen / 1 Parcel") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("2 Dozen", "1 Parcel", "5 Pieces", "3 Boxes").forEach { preset ->
                            SuggestionChip(
                                onClick = { editingNote = preset },
                                label = { Text(preset) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateBasketQuantityNote(item.productId, editingNote)
                        editingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MidnightCharcoal)
                ) {
                    Text("सेव करें / Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text("रद्द करें / Cancel")
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("बास्केट साफ़ करें? / Clear Basket?") },
            text = { Text("क्या आप Enquiry Basket से सभी ${basketItems.size} उत्पाद हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearBasket()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("हाँ, साफ़ करें / Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("नहीं / Cancel")
                }
            }
        )
    }
}
