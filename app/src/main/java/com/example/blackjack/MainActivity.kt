package com.example.blackjack

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class MainActivity : AppCompatActivity() {

    private lateinit var tvDealerCards  : TextView
    private lateinit var tvPlayerCards  : TextView
    private lateinit var tvDealerScore  : TextView
    private lateinit var tvPlayerScore  : TextView
    private lateinit var tvStatus       : TextView
    private lateinit var tvBalance      : TextView
    private lateinit var tvBet          : TextView
    private lateinit var btnDeal        : Button
    private lateinit var btnHit         : Button
    private lateinit var btnStand       : Button
    private lateinit var btnDouble      : Button
    private lateinit var btnBet10       : Button
    private lateinit var btnBet25       : Button
    private lateinit var btnBet50       : Button
    private lateinit var btnBet100      : Button
    private lateinit var btnClearBet    : Button
    private lateinit var layoutGame     : LinearLayout
    private lateinit var layoutBetting  : LinearLayout
    private lateinit var cardDealerView : CardView
    private lateinit var cardPlayerView : CardView

    private val game = BlackjackGame()

    // ── Lifecycle ────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindViews()
        hookButtons()
        render()
    }

    // ── View binding ─────────────────────────────────────────────────────────

    private fun bindViews() {
        tvDealerCards  = findViewById(R.id.tvDealerCards)
        tvPlayerCards  = findViewById(R.id.tvPlayerCards)
        tvDealerScore  = findViewById(R.id.tvDealerScore)
        tvPlayerScore  = findViewById(R.id.tvPlayerScore)
        tvStatus       = findViewById(R.id.tvStatus)
        tvBalance      = findViewById(R.id.tvBalance)
        tvBet          = findViewById(R.id.tvBet)
        btnDeal        = findViewById(R.id.btnDeal)
        btnHit         = findViewById(R.id.btnHit)
        btnStand       = findViewById(R.id.btnStand)
        btnDouble      = findViewById(R.id.btnDouble)
        btnBet10       = findViewById(R.id.btnBet10)
        btnBet25       = findViewById(R.id.btnBet25)
        btnBet50       = findViewById(R.id.btnBet50)
        btnBet100      = findViewById(R.id.btnBet100)
        btnClearBet    = findViewById(R.id.btnClearBet)
        layoutGame     = findViewById(R.id.layoutGameButtons)
        layoutBetting  = findViewById(R.id.layoutBetting)
        cardDealerView = findViewById(R.id.cardDealer)
        cardPlayerView = findViewById(R.id.cardPlayer)
    }

    // ── Button wiring ─────────────────────────────────────────────────────────

    private fun hookButtons() {
        btnBet10.setOnClickListener   { addBet(10) }
        btnBet25.setOnClickListener   { addBet(25) }
        btnBet50.setOnClickListener   { addBet(50) }
        btnBet100.setOnClickListener  { addBet(100) }
        btnClearBet.setOnClickListener {
            game.currentBet = 0
            render()
        }

        btnDeal.setOnClickListener {
            if (game.currentBet == 0) {
                toast("Place a bet first!")
                return@setOnClickListener
            }
            game.deal()
            animateBoth()
            render()
        }

        btnHit.setOnClickListener {
            game.hit()
            animateCard(cardPlayerView)
            render()
        }

        btnStand.setOnClickListener {
            game.stand()
            render()
        }

        btnDouble.setOnClickListener {
            if (game.balance < game.currentBet) {
                toast("Not enough balance to double!")
                return@setOnClickListener
            }
            game.doubleDown()
            animateCard(cardPlayerView)
            render()
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun addBet(amount: Int) {
        if (game.state != GameState.BETTING) return
        if (game.balance < game.currentBet + amount) {
            toast("Not enough balance!")
            return
        }
        game.currentBet += amount
        render()
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun animateBoth() {
        animateCard(cardDealerView)
        animateCard(cardPlayerView)
    }

    private fun animateCard(view: CardView) {
        val sx = ObjectAnimator.ofFloat(view, "scaleX", 0f, 1f)
        val sy = ObjectAnimator.ofFloat(view, "scaleY", 0f, 1f)
        val al = ObjectAnimator.ofFloat(view, "alpha",  0f, 1f)
        AnimatorSet().apply {
            playTogether(sx, sy, al)
            duration = 280
            start()
        }
    }

    // ── Render ────────────────────────────────────────────────────────────────

    private fun render() {
        tvBalance.text = "\uD83D\uDCB0 Balance: \$${game.balance}"
        tvBet.text     = "\uD83C\uDFAF Bet: \$${game.currentBet}"

        when (game.state) {

            GameState.BETTING -> {
                tvDealerCards.text = "\uD83C\uDCA0 \uD83C\uDCA0"
                tvPlayerCards.text = "\uD83C\uDCA0 \uD83C\uDCA0"
                tvDealerScore.text = "Score: ?"
                tvPlayerScore.text = "Score: ?"
                tvStatus.text      = "Place your bet and deal!"
                layoutBetting.visibility = View.VISIBLE
                layoutGame.visibility    = View.GONE
                btnDeal.visibility       = View.VISIBLE
                refreshBetButtons()
            }

            GameState.PLAYER_TURN -> {
                tvDealerCards.text = game.dealerCards(hideHole = true)
                tvPlayerCards.text = game.playerCards()
                tvDealerScore.text = "Score: ${game.dealerVisibleScore()}"
                tvPlayerScore.text = "Score: ${game.playerScore()}"
                tvStatus.text      = "Your turn — Hit or Stand?"
                layoutBetting.visibility = View.GONE
                layoutGame.visibility    = View.VISIBLE
                btnDeal.visibility       = View.GONE
                btnDouble.isEnabled      = game.playerHand.size == 2 && game.balance >= game.currentBet
                btnHit.isEnabled         = true
                btnStand.isEnabled       = true
            }

            GameState.GAME_OVER -> {
                tvDealerCards.text = game.dealerCards(hideHole = false)
                tvPlayerCards.text = game.playerCards()
                tvDealerScore.text = "Score: ${game.dealerScore()}"
                tvPlayerScore.text = "Score: ${game.playerScore()}"
                tvStatus.text      = game.resultMessage
                layoutBetting.visibility = View.VISIBLE
                layoutGame.visibility    = View.GONE
                btnDeal.visibility       = View.VISIBLE

                val savedMessage = game.resultMessage
                game.resetRound()

                if (game.balance <= 0) {
                    game.balance = 1000
                    tvStatus.text = "$savedMessage\n\nGame over — restarting with \$1000!"
                }

                refreshBetButtons()
            }
        }
    }

    private fun refreshBetButtons() {
        val canBet = game.state == GameState.BETTING
        btnBet10.isEnabled    = canBet && game.balance >= game.currentBet + 10
        btnBet25.isEnabled    = canBet && game.balance >= game.currentBet + 25
        btnBet50.isEnabled    = canBet && game.balance >= game.currentBet + 50
        btnBet100.isEnabled   = canBet && game.balance >= game.currentBet + 100
        btnClearBet.isEnabled = canBet && game.currentBet > 0
        btnDeal.isEnabled     = game.currentBet > 0
    }
}
