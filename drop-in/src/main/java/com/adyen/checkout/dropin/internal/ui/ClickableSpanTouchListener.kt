/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 10/12/2026.
 */

package com.adyen.checkout.dropin.internal.ui

import android.annotation.SuppressLint
import android.text.Spanned
import android.text.style.ClickableSpan
import android.view.MotionEvent
import android.view.View
import android.widget.TextView

internal object ClickableSpanTouchListener : View.OnTouchListener {

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View, event: MotionEvent): Boolean {
        val span = (view as? TextView)?.findClickableSpan(event)
        val action = event.actionMasked
        if (span != null && action == MotionEvent.ACTION_UP) span.onClick(view)
        return span != null && (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP)
    }

    private fun TextView.findClickableSpan(event: MotionEvent): ClickableSpan? {
        val spanned = text as? Spanned
        val layout = layout
        if (spanned == null || layout == null) return null

        val x = event.x - totalPaddingLeft + scrollX
        val y = event.y.toInt() - totalPaddingTop + scrollY
        val line = layout.getLineForVertical(y)
        val isInsideLine = y in layout.getLineTop(line)..layout.getLineBottom(line) &&
            x in layout.getLineLeft(line)..layout.getLineRight(line)
        val offset = layout.getOffsetForHorizontal(line, x)
        return spanned.getSpans(offset, offset, ClickableSpan::class.java).firstOrNull()?.takeIf { isInsideLine }
    }
}
