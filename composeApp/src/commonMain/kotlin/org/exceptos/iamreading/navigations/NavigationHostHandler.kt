package org.exceptos.iamreading.navigations

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import org.exceptos.iamreading.data.model.BookStatus
import org.exceptos.iamreading.screens.book_details.BookDetails
import org.exceptos.iamreading.screens.book_lists.AddBook
import org.exceptos.iamreading.screens.book_lists.AllBooks
import org.exceptos.iamreading.screens.book_lists.BookLists
import org.exceptos.iamreading.screens.home.Home
import org.exceptos.iamreading.screens.note.BookNotes
import org.exceptos.iamreading.screens.note.BookNotesLists
import org.exceptos.iamreading.screens.profile.Profile

@Composable
fun NavigationHostHandler(navController: NavHostController) {
    NavHost(navController, startDestination = NavigationObjects.HomeScreen) {

        composable<NavigationObjects.HomeScreen> {
            Home(
                onNavigateToBookLists = { status ->
                    navController.navigate(NavigationObjects.BookListsScreen(status.name))
                },
                onNavigateToAddBook = {
                    navController.navigate(NavigationObjects.AddBookScreen)
                },
                onNavigateToBookDetails = { bookId ->
                    navController.navigate(NavigationObjects.BookDetailsScreen(bookId))
                },
                onNavigateToAllBooks = {
                    navController.navigate(NavigationObjects.AllBooksScreen)
                },
                onNavigateToProfile = {
                    navController.navigate(NavigationObjects.ProfileScreen)
                }
            )
        }

        composable<NavigationObjects.ProfileScreen> {
            Profile(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<NavigationObjects.AllBooksScreen> {
            AllBooks(
                onNavigateToAddBook = {
                    navController.navigate(NavigationObjects.AddBookScreen)
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToBookDetails = { bookId ->
                    navController.navigate(NavigationObjects.BookDetailsScreen(bookId))
                }
            )
        }

        composable<NavigationObjects.BookListsScreen> { backStackEntry ->
            BookLists(
                status = BookStatus.valueOf(
                    backStackEntry.toRoute<NavigationObjects.BookListsScreen>().status
                ),
                onNavigateToAddBook = {
                    navController.navigate(NavigationObjects.AddBookScreen)
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToBookDetails = { bookId ->
                    navController.navigate(NavigationObjects.BookDetailsScreen(bookId))
                }
            )
        }

        composable<NavigationObjects.AddBookScreen> {
            AddBook(
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }

        composable<NavigationObjects.BookDetailsScreen> {
            BookDetails(
                bookId = it.toRoute<NavigationObjects.BookDetailsScreen>().bookId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToBookNotes = { bookId ->
                    navController.navigate(NavigationObjects.BookNotesScreen(bookId))
                },
                onNavigateToBookNotesList = { bookId ->
                    navController.navigate(NavigationObjects.BookNotesListScreen(bookId))
                }
            )
        }

        composable<NavigationObjects.BookNotesScreen> {
            BookNotes(
                bookId = it.toRoute<NavigationObjects.BookNotesScreen>().bookId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<NavigationObjects.BookNotesListScreen> {
            BookNotesLists(
                bookId = it.toRoute<NavigationObjects.BookNotesListScreen>().bookId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddNote = { bookId ->
                    navController.navigate(NavigationObjects.BookNotesScreen(bookId))
                }
            )
        }

    }
}