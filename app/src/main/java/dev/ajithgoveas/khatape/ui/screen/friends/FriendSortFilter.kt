package dev.ajithgoveas.khatape.ui.screen.friends

enum class FriendSort { NAME, HIGHEST_DEBT, HIGHEST_CREDIT }

enum class FriendFilter(val displayName: String) {
    All("All"),
    OwesYou("Owes you"),
    YouOwe("You owe"),
    Settled("Settled")
}