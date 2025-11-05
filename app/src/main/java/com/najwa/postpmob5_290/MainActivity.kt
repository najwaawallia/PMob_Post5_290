package com.najwa.postpmob5_290

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.najwa.postpmob5_290.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter
    private val postList = mutableListOf<Post>()

    private val addPostLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                val nama = data?.getStringExtra("nama") ?: ""
                val caption = data?.getStringExtra("caption") ?: ""
                val imageUri = data?.getStringExtra("imageUri") ?: ""
                val uri = Uri.parse(imageUri)

                postList.add(0, Post(uri, nama, uri, caption))
                postAdapter.notifyItemInserted(0)
                binding.postRecyclerView.scrollToPosition(0)
            }
        }
    private val editPostLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val newCaption = data?.getStringExtra("newCaption") ?: ""
                val newImageUri = data?.getStringExtra("newImageUri") ?: ""
                val position = data?.getIntExtra("position", -1) ?: -1

                if (position != -1) {
                    val post = postList[position]
                    post.caption = newCaption
                    post.postImageUri = if (newImageUri.isNotEmpty()) Uri.parse(newImageUri) else post.postImageUri
                    postAdapter.notifyItemChanged(position)
                }
            }
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ tombol tambah post
        binding.btnAddPost.setOnClickListener {
            val intent = Intent(this, AddPostActivity::class.java)
            addPostLauncher.launch(intent)
        }

        // daftar story
        val storyList = listOf(
            Story(R.drawable.ww, "najwaaawallia"),
            Story(R.drawable.bebek, "bebek"),
            Story(R.drawable.ayam, "ayam"),
            Story(R.drawable.kuda, "kuda"),
            Story(R.drawable.kambing, "kambing"),
            Story(R.drawable.buaya, "buaya"),
            Story(R.drawable.kelinci, "kelinci"),
            Story(R.drawable.ikan, "ikan")
        )

        storyAdapter = StoryAdapter(storyList)
        binding.storyRecyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.storyRecyclerView.adapter = storyAdapter

        postList.addAll(
            listOf(
                Post(
                    Uri.parse("android.resource://$packageName/${R.drawable.ww}"),
                    "najwaaawallia",
                    Uri.parse("android.resource://$packageName/${R.drawable.wawa}"),
                    "Uwiii indah bangett!"
                ),
                Post(
                    Uri.parse("android.resource://$packageName/${R.drawable.bebek}"),
                    "jeno",
                    Uri.parse("android.resource://$packageName/${R.drawable.jeno}"),
                    "Handsome :P"
                ),
                Post(
                    Uri.parse("android.resource://$packageName/${R.drawable.kuda}"),
                    "jaemin",
                    Uri.parse("android.resource://$packageName/${R.drawable.jaemin}"),
                    "Jangan lupa streaming nanti yaa!!"
                ),
                Post(
                    Uri.parse("android.resource://$packageName/${R.drawable.buaya}"),
                    "renjun",
                    Uri.parse("android.resource://$packageName/${R.drawable.renjun}"),
                    "Madang semuaaa :D"
                )
            )
        )

        postAdapter = PostAdapter(
            postList,
            onEdit = { post, position ->
                val intent = Intent(this, EditPostActivity::class.java)
                intent.putExtra("position", position)
                intent.putExtra("imageUri", post.postImageUri.toString())
                intent.putExtra("caption", post.caption)
                editPostLauncher.launch(intent)
            },
            onDelete = { position ->
                postList.removeAt(position)
                postAdapter.notifyItemRemoved(position)
            }
        )

        binding.postRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.postRecyclerView.adapter = postAdapter
    }
}
