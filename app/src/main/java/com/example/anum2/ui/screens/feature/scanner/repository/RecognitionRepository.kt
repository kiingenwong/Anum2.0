package com.example.anum2.ui.screens.home.feature.scanner.repository

import com.example.anum2.ui.screens.home.feature.scanner.model.RecognitionModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RecognitionRepository {

    private val database = FirebaseDatabase.getInstance(
        "https://anum2-c877a-default-rtdb.asia-southeast1.firebasedatabase.app/"
    )

    private val ref = database.getReference("devices")

    fun getDeviceData(
        deviceId: String,
        onResult: (RecognitionModel?) -> Unit
    ) {
        ref.child(deviceId)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    val model = snapshot.getValue(RecognitionModel::class.java)
                    onResult(model)
                }

                override fun onCancelled(error: DatabaseError) {
                    onResult(null)
                }
            })
    }
}