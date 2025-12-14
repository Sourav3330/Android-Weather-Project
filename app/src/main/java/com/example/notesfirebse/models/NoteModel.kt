package com.example.notesfirebse.models

import android.R

data class NoteModel(
    var id : String,
    var title:String,
    var Content:String,
    var date : Long,
    var Color: Int
){
  constructor():this(
      "",
      "",
      "",
      0,
      0
  )

}
