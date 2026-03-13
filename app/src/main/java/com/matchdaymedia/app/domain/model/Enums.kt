package com.matchdaymedia.app.domain.model

enum class MatchStatus {
    UPCOMING,
    LIVE,
    FINISHED,
}

enum class EventType {
    KICK_OFF,
    GOAL,
    SUBSTITUTION,
    YELLOW_CARD,
    RED_CARD,
    HALF_TIME,
    FULL_TIME,
    MAN_OF_THE_MATCH,
    CUSTOM,
}

enum class GraphicType {
    STARTING_XI,
    KICK_OFF,
    GOAL,
    SUBSTITUTION,
    YELLOW_CARD,
    RED_CARD,
    HALF_TIME,
    FULL_TIME,
    MAN_OF_THE_MATCH,
    RESULT_UPDATE,
    LEAGUE_TABLE,
}

enum class AspectRatioType(val width: Int, val height: Int) {
    SQUARE(1080, 1080),
    PORTRAIT(1080, 1350),
    STORY(1080, 1920),
}

enum class TeamSide {
    HOME,
    AWAY,
}

