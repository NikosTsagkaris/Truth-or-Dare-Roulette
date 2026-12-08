package com.ntvelop.truthordareroulette.model

import java.io.Serializable

enum class CommandType {
    TRUTH,
    DARE
}

data class GameCommand(
    val type: CommandType,
    val text: String
) : Serializable
