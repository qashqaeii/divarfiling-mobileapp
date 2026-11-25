package ir.divarfiling.mobile.core.session

import kotlinx.coroutines.sync.Mutex
import javax.inject.Inject
import javax.inject.Singleton

/** Serializes cache writes against account changes and logout. */
@Singleton
class SessionTransitionGuard @Inject constructor() {
    val mutex = Mutex()
}
