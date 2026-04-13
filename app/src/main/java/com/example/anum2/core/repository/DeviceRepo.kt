package com.example.anum2.core.repository

import com.example.anum2.core.model.DeviceModel
import com.google.firebase.database.*

class DeviceRepo {

    private val database = FirebaseDatabase.getInstance(
        "https://anum2-c877a-default-rtdb.asia-southeast1.firebasedatabase.app/"
    )

    private val ref = database.getReference("devices")

    fun listenDevice(
        deviceId: String,
        onResult: (DeviceModel?) -> Unit
    ) {
        ref.child(deviceId)
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    val device = snapshot.getValue(DeviceModel::class.java)
                    onResult(device)
                }

                override fun onCancelled(error: DatabaseError) {
                    onResult(null)
                }
            })
    }
}