package org.exceptos.iamreading.screens.book_lists

import androidx.compose.foundation.background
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
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.launch
import org.exceptos.iamreading.data.model.BookStatus
import org.exceptos.iamreading.widgets.FloatingSnackbarHost
import org.exceptos.iamreading.widgets.IamReadingTextField
import org.exceptos.iamreading.widgets.TextWidget
import iamreading.composeapp.generated.resources.Res
import iamreading.composeapp.generated.resources.ic_add
import iamreading.composeapp.generated.resources.ic_arrow_left

import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import org.exceptos.iamreading.utils.rememberImagePicker
import org.exceptos.iamreading.widgets.ImageSourceBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBook(
    onNavigateBack: () -> Unit = {}
) {

    val bookListViewModel: BookListsViewModel = remember { BookListsViewModel() }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var totalPages by remember { mutableStateOf("") }
    var coverImageUrl by remember { mutableStateOf<String?>(null) }
    var showImageChoiceSheet by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf(BookStatus.WANT_TO_READ) }

    val imagePicker = rememberImagePicker { savedPath ->
        if (savedPath != null) {
            coverImageUrl = savedPath
        }
        showImageChoiceSheet = false
    }

    var titleError by remember { mutableStateOf(false) }
    var authorError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        snackbarHost = {
            FloatingSnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    TextWidget(
                        "Add New Book",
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
                                val isTitleEmpty = title.isBlank()
                                val isAuthorEmpty = author.isBlank()

                                if (isTitleEmpty || isAuthorEmpty) {
                                    titleError = isTitleEmpty
                                    authorError = isAuthorEmpty

                                    val emptyFields = buildList {
                                        if (isTitleEmpty) add("Title")
                                        if (isAuthorEmpty) add("Author")
                                    }

                                    val message = if (emptyFields.size == 1) {
                                        "${emptyFields.first()} cannot be empty"
                                    } else {
                                        "Please fill in the required fields: ${
                                            emptyFields.joinToString(
                                                ", "
                                            )
                                        }"
                                    }
                                    errorMessage = message

                                    coroutineScope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        snackbarHostState.showSnackbar(
                                            message = message,
                                            duration = SnackbarDuration.Short
                                        )
                                    }

                                } else {
                                    bookListViewModel.addBook(
                                        title = title,
                                        author = author,
                                        description = description,
                                        imageUrl = coverImageUrl,
                                        status = selectedStatus,
                                        totalPages = totalPages.toIntOrNull() ?: 0,
                                        currentPage = 0
                                    )

                                    onNavigateBack()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                                .padding(top = 8.dp)
                                .height(56.dp),
                        ) {
                            TextWidget(
                                "Add Book",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onPrimary,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Image cover placeholder
            Box(
                modifier = Modifier
                    .width(170.dp)
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        showImageChoiceSheet = true
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!coverImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = coverImageUrl,
                        contentDescription = "Book Cover",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 26.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_add),
                            contentDescription = "Add Image",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        TextWidget(
                            text = "Add book cover",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            IamReadingTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError && it.isNotBlank()) titleError = false
                },
                label = "Title",
                isError = titleError,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            IamReadingTextField(
                value = author,
                onValueChange = {
                    author = it
                    if (authorError && it.isNotBlank()) authorError = false
                },
                label = "Author",
                isError = authorError,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            IamReadingTextField(
                value = description,
                onValueChange = { description = it },
                label = "Description (optional)",
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            IamReadingTextField(
                value = totalPages,
                onValueChange = { totalPages = it },
                label = "Total Pages (optional)",
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Status selector (similar to BookDetails)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
                    .padding(top = 14.dp)
            ) {
                Text(
                    "Reading Status (can be changed later)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BookStatus.values().forEach { status ->
                        val isSelected = selectedStatus == status
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { selectedStatus = status },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(
                                    alpha = 0.1f
                                ) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedStatus = status }
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = status.name.replace('_', ' '),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showImageChoiceSheet) {
            ImageSourceBottomSheet(
                onDismiss = { showImageChoiceSheet = false },
                onGalleryClick = {
                    imagePicker.launchGallery()
                },
                onCameraClick = {
                    imagePicker.launchCamera()
                },
                onRemoveClick = if (!coverImageUrl.isNullOrBlank()) {
                    {
                        coverImageUrl = null
                        showImageChoiceSheet = false
                    }
                } else null
            )
        }
    }
}

