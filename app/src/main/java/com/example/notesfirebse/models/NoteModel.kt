package com.example.notesfirebse.models

import android.R

data class NoteModel(
    var id : String,
    var title:String,
    var Content:String,
    var date : Long,
    var Color: Int
){
  constructor():this(  //secondary constructor
      "",
      "",
      "",
      0,
      0
  )

}
//Firebase, when it loads your data from the database, doesn’t know what those values are yet.
//It first creates an empty object — then fills in the values one by one.
//
//So it needs a constructor like:
//: this("", "", "", 0, 0) → means:
//"Call the main constructor and pass empty/default values to it."