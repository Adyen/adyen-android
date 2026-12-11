package com.adyen.checkout.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestLintResult
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import org.junit.Test

internal class NotBundleSaveableTest {

    @Test
    fun whenItemKeyIsNotSaveable_thenIssueIsDetected() {
        check(
            """
            package test

            import androidx.compose.foundation.lazy.LazyListScope

            class PlainKey

            fun LazyListScope.content() {
                item(key = PlainKey()) {}
            }
            """,
        ).expect(
            """
            src/test/Test.kt:8: Error: Key of type PlainKey can't be saved in a Bundle, use a String, primitive, enum, Parcelable or Serializable [NotBundleSaveable]
                item(key = PlainKey()) {}
                           ~~~~~~~~~~
            1 errors, 0 warnings
            """,
        )
    }

    @Test
    fun whenStickyHeaderKeyIsNotSaveable_thenIssueIsDetected() {
        check(
            """
            package test

            import androidx.compose.foundation.lazy.LazyListScope

            class PlainKey

            fun LazyListScope.content(key: PlainKey) {
                stickyHeader(key = key) {}
            }
            """,
        ).expect(
            """
            src/test/Test.kt:8: Error: Key of type PlainKey can't be saved in a Bundle, use a String, primitive, enum, Parcelable or Serializable [NotBundleSaveable]
                stickyHeader(key = key) {}
                                   ~~~
            1 errors, 0 warnings
            """,
        )
    }

    @Test
    fun whenItemsKeyLambdaReturnsNotSaveable_thenIssueIsDetected() {
        check(
            """
            package test

            import androidx.compose.foundation.lazy.LazyListScope
            import androidx.compose.foundation.lazy.items
            import androidx.compose.foundation.lazy.itemsIndexed

            class PlainKey
            class Item(val key: PlainKey)

            fun LazyListScope.content(list: List<Item>) {
                items(list, key = { it.key }) {}
                itemsIndexed(list, key = { _, item -> item.key }) { _, _ -> }
            }
            """,
        ).expect(
            """
            src/test/Test.kt:11: Error: Key of type PlainKey can't be saved in a Bundle, use a String, primitive, enum, Parcelable or Serializable [NotBundleSaveable]
                items(list, key = { it.key }) {}
                                    ~~~~~~
            src/test/Test.kt:12: Error: Key of type PlainKey can't be saved in a Bundle, use a String, primitive, enum, Parcelable or Serializable [NotBundleSaveable]
                itemsIndexed(list, key = { _, item -> item.key }) { _, _ -> }
                                                      ~~~~~~~~
            2 errors, 0 warnings
            """,
        )
    }

    @Test
    fun whenGridItemKeyIsNotSaveable_thenIssueIsDetected() {
        check(
            """
            package test

            import androidx.compose.foundation.lazy.grid.LazyGridScope

            class PlainKey

            fun LazyGridScope.content() {
                item(key = PlainKey()) {}
            }
            """,
        ).expect(
            """
            src/test/Test.kt:8: Error: Key of type PlainKey can't be saved in a Bundle, use a String, primitive, enum, Parcelable or Serializable [NotBundleSaveable]
                item(key = PlainKey()) {}
                           ~~~~~~~~~~
            1 errors, 0 warnings
            """,
        )
    }

    @Test
    fun whenPagerKeyLambdaReturnsNotSaveable_thenIssueIsDetected() {
        check(
            """
            package test

            import androidx.compose.foundation.pager.HorizontalPager
            import androidx.compose.foundation.pager.VerticalPager

            class PlainKey

            fun content(keys: List<PlainKey>) {
                HorizontalPager(state = Unit, key = { keys[it] }) {}
                VerticalPager(state = Unit, key = { keys[it] }) {}
            }
            """,
        ).expect(
            """
            src/test/Test.kt:9: Error: Key of type PlainKey can't be saved in a Bundle, use a String, primitive, enum, Parcelable or Serializable [NotBundleSaveable]
                HorizontalPager(state = Unit, key = { keys[it] }) {}
                                                      ~~~~~~~~
            src/test/Test.kt:10: Error: Key of type PlainKey can't be saved in a Bundle, use a String, primitive, enum, Parcelable or Serializable [NotBundleSaveable]
                VerticalPager(state = Unit, key = { keys[it] }) {}
                                                    ~~~~~~~~
            2 errors, 0 warnings
            """,
        )
    }

