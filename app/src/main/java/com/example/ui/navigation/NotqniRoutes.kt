package com.example.ui.navigation

object NotqniRoutes {
    const val DASHBOARD = "dashboard"
    const val PROFILES = "profiles"
    const val ASSESSMENT = "assessment"
    const val SPEECH_TRAINING = "speech_training"
    const val LANGUAGE_DEV = "language_dev"
    const val PHONEMES = "phonemes"
    const val STUTTERING = "stuttering"
    const val AUDITORY = "auditory"
    const val PHONOLOGICAL = "phonological"
    const val GAMES = "games"
    const val GAME_PLAY = "game_play/{gameId}"
    const val STORIES = "stories"
    const val PROGRESS = "progress"
    const val PARENT_GUIDE = "parent_guide"

    fun gamePlayRoute(gameId: Int): String = "game_play/$gameId"
}
