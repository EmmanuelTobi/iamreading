package org.exceptos.iamreading.screens.note

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import iamreading.composeapp.generated.resources.Res
import iamreading.composeapp.generated.resources.ic_add
import iamreading.composeapp.generated.resources.ic_arrow_left
import iamreading.composeapp.generated.resources.ic_close
import iamreading.composeapp.generated.resources.ic_sticky_note
import org.exceptos.iamreading.widgets.FloatingSnackbarHost
import org.exceptos.iamreading.widgets.IamReadingTextField
import org.exceptos.iamreading.widgets.TextWidget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookNotes(
    bookId: Int,
    onNavigateBack: () -> Unit = {},
    viewModel: BookNotesViewModel = remember { BookNotesViewModel() }
) {
    val book by viewModel.book.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var noteText by remember { mutableStateOf("") }
    var pageNumber by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }
    var noteTextError by remember { mutableStateOf(false) }
    var pageNumberError by remember { mutableStateOf(false) }

    LaunchedEffect(bookId) {
        viewModel.loadBook(bookId)
    }

    Scaffold(
        snackbarHost = {
            FloatingSnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    TextWidget(
                        text = book?.let { "Add Notes" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = { onNavigateBack() }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_left),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.background,
                content = {
                    Row {
                        Button(
                            onClick = {
                                val isPageEmpty = pageNumber.isBlank() || pageNumber.toIntOrNull() == null
                                val isNoteEmpty = noteText.isBlank()

                                if (isPageEmpty || isNoteEmpty) {
                                    pageNumberError = isPageEmpty
                                    noteTextError = isNoteEmpty

                                    val emptyFields = buildList {
                                        if (isPageEmpty) add("Valid Page Number")
                                        if (isNoteEmpty) add("Note Content")
                                    }

                                    val errorMessage = "Please enter: ${emptyFields.joinToString(", ")}"

                                    coroutineScope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        snackbarHostState.showSnackbar(
                                            message = errorMessage,
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                } else {
                                    viewModel.addBookNote(
                                        description = noteText,
                                        pageNumber = pageNumber.toInt(),
                                        noteImage = selectedImageUri ?: "",
                                        onSuccess = onNavigateBack
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .height(56.dp)
                        ) {
                            TextWidget(
                                text = "Save Note",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.W500
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Image Upload Place View
            Card(
                modifier = Modifier
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        selectedImageUri = if (selectedImageUri == null) {
                            "page_image_attached.jpg"
                        } else null
                    }
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri == null) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_add),
                                contentDescription = "Upload Page Image",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            TextWidget(
                                "Upload the book page",
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_sticky_note),
                                    contentDescription = "Uploaded Page Image",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Column {
                                    Text(
                                        "Page image attached",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        selectedImageUri ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { selectedImageUri = null }) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_close),
                                    contentDescription = "Remove Image",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            IamReadingTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    if (noteTextError && it.isNotBlank()) noteTextError = false
                },
                label = "Write note or thoughts...",
                isError = noteTextError,
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            IamReadingTextField(
                value = pageNumber,
                onValueChange = {
                    pageNumber = it
                    if (pageNumberError && it.isNotBlank()) pageNumberError = false
                },
                label = "Page Number",
                isError = pageNumberError,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}
