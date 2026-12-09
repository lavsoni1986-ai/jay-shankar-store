package com.bharatos.jayshankarstore.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.bharatos.jayshankarstore.data.remote.ProductDto
import com.bharatos.jayshankarstore.data.repository.ApiResult
import com.bharatos.jayshankarstore.ui.components.EmptyState
import com.bharatos.jayshankarstore.ui.components.ErrorState
import com.bharatos.jayshankarstore.ui.components.LoadingState
import com.bharatos.jayshankarstore.ui.theme.DeepCopper
import com.bharatos.jayshankarstore.ui.theme.MidnightCharcoal
import com.bharatos.jayshankarstore.ui.theme.MutedCopper
import com.bharatos.jayshankarstore.ui.theme.WarmBorder
import com.bharatos.jayshankarstore.ui.theme.WarmIvory
import com.bharatos.jayshankarstore.ui.theme.WarmSurfaceCard
import com.bharatos.jayshankarstore.ui.theme.WarmSurfaceMuted
import com.bharatos.jayshankarstore.ui.theme.WhatsAppGreen
import com.bharatos.jayshankarstore.ui.viewmodel.StoreViewModel
import com.bharatos.jayshankarstore.util.ShareHelper
import com.bharatos.jayshankarstore.util.WhatsAppHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    slug: String,
    viewModel: StoreViewModel,
    onOpenBasket: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var product by remember(slug) { mutableStateOf<ProductDto?>(null) }
    var isLoading by remember(slug) { mutableStateOf(true) }
    var errorMsg by remember(slug) { mutableStateOf<String?>(null) }
    var retryTick by remember { mutableIntStateOf(0) }

    var showBasketDialog by remember { mutableStateOf(false) }
    var quantityNote by remember { mutableStateOf("1 Parcel") }

    LaunchedEffect(slug, retryTick) {
        isLoading = true
        errorMsg = null
        when (val res = viewModel.fetchProductBySlug(slug)) {
            is ApiResult.Success -> product = res.data
            is ApiResult.Error -> errorMsg = res.message
        }
        isLoading = false
    }

    val isFavFlow = remember(product?.id) {
        product?.let { viewModel.isFavorite(it.id) }
    }
    val isFavorite by (isFavFlow?.collectAsState(initial = false) ?: remember { mutableStateOf(false) })

    Scaffold(
        containerColor = WarmIvory,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = product?.name ?: "उत्पाद विवरण",
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    product?.let { p ->
                        IconButton(onClick = {
                            viewModel.toggleFavorite(p)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (!isFavorite) "पसंदीदा में सेव किया गया / Saved to Favorites"
                                    else "पसंदीदा से हटाया गया / Removed from Favorites"
                                )
                            }
                        }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle favorite",
                                tint = if (isFavorite) MutedCopper else MidnightCharcoal
                            )
                        }
                        IconButton(onClick = { ShareHelper.shareProduct(context, p) }) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share product")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WarmSurfaceCard,
                    titleContentColor = MidnightCharcoal
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading -> LoadingState()
                errorMsg != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ErrorState(message = errorMsg!!, onRetry = { retryTick++ })
                    }
                }
                product == null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            title = "उत्पाद उपलब्ध नहीं है",
                            subtitle = "यह उत्पाद हटाया जा चुका है या उपलब्ध नहीं है।",
                            onAction = onBack,
                            actionLabel = "वापस जाएं / Back"
                        )
                    }
                }
                else -> {
                    val p = product!!
                    val images = p.httpsImages()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .background(WarmSurfaceMuted),
                            contentAlignment = Alignment.Center
                        ) {
                            if (images.isNotEmpty()) {
                                val pagerState = rememberPagerState(pageCount = { images.size })
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize()
                                ) { page ->
                                    SubcomposeAsyncImage(
                                        model = images[page],
                                        contentDescription = p.name,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize(),
                                        error = {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Image,
                                                    contentDescription = null,
                                                    tint = MutedCopper,
                                                    modifier = Modifier.size(48.dp)
                                                )
                                            }
                                        }
                                    )
                                }

                                if (images.size > 1) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        repeat(images.size) { index ->
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (pagerState.currentPage == index) MutedCopper
                                                        else Color.White.copy(alpha = 0.7f)
                                                    )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Icon(
                                    Icons.Outlined.Image,
                                    contentDescription = null,
                                    tint = MutedCopper.copy(alpha = 0.5f),
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(WarmSurfaceCard)
                                .padding(16.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (p.category.isNotBlank()) {
                                    Surface(color = WarmIvory, shape = RoundedCornerShape(999.dp)) {
                                        Text(
                                            text = p.category,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DeepCopper,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (!p.brand.isNullOrBlank()) {
                                    Surface(color = MidnightCharcoal, shape = RoundedCornerShape(999.dp)) {
                                        Text(
                                            text = p.brand,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = WarmIvory,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (p.isWholesale) {
                                    Surface(
                                        color = WarmSurfaceMuted,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(1.dp, WarmBorder)
                                    ) {
                                        Text(
                                            text = "WHOLESALE",
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            if (!p.shortDescription.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = p.shortDescription,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepCopper
                                )
                            }

                            if (!p.description.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = p.description,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            val tags = p.tags.orEmpty().filter { it.isNotBlank() }
                            if (tags.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    tags.forEach { tag ->
                                        Surface(
                                            color = WarmIvory,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, WarmBorder)
                                        ) {
                                            Text(
                                                text = "#$tag",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            if (p.enquiryAvailable) {
                                Button(
                                    onClick = { showBasketDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = MidnightCharcoal),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Outlined.AddShoppingCart, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Enquiry Basket में जोड़ें / Add to Basket")
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = { WhatsAppHelper.openProductEnquiry(context, p) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.Chat, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("WhatsApp पर तुरंत पूछें")
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenBasket,
                                    border = BorderStroke(1.dp, MutedCopper),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Basket देखें")
                                }
                                OutlinedButton(
                                    onClick = { ShareHelper.shareProduct(context, p) },
                                    border = BorderStroke(1.dp, WarmBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share")
                                }
                            }
                        }
                    }

                    if (showBasketDialog) {
                        AlertDialog(
                            onDismissRequest = { showBasketDialog = false },
                            title = { Text("Enquiry Basket में जोड़ें") },
                            text = {
                                Column {
                                    Text(
                                        text = "आवश्यक थोक मात्रा दर्ज करें / Enter wholesale quantity:",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = quantityNote,
                                        onValueChange = { quantityNote = it },
                                        placeholder = { Text("e.g., 2 Dozen / 1 Parcel") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("2 Dozen", "1 Parcel", "5 Pieces", "3 Boxes").forEach { preset ->
                                            SuggestionChip(
                                                onClick = { quantityNote = preset },
                                                label = { Text(preset) }
                                            )
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        viewModel.addOrUpdateBasketItem(p, quantityNote)
                                        showBasketDialog = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Enquiry Basket में जोड़ा गया")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MidnightCharcoal)
                                ) {
                                    Text("जोड़ें / Add")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showBasketDialog = false }) {
                                    Text("रद्द करें / Cancel")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
