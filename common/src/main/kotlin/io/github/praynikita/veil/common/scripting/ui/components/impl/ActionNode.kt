package io.github.praynikita.veil.common.scripting.ui.components.impl

import io.github.praynikita.veil.common.scripting.ui.components.Node
import io.github.praynikita.veil.common.scripting.ui.components.NodeType

enum class ActionType {
    LAUNCHED,
    DISPOSE
}

class ActionNode(
    val actionType: ActionType,
    val key: Any = Unit,
    val callback: () -> Unit
): Node(NodeType.ACTION)