package com.abhinav.kvickly.feature.auth.presentation

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource

@Immutable
data class UiText(
    @param:StringRes val resId: Int,
    val args: List<Any> = emptyList(),
) {
    constructor(@StringRes resId: Int, vararg args: Any) : this(resId, args.toList())

    fun resolve(context: Context): String {
        if (args.isEmpty()) return context.getString(resId)
        val resolvedArgs = args.map { arg ->
            if (arg is UiText) arg.resolve(context) else arg
        }.toTypedArray()
        return context.getString(resId, *resolvedArgs)
    }

    @Composable
    fun asString(): String {
        if (args.isEmpty()) return stringResource(resId)
        val resolvedArgs = args.map { arg ->
            if (arg is UiText) arg.asString() else arg
        }.toTypedArray()
        return stringResource(resId, *resolvedArgs)
    }
}
