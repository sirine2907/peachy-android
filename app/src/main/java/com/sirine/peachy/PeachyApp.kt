package com.sirine.peachy

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt builds its dependency graph from this class, a bit like calling
 * `configureDependencies()` for get_it in a Flutter `main()`.
 */
@HiltAndroidApp
class PeachyApp : Application()
