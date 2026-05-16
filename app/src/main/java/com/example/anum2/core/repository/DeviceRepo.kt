package com.example.anum2.core.repository

import com.example.anum2.core.model.DeviceModel
import com.google.firebase.database.*

class DeviceRepo(companyCode: String) {

    private val database = FirebaseDatabase.getInstance(
        "https://anum2-c877a-default-rtdb.asia-southeast1.firebasedatabase.app/"
    )

    private val ref = database.getReference("devices/$companyCode")

    fun listenDevice(
        deviceId: String,
        onResult: (DeviceModel?) -> Unit
    ): () -> Unit {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val device = snapshot.getValue(DeviceModel::class.java)
                onResult(device?.copy(id = snapshot.key ?: device.id))
            }
            override fun onCancelled(error: DatabaseError) {
                onResult(null)
            }
        }
        ref.child(deviceId).addValueEventListener(listener)
        return { ref.child(deviceId).removeEventListener(listener) }
    }

    fun listenAllDevices(
        onResult: (List<DeviceModel>) -> Unit
    ): () -> Unit {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    val device = runCatching { child.getValue(DeviceModel::class.java) }
                        .getOrNull()
                    device?.copy(id = child.key ?: device.id)
                }
                onResult(list)
            }
            override fun onCancelled(error: DatabaseError) {
                onResult(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        return { ref.removeEventListener(listener) }
    }

    fun setOnline(deviceId: String, online: Boolean) {
        ref.child(deviceId).child("online").setValue(online)
    }
}
