package com.example.chillycips

import kotlin.random.Random

object ChipBrain {
    // Q-Table: Durumları ve puanları saklar
    val qTable = mutableMapOf<String, Double>()
    private const val learningRate = 0.1
    private const val discountFactor = 0.9

    // Ajanı eğitme fonksiyonu
    fun train(episodes: Int = 100000) {
        repeat(episodes) {
            var chips = 9
            var spicy = 3
            var agentS = 0
            var userS = 0
            var turn = "agent"
            val history = mutableListOf<String>()

            while (chips > 0 && agentS < 2 && userS < 2) {
                val state = "$chips-$agentS-$userS"
                if (turn == "agent") history.add(state)

                val isSpicy = Random.nextInt(chips) < spicy
                if (isSpicy) {
                    if (turn == "agent") agentS++ else userS++
                    spicy--
                }
                chips--
                turn = if (turn == "agent") "user" else "agent"
            }

            // Ödül belirleme
            val reward = if (userS >= 2) 100.0 else if (agentS >= 2) -100.0 else 0.0

            // Q-Table güncelleme (Bellman denklemi basitleştirilmiş hali)
            history.forEach { s ->
                val oldQ = qTable.getOrDefault(s, 0.0)
                qTable[s] = oldQ + learningRate * (reward - oldQ)
            }
        }
    }
}