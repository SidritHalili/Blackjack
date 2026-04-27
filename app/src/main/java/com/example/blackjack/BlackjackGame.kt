package com.example.blackjack

enum class GameState {
    BETTING,
    PLAYER_TURN,
    GAME_OVER
}

data class Card(val suit: String, val rank: String) {

    val value: Int
        get() = when (rank) {
            "A"                  -> 11
            "K", "Q", "J", "10" -> 10
            else                 -> rank.toInt()
        }

    override fun toString(): String = "$rank$suit"
}

class BlackjackGame {

    private val suits = listOf("\u2660", "\u2665", "\u2666", "\u2663")
    private val ranks = listOf("2","3","4","5","6","7","8","9","10","J","Q","K","A")
    private val deck  = mutableListOf<Card>()

    var playerHand    = mutableListOf<Card>()
    var dealerHand    = mutableListOf<Card>()
    var balance       = 1000
    var currentBet    = 0
    var state         = GameState.BETTING
    var resultMessage = ""
    var playerTurn    = false

    init {
        buildDeck()
    }

    private fun buildDeck() {
        deck.clear()
        repeat(6) {
            suits.forEach { s ->
                ranks.forEach { r ->
                    deck.add(Card(s, r))
                }
            }
        }
        deck.shuffle()
    }

    private fun draw(): Card {
        if (deck.size < 52) buildDeck()
        return deck.removeAt(0)
    }

    fun score(hand: List<Card>): Int {
        var total = hand.sumOf { it.value }
        var aces  = hand.count { it.rank == "A" }
        while (total > 21 && aces > 0) {
            total -= 10
            aces--
        }
        return total
    }

    fun playerScore() = score(playerHand)
    fun dealerScore()  = score(dealerHand)

    fun playerCards(): String = playerHand.joinToString("  ")

    fun dealerCards(hideHole: Boolean): String {
        return if (hideHole && dealerHand.size >= 2) {
            "\uD83C\uDCA0  ${dealerHand[0]}"
        } else {
            dealerHand.joinToString("  ")
        }
    }

    fun dealerVisibleScore(): String {
        return if (playerTurn && dealerHand.isNotEmpty()) {
            "${dealerHand[0].value}+"
        } else {
            dealerScore().toString()
        }
    }

    fun deal() {
        playerHand = mutableListOf(draw(), draw())
        dealerHand = mutableListOf(draw(), draw())
        balance   -= currentBet
        playerTurn = true
        state      = GameState.PLAYER_TURN

        if (score(playerHand) == 21) {
            playerTurn = false
            finishHand()
        }
    }

    fun hit() {
        playerHand.add(draw())
        val s = score(playerHand)
        when {
            s > 21  -> { playerTurn = false; finishHand() }
            s == 21 -> stand()
        }
    }

    fun stand() {
        playerTurn = false
        while (score(dealerHand) < 17) {
            dealerHand.add(draw())
        }
        finishHand()
    }

    fun doubleDown() {
        balance    -= currentBet
        currentBet *= 2
        playerHand.add(draw())
        playerTurn = false
        if (score(playerHand) > 21) {
            finishHand()
        } else {
            stand()
        }
    }

    private fun finishHand() {
        val ps = score(playerHand)
        val ds = score(dealerHand)
        val playerBJ = playerHand.size == 2 && ps == 21
        val dealerBJ = dealerHand.size == 2 && ds == 21

        when {
            playerBJ && dealerBJ -> {
                balance += currentBet
                resultMessage = "\uD83E\uDD1D Push \u2014 both Blackjack! Bet returned."
            }
            playerBJ -> {
                val win = (currentBet * 1.5).toInt()
                balance += currentBet + win
                resultMessage = "\uD83C\uDF89 BLACKJACK! You win \$$win!"
            }
            ps > 21 -> {
                resultMessage = "\uD83D\uDCA5 Bust! You lose \$$currentBet."
            }
            ds > 21 -> {
                balance += currentBet * 2
                resultMessage = "\uD83C\uDF8A Dealer busts! You win \$$currentBet!"
            }
            ps > ds -> {
                balance += currentBet * 2
                resultMessage = "\uD83C\uDFC6 You win \$$currentBet! ($ps vs $ds)"
            }
            ps < ds -> {
                resultMessage = "\uD83D\uDE22 Dealer wins. ($ps vs $ds)"
            }
            else -> {
                balance += currentBet
                resultMessage = "\uD83E\uDD1D Push \u2014 tie! Bet returned."
            }
        }
        state = GameState.GAME_OVER
    }

    fun resetRound() {
        currentBet = 0
        state      = GameState.BETTING
        playerTurn = false
    }
}
