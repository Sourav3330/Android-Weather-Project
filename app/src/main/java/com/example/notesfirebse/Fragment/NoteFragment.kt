package com.example.notesfirebse.Fragment


import android.app.Dialog

import android.content.Context
import android.content.Intent

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.bumptech.glide.Glide
import com.example.notesfirebse.Adaoters.NoteAdapter
import com.example.notesfirebse.MainActivity
import com.example.notesfirebse.R
import com.example.notesfirebse.Utils.SwipeGesture
import com.example.notesfirebse.Utils.hideKeyboard
import com.example.notesfirebse.models.GridModel
import com.example.notesfirebse.models.NoteModel
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.transition.MaterialElevationScale
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

import com.google.firebase.firestore.Query

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch



class NoteFragment : Fragment() {
    lateinit var addNoteFab: LinearLayout
    lateinit var noteUser: ImageView
    lateinit var search: EditText
    lateinit var chatFabText: TextView
    private var backPressTime: Long = 0
    lateinit var rvNote: RecyclerView
    lateinit var noData: ImageView
    lateinit var options: FirestoreRecyclerOptions<NoteModel>
    lateinit var firebaseAdapter: NoteAdapter
    lateinit var noteGrid: ImageView
    private var isGrid = false
    var layoutManager = StaggeredGridLayoutManager(1, StaggeredGridLayoutManager.VERTICAL)
    private var backToast: Toast? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        exitTransition = MaterialElevationScale(false).apply {//Animation when this screen closes or you go to another fragment
            duration = 350
        }
        enterTransition = MaterialElevationScale(false).apply {//Animation when this screen opens or you come back to it.
            duration = 350
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val callback = object : OnBackPressedCallback(true) {//Creates a custom listener that catches the back button pres
            override fun handleOnBackPressed() {//This code runs every time the back button is pressed.
                if (backPressTime + 2000 > System.currentTimeMillis()) {//Checks if the user pressed back again within 2 seconds.
                    backToast?.cancel()//Cancels any previous toast message.
                    activity?.moveTaskToBack(true)//Sends your app to the background.
                    activity?.finish()//Closes the activity (app exits).
                    return
                } else {
                    val backToast =
                        Toast.makeText(context, "Double Press To Exit", Toast.LENGTH_SHORT)
                    backToast.show()
                }
                backPressTime = System.currentTimeMillis()//Saves the current time to check the next press.
            }


        }
        //viewLifecycleOwner = ensures that the callback works only while the Fragment’s view exists.
        //→ If the fragment is destroyed or you leave the screen, the callback automatically stops — preventing memory leaks or crashes.
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)//Registers this callback so your fragment can handle the back button.
        val view = inflater.inflate(R.layout.note_fragment, container, false)

        rvNote = view.findViewById(R.id.rv_note)
        setUpFirebaseAdapter()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {//It’s the perfect place to set up UI things, click listeners, colors, etc.
        super.onViewCreated(view, savedInstanceState)
        val navController = Navigation.findNavController(view)
        requireView().hideKeyboard()

        CoroutineScope(Dispatchers.Main).launch {

            delay(10)//Wait for 10 milliseconds before running the next code (just a tiny pause to let the screen fully load).
            activity?.window?.statusBarColor = resources.getColor(android.R.color.transparent)//Makes the status bar (top bar) transparent.
            activity?.window?.navigationBarColor = resources.getColor(android.R.color.transparent)//Makes the navigation bar (bottom bar) transparent.
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)//Allows the app to draw over the system bars.
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)//Removes any translucent effect so transparency works properly.

        }

        addNoteFab = view.findViewById(R.id.add_note_fab)
        rvNote = view.findViewById(R.id.rv_note)
        noData = view.findViewById(R.id.no_data_icon)
        chatFabText = view.findViewById(R.id.chatFabText)
        noteUser = view.findViewById(R.id.note_user)
        search = view.findViewById(R.id.search)
        noteGrid = view.findViewById(R.id.note_grid)


