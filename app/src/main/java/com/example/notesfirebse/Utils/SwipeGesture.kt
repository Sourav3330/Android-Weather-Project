package com.example.notesfirebse.Utils

import android.content.Context
import android.graphics.Canvas
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.notesfirebse.R
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator

abstract class SwipeGesture(context: Context): ItemTouchHelper.SimpleCallback (   //ItemTouchHelper.SimpleCallback this android handler class provide the functionality of swipe
    0,                                                                  //Detects gestures (swipe or drag),Animates item movement,Notifies you when the action is complete
    ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
){

    val deletecolor = ContextCompat.getColor(context, R.color.card_red)
    val deleteicon = R.drawable.delete_icon  // add the drawable items to use in onchiled()

    override fun onMove(  // this fun used when we use drag operation in our app but in my case i only need swipe
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        return false
    }

    override fun onChildDraw(
        c: Canvas,  // the background colour of item which is deleted
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        RecyclerViewSwipeDecorator.Builder(   //we use a library so that we dont need to write the big code and explain all the function parameter
            c,
            recyclerView,
            viewHolder,
            dY,
            dX,
            actionState,
            isCurrentlyActive

        )
            .addSwipeLeftBackgroundColor(deletecolor)
            .addSwipeLeftActionIcon(deleteicon)
            .addSwipeRightActionIcon(deleteicon)
            .addSwipeRightBackgroundColor(deletecolor)
            .addSwipeRightActionIcon(deleteicon)
            .create()  //it only create the colour or icon not finally apply
            .decorate()// finaly apply
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)  //last return it to parent class to actualyy implement
    }

}