package com.example.matchinggame

import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MatchingGameActivity : AppCompatActivity() {

    // UI Components
    private lateinit var rvLeftColumn: RecyclerView
    private lateinit var rvRightColumn: RecyclerView
    private lateinit var tvTimer: TextView
    private lateinit var tvCombo: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnClose: ImageButton

    // Adapters
    private lateinit var leftAdapter: MatchingCardAdapter
    private lateinit var rightAdapter: MatchingCardAdapter

    // Game Data
    private val wordPairs = listOf(
        WordPair(1, "brown", "marrón"),
        WordPair(2, "phone", "teléfono"),
        WordPair(3, "coat", "abrigo"),
        WordPair(4, "to pay", "pagar"),
        WordPair(5, "salad", "ensalada")
    )

    private lateinit var leftCards: MutableList<MatchingCard>
    private lateinit var rightCards: MutableList<MatchingCard>

    // Game State
    private var selectedLeftPosition: Int? = null
    private var selectedRightPosition: Int? = null
    private var matchedPairs = 0
    private var comboCount = 0
    private var countDownTimer: CountDownTimer? = null
    private var timeLeftInMillis = 120000L // 2 minutes

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_matching_game)

        initializeViews()
        setupGame()
        startTimer()
    }

    private fun initializeViews() {
        rvLeftColumn = findViewById(R.id.rvLeftColumn)
        rvRightColumn = findViewById(R.id.rvRightColumn)
        tvTimer = findViewById(R.id.tvTimer)
        tvCombo = findViewById(R.id.tvCombo)
        progressBar = findViewById(R.id.progressBar)
        btnClose = findViewById(R.id.btnClose)

        btnClose.setOnClickListener { finish() }
    }

    private fun setupGame() {
        leftCards = wordPairs.map { pair ->
            MatchingCard(
                pairId = pair.id,
                word = pair.englishWord,
                isLeftColumn = true
            )
        }.shuffled().toMutableList()

        rightCards = wordPairs.map { pair ->
            MatchingCard(
                pairId = pair.id,
                word = pair.translatedWord,
                isLeftColumn = false
            )
        }.shuffled().toMutableList()

        leftAdapter = MatchingCardAdapter(leftCards) { position, card ->
            onLeftCardClicked(position, card)
        }
        rvLeftColumn.apply {
            layoutManager = LinearLayoutManager(this@MatchingGameActivity)
            adapter = leftAdapter
        }

        rightAdapter = MatchingCardAdapter(rightCards) { position, card ->
            onRightCardClicked(position, card)
        }
        rvRightColumn.apply {
            layoutManager = LinearLayoutManager(this@MatchingGameActivity)
            adapter = rightAdapter
        }

        updateProgress()
    }

    private fun onLeftCardClicked(position: Int, card: MatchingCard) {
        selectedLeftPosition?.let { prevPos ->
            leftAdapter.updateCardSelection(prevPos, false)
        }

        selectedLeftPosition = position
        leftAdapter.updateCardSelection(position, true)

        checkForMatch()
    }

    private fun onRightCardClicked(position: Int, card: MatchingCard) {
        selectedRightPosition?.let { prevPos ->
            rightAdapter.updateCardSelection(prevPos, false)
        }

        selectedRightPosition = position
        rightAdapter.updateCardSelection(position, true)

        checkForMatch()
    }

    private fun checkForMatch() {
        val leftPos = selectedLeftPosition
        val rightPos = selectedRightPosition

        // Wait until both cards are selected
        if (leftPos == null || rightPos == null) return

        val leftCard = leftCards[leftPos]
        val rightCard = rightCards[rightPos]

        // Check if pair IDs match
        if (leftCard.pairId == rightCard.pairId) {
            // Correct match!
            handleCorrectMatch(leftPos, rightPos)
        } else {
            // Incorrect match
            handleIncorrectMatch(leftPos, rightPos)
        }
    }

    private fun handleCorrectMatch(leftPos: Int, rightPos: Int) {
        comboCount++
        updateCombo()

        leftAdapter.markAsMatched(leftPos)
        rightAdapter.markAsMatched(rightPos)

        val leftViewHolder = rvLeftColumn.findViewHolderForAdapterPosition(leftPos)
        val rightViewHolder = rvRightColumn.findViewHolderForAdapterPosition(rightPos)

        leftViewHolder?.itemView?.let { animateFadeOut(it) }
        rightViewHolder?.itemView?.let { animateFadeOut(it) }

        matchedPairs++
        updateProgress()

        selectedLeftPosition = null
        selectedRightPosition = null

        if (matchedPairs == wordPairs.size) {
            handleGameComplete()
        }
    }

    private fun handleIncorrectMatch(leftPos: Int, rightPos: Int) {
        comboCount = 0
        updateCombo()

        val leftViewHolder = rvLeftColumn.findViewHolderForAdapterPosition(leftPos)
        val rightViewHolder = rvRightColumn.findViewHolderForAdapterPosition(rightPos)

        leftAdapter.animateIncorrectMatch(leftPos, leftViewHolder)
        rightAdapter.animateIncorrectMatch(rightPos, rightViewHolder)

        leftViewHolder?.itemView?.postDelayed({
            leftAdapter.updateCardSelection(leftPos, false)
            rightAdapter.updateCardSelection(rightPos, false)
            selectedLeftPosition = null
            selectedRightPosition = null
        }, 500)
    }

    private fun animateFadeOut(view: View) {
        val fadeOut = AnimationUtils.loadAnimation(this, R.anim.anim_fade_scale)
        view.startAnimation(fadeOut)
    }

    private fun updateCombo() {
        tvCombo.text = "COMBO x$comboCount"
        if (comboCount > 0) {
            tvCombo.setTextColor(getColor(R.color.correctMatch))
        } else {
            tvCombo.setTextColor(getColor(R.color.textSecondary))
        }
    }

    private fun updateProgress() {
        val progress = (matchedPairs.toFloat() / wordPairs.size * 100).toInt()
        ObjectAnimator.ofInt(progressBar, "progress", progress)
            .setDuration(300)
            .start()
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimer()
            }

            override fun onFinish() {
                handleTimeUp()
            }
        }.start()
    }

    private fun updateTimer() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        tvTimer.text = String.format("%d:%02d", minutes, seconds)
    }

    private fun handleTimeUp() {
        Toast.makeText(this, "Time's up!", Toast.LENGTH_SHORT).show()
        // You can add game over logic here
    }

    private fun handleGameComplete() {
        countDownTimer?.cancel()
        Toast.makeText(this, "🎉 Perfect! All pairs matched!", Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}