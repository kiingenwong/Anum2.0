package com.example.anum2.ui.screens.scanner.repository

import android.util.Log
import com.example.anum2.ui.screens.scanner.model.RecognitionModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RecognitionRepository {

    private val database = FirebaseDatabase.getInstance(
        "https://anum2-c877a-default-rtdb.asia-southeast1.firebasedatabase.app/"
    )

    private val ref = database.getReference("recognitionModels")

    fun createRecognitionModel(model: RecognitionModel) {
        ref.child(model.objectId)
            .setValue(model)
            .addOnSuccessListener {
                Log.d("FIREBASE", "Write success")
            }
            .addOnFailureListener {
                Log.e("FIREBASE", "Write failed: ${it.message}")
            }
    }

    fun getRecognitionModel(
        objectID: String,
        onResult: (RecognitionModel?) -> Unit
    ) {
        ref.child(objectID)
            .addListenerForSingleValueEvent(object: ValueEventListener {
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