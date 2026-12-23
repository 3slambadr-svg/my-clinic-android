package com.drbadr.myclinic

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.fragment.app.FragmentActivity
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicApp

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = AppState(demo = BuildConfig.DEMO_MODE)

        setContent {
            LaunchedEffect(Unit) { state.start() }
            MyClinicApp(state)
        }
    }
}
