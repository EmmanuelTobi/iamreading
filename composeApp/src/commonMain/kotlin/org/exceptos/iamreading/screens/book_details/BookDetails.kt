package org.exceptos.iamreading.screens.book_details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import iamreading.composeapp.generated.resources.Res
import iamreading.composeapp.generated.resources.ic_add
import iamreading.composeapp.generated.resources.ic_arrow_left
import iamreading.composeapp.generated.resources.ic_auto_awesome
import iamreading.composeapp.generated.resources.ic_delete
import iamreading.composeapp.generated.resources.ic_edit
import iamreading.composeapp.generated.resources.ic_info
import iamreading.composeapp.generated.resources.ic_sticky_note
import org.exceptos.iamreading.data.model.BookNotes
import org.exceptos.iamreading.data.model.BookStatus
import org.exceptos.iamreading.themes.AccentGreen
import org.exceptos.iamreading.themes.Primary
import org.exceptos.iamreading.views.BookItem
import org.exceptos.iamreading.screens.note.NoteDetailsBottomSheet
import org.exceptos.iamreading.views.NoteItem
import org.exceptos.iamreading.widgets.TextWidget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetails(
    bookId: Int,
    onNavigateBack: () -> Unit = {},
    onNavigateToBookNotes: (Int) -> Unit = {},
    onNavigateToBookNotesList: (Int) -> Unit = {},
    viewModel: BookDetailsViewModel = remember { BookDetailsViewModel() }
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var currentPage by remember { mutableStateOf("") }
    var selectedNoteForBottomSheet by remember { mutableStateOf<BookNotes?>(null) }

    LaunchedEffect(bookId) {
        viewModel.loadBook(bookId)
        viewModel.loadBookNotes()
    }

    val book by viewModel.book.collectAsState()
    val bookNotes by viewModel.bookNotes.collectAsState()
    val currentBookPage by viewModel.currentPage.collectAsState()
    val averageReadingPace by viewModel.averageReadingPace.collectAsState()

    LaunchedEffect(currentBookPage) {
        currentPage = currentBookPage.toString()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (book?.status) {
                            BookStatus.CURRENTLY_READING.name -> "Reading Progress"
                            BookStatus.FINISHED.name -> "Book Finished"
                            else -> "Book Details"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_left),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_edit),
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_delete),
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Book Info
            item {
                book?.let { currentBook ->
                    BookItem(
                        drawableResource = null,
                        title = currentBook.title,
                        description = currentBook.description,
                        author = currentBook.author,
                        showStatus = false,
                        status = currentBook.status
                    )
                }
            }

            // Smooth Reading Status & Action Section
            item {
                book?.let { currentBook ->

                    val currentStatus = try {
                        BookStatus.valueOf(currentBook.status)
                    } catch (_: Exception) {
                        BookStatus.WANT_TO_READ
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Reading Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Detailed View according to Status
                        when (currentStatus) {
                            BookStatus.WANT_TO_READ -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_info),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "You have not started reading",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        TextWidget(
                                            text = "Ready to start reading this book? Tap the button below to start reading your new added book.",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Button(
                                            onClick = { viewModel.updateBookStatus(BookStatus.CURRENTLY_READING) },
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                            shape = RoundedCornerShape(26.dp)
                                        ) {
                                            Text(
                                                text = "Start Reading",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            BookStatus.CURRENTLY_READING -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Hero Card with progress
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Primary.copy(alpha = 0.08f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(20.dp)
                                        ) {
                                            val currentPageNum = currentBookPage ?: 0
                                            val totalPages = currentBook.totalPages.takeIf { it > 0 } ?: 200
                                            val progress = (currentPageNum.toFloat() / totalPages).coerceIn(0f, 1f)

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${(progress * 100).toInt()}%",
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Currently Reading",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Primary
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            LinearProgressIndicator(
                                                progress = { progress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(4.dp)),
                                                color = Primary,
                                                trackColor = Primary.copy(alpha = 0.15f)
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text(
                                                text = "Page $currentPageNum of $totalPages",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                        }
                                    }

                                }
                            }

                            BookStatus.FINISHED -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = AccentGreen.copy(alpha = 0.08f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_auto_awesome),
                                                contentDescription = null,
                                                tint = AccentGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "Finished Reading 🎉",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AccentGreen
                                            )
                                        }
                                        Text(
                                            text = "Congratulations! You completed reading this book.",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Button(
                                            onClick = { viewModel.updateBookStatus(BookStatus.CURRENTLY_READING) },
                                            modifier = Modifier.fillMaxWidth().height(44.dp),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Re-read Book", fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notes Section
            if (book?.status == BookStatus.CURRENTLY_READING.name || bookNotes.isNotEmpty()) {
                item {
                    Column(

                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row (
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Primary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_sticky_note),
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Notes",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                onClick = { book?.let { onNavigateToBookNotes(it.id) } },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_add),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Add Note", fontWeight = FontWeight.Medium)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                if (bookNotes.isEmpty()) {

                    item {
                        Text(
                            text = "No notes added yet.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                } else {
                    val recentNotes = bookNotes.take(3)
                    itemsIndexed(recentNotes) { index, note ->
                        NoteItem(
                            note = note,
                            showDivider = index < recentNotes.size - 1,
                            onClick = {
                                selectedNoteForBottomSheet = note
                            }
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { book?.let { onNavigateToBookNotesList(it.id) } }
                            ) {
                                Text(
                                    text = if (bookNotes.size > 3) "View More (${bookNotes.size})" else "View All Notes",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Statistics Section
            if (book?.status == BookStatus.CURRENTLY_READING.name || book?.status == BookStatus.FINISHED.name) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Statistics",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Statistics items
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatItem(
                                label = "Total Pages Read",
                                value = "${currentBookPage ?: 0}"
                            )
                            StatItem(
                                label = "Average Reading Pace",
                                value = averageReadingPace
                            )
                        }
                    }
                }
            }

        }

        selectedNoteForBottomSheet?.let { note ->
            NoteDetailsBottomSheet(
                note = note,
                onDismiss = { selectedNoteForBottomSheet = null }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Book") },
                text = { Text("Are you sure you want to delete this book?") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteBook()
                            showDeleteDialog = false
                            onNavigateBack()
                        }
                    ) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
