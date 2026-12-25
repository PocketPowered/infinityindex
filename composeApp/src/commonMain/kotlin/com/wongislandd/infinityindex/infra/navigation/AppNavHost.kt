package com.wongislandd.infinityindex.infra.navigation

import ID_ARG
import NavigationItem
import NavigationItemType
import ROOT_ENTITY_ARG
import ROOT_ENTITY_ID_ARG
import TITLE_ARG
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.wongislandd.infinityindex.browse.BrowseScreen
import com.wongislandd.infinityindex.browse.InfinityIndexSplashScreen
import com.wongislandd.infinityindex.infra.composables.GenericDetailsScreen
import com.wongislandd.infinityindex.infra.composables.GenericListScreen
import com.wongislandd.infinityindex.infra.composables.RelatedEntityListConfiguration
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.models.network.NetworkCharacter
import com.wongislandd.infinityindex.models.network.NetworkComic
import com.wongislandd.infinityindex.models.network.NetworkCreator
import com.wongislandd.infinityindex.models.network.NetworkEvent
import com.wongislandd.infinityindex.models.network.NetworkSeries
import com.wongislandd.infinityindex.models.network.NetworkStory
import com.wongislandd.infinityindex.settings.SettingsScreen
import com.wongislandd.infinityindex.viewmodels.AllCharactersListViewModel
import com.wongislandd.infinityindex.viewmodels.AllComicsListViewModel
import com.wongislandd.infinityindex.viewmodels.AllCreatorsListViewModel
import com.wongislandd.infinityindex.viewmodels.AllEventsListViewModel
import com.wongislandd.infinityindex.viewmodels.AllSeriesListViewModel
import com.wongislandd.infinityindex.viewmodels.AllStoriesListViewModel
import com.wongislandd.infinityindex.viewmodels.CharacterDetailsViewModel
import com.wongislandd.infinityindex.viewmodels.ComicDetailsViewModel
import com.wongislandd.infinityindex.viewmodels.CreatorDetailsViewModel
import com.wongislandd.infinityindex.viewmodels.EventDetailsViewModel
import com.wongislandd.infinityindex.viewmodels.RelatedCharactersListViewModel
import com.wongislandd.infinityindex.viewmodels.RelatedComicsListViewModel
import com.wongislandd.infinityindex.viewmodels.RelatedCreatorsListViewModel
import com.wongislandd.infinityindex.viewmodels.RelatedEventsListViewModel
import com.wongislandd.infinityindex.viewmodels.RelatedSeriesListViewModel
import com.wongislandd.infinityindex.viewmodels.RelatedStoriesListViewModel
import com.wongislandd.infinityindex.viewmodels.SeriesDetailsViewModel
import com.wongislandd.infinityindex.viewmodels.StoryDetailsViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    startDestination: String = NavigationItem.Browse.route,
) {
    val navController = LocalNavHostController.current
    val pageTurnEnterTransition = slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(235)
    )

    val pageTurnExitTransition = slideOutHorizontally(
        targetOffsetX = { -it },
        animationSpec = tween(235)
    )

    val pageReturnEnterTransition = slideInHorizontally(
        initialOffsetX = { -it },
        animationSpec = tween(235)
    )

    val pageReturnExitTransition = slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(235)
    )

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            pageTurnEnterTransition
        },
        exitTransition = {
            pageTurnExitTransition
        },
        popEnterTransition = {
            pageReturnEnterTransition
        },
        popExitTransition = {
            pageReturnExitTransition
        },
        modifier = modifier
    ) {
        composable("library/recent") { com.wongislandd.infinityindex.browse.LibraryScreen(true) }
        composable("library") { com.wongislandd.infinityindex.browse.LibraryScreen() }
        composable("find/{scope}") { entry ->
            val scope = entry.arguments?.read { getString("scope") }
            com.wongislandd.infinityindex.browse.SearchScreen(EntityType.entries.find { it.name == scope })
        }
        NavigationItem.entries.forEach { navItem ->
            when (navItem.type) {
                NavigationItemType.ALL -> {
                    composable(route = navItem.route) {
                        when (navItem) {
                            NavigationItem.AllComicListScreen -> GenericListScreen<NetworkComic, AllComicsListViewModel>()
                            NavigationItem.AllCreatorListScreen -> GenericListScreen<NetworkCreator, AllCreatorsListViewModel>()
                            NavigationItem.AllCharacterListScreen -> GenericListScreen<NetworkCharacter, AllCharactersListViewModel>()
                            NavigationItem.AllSeriesListScreen -> GenericListScreen<NetworkSeries, AllSeriesListViewModel>()
                            NavigationItem.AllEventListScreen -> GenericListScreen<NetworkEvent, AllEventsListViewModel>()
                            NavigationItem.AllStoriesListScreen -> GenericListScreen<NetworkStory, AllStoriesListViewModel>()
                            else -> throw IllegalStateException()
                        }
                    }
                }

                NavigationItemType.DETAILS -> {
                    composable(
                        route = navItem.route,
                        arguments = listOf(
                            navArgument(ID_ARG) { type = NavType.IntType },
                            navArgument(TITLE_ARG) { type = NavType.StringType; nullable = true }
                        )
                    ) { backStackEntry ->
                        val primaryId = backStackEntry.arguments?.read { getIntOrNull(ID_ARG) }
                            ?: throw IllegalArgumentException("Missing ID argument")
                        val title = backStackEntry.arguments?.read { getStringOrNull(TITLE_ARG) }
                        when (navItem) {
                            NavigationItem.ComicDetailsScreen -> GenericDetailsScreen<ComicDetailsViewModel>(
                                primaryId,
                                title
                            )

                            NavigationItem.CreatorDetailsScreen -> GenericDetailsScreen<CreatorDetailsViewModel>(
                                primaryId,
                                title
                            )

                            NavigationItem.CharacterDetailsScreen -> GenericDetailsScreen<CharacterDetailsViewModel>(
                                primaryId,
                                title
                            )

                            NavigationItem.SeriesDetailsScreen -> GenericDetailsScreen<SeriesDetailsViewModel>(
                                primaryId,
                                title
                            )

                            NavigationItem.EventDetailsScreen -> GenericDetailsScreen<EventDetailsViewModel>(
                                primaryId,
                                title
                            )

                            NavigationItem.StoryDetailsScreen -> GenericDetailsScreen<StoryDetailsViewModel>(
                                primaryId,
                                title
                            )

                            else -> throw IllegalStateException()
                        }
                    }
                }

                NavigationItemType.RELATED -> {
                    composable(
                        route = navItem.route,
                        arguments = listOf(
                            navArgument(ROOT_ENTITY_ARG) { type = NavType.StringType },
                            navArgument(ROOT_ENTITY_ID_ARG) { type = NavType.IntType },
                            navArgument(TITLE_ARG) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val rootEntity = backStackEntry.arguments?.read { getStringOrNull(ROOT_ENTITY_ARG) }
                            ?: throw IllegalArgumentException("Missing root entity argument")
                        val rootEntityId = backStackEntry.arguments?.read { getIntOrNull(ROOT_ENTITY_ID_ARG) }
                            ?: throw IllegalArgumentException("Missing root entity ID argument")
                        val title = backStackEntry.arguments?.read { getStringOrNull(TITLE_ARG) }

                        when (navItem) {
                            NavigationItem.RelatedComicListScreen -> {
                                GenericListScreen<NetworkComic, RelatedComicsListViewModel>(
                                    getConfig(
                                        rootEntity,
                                        rootEntityId,
                                        EntityType.COMICS.name,
                                        title
                                    )
                                )
                            }

                            NavigationItem.RelatedCharactersListScreen -> {
                                GenericListScreen<NetworkCharacter, RelatedCharactersListViewModel>(
                                    getConfig(
                                        rootEntity,
                                        rootEntityId,
                                        EntityType.CHARACTERS.name,
                                        title
                                    )
                                )
                            }

                            NavigationItem.RelatedCreatorsListScreen -> {
                                GenericListScreen<NetworkCreator, RelatedCreatorsListViewModel>(
                                    getConfig(
                                        rootEntity,
                                        rootEntityId,
                                        EntityType.CREATORS.name,
                                        title
                                    )
                                )
                            }

                            NavigationItem.RelatedSeriesListScreen -> {
                                GenericListScreen<NetworkSeries, RelatedSeriesListViewModel>(
                                    getConfig(
                                        rootEntity,
                                        rootEntityId,
                                        EntityType.SERIES.name,
                                        title
                                    )
                                )
                            }

                            NavigationItem.RelatedEventsListScreen -> {
                                GenericListScreen<NetworkEvent, RelatedEventsListViewModel>(
                                    getConfig(
                                        rootEntity,
                                        rootEntityId,
                                        EntityType.EVENTS.name,
                                        title
                                    )
                                )
                            }

                            NavigationItem.RelatedStoriesListScreen -> {
                                GenericListScreen<NetworkStory, RelatedStoriesListViewModel>(
                                    getConfig(
                                        rootEntity,
                                        rootEntityId,
                                        EntityType.STORIES.name,
                                        title
                                    )
                                )
                            }

                            else -> throw IllegalStateException()
                        }
                    }
                }

                NavigationItemType.OTHER -> {
                    composable(route = navItem.route) {
                        when (navItem) {
                            NavigationItem.Splash -> {
                                InfinityIndexSplashScreen()
                            }
                            NavigationItem.Browse -> {
                                BrowseScreen()
                            }
                            NavigationItem.Settings -> {
                                SettingsScreen()
                            }
                            else -> BrowseScreen()
                        }
                    }
                }
            }
        }
    }
}

private fun getConfig(
    rootEntityType: String,
    rootEntityId: Int,
    relatedEntityType: String,
    title: String?
): RelatedEntityListConfiguration {
    return RelatedEntityListConfiguration(
        EntityType.valueOf(rootEntityType),
        rootEntityId,
        EntityType.valueOf(relatedEntityType),
        title
    )
}