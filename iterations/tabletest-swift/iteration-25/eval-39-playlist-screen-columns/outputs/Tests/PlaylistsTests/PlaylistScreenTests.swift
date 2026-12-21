import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// Where the screen starts: the whole library, or the smart playlist "Late-night jazz".
    enum Screen: String {
        case library
        case playlist
        case playlistWithUnreadRule = "playlist with an unread rule"

        /// The library starts with no rule, the playlists with the rule "jazz"; all most recently added first.
        func opened(after change: Change) -> PlaylistScreen {
            switch self {
            case .library:
                PlaylistScreen.library(change.applied(to: SongQuery(rules: SmartRules(), order: .recentlyAdded)))
            case .playlist:
                opened(playlist(unreadRules: 0), after: change)
            case .playlistWithUnreadRule:
                opened(playlist(unreadRules: 1), after: change)
            }
        }

        private func playlist(unreadRules: Int) -> SavedPlaylist {
            SavedPlaylist(
                name: "Late-night jazz",
                query: SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded),
                unreadRules: unreadRules)
        }

        private func opened(_ playlist: SavedPlaylist, after change: Change) -> PlaylistScreen {
            PlaylistScreen(source: .playlist(playlist), query: change.applied(to: playlist.query))
        }
    }

    /// What the user does to the rules on screen.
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

    /// The library never counts as edited. Opening a playlist with an unread rule is never offered
    /// "update": writing it back would delete the rule a newer app version added.
    @TableTest("""
        Scenario                            | Screen                       | Change                                                                                 | Edited? | Actions?
        Library with no rule to save        | library                      | {no change, changes the order}                                                         | false   | []
        Library with a rule to save         | library                      | {adds a genre rule, adds a rating rule, adds an unplayed-only rule}                    | false   | [saveAsPlaylist]
        Playlist, query as stored           | playlist                     | no change                                                                              | false   | []
        Playlist with rules to write back   | playlist                     | {adds a genre rule, adds a rating rule, adds an unplayed-only rule, changes the order} | true    | [revert, saveAsNew, update]
        Playlist query without any rule     | playlist                     | removes every rule                                                                     | true    | [revert]
        Unread rule, query as stored        | playlist with an unread rule | no change                                                                              | false   | []
        Unread rule, rules still on screen  | playlist with an unread rule | {adds a genre rule, adds a rating rule, adds an unplayed-only rule, changes the order} | true    | [revert, saveAsNew]
        Unread rule, query without any rule | playlist with an unread rule | removes every rule                                                                     | true    | [revert]
        """)
    func offersTheActionsTheRulesOnScreenCall(screen: Screen, change: Change, edited: Bool, actions: [PlaylistScreen.Action]) {
        let opened = screen.opened(after: change)
        #expect(opened.isEdited == edited)
        #expect(opened.actions == actions)
    }
}
