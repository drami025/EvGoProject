package com.example.evgoproject.screens.detail

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.evgoproject.R
import com.example.evgoproject.databinding.ActivityDetailBinding
import com.example.evgoproject.model.Character
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailActivity : ComponentActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.bind(
            layoutInflater.inflate(R.layout.activity_detail, null, false)
        )

        setContentView(binding.root)

        val character = intent.getParcelableExtra<Character>(CHARACTER_DETAILS)

        Glide.with(this as Context)
            .load(character?.image)
            .into(binding.characterImage)

        binding.characterName.text = character?.name
        binding.statusValue.text = character?.status
        binding.speciesValue.text = character?.species
        binding.originValue.text = character?.origin
        binding.createdValue.text = character?.created

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val viewInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(view.paddingLeft, viewInsets.top, view.paddingRight, view.paddingBottom)
            insets
        }
    }

    companion object {
        const val CHARACTER_DETAILS = "character_details"
    }
}