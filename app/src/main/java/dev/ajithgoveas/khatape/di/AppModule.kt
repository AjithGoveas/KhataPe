package dev.ajithgoveas.khatape.di

import androidx.room.Room
import androidx.work.WorkManager
import dev.ajithgoveas.khatape.data.local.AppDatabase
import dev.ajithgoveas.khatape.data.local.PreferenceManager
import dev.ajithgoveas.khatape.data.repository.FriendRepository
import dev.ajithgoveas.khatape.data.repository.FriendSummaryRepository
import dev.ajithgoveas.khatape.data.repository.ReminderRepositoryImpl
import dev.ajithgoveas.khatape.data.repository.SettingsRepository
import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import dev.ajithgoveas.khatape.data.worker.DueSummaryWorker
import dev.ajithgoveas.khatape.data.worker.ReminderWorker
import dev.ajithgoveas.khatape.data.worker.SettleTransactionWorker
import dev.ajithgoveas.khatape.domain.repository.ReminderRepository
import dev.ajithgoveas.khatape.domain.usecase.transaction.AddTransactionUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.CreateFriendUseCase
import dev.ajithgoveas.khatape.domain.usecase.settings.DeleteAllUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.DeleteFriendUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.DeleteTransactionUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendByIdUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendSummariesUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendSummaryByIdUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.GetTransactionByIdUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.GetTransactionsForFriendUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.SettleTransactionUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.UpdateTransactionUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetBalanceOverviewUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetCashFlowHistoryUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetDistributionUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetNetWorthTrendUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetUserBudgetUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetWeeklyFlowUseCase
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
import dev.ajithgoveas.khatape.data.local.datastore.AuthDataStoreManager
import dev.ajithgoveas.khatape.domain.repository.AuthRepository
import dev.ajithgoveas.khatape.data.repository.AuthRepositoryImpl
import dev.ajithgoveas.khatape.domain.usecase.auth.RegisterUserUseCase
import dev.ajithgoveas.khatape.domain.usecase.auth.LoginUserUseCase
import dev.ajithgoveas.khatape.domain.usecase.auth.CheckAuthStatusUseCase
import dev.ajithgoveas.khatape.ui.screen.auth.AuthViewModel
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
            .fallbackToDestructiveMigration(false)
            .build()
    }

    // DAOs
    single { get<AppDatabase>().friendDao() }
    single { get<AppDatabase>().transactionDao() }
    single { get<AppDatabase>().friendSummaryDao() }

    // Repositories & Preferences
    singleOf(::PreferenceManager)
    singleOf(::SettingsRepository)
    singleOf(::FriendRepository)
    singleOf(::TransactionRepository)
    singleOf(::FriendSummaryRepository)
    singleOf(::ReminderRepositoryImpl) bind ReminderRepository::class
    singleOf(::AuthDataStoreManager)
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class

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
    factoryOf(::GetCashFlowHistoryUseCase)
    factoryOf(::ScheduleReminderUseCase)
    factoryOf(::GetUserBudgetUseCase)
    factoryOf(::RegisterUserUseCase)
    factoryOf(::LoginUserUseCase)
    factoryOf(::CheckAuthStatusUseCase)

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
    viewModelOf(::AuthViewModel)

    // Workers
    workerOf(::SettleTransactionWorker)
    workerOf(::ReminderWorker)
    workerOf(::DueSummaryWorker)
}
