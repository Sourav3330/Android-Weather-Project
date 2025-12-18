package com.example.notesfirebse.models

data class GridModel(var isGrid: Boolean)
{

    constructor():this(
        false
    )
}
//true = grid view, false = list view
//creates default value for Firebase or when you create empty object