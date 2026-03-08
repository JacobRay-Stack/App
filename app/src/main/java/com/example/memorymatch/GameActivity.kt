package com.example.memorymatch

import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.memorymatch.databinding.ActivityGameBinding

class GameActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DIFFICULTY = "difficulty"
        const val DIFFICULTY_EASY = "easy"
        const val DIFFICULTY_HARD = "hard"

        // 4x4 grid (8 pairs)
        private val EMOJIS_EASY = listOf(
            "🎮", "🎯", "🎲", "🎸",
            "🎺", "🎻", "🎹", "🎪"
        )

        // 6x6 grid (18 pairs)
        private val EMOJIS_HARD = listOf(
            "🎮", "🎯", "🎲", "🎸",
            "🎺", "🎻", "🎹", "🎪",
            "🏆", "🎃", "🌟", "🚀",
            "🦄", "🐉", "🍕", "🎠",
            "🌈", "🎡"
        )
    }

    private lateinit var binding: ActivityGameBinding
    private lateinit var adapter: CardAdapter
    private lateinit var prefs: SharedPreferences

    private val cards = mutableListOf<Card>()
    private var firstFlippedIndex = -1
    private var moves = 0
    private var matches = 0
    private var canFlip = true
    private var seconds = 0
    private var timerRunning = false
    private var difficulty = DIFFICULTY_EASY
    private var columns = 4
    private var emojis = EMOJIS_EASY

    private val handler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (timerRunning) {
                seconds++
                updateStats()
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences("MemoryMatch", MODE_PRIVATE)
        difficulty = intent.getStringExtra(EXTRA_DIFFICULTY) ?: DIFFICULTY_EASY

        if (difficulty == DIFFICULTY_HARD) {
            emojis = EMOJIS_HARD
            columns = 6
            binding.difficultyLabel.text = "Hard Mode"
        } else {
            emojis = EMOJIS_EASY
            columns = 4
            binding.difficultyLabel.text = "Easy Mode"
        }

        binding.restartButton.setOnClickListener { restartGame() }
        binding.backButton.setOnClickListener { finish() }

        setupGame()
    }

    private fun setupGame() {
        val cardEmojis = (emojis + emojis).shuffled()
        cards.clear()
        cardEmojis.forEachIndexed { index, emoji ->
            cards.add(Card(index, emoji))
        }

        adapter = CardAdapter(cards) { position -> onCardClick(position) }
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(this@GameActivity, columns)
            adapter = this@GameActivity.adapter
        }

        moves = 0
        matches = 0
        seconds = 0
        firstFlippedIndex = -1
        canFlip = true
        timerRunning = false
        handler.removeCallbacks(timerRunnable)
        updateStats()
    }

    private fun onCardClick(position: Int) {
        val card = cards[position]
        if (!canFlip || card.isFlipped || card.isMatched) return

        // Start timer on first card flip
        if (!timerRunning) {
            timerRunning = true
            handler.postDelayed(timerRunnable, 1000)
        }

        card.isFlipped = true
        adapter.notifyItemChanged(position)

        if (firstFlippedIndex == -1) {
            firstFlippedIndex = position
        } else {
            moves++
            canFlip = false
            updateStats()

            val firstIndex = firstFlippedIndex
            val firstCard = cards[firstIndex]
            firstFlippedIndex = -1

            if (firstCard.emoji == card.emoji) {
                // Match found
                firstCard.isMatched = true
                card.isMatched = true
                matches++
                canFlip = true
                adapter.notifyItemChanged(firstIndex)
                adapter.notifyItemChanged(position)

                if (matches == emojis.size) {
                    timerRunning = false
                    handler.removeCallbacks(timerRunnable)
                    handler.postDelayed({ showWinDialog() }, 300)
                }
            } else {
                // No match — flip back after a short delay
                handler.postDelayed({
                    firstCard.isFlipped = false
                    card.isFlipped = false
                    adapter.notifyItemChanged(firstIndex)
                    adapter.notifyItemChanged(position)
                    canFlip = true
                }, 900)
            }
        }
    }

    private fun updateStats() {
        binding.movesText.text = "Moves: $moves"
        binding.timerText.text = formatTime(seconds)
        val remaining = emojis.size - matches
        binding.pairsText.text = "Pairs left: $remaining"
    }

    private fun formatTime(s: Int): String {
        val m = s / 60
        val sec = s % 60
        return if (m > 0) "${m}m ${sec.toString().padStart(2, '0')}s" else "${sec}s"
    }

    private fun showWinDialog() {
        val prefKey = if (difficulty == DIFFICULTY_HARD) "hard" else "easy"
        val bestMoves = prefs.getInt("best_moves_$prefKey", -1)
        val bestTime = prefs.getInt("best_time_$prefKey", -1)
        val isNewRecord = bestMoves == -1 || moves < bestMoves ||
                (moves == bestMoves && seconds < bestTime)

        if (isNewRecord) {
            prefs.edit()
                .putInt("best_moves_$prefKey", moves)
                .putInt("best_time_$prefKey", seconds)
                .apply()
        }

        val message = buildString {
            appendLine("Moves: $moves")
            appendLine("Time: ${formatTime(seconds)}")
            appendLine()
            if (isNewRecord) {
                appendLine("🏆 New Record!")
            } else {
                appendLine("Best: $bestMoves moves in ${formatTime(bestTime)}")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("You Win! 🎉")
            .setMessage(message.trim())
            .setPositiveButton("Play Again") { _, _ -> restartGame() }
            .setNegativeButton("Menu") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun restartGame() {
        handler.removeCallbacks(timerRunnable)
        setupGame()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timerRunnable)
    }
}
