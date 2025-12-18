package com.example.notesfirebse.Fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.Navigation
import com.example.notesfirebse.Utils.hideKeyboard
import com.example.notesfirebse.models.NoteModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.transition.MaterialContainerTransform
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.thebluealliance.spectrum.SpectrumPalette
import com.yahiaangelo.markdownedittext.MarkdownEditText
import com.yahiaangelo.markdownedittext.MarkdownStylesBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import androidx.core.content.ContextCompat
import com.example.notesfirebse.R
import com.google.android.material.card.MaterialCardView

class SaveEdit : Fragment() {
    lateinit var noteContentFragmentParent: RelativeLayout
    lateinit var toolbarFragmentNoteContent: RelativeLayout
    private lateinit var navController: NavController
    private val data = NoteModel()
    private var note: NoteModel?=null
    lateinit var lastEdited: TextView
    lateinit var saveNote: ImageView
    lateinit var etTitle: EditText
    lateinit var etNoteContent: MarkdownEditText
    lateinit var fabColorPick: FloatingActionButton
    lateinit var bottomBar: LinearLayout
    lateinit var styleBar: MarkdownStylesBar
    private var color:Int=-1315861
    private var noteId:String?=null
    private var mContext: Context?=null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val animation = MaterialContainerTransform().apply {//This is a Material Design animation from Google’s com.google.android.material.transition library.
            drawingViewId= R.id.fragments//This tells the animation which view hierarchy to draw on. Usually, R.id.fragments is the ID of your FragmentContainerView (the parent container hosting fragments).

            scrimColor = ContextCompat.getColor(requireContext(), R.color.transparent)//The scrim is the background overlay shown during the transition (like a dim or fade effect).

            duration = 300L
        }
        sharedElementEnterTransition = animation
        sharedElementReturnTransition = animation
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val callBack = object: OnBackPressedCallback(true){//This creates a custom handler for the device’s back button.The parameter true → means this callback is enabled immediately.
            override fun handleOnBackPressed() {//OnBackPressedCallback
            //Custom handler that defines what to do when back is pressed
                if (etTitle.text.toString().isEmpty()
                    && etNoteContent.text.toString().isEmpty()
                    && noteId==null){//Checks if it’s a new note if note id exist then the condition is false and go to else block

                  //  Navigation.findNavController(view!!).navigate(R.id.action_save_edit_to_note_frag)
                    navController.navigate(R.id.action_save_edit_to_note_frag)
                }
                else{
                    saveNote()
                }
            }

        }
        //onBackPressedDispatcher is the main system component in Android that detects and manages back button presses for modern apps (especially with Fragments and Jetpack Navigation).
      requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner,callBack)//This ensures it automatically removes itself when the fragment is destroyed//
       //addCallback(viewLifecycleOwner, callback) Registers your callback and automatically removes it when fragment is destroyed
        return inflater.inflate(R.layout.save_edit,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.apply {
            noteContentFragmentParent =findViewById(R.id.noteContentFragmentParent)
            toolbarFragmentNoteContent=findViewById(R.id.toolbarFragmentNoteContent)
            navController= Navigation.findNavController(this)
            lastEdited = findViewById(R.id.last_edited)
            saveNote=findViewById(R.id.save_note)
            etTitle=findViewById(R.id.et_title)
            etNoteContent=findViewById(R.id.et_noteContent)
            fabColorPick=findViewById(R.id.fab_color_pic)
            bottomBar=findViewById(R.id.bottom_bar)
            styleBar=findViewById(R.id.style_bar)

        }
        noteId =arguments?.getString("noteId")//it check for the note id if the user click the note in note fragment then from the note fragment argumen of note is send through bundle passing

        CoroutineScope(Dispatchers.Main).launch {
            delay(10)//You used a small delay(10) to let the view fully inflate before applying the animation.
            //This line connects the note card (in the list) to the full note view (in the editor)
            //by giving them the same transition name, so Android can smoothly animate between them.
            //That transition name is used by the Android Transition Framework to link two views across different screens (like between two fragments or activities) so the system knows which elements should animate together during navigation.
            ViewCompat.setTransitionName(//this block assign a tag that is used by the animation system In a Notes App, a note card expands into a full note editor.
                noteContentFragmentParent,
                "recyclerView_${note?.id}"
            )
        }

        requireView().hideKeyboard()
        setUpNote()
        lastEdited.text=getString(R.string.edited_on, SimpleDateFormat.getInstance().format(Date()))

        try {

            etNoteContent.setOnFocusChangeListener{ _,hasFocus ->//hasFocus → a boolean (true if focused, false if not)
                if (hasFocus){
                    bottomBar.visibility=View.VISIBLE

                    etNoteContent.setStylesBar(styleBar)
                }
                else{
                       bottomBar.visibility=View.GONE
                }
            }
        }
        catch (e: Throwable){
            Log.d("TAG",e.stackTraceToString())

        }

        fabColorPick.setOnClickListener {
            val bottomSheetDialog= BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
            val bottomSheetView:View=layoutInflater.inflate(R.layout.bottom_sheet_layout,null)
            with(bottomSheetDialog){
                setContentView(bottomSheetView)
                show()
            }
            val colorPicker=bottomSheetDialog.findViewById<SpectrumPalette>(R.id.colorPicker)
            val bottomSheetParent=bottomSheetDialog.findViewById<MaterialCardView>(R.id.bottom_sheet_parent)
            colorPicker?.apply {
                setSelectedColor(color)
              //  bottomSheetParent?.setCardBackgroundColor(color)
                setOnColorSelectedListener {

                    value->
                    color=value
                    noteContentFragmentParent.setBackgroundColor(color)

                    toolbarFragmentNoteContent.setBackgroundColor(color)
                    bottomBar.setBackgroundColor(color)
                    activity?.window?.statusBarColor=color
                    activity?.window?.navigationBarColor=color

                   // bottomSheetParent?.setCardBackgroundColor(color)
                }
            }
                //Every BottomSheetDialog internally uses a BottomSheetBehavior.
            //
            //This behavior controls how the sheet behaves on screen:
            //
            //Collapsed (half-height)
            //
            //Expanded (full height)
            //
            //Hidden (off-screen)
            bottomSheetView.post{//So, .post { ... } delays that code until after the view has been measured and attached — just after the layout pass.
                bottomSheetDialog.behavior.state= BottomSheetBehavior.STATE_EXPANDED
            }


        }

        saveNote.setOnClickListener {
            saveNote()
        }
    }
    private fun setUpNote(){
      //When the user clicks a note in your RecyclerView list, you pass its noteId through a Bundle.
        //
        //This retrieves that ID.
        //
        //If noteId is null, it means the user is creating a new note, not editing an existing one.
          noteId=arguments?.getString("noteId")
        if(noteId==null){//create new note date time
            lastEdited.text=getString(R.string.edited_on, SimpleDateFormat.getInstance().format(Date()))

        }

        //When you write noteId!!, you are asserting that it is not null.
        //
        //Kotlin will skip null checks and treat it like a non-null String.
        if(noteId!=null){
            FirebaseFirestore.getInstance().collection("notes").document(FirebaseAuth.getInstance().uid.toString())
                .collection("myNotes").document(noteId!!).addSnapshotListener { value, error ->//addSnapshotListener sets up a real-time listener, meaning your UI will auto-update if the note changes in Firestore.connected with real time firebase
                    var data =value?.toObject(NoteModel::class.java)//Converts the Firestore document snapshot into your model class NoteModel.You must ensure NoteModel has a no-argument constructor and matches Firestore field names.
//What !! actually is
//
//The !! operator is called the not-null assertion operator.
//Its job is to convert a nullable type (Type?) into a non-nullable type (Type).
                    if(data!=null){
                        etTitle.setText(data.title)
                        etNoteContent.renderMD(data.Content)
                        lastEdited.text=getString(R.string.edited_on, SimpleDateFormat.getInstance().format(Date(data.date)))


                        color=data.Color
                        noteContentFragmentParent.setBackgroundColor(color)

                        toolbarFragmentNoteContent.setBackgroundColor(color)
                        bottomBar.setBackgroundColor(color)
                        activity?.window?.statusBarColor=color
                        activity?.window?.navigationBarColor=color
//The safe call operator (?.) lets you access properties or call functions on a nullable object only if it’s not null.
//title?.length = null (no crash) same in upper code

                    }
                }
        }


    }



    private fun saveNote() {
        val titleText = if (etTitle.text.toString().isEmpty()) "Untitled Note" else etTitle.text.toString()
        val contentText = etNoteContent.getMD()

        if (titleText.isEmpty() && contentText.isEmpty()) {
            Toast.makeText(requireContext(), "Cannot save empty note", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = FirebaseAuth.getInstance().uid ?: return //ensures the function exits if no user is logged in (avoiding crashes).return crnt user id
        val documentReference = if (noteId == null) {
            FirebaseFirestore.getInstance()
                .collection("notes")
                .document(uid)
                .collection("myNotes")
                .document()//here the new note id is generated
        } else {
            FirebaseFirestore.getInstance()
                .collection("notes")
                .document(uid)
                .collection("myNotes")
                .document(noteId!!)//if editing a note then the note id is used here
        }

        val newData = NoteModel().apply {//This block creates a NoteModel object (your data class) and fills it with all the fields you want to save to Firestore.
            id = documentReference.id
            title = titleText
            Content = contentText
            date = Date().time
            Color = color
        }

        documentReference.set(newData)//documentReference points to a Firestore path like:notes / <UID> / myNotes / <noteId>.set(newData) writes this object to Firestore at that location.
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Note Saved", Toast.LENGTH_SHORT).show()
                navController.navigate(R.id.action_save_edit_to_note_frag)
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to save note", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateNote() {
      data.id=noteId!!
        data.title=etTitle.text.toString()
        data.Content=etNoteContent.getMD()
        data.date=Date().time
        data.Color=color

        FirebaseFirestore.getInstance().collection("notes").document(FirebaseAuth.getInstance().uid.toString())
            .collection("myNotes").document(noteId!!).set(data).addOnSuccessListener {

                navController= Navigation.findNavController(requireView())

                navController.navigate(R.id.action_save_edit_to_note_frag)
            }
    }
}