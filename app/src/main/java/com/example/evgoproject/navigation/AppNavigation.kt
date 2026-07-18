package com.example.evgoproject.navigation

import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.evgoproject.screens.detail.DetailActivity
import com.example.evgoproject.screens.search.SearchScreen

@Composable
fun AppNavigation(
    modifier: Modifier,
) {
    val backStack = rememberNavBackStack(Search)
    val activity = LocalActivity.current

    NavDisplay(
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        backStack = backStack,
        entryProvider = entryProvider {
            entry <Search> {
                SearchScreen(
                    modifier = modifier,
                    onCharacterClicked = { character ->
                        activity?.startActivity(
                            Intent(
                                activity,
                                DetailActivity::class.java,
                            ).putExtra(
                                "character_details", character,
                            )
                        )
                    }
                )
            }
        }
    )
}