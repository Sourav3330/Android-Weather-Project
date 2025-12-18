package com.example.notesfirebse.Adaoters

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.example.notesfirebse.R
import com.example.notesfirebse.models.NoteModel
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import io.noties.markwon.AbstractMarkwonPlugin
import org.w3c.dom.Text
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonVisitor
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.ext.tasklist.TaskListPlugin
import org.commonmark.node.SoftLineBreak
import java.text.SimpleDateFormat

class NoteAdapter(var options: FirestoreRecyclerOptions<NoteModel>,var context: Context) : FirestoreRecyclerAdapter<NoteModel, NoteAdapter.NoteViewHolder> (options) {


    class NoteViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
        val contentCard: CardView = itemView.findViewById(R.id.content_card)
        val titleCard: CardView  = itemView.findViewById(R.id.title_card)
        val noteContent: TextView = itemView.findViewById(R.id.note_content)
        val noteTitle: TextView=itemView.findViewById(R.id.note_title)
        val noteDate: TextView = itemView.findViewById(R.id.note_date)


        //Markdown is a special way of writing text that adds formatting using symbols. like=Hello → bold,Bye → strikethrough (crossed out),✅ and ☐ → checkboxes or task list items
        //💡 What is Markwon?
        //A library that reads Markdown and shows it properly in a TextView
        //Android’s TextView (by default) cannot show Markdown.
        //If you write "**Hello**" in bold in a TextView, it will literally show Hello, not bold text.
        //
        //👉 Markwon is a library that fixes this problem.
        //
        //It reads Markdown text and shows it with proper formatting inside a TextView.
        val markWon = Markwon.builder(itemView.context)  // now view support the markdown formating
            .usePlugin(StrikethroughPlugin.create())  //this plugine add Strikethrough means line on the text
            .usePlugin(TaskListPlugin.create(itemView.context)) //this plugine add TaskList means checkbox ✅ and ☐
            .usePlugin(object : AbstractMarkwonPlugin(){//This code tells Markwon:
                //means when we write note and we have go to next line without complete the line then the note must be save in that way, so the note not save in a single line it must end the current line
               // “Whenever you see a line break in the text, move to a new line in the TextView.”
            //if we write this    //Hello
                                  //World
                //then without this code it becomes // Hello World
                override fun configureVisitor(builder: MarkwonVisitor.Builder) {//Function that changes how text is read and displayed
                    super.configureVisitor(builder)
                    builder.on(SoftLineBreak::class.java){//Detect when a line break happens in text
                        visitor,_->visitor.forceNewLine() }//Tell it to actually go to the next line
                }
            }).build()
        //This code makes sure that when your note text has a line break, it shows a new line in the app instead of joining the lines together.

    }


    //This code creates one item view for your RecyclerView.
    //  It tells Android how to make each note card appear on the screen.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.note_layout,parent,false)
             return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int, model: NoteModel) {
    holder.apply {
        markWon.setMarkdown(noteContent,model.Content)
        noteTitle.text = model.title
        titleCard.setCardBackgroundColor(model.Color)
        contentCard.setCardBackgroundColor(model.Color)
        //This is the date stored in your NoteModel (maybe when the note was created or updated).
        //SimpleDateFormat.getInstance()->→ This creates a date formatter that can convert a date/time into a readable string like
        //
        noteDate.text=_root_ide_package_.java.text.SimpleDateFormat.getInstance().format(model.date)
        if(model.Content==""){
            contentCard.visibility=View.GONE
        }
        else if (noteContent.text.isEmpty()){
            contentCard.visibility=View.GONE
        }

        //NoteAdapter(options, context).snapshots.getSnapshot(position).id
        //Gets the document ID of the clicked note from Firestore. an link to a "note id" that is in put string()
        titleCard.setOnClickListener {
            val bundle= Bundle()
            bundle.putString("noteId", NoteAdapter(options,context).snapshots.getSnapshot(position).id)//
            Navigation.findNavController(it)
                .navigate(R.id.action_note_frag_to_save_edit,bundle)
        }
        noteTitle.setOnClickListener {
            val bundle= Bundle()
            bundle.putString("noteId", NoteAdapter(options,context).snapshots.getSnapshot(position).id)
            Navigation.findNavController(it)
                .navigate(R.id.action_note_frag_to_save_edit,bundle)
        }
        contentCard.setOnClickListener {
            val bundle= Bundle()
            bundle.putString("noteId", NoteAdapter(options,context).snapshots.getSnapshot(position).id)
            Navigation.findNavController(it)
                .navigate(R.id.action_note_frag_to_save_edit,bundle)
        }
        noteContent.setOnClickListener {
            val bundle= Bundle()
            bundle.putString("noteId", NoteAdapter(options,context).snapshots.getSnapshot(position).id)
            Navigation.findNavController(it)
                .navigate(R.id.action_note_frag_to_save_edit,bundle)
        }

        noteDate.setOnClickListener {
    val bundle= Bundle()
    bundle.putString("noteId", NoteAdapter(options,context).snapshots.getSnapshot(position).id)
    Navigation.findNavController(it)
        .navigate(R.id.action_note_frag_to_save_edit,bundle)
}
        itemView.setOnClickListener {
            val bundle= Bundle()
            bundle.putString("noteId", NoteAdapter(options,context).snapshots.getSnapshot(position).id)
            Navigation.findNavController(it)
                .navigate(R.id.action_note_frag_to_save_edit,bundle)
        }



    }
    }


}