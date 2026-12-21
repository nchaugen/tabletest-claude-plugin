import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// The screen a user starts from.
    enum Screen: String {
        case library
        case playlist
        case playlistWithAnUnreadRule = "playlist with an unread rule"

        /// The library has no rules and shows songs most recently added first. The playlist is
        /// "Late-night jazz": jazz, most recently added first.
        func opened() -> PlaylistScreen {
            let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)
            switch self {
            case .library:
                return .library(SongQuery(rules: SmartRules(), order: .recentlyAdded))
            case .playlist:
                return .opening(SavedPlaylist(name: "Late-night jazz", query: jazz, unreadRules: 0))
            case .playlistWithAnUnreadRule:
                return .opening(SavedPlaylist(name: "Late-night jazz", query: jazz, unreadRules: 1))
            }
        }
    }

    /// What the user does to the rules and the order on screen.
    enum Change: String {
        case none = "no change"
        case addsAGenreRule = "adds a genre rule"
        case addsARatingRule = "adds a rating rule"
        case addsAnUnplayedOnlyRule = "adds an unplayed-only rule"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        func applied(to query: SongQuery) -> SongQuery {
            var changed = query
            switch self {
            case .none: break
            case .addsAGenreRule: changed.rules.genres.insert(.rock)
            case .addsARatingRule: changed.rules.minRating = 4
            case .addsAnUnplayedOnlyRule: changed.rules.unplayedOnly = true
            case .changesTheOrder: changed.order = .artist
            case .removesEveryRule: changed.rules = SmartRules()
            }
            return changed
        }
    }

    /// A playlist needs a rule to be updated or saved anew; the library needs one to be saved as a
    /// playlist. A playlist that holds an unread rule is never offered an update.
    @TableTest("""
        Scenario                        | Screen                                   | Change                                                              | Edited? | Actions?
        Library with no rules           | library                                  | no change                                                           | false   | []
        Rule chosen on the library      | library                                  | {adds a genre rule, adds a rating rule, adds an unplayed-only rule} | false   | [saveAsPlaylist]
        Library only re-sorted          | library                                  | changes the order                                                   | false   | []
        Playlist untouched              | {playlist, playlist with an unread rule} | no change                                                           | false   | []
        Playlist given a rule           | playlist                                 | adds a rating rule                                                  | true    | [revert, saveAsNew, update]
        Playlist re-sorted              | playlist                                 | changes the order                                                   | true    | [revert, saveAsNew, update]
        Playlist left without a rule    | playlist                                 | removes every rule                                                  | true    | [revert]
        Playlist holding an unread rule | playlist with an unread rule             | adds a rating rule                                                  | true    | [revert, saveAsNew]
        """)
    func offersTheActionsTheRulesOnScreenAllow(
        screen: Screen, change: Change, edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        var opened = screen.opened()
        opened.query = change.applied(to: opened.query)
        #expect(opened.isEdited == edited)
        #expect(opened.actions == actions)
    }
}
