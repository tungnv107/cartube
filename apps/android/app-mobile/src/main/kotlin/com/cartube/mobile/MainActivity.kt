package com.cartube.mobile
import android.os.Bundle
import androidx.car.app.connection.CarConnection
import com.cartube.safety.*
import com.cartube.ui.CarTubeActivity

class MainActivity : CarTubeActivity() {
    override val surface = Surface.Phone
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Connection indicates projection, never a parked state. Conservatively block phone video while connected.
        CarConnection(this).type.observe(this) { type ->
            updateRestriction(if(type == CarConnection.CONNECTION_TYPE_NOT_CONNECTED) Restriction.Permitted else Restriction.Restricted)
        }
    }
}
