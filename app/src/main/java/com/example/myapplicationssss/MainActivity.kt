package com.example.myapplicationssss

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.InputStream

data class User(
    val id: String,
    val username: String,
    val profileResId: Int? = null,
    var profileBitmap: Bitmap? = null,
    var profileUri: Uri? = null
)

data class Post(
    val id: String,
    var username: String,
    var caption: String,
    var imageUri: Uri? = null,
    var imageBitmap: Bitmap? = null,
    var imageResId: Int? = null,
    var profileResId: Int? = null,
    var profileBitmap: Bitmap? = null,
    var profileUri: Uri? = null
)

class MainActivity : AppCompatActivity() {
    private lateinit var rvStories: RecyclerView
    private lateinit var rvPosts: RecyclerView
    private lateinit var fabAddPost: FloatingActionButton

    private val users = mutableListOf(
        User("1", "intan_dwi", R.drawable.profil),
        User("2", "minda_04", R.drawable.profil),
        User("3", "rubi_community", R.drawable.profil),
        User("4", "rizka", R.drawable.profil),
        User("5", "amanda", R.drawable.profil)
    )

    private val posts = mutableListOf(
        Post(
            "1",
            "intan_dwi",
            "Liburan ke pantai 🏖️",
            imageResId = R.drawable.img,
            profileResId = R.drawable.img
        ),
        Post(
            "2",
            "minda_04",
            "Hari yang menyenangkan! ⭐",
            imageResId = R.drawable.img_1,
            profileResId = R.drawable.img_2
        ),
        Post(
            "3",
            "rubi_community",
            "Edukasi anak SD 💚",
            imageResId = R.drawable.img_2,
            profileResId = R.drawable.profil
        ),
        Post(
            "4",
            "rizka",
            "Ngopi sore ☕",
            imageResId = R.drawable.img_3,
            profileResId = R.drawable.profil
        ),
        Post(
            "5",
            "amanda",
            "Self healing 🌿",
            imageResId = R.drawable.img_4,
            profileResId = R.drawable.profil
        )
    )

    private lateinit var storiesAdapter: StoriesAdapter
    private lateinit var postsAdapter: PostsAdapter

    // Separate variables for profile and post images
    private var currentProfileUri: Uri? = null
    private var currentProfileBitmap: Bitmap? = null
    private var currentPostUri: Uri? = null
    private var currentPostBitmap: Bitmap? = null
    private var currentImageView: ImageView? = null
    private var currentImageType: String = "" // "profile" or "post"

    // Permission launcher
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(this, "Permission ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    // Image picker launcher
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    val inputStream: InputStream? = contentResolver.openInputStream(uri)
                    val bitmap = BitmapFactory.decodeStream(inputStream)

                    // Save to appropriate variable based on type
                    if (currentImageType == "profile") {
                        currentProfileUri = uri
                        currentProfileBitmap = bitmap
                    } else {
                        currentPostUri = uri
                        currentPostBitmap = bitmap
                    }

                    // Display in ImageView
                    currentImageView?.setImageBitmap(bitmap)
                    currentImageView?.scaleType = ImageView.ScaleType.CENTER_CROP
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal memuat gambar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportActionBar?.title = "PostPrak5"

        initViews()
        setupRecyclerViews()
        setupFab()
    }

    private fun initViews() {
        rvStories = findViewById(R.id.rvStories)
        rvPosts = findViewById(R.id.rvPosts)
        fabAddPost = findViewById(R.id.fabAddPost)
    }

    private fun setupRecyclerViews() {
        storiesAdapter = StoriesAdapter(users)
        rvStories.adapter = storiesAdapter
        rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        postsAdapter = PostsAdapter(posts,
            onEditClick = { post -> showEditDialog(post) },
            onDeleteClick = { post -> showDeleteDialog(post) }
        )
        rvPosts.adapter = postsAdapter
        rvPosts.layoutManager = LinearLayoutManager(this)
    }

    private fun setupFab() {
        fabAddPost.setOnClickListener {
            showCreateDialog()
        }
    }