//Firestore Database
//│
//└── notes (collection)
//     ├── user1 (document)
//     ├── user2 (document)
//     ├── user3 (document)

        FirebaseFirestore.getInstance().collection("notes")
            .document(FirebaseAuth.getInstance().uid.toString())//This line points to a specific document in Firestore that belongs to the currently logged-in user.
            .addSnapshotListener { value, error ->   //Sets up a real-time listener. Whenever the Firestore document changes, this block of code runs automatically.
                val data = value?.toObject(GridModel::class.java)//	Converts the Firestore document into a Kotlin object of type GridModel.

                if (data?.isGrid != null) {//data?.isGrid = the value saved in Firestore (true = grid, false = list).
                    isGrid = data.isGrid  //If it exists, save it locally in isGrid.
                }

                if (isGrid == true) {
                    layoutManager =
                        StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
                         rvNote.layoutManager = layoutManager
                } else {
                    layoutManager =
                        StaggeredGridLayoutManager(1, StaggeredGridLayoutManager.VERTICAL)
                    rvNote.layoutManager = layoutManager
                }

                noteGrid.setOnClickListener {
                    if (isGrid == false) {
                        layoutManager =
                            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
                        rvNote.layoutManager = layoutManager
                        val gridModal = GridModel()
                        isGrid = true

                        gridModal.isGrid = isGrid
                        FirebaseFirestore.getInstance().collection("notes")
                            .document(FirebaseAuth.getInstance().uid.toString()).set(gridModal)
                    } else {
                        layoutManager =
                            StaggeredGridLayoutManager(1, StaggeredGridLayoutManager.VERTICAL)
                        rvNote.layoutManager = layoutManager
                        val gridModal = GridModel()
                        isGrid = false

                        gridModal.isGrid = isGrid
                        FirebaseFirestore.getInstance().collection("notes")
                            .document(FirebaseAuth.getInstance().uid.toString()).set(gridModal)
                    }
                }
            }
        noteUser.setOnClickListener {
            val dialog = Dialog(requireContext(), R.style.BottomSheetDialogTheme)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)//This line removes the default title bar from your dialog so it looks cleaner.
            dialog.setContentView(R.layout.account_dialog)
            dialog.show()


            val userProfile: ImageView = dialog.findViewById(R.id.user_profile)

            val userName: TextView = dialog.findViewById(R.id.User_Name)

            val userMail: TextView = dialog.findViewById(R.id.User_mail)
            val userLogout: Button = dialog.findViewById(R.id.user_logout_button)

            Glide.with(requireContext()).load(FirebaseAuth.getInstance().currentUser?.photoUrl).into(userProfile)//A popular Android library for loading and displaying images efficiently.
            userName.text = FirebaseAuth.getInstance().currentUser?.displayName//
            userMail.text = FirebaseAuth.getInstance().currentUser?.email//

            userLogout.setOnClickListener {
                FirebaseAuth.getInstance().signOut()

                startActivity(Intent(requireActivity(), MainActivity::class.java))
                requireActivity().finish()
            }
        }


        search.addTextChangedListener(object : TextWatcher { //This code filters your notes in real-time as the user types in the search box.


            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                noData.visibility = View.GONE
                setUpFirebaseAdapter()
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {//Runs before the user types or deletes a character.
                if (p0?.isEmpty()!!) {
                    setUpFirebaseAdapter()
                }
                val query = FirebaseFirestore.getInstance().collection("notes").document(//Looks for notes whose title starts with the text typed (p0).
                    FirebaseAuth.getInstance().uid.toString()
                ).collection("myNotes").orderBy("title").startAt(p0.toString())
                    .endAt(p0.toString() + "\uF8FF")//\uF8FF is a trick in Firestore to include all strings starting with the typed text.
                options = FirestoreRecyclerOptions.Builder<NoteModel>()
                    .setQuery(query, NoteModel::class.java).setLifecycleOwner(viewLifecycleOwner)
                    .build()
                firebaseAdapter = NoteAdapter(options, requireActivity())
                recyclerViewSetup()
            }
//Runs after the user types or deletes a character.
//
//If the search box is empty, it resets the RecyclerView to show all notes.
            override fun afterTextChanged(p0: Editable?) {
                if (p0?.isEmpty()!!) {
                    setUpFirebaseAdapter()
                } else {

                }
            }

        })
        //This code listens for the keyboard “search” button (usually the magnifying glass key) and hides the keyboard when the user presses it.
        //setOnEditorActionListener
        //
        //This sets a listener for special keyboard actions on the EditText (search).
        //
        //For example: pressing Enter, Done, or Search on the soft keyboard.
        search.setOnEditorActionListener { v, actionId, _ ->//v = view,The action ID from the keyboard — tells you which button was pressed (IME_ACTION_SEARCH, IME_ACTION_DONE, etc.).

            if (actionId == EditorInfo.IME_ACTION_SEARCH) { // it means when user press the search btn on keyboard after write some twxt then perform this block

                v.clearFocus()
                requireView().hideKeyboard()
            }
            return@setOnEditorActionListener true
        }
        rvNote.setOnScrollChangeListener { _, scrollX, scrollY, _, oldScrollY ->//Listens when the RecyclerView is scrolled.
            when {
                scrollY > oldScrollY -> {
                    chatFabText.visibility = View.GONE
                }

                scrollX == scrollY -> {
                    chatFabText.visibility = View.VISIBLE
                }

                else -> {
                    chatFabText.visibility = View.VISIBLE
                }
            }

        }

        addNoteFab.setOnClickListener {
            navController.navigate(R.id.action_note_frag_to_save_edit)
        }
        swipeToGesture(rvNote)

        FirebaseFirestore.getInstance().collection("notes")
            .document(FirebaseAuth.getInstance().uid.toString())
            .collection("myNotes").addSnapshotListener { value, error ->
                if (error != null) {
                    // show placeholder and log the cause
                    noData.visibility = View.VISIBLE
                    android.util.Log.e("FirestoreError", "Listener error", error)
                    return@addSnapshotListener
                }
                if (value == null || value.isEmpty) {
                    noData.visibility = View.VISIBLE
                } else {
                    noData.visibility = View.GONE
                }
            }
    }

    private fun swipeToGesture(rvNote: RecyclerView) {

        val swipeGesture = object : SwipeGesture(requireContext()) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                var actionBtnTapped = false

                val position = viewHolder.position
                val previousId = firebaseAdapter.snapshots.getSnapshot(position).id

                val note = firebaseAdapter.getItem(position)
                try {
                    when (direction) {
                        ItemTouchHelper.LEFT -> {
                            FirebaseFirestore.getInstance().collection("notes")
                                .document(FirebaseAuth.getInstance().uid.toString())
                                .collection("myNotes")
                                .document(firebaseAdapter.snapshots.getSnapshot(position).id)
                                .delete()
                            search.apply {
                                hideKeyboard()
                                clearFocus()
                            }
                            val snackBar = Snackbar.make(
                                requireView(), "Note Delete", Snackbar.LENGTH_LONG
                            ).addCallback(object : BaseTransientBottomBar.BaseCallback<Snackbar>() {
                                override fun onDismissed(
                                    transientBottomBar: Snackbar?,
                                    event: Int
                                ) {
                                    super.onDismissed(transientBottomBar, event)
                                }

                                override fun onShown(transientBottomBar: Snackbar?) {
                                    transientBottomBar?.setAction("UNDO") {
                                        FirebaseFirestore.getInstance().collection("notes")
                                            .document(FirebaseAuth.getInstance().uid.toString())
                                            .collection("myNotes").document().set(note)
                                        actionBtnTapped = true

                                    }
                                    super.onShown(transientBottomBar)
                                }
                            }).apply {
                                animationMode = Snackbar.ANIMATION_MODE_FADE
                                setAnchorView(R.id.add_note_fab)
                            }
                            snackBar.setActionTextColor(
                                ContextCompat.getColor(
                                    requireContext(),
                                    R.color.orangeRed
                                )
                            )
                            snackBar.show()
                        }

                        ItemTouchHelper.RIGHT -> {
                            FirebaseFirestore.getInstance().collection("notes")
                                .document(FirebaseAuth.getInstance().uid.toString())
                                .collection("myNotes")
                                .document(firebaseAdapter.snapshots.getSnapshot(position).id)
                                .delete()
                            search.apply {
                                hideKeyboard()
                                clearFocus()
                            }
                            val snackBar = Snackbar.make(
                                requireView(), "Note Delete", Snackbar.LENGTH_LONG
                            ).addCallback(object : BaseTransientBottomBar.BaseCallback<Snackbar>() {
                                override fun onDismissed(
                                    transientBottomBar: Snackbar?,
                                    event: Int
                                ) {
                                    super.onDismissed(transientBottomBar, event)
                                }

                                override fun onShown(transientBottomBar: Snackbar?) {
                                    transientBottomBar?.setAction("UNDO") {
                                        FirebaseFirestore.getInstance().collection("notes")
                                            .document(FirebaseAuth.getInstance().uid.toString())
                                            .collection("myNotes").document().set(note)
                                        actionBtnTapped = true

                                    }
                                    super.onShown(transientBottomBar)
                                }
                            }).apply {
                                animationMode = Snackbar.ANIMATION_MODE_FADE
                                setAnchorView(R.id.add_note_fab)
                            }
                            snackBar.setActionTextColor(
                                ContextCompat.getColor(
                                    requireContext(),
                                    R.color.orangeRed
                                )
                            )
                            snackBar.show()
                        }


                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_SHORT).show()
                }

            }
        }
        val touchHelper= ItemTouchHelper(swipeGesture)
        touchHelper.attachToRecyclerView(rvNote)
    }




    private fun setUpFirebaseAdapter() {
       val query: Query = FirebaseFirestore.getInstance().collection("notes").document(FirebaseAuth.getInstance().uid.toString())
          .collection("myNotes").orderBy("date",Query.Direction.DESCENDING)

       // options=FirestoreRecyclerOptions.Builder<NoteModel>()setQuery(query,NoteModel::class.java).setLifecycleOwner(viewLifecycleOwner).build()
           options = FirestoreRecyclerOptions.Builder<NoteModel>().setQuery(query,NoteModel::class.java).setLifecycleOwner(viewLifecycleOwner).build()
           firebaseAdapter = NoteAdapter(options,requireActivity())
        recyclerViewSetup()
    }
    private fun recyclerViewSetup() {
        rvNote.setHasFixedSize(true)
        rvNote.adapter=firebaseAdapter
        rvNote.layoutManager = layoutManager
        rvNote.viewTreeObserver.addOnDrawListener {
            true
        }

    }
    private var mContext: Context? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
    }

    override fun onDetach() {
        super.onDetach()
    mContext=null
    }
}