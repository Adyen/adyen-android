/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 11/12/2026.
 */

package com.adyen.checkout.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiArrayType
import com.intellij.psi.PsiClassType
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiPrimitiveType
import com.intellij.psi.PsiType
import com.intellij.psi.PsiTypeParameter
import com.intellij.psi.PsiWildcardType
import com.intellij.psi.util.PsiUtil
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UCallableReferenceExpression
import org.jetbrains.uast.UExpression
import org.jetbrains.uast.ULambdaExpression
import org.jetbrains.uast.UReturnExpression
import org.jetbrains.uast.getParentOfType
import org.jetbrains.uast.visitor.AbstractUastVisitor

internal val NOT_BUNDLE_SAVEABLE_ISSUE = Issue.create(
    id = "NotBundleSaveable",
    briefDescription = "Value can't be saved in a Bundle",
    explanation = """
        Lazy layout and pager keys, and rememberSaveable values without a custom saver, are saved in a Bundle, so they
         have to be a type a Bundle supports, such as a String, primitive, enum, Parcelable or Serializable. Otherwise
         saving the state crashes.
    """.trimIndent().replace(Regex("(\n*)\n"), "$1"),
    implementation = Implementation(NotBundleSaveableDetector::class.java, Scope.JAVA_FILE_SCOPE),
    category = Category.CORRECTNESS,
    priority = 7,
    severity = Severity.ERROR,
)

internal class NotBundleSaveableDetector : Detector(), SourceCodeScanner {

    override fun getApplicableMethodNames(): List<String> = listOf(
        "item",
        "items",
        "itemsIndexed",
        "stickyHeader",
        "HorizontalPager",
        "VerticalPager",
        REMEMBER_SAVEABLE,
    )

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        val packageName = context.evaluator.getPackage(method)?.qualifiedName ?: return
        val argumentsByName = context.evaluator.computeArgumentMapping(node, method)
            .entries
            .associate { (argument, parameter) -> parameter.name to argument }

        when {
            method.name == REMEMBER_SAVEABLE && packageName == SAVEABLE_PACKAGE ->
                checkRememberSaveable(context, node, argumentsByName)

            packageName.startsWith(LAZY_PACKAGE) || packageName == PAGER_PACKAGE ->
                argumentsByName[KEY_PARAMETER]?.let { checkKey(context, it) }
        }
    }

    // Without a saver the value goes through autoSaver, which saves the value of a MutableState rather than the state.
    private fun checkRememberSaveable(
        context: JavaContext,
        node: UCallExpression,
        argumentsByName: Map<String, UExpression>,
    ) {
        if (SAVER_PARAMETERS.any { it in argumentsByName }) return
        val returnType = node.getExpressionType() ?: return
        val type = PsiUtil.substituteTypeParameter(returnType, MUTABLE_STATE, 0, false) ?: returnType
        if (isSaveable(context, type) == false) {
            context.report(
                NOT_BUNDLE_SAVEABLE_ISSUE,
                node,
                context.getCallLocation(node, includeReceiver = false, includeArguments = false),
                "Value of type ${type.presentableText} can't be saved in a Bundle, pass a saver or use a String, " +
                    "primitive, enum, Parcelable or Serializable",
            )
        }
    }

    private fun checkKey(context: JavaContext, key: UExpression) {
        keyValues(key).forEach { value ->
            val type = value.getExpressionType() ?: return@forEach
            if (isSaveable(context, type) == false) {
                context.report(
                    NOT_BUNDLE_SAVEABLE_ISSUE,
                    value,
                    context.getLocation(value),
                    "Key of type ${type.presentableText} can't be saved in a Bundle, use a String, primitive, enum, " +
                        "Parcelable or Serializable",
                )
            }
        }
    }

    // A key lambda is checked by what it returns, a function reference can't be resolved to a type so it is skipped.
    private fun keyValues(key: UExpression): List<UExpression> = when (key) {
        is ULambdaExpression -> returnedValues(key)
        is UCallableReferenceExpression -> emptyList()
        else -> listOf(key)
    }

    private fun returnedValues(lambda: ULambdaExpression): List<UExpression> {
        val values = mutableListOf<UExpression>()
        lambda.body.accept(
            object : AbstractUastVisitor() {
                override fun visitReturnExpression(node: UReturnExpression): Boolean {
                    if (node.getParentOfType<ULambdaExpression>(strict = true) == lambda) {
                        node.returnExpression?.let(values::add)
                    }
                    return super.visitReturnExpression(node)
                }
            },
        )
        return values
    }

    /**
     * Whether a value of [type] can be saved to a Bundle, or null when that can't be told from the type alone, such
     * as for `Any` or a type parameter.
     */
    private fun isSaveable(context: JavaContext, type: PsiType): Boolean? = when (type) {
        is PsiPrimitiveType -> true
        is PsiArrayType -> isSaveable(context, type.componentType)
        is PsiWildcardType -> type.bound?.let { isSaveable(context, it) }
        is PsiClassType -> isClassSaveable(context, type)
        else -> null
    }

    private fun isClassSaveable(context: JavaContext, type: PsiClassType): Boolean? {
        val psiClass = type.resolve() ?: return null
        val qualifiedName = psiClass.qualifiedName
        val evaluator = context.evaluator
        val isSaveableClass = SAVEABLE_SUPERTYPES.any { evaluator.inheritsFrom(psiClass, it, false) }
        // A Serializable collection still fails to save when its elements can't be, so the elements decide too. They
        // are resolved as seen from the collection interface, which also covers subclasses that fix the element type.
        val collection = COLLECTION_TYPE_PARAMETERS.entries.firstOrNull { (collectionName, _) ->
            evaluator.inheritsFrom(psiClass, collectionName, false)
        }
        return when {
            psiClass is PsiTypeParameter || qualifiedName == OBJECT -> null
            // The implementation behind a collection interface is unknown, and in practice a Serializable stdlib one.
            collection != null && (psiClass.isInterface || isSaveableClass) -> collection.value
                .map { index ->
                    PsiUtil.substituteTypeParameter(type, collection.key, index, false)?.let { isSaveable(context, it) }
                }
                .combine()

            qualifiedName == CHAR_SEQUENCE || psiClass.isEnum -> true
            collection == null && isSaveableClass -> true
            else -> false
        }
    }

    private fun List<Boolean?>.combine(): Boolean? = when {
        any { it == false } -> false
        any { it == null } -> null
        else -> true
    }

    companion object {
        private const val LAZY_PACKAGE = "androidx.compose.foundation.lazy"
        private const val PAGER_PACKAGE = "androidx.compose.foundation.pager"
        private const val SAVEABLE_PACKAGE = "androidx.compose.runtime.saveable"
        private const val REMEMBER_SAVEABLE = "rememberSaveable"
        private const val MUTABLE_STATE = "androidx.compose.runtime.MutableState"
        private val SAVER_PARAMETERS = listOf("saver", "stateSaver")
        private const val KEY_PARAMETER = "key"
        private const val OBJECT = "java.lang.Object"
        private const val CHAR_SEQUENCE = "java.lang.CharSequence"
        private val COLLECTION_TYPE_PARAMETERS = mapOf(
            "java.util.Collection" to listOf(0),
            "java.util.Map" to listOf(0, 1),
        )
        private val SAVEABLE_SUPERTYPES = listOf("android.os.Parcelable", "java.io.Serializable")
    }
}
