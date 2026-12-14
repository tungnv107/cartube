package com.cartube.automotive

import android.car.Car
import android.car.drivingstate.CarUxRestrictionsManager
import android.os.Handler
import android.os.Looper
import com.cartube.safety.*
import com.cartube.ui.CarTubeActivity

class AutomotiveActivity : CarTubeActivity() {
    override val surface = Surface.AAOS
    private var car: Car? = null
    private var manager: CarUxRestrictionsManager? = null
    private var connectionGeneration = 0
    override fun onStart() {
        super.onStart()
        val generation = ++connectionGeneration
        updateRestriction(Restriction.Unknown)
        try {
            car = Car.createCar(this, Handler(Looper.getMainLooper()), Car.CAR_WAIT_TIMEOUT_DO_NOT_WAIT) { connected, ready ->
                if(generation != connectionGeneration) return@createCar
                if(!ready) { manager=null;updateRestriction(Restriction.Unknown);return@createCar }
                runCatching {
                    val ux = connected.getCarManager(Car.CAR_UX_RESTRICTION_SERVICE) as? CarUxRestrictionsManager
                        ?: error("UX restriction service unavailable")
                    manager=ux
                    ux.registerListener { state ->
                        if(generation == connectionGeneration) updateRestriction(if(state.isRequiresDistractionOptimization) Restriction.Restricted else Restriction.Permitted)
                    }
                    updateRestriction(if(ux.currentCarUxRestrictions.isRequiresDistractionOptimization) Restriction.Restricted else Restriction.Permitted)
                }.onFailure { updateRestriction(Restriction.Unknown) }
            }
        } catch (_: Exception) { updateRestriction(Restriction.Unknown) }
        catch (_: LinkageError) { updateRestriction(Restriction.Unknown) }
    }
    override fun onStop() {
        connectionGeneration++
        updateRestriction(Restriction.Unknown)
        runCatching { manager?.unregisterListener() };manager=null
        car?.disconnect();car=null
        super.onStop()
    }
}
