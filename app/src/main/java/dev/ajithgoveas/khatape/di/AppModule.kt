package dev.ajithgoveas.khatape.di

import androidx.room.Room
import androidx.work.WorkManager
import dev.ajithgoveas.khatape.data.local.AppDatabase
import dev.ajithgoveas.khatape.data.local.ThemePreferenceManager
import dev.ajithgoveas.khatape.data.repository.FriendRepository
import dev.ajithgoveas.khatape.data.repository.FriendSummaryRepository
import dev.ajithgoveas.khatape.data.repository.ReminderRepositoryImpl
import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import dev.ajithgoveas.khatape.data.worker.DueSummaryWorker
import dev.ajithgoveas.khatape.data.worker.ReminderWorker
import dev.ajithgoveas.khatape.data.worker.SettleTransactionWorker
import dev.ajithgoveas.khatape.domain.repository.ReminderRepository
import dev.ajithgoveas.khatape.domain.usecase.*
import dev.ajithgoveas.khatape.domain.usecase.analytics.*
import dev.ajithgoveas.khatape.domain.usecase.notification.ScheduleReminderUseCase
import dev.ajithgoveas.khatape.ui.screen.addExpense.AddExpenseViewModel
import dev.ajithgoveas.khatape.ui.screen.analytics.AnalyticsViewModel
import dev.ajithgoveas.khatape.ui.screen.dashboard.DashboardViewModel
import dev.ajithgoveas.khatape.ui.screen.editExpense.EditExpenseViewModel
import dev.ajithgoveas.khatape.ui.screen.friendDetail.FriendDetailViewModel
import dev.ajithgoveas.khatape.ui.screen.friends.CreateFriendViewModel
import dev.ajithgoveas.khatape.ui.screen.friends.FriendsViewModel
import dev.ajithgoveas.khatape.ui.screen.settings.SettingsViewModel
import dev.ajithgoveas.khatape.ui.screen.viewExpense.ViewExpenseViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {
    // Database
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "khatape.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    // DAOs
    single { get<AppDatabase>().friendDao() }
    single { get<AppDatabase>().transactionDao() }
    single { get<AppDatabase>().friendSummaryDao() }

    // Repositories & Preferences
    singleOf(::ThemePreferenceManager)
    singleOf(::FriendRepository)
    singleOf(::TransactionRepository)
    singleOf(::FriendSummaryRepository)
    singleOf(::ReminderRepositoryImpl) bind ReminderRepository::class

    // WorkManager
    single { WorkManager.getInstance(androidContext()) }

    // Use Cases
    factoryOf(::AddTransactionUseCase)
    factoryOf(::CreateFriendUseCase)
    factoryOf(::DeleteAllUseCase)
    factoryOf(::DeleteFriendUseCase)
    factoryOf(::DeleteTransactionUseCase)
    factoryOf(::GetFriendByIdUseCase)
    factoryOf(::GetFriendSummariesUseCase)
    factoryOf(::GetFriendSummaryByIdUseCase)
    factoryOf(::GetTransactionByIdUseCase)
    factoryOf(::GetTransactionsForFriendUseCase)
    factoryOf(::SettleTransactionUseCase)
    factoryOf(::UpdateTransactionUseCase)
    factoryOf(::GetBalanceOverviewUseCase)
    factoryOf(::GetDistributionUseCase)
    factoryOf(::GetNetWorthTrendUseCase)
    factoryOf(::GetWeeklyFlowUseCase)
    factoryOf(::ScheduleReminderUseCase)

    // ViewModels
    viewModelOf(::DashboardViewModel)
    viewModelOf(::FriendsViewModel)
    viewModelOf(::CreateFriendViewModel)
    viewModelOf(::FriendDetailViewModel)
    viewModelOf(::AddExpenseViewModel)
    viewModelOf(::EditExpenseViewModel)
    viewModelOf(::ViewExpenseViewModel)
    viewModelOf(::AnalyticsViewModel)
    viewModelOf(::SettingsViewModel)

    // Workers
    workerOf(::SettleTransactionWorker)
    workerOf(::ReminderWorker)
    workerOf(::DueSummaryWorker)
}
