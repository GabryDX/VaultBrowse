package com.heronikostudios.vaultbrowse

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlin.math.abs

/**
 * SwipeRefreshLayout subclass that prevents accidental reloads during
 * horizontal swipes (carousels, galleries) and small vertical nudges.
 * Requires a clearly downward gesture before intercepting touch events.
 */
class SmartSwipeRefreshLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SwipeRefreshLayout(context, attrs) {

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var startX = 0f
    private var startY = 0f
    private var rejectGesture = false

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                startY = event.y
                rejectGesture = false
            }
            MotionEvent.ACTION_MOVE -> {
                if (rejectGesture) return false

                val dx = abs(event.x - startX)
                val dy = event.y - startY

                // If user drags horizontally or at a shallow angle, let WebView handle the gesture
                if (dx > touchSlop && dy < dx * VERTICAL_BIAS_RATIO) {
                    rejectGesture = true
                    return false
                }

                // Ignore tiny downward nudges and upward drags
                if (dy < touchSlop * MIN_VERTICAL_SLOP_MULTIPLIER) {
                    return false
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                rejectGesture = false
            }
        }

        return super.onInterceptTouchEvent(event)
    }

    companion object {
        private const val VERTICAL_BIAS_RATIO = 1.8f
        private const val MIN_VERTICAL_SLOP_MULTIPLIER = 2.5f
    }
}
