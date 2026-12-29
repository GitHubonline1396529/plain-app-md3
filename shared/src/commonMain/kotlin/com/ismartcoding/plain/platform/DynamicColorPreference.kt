package com.ismartcoding.plain.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

expect fun readDynamicColorPreference(): Boolean

expect fun writeDynamicColorPreference(enabled: Boolean)

// Fork-only preference. It is intentionally stored outside plain-core's Rust
// preference registry: that registry rejects unknown keys, and this fork does
// not own the plain-core crate. Android uses SharedPreferences; iOS is a stub.
private val dynamicColorState: MutableStateFlow<Boolean> by lazy {
    MutableStateFlow(readDynamicColorPreference())
}

val dynamicColorEnabledFlow: StateFlow<Boolean> get() = dynamicColorState

fun isDynamicColorEnabled(): Boolean = dynamicColorState.value

fun setDynamicColorEnabled(enabled: Boolean) {
    writeDynamicColorPreference(enabled)
    dynamicColorState.value = enabled
}
