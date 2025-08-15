package org.riezki.record.core.data.service.content_screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.riezki.record.core.domain.local_persistent.SenpressDataStore
import com.torrydo.floatingbubbleview.FloatingBubbleListener
import com.torrydo.floatingbubbleview.service.expandable.BubbleBuilder
import com.torrydo.floatingbubbleview.service.expandable.ExpandableBubbleService
import com.torrydo.floatingbubbleview.service.expandable.ExpandedBubbleBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

@AndroidEntryPoint
class ScreenSaverService : ExpandableBubbleService() {

    @Inject
    lateinit var dataStore: SenpressDataStore
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private var isScreenSaverActive by mutableStateOf(false)

    override fun onCreate() {
        super.onCreate()
        minimize()

        scope.launch {
            dataStore.readIsScreenSaverActiveOrNot.collect {
                isScreenSaverActive = it
            }
        }
    }

    override fun configBubble(): BubbleBuilder? {
        return BubbleBuilder(this)
            // or our sweetie, Jetpack Compose
            .bubbleCompose {

            }

            // set start location for the bubble, (x=0, y=0) is the top-left
            .startLocation(20, 20)    // in dp

            // enable auto animate bubble to the left/right side when release, true by default
            .enableAnimateToEdge(true)

            // the more value (dp), the larger closeable-area
            .distanceToClose(60)

            .addFloatingBubbleListener(object : FloatingBubbleListener {
                override fun onFingerMove(x: Float, y: Float) {} // The location of the finger on the screen which triggers the movement of the bubble.
                override fun onFingerUp(x: Float, y: Float) {}   // ..., when finger release from bubble
                override fun onFingerDown(x: Float, y: Float) {} // ..., when finger tap the bubble
            })

            // set the clickable perimeter of the bubble in pixels (default = 5f)
            .triggerClickablePerimeterPx(5f)
    }

    override fun configExpandedBubble(): ExpandedBubbleBuilder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}