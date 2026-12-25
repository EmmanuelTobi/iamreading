package org.exceptos.iamreading.screens.book_lists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import org.jetbrains.compose.resources.painterResource
import iamreading.composeapp.generated.resources.Res
import iamreading.composeapp.generated.resources.ic_add
import iamreading.composeapp.generated.resources.ic_arrow_left
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.drop
import org.exceptos.iamreading.data.model.BookStatus
import org.exceptos.iamreading.handlers.ResultHandler
import org.exceptos.iamreading.views.BookItem
import org.exceptos.iamreading.widgets.BottomSheets
import org.exceptos.iamreading.widgets.LoadingView
import org.exceptos.iamreading.widgets.TextWidget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookLists(
    status: BookStatus = BookStatus.WANT_TO_READ,
    onNavigateToAddBook: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onNavigateToBookDetails: (Int) -> Unit = {},
    viewModel: BookListsViewModel = remember {
        BookListsViewModel()
    }
) {

    val openBottomSheet = remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        getScreenTitle(status),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.books.drop(1)
                        onNavigateBack()
                    }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_left),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
            )
        },
        floatingActionButton = {

            if(openBottomSheet.value) {

                BottomSheets(
                    onDismiss = {
                        openBottomSheet.value = false
                        viewModel.books.drop(1)
                        onNavigateBack()
                    },
                    content = {
                        AddBook(
                            onNavigateBack = {
                                viewModel.books.drop(1)
                                onNavigateBack()
                            }
                        )
                    },
                    title = "Add New Book"
                )

            } else {

                FloatingActionButton(
                    onClick = {
                        onNavigateToAddBook()
                    },
                    content = {
                        Row (
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                painter = painterResource(Res.drawable.ic_add),
                                contentDescription = "Add Book",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextWidget(
                                text = "Add Book",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    },
                    shape = RoundedCornerShape(36.dp)
                )

            }

        }
    ) { paddingValues ->

        LaunchedEffect(
            key1 = status,
            block = {
                viewModel.setBookStatus(status)
            }
        )

        val books by viewModel.books.collectAsState()
        books.let { result ->

            when(result) {
                is ResultHandler.Success -> {
                    println(result.data)

                    if(result.data.isEmpty()) {

                        Column (
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TextWidget(
                                text = "No books found",
                                fontSize = 20.sp,
                            )
                        }

                    } else if(result.data.isNotEmpty()) {

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {

                            itemsIndexed(items = result.data) { index, book ->
                                Box(
                                    Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        onNavigateToBookDetails(book.id)
                                    }
                                ) {
                                    BookItem(
                                        imageUrl = book.imageUrl,
                                        drawableResource = null,
                                        title = book.title,
                                        description = book.description,
                                        author = book.author,
                                        status = book.status,
                                        showDescription = false,
                                        showDivider = index < result.data.size - 1
                                    )
                                }
                            }

                        }

                    }

                }
                is ResultHandler.Error -> {
                    println("Error occurred")
                }
                is ResultHandler.Loading -> {
                    LoadingView()
                }
            }

        }

    }
}

private fun getScreenTitle(status: BookStatus): String {
    return when (status) {
        BookStatus.CURRENTLY_READING -> "Currently Reading"
        BookStatus.WANT_TO_READ -> "Want to Read"
        BookStatus.FINISHED -> "Finished Books"
    }
}