    private fun checkPermissionAndPickImage(imageView: ImageView, imageType: String) {
        currentImageView = imageView
        currentImageType = imageType

        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                openImagePicker()
            }
            else -> {
                requestPermissionLauncher.launch(permission)
            }
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageLauncher.launch(intent)
    }

    @SuppressLint("MissingInflatedId")
    private fun showCreateDialog() {
        // Reset all image variables
        currentProfileUri = null
        currentProfileBitmap = null
        currentPostUri = null
        currentPostBitmap = null

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_post, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<EditText>(R.id.etCaption)
        val btnAddProfile = dialogView.findViewById<Button>(R.id.btnAddProfile)
        val ivProfilePreview = dialogView.findViewById<ImageView>(R.id.ivProfilePreview)
        val btnAddImage = dialogView.findViewById<Button>(R.id.btnAddImage)
        val ivPreview = dialogView.findViewById<ImageView>(R.id.ivPreview)

        // Pick profile image
        btnAddProfile.setOnClickListener {
            checkPermissionAndPickImage(ivProfilePreview, "profile")
        }

        // Pick post image
        btnAddImage.setOnClickListener {
            checkPermissionAndPickImage(ivPreview, "post")
        }

        AlertDialog.Builder(this)
            .setTitle("Tambah Post Baru")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val username = etUsername.text.toString().trim()
                val caption = etCaption.text.toString().trim()

                if (username.isEmpty()) {
                    Toast.makeText(this, "Username tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (caption.isEmpty()) {
                    Toast.makeText(this, "Caption tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Add new user with profile photo
                if (users.none { it.username.equals(username, ignoreCase = true) }) {
                    users.add(
                        User(
                            id = System.currentTimeMillis().toString(),
                            username = username,
                            profileResId = null,
                            profileBitmap = currentProfileBitmap,
                            profileUri = currentProfileUri
                        )
                    )
                    storiesAdapter.notifyItemInserted(users.size - 1)
                }

                val newPost = Post(
                    id = System.currentTimeMillis().toString(),
                    username = username,
                    caption = caption,
                    imageUri = currentPostUri,
                    imageBitmap = currentPostBitmap,
                    profileResId = null,
                    profileBitmap = currentProfileBitmap,
                    profileUri = currentProfileUri
                )

                posts.add(0, newPost)
                postsAdapter.notifyItemInserted(0)
                rvPosts.scrollToPosition(0)

                Toast.makeText(this, "Post berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    @SuppressLint("MissingInflatedId")
    private fun showEditDialog(post: Post) {
        // Load existing images
        currentProfileUri = post.profileUri
        currentProfileBitmap = post.profileBitmap
        currentPostUri = post.imageUri
        currentPostBitmap = post.imageBitmap

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_post, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<EditText>(R.id.etCaption)
        val btnAddProfile = dialogView.findViewById<Button>(R.id.btnAddProfile)
        val ivProfilePreview = dialogView.findViewById<ImageView>(R.id.ivProfilePreview)
        val btnAddImage = dialogView.findViewById<Button>(R.id.btnAddImage)
        val ivPreview = dialogView.findViewById<ImageView>(R.id.ivPreview)

        etUsername.setText(post.username)
        etCaption.setText(post.caption)

        // Load existing profile image
        when {
            post.profileBitmap != null -> {
                ivProfilePreview.setImageBitmap(post.profileBitmap)
                ivProfilePreview.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            post.profileUri != null -> {
                ivProfilePreview.setImageURI(post.profileUri)
                ivProfilePreview.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            post.profileResId != null -> {
                ivProfilePreview.setImageResource(post.profileResId!!)
                ivProfilePreview.scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }

        // Load existing post image
        when {
            post.imageBitmap != null -> {
                ivPreview.setImageBitmap(post.imageBitmap)
                ivPreview.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            post.imageUri != null -> {
                ivPreview.setImageURI(post.imageUri)
                ivPreview.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            post.imageResId != null -> {
                ivPreview.setImageResource(post.imageResId!!)
                ivPreview.scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }

        btnAddProfile.setOnClickListener {
            checkPermissionAndPickImage(ivProfilePreview, "profile")
        }

        btnAddImage.setOnClickListener {
            checkPermissionAndPickImage(ivPreview, "post")
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Post")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val username = etUsername.text.toString().trim()
                val caption = etCaption.text.toString().trim()

                if (username.isEmpty()) {
                    Toast.makeText(this, "Username tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (caption.isEmpty()) {
                    Toast.makeText(this, "Caption tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                post.username = username
                post.caption = caption
                post.imageUri = currentPostUri
                post.imageBitmap = currentPostBitmap
                post.profileUri = currentProfileUri
                post.profileBitmap = currentProfileBitmap

                postsAdapter.notifyDataSetChanged()
                Toast.makeText(this, "Post diperbarui", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteDialog(post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Hapus ${post.username}")
            .setMessage("Apakah Anda yakin ingin menghapus post ini?")
            .setPositiveButton("Hapus") { _, _ ->
                val position = posts.indexOf(post)
                posts.remove(post)
                postsAdapter.notifyItemRemoved(position)
                Toast.makeText(this, "Post ${post.username} berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}

// StoriesAdapter
class StoriesAdapter(private val users: List<User>) :
    RecyclerView.Adapter<StoriesAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val ivProfile: ImageView = view.findViewById(R.id.ivProfile)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_story, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        holder.tvUsername.text = user.username

        when {
            user.profileBitmap != null -> {
                holder.ivProfile.setImageBitmap(user.profileBitmap)
                holder.ivProfile.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            user.profileUri != null -> {
                holder.ivProfile.setImageURI(user.profileUri)
                holder.ivProfile.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            user.profileResId != null -> {
                holder.ivProfile.setImageResource(user.profileResId)
                holder.ivProfile.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            else -> {
                holder.ivProfile.setImageResource(android.R.drawable.ic_menu_gallery)
                holder.ivProfile.scaleType = ImageView.ScaleType.CENTER_INSIDE
            }
        }
    }

    override fun getItemCount() = users.size
}

// PostsAdapter
class PostsAdapter(
    private val posts: List<Post>,
    private val onEditClick: (Post) -> Unit,
    private val onDeleteClick: (Post) -> Unit
) : RecyclerView.Adapter<PostsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val tvCaption: TextView = view.findViewById(R.id.tvCaption)
        val ivProfile: ImageView = view.findViewById(R.id.ivProfile)
        val ivPost: ImageView = view.findViewById(R.id.ivPost)
        val btnMenu: ImageButton = view.findViewById(R.id.btnMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post = posts[position]
        holder.tvUsername.text = post.username
        holder.tvCaption.text = post.caption

        // Profile image
        when {
            post.profileBitmap != null -> {
                holder.ivProfile.setImageBitmap(post.profileBitmap)
                holder.ivProfile.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            post.profileUri != null -> {
                holder.ivProfile.setImageURI(post.profileUri)
                holder.ivProfile.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            post.profileResId != null -> {
                holder.ivProfile.setImageResource(post.profileResId!!)
                holder.ivProfile.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            else -> {
                holder.ivProfile.setImageResource(android.R.drawable.ic_menu_gallery)
                holder.ivProfile.scaleType = ImageView.ScaleType.CENTER_INSIDE
            }
        }

        // Post image
        when {
            post.imageBitmap != null -> {
                holder.ivPost.setImageBitmap(post.imageBitmap)
                holder.ivPost.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            post.imageUri != null -> {
                holder.ivPost.setImageURI(post.imageUri)
                holder.ivPost.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            post.imageResId != null -> {
                holder.ivPost.setImageResource(post.imageResId!!)
                holder.ivPost.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            else -> {
                holder.ivPost.setImageResource(android.R.drawable.ic_menu_gallery)
                holder.ivPost.scaleType = ImageView.ScaleType.CENTER_INSIDE
            }
        }

        holder.btnMenu.setOnClickListener {
            showPopupMenu(holder.btnMenu, post)
        }
    }

    private fun showPopupMenu(view: View, post: Post) {
        val popup = PopupMenu(view.context, view)
        popup.menuInflater.inflate(R.menu.menu_post, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> {
                    onEditClick(post)
                    true
                }
                R.id.action_delete -> {
                    onDeleteClick(post)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    override fun getItemCount() = posts.size
}