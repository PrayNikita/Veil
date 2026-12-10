package io.github.praynikita.veil.common.scripting.bindings

import io.github.praynikita.veil.common.scripting.JSModule
import io.github.praynikita.veil.common.scripting.ScriptRuntime
import io.github.praynikita.veil.common.scripting.type.ModuleInfo

class BindingsContext(
    val moduleInfo: ModuleInfo,
    val runtime: ScriptRuntime,
    val module: JSModule
)