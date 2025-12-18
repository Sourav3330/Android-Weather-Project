package com.example.notesfirebse.Utils

import android.content.Context.INPUT_METHOD_SERVICE
import android.view.View
import android.view.inputmethod.InputMethod
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputMethodManager.HIDE_NOT_ALWAYS

fun View.hideKeyboard()=(context.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
    .hideSoftInputFromWindow(windowToken,HIDE_NOT_ALWAYS)

//fun View.hideKeyboard()=You’re creating a function that works for any View (like EditText, Button, etc.)
//.getSystem Service =getting sys level services
//.hideSoftInputFromWindow(windowToken,HIDE_NOT_ALWAYS) = this line atually done the hide
//You can think of context as a handle that tells Android “who you are and where you are” when your app asks for something.
//Here, context refers to the Context of the View (like an EditText, Button, etc.).
//asks the Android system: “Give me the service that manages the input methods (keyboard).”

//Every visible View (like an EditText, Button, etc.) lives inside a Window — and that window has a unique token.
//“Hey Android, please hide the keyboard that’s currently attached to this particular window (the one containing this view).”
//windowToken tells which screen or view to hide the keyboard from.
//Without it, Android wouldn’t know where to hide the keyboard.

//To call it, Android needs to know which app and environment is asking — and that’s what context provides.

//editText.setOnFocusChangeListener { v, hasFocus ->
  //  if (!hasFocus) {
     //   v.hideKeyboard()
 //  }
//}

//HIDE_NOT_ALWAYS
//It tells Android:
//Hide the keyboard if it’s currently shown
//But if the system finds a reason not to (for example, focus is switching quickly to another text field), it may skip hiding it