    @Test
    fun whenKeysAreSaveable_thenNoIssueIsDetected() {
        check(
            """
            package test

            import android.os.Parcelable
            import androidx.compose.foundation.lazy.LazyListScope
            import androidx.compose.foundation.lazy.items
            import java.io.Serializable

            enum class EnumKey { A }
            class ParcelableKey : Parcelable
            class SerializableKey : Serializable
            class Item(val id: String, val parcelableKey: ParcelableKey?)

            fun LazyListScope.content(list: List<Item>, nullableId: Long?) {
                item(key = "header") {}
                item(key = 1) {}
                item(key = nullableId) {}
                item(key = EnumKey.A) {}
                item(key = SerializableKey()) {}
                item(key = intArrayOf(1)) {}
                item(key = listOf("a", "b")) {}
                item {}
                items(list, key = { it.id }) {}
                items(list, key = { it.parcelableKey ?: it.id }) {}
                items(list) {}
            }
            """,
        ).expectClean()
    }

    @Test
    fun whenKeyTypeIsUnknown_thenNoIssueIsDetected() {
        check(
            """
            package test

            import androidx.compose.foundation.lazy.LazyListScope
            import androidx.compose.foundation.lazy.items

            fun <K> LazyListScope.content(anyKey: Any, genericKey: K, list: List<K>) {
                item(key = anyKey) {}
                item(key = genericKey) {}
                items(list, key = { it }) {}
            }
            """,
        ).expectClean()
    }

    @Test
    fun whenLookAlikeFunctionIsCalled_thenNoIssueIsDetected() {
        check(
            """
            package test

            class PlainKey

            fun item(key: Any?, content: () -> Unit) = content()

            fun content() {
                item(key = PlainKey()) {}
            }
            """,
        ).expectClean()
    }

    private fun check(source: String): TestLintResult = lint()
        .files(*STUBS, kotlin("src/test/Test.kt", source).indented())
        .issues(NOT_BUNDLE_SAVEABLE_ISSUE)
        .allowMissingSdk()
        .run()

    companion object {

        private val STUBS: Array<TestFile> = arrayOf(
            kotlin(
                """
                package android.os

                interface Parcelable
                """,
            ).indented(),
            kotlin(
                """
                package androidx.compose.foundation.lazy

                interface LazyListScope {
                    fun item(key: Any? = null, contentType: Any? = null, content: () -> Unit)
                    fun items(count: Int, key: ((index: Int) -> Any)? = null, itemContent: (Int) -> Unit)
                    fun stickyHeader(key: Any? = null, contentType: Any? = null, content: () -> Unit)
                }

                fun <T> LazyListScope.items(
                    items: List<T>,
                    key: ((item: T) -> Any)? = null,
                    itemContent: (item: T) -> Unit,
                ) = Unit

                fun <T> LazyListScope.itemsIndexed(
                    items: List<T>,
                    key: ((index: Int, item: T) -> Any)? = null,
                    itemContent: (index: Int, item: T) -> Unit,
                ) = Unit
                """,
            ).indented(),
            kotlin(
                """
                package androidx.compose.foundation.lazy.grid

                interface LazyGridScope {
                    fun item(key: Any? = null, contentType: Any? = null, content: () -> Unit)
                }
                """,
            ).indented(),
            kotlin(
                """
                package androidx.compose.foundation.pager

                fun HorizontalPager(state: Any, key: ((index: Int) -> Any)? = null, pageContent: (Int) -> Unit) = Unit

                fun VerticalPager(state: Any, key: ((index: Int) -> Any)? = null, pageContent: (Int) -> Unit) = Unit
                """,
            ).indented(),
        )
    }
}
