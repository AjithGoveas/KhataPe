package dev.ajithgoveas.khatape.domain.usecase.analytics

import dev.ajithgoveas.khatape.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class GetUserBudgetUseCase(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<Double> = settingsRepository.getBudgetLimit()
}
