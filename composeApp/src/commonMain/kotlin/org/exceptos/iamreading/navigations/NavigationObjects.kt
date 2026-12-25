package org.exceptos.iamreading.navigations

import kotlinx.serialization.Serializable

class NavigationObjects {

    @Serializable
    object HomeScreen

    @Serializable
    data class BookListsScreen (
        // BookStatus name: enum route arguments crash on iOS without a custom NavType
        val status: String
    )

    @Serializable
    object AllBooksScreen

    @Serializable
    object AddBookScreen

    @Serializable
    data class BookDetailsScreen (
        val bookId: Int
    )

    @Serializable
    data class BookNotesScreen (
        val bookId: Int
    )

    @Serializable
    data class BookNotesListScreen (
        val bookId: Int
    )

    @Serializable
    object ProfileScreen

}