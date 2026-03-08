package com.example.memorymatch

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.memorymatch.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences("MemoryMatch", MODE_PRIVATE)

        binding.playButton.setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java))
        }

        binding.easyButton.setOnClickListener {
            startGame(GameActivity.DIFFICULTY_EASY)
        }

        binding.hardButton.setOnClickListener {
            startGame(GameActivity.DIFFICULTY_HARD)
        }
    }

    override fun onResume() {
        super.onResume()
        updateBestScores()
    }

    private fun startGame(difficulty: String) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra(GameActivity.EXTRA_DIFFICULTY, difficulty)
        startActivity(intent)
    }

    private fun updateBestScores() {
        val easyMoves = prefs.getInt("best_moves_easy", -1)
        val hardMoves = prefs.getInt("best_moves_hard", -1)

        val easyText = if (easyMoves > 0) {
            val easyTime = prefs.getInt("best_time_easy", 0)
            "Easy best: $easyMoves moves, ${formatTime(easyTime)}"
        } else {
            "Easy: No record yet"
        }

        val hardText = if (hardMoves > 0) {
            val hardTime = prefs.getInt("best_time_hard", 0)
            "Hard best: $hardMoves moves, ${formatTime(hardTime)}"
        } else {
            "Hard: No record yet"
        }

        binding.bestScoreText.text = "$easyText\n$hardText"
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return if (m > 0) "${m}m ${s}s" else "${s}s"
    }
}
