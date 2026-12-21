import TableTest
import Testing
@testable import Playlists

/// Fixture: the library opens with no rules, most recently added first. The smart playlist
/// "Late-night jazz" holds jazz, most recently added first. The user makes the change on the
/// screen and has not updated the playlist.
struct PlaylistScreenTests {

    enum Screen: String {
        case library
        case playlist
        case playlistWithUnreadRule = "playlist with an unread rule"

        func afterChange(_ change: Change) -> PlaylistScreen {
            let query = change.applied(to: baseQuery)
            switch self {
            case .library: return .library(query)
            case .playlist: return PlaylistScreen(source: .playlist(Self.lateNightJazz(unreadRules: 0)), query: query)
            case .playlistWithUnreadRule:
                return PlaylistScreen(source: .playlist(Self.lateNightJazz(unreadRules: 1)), query: query)
            }
        }

        private var baseQuery: SongQuery {
            self == .library
                ? SongQuery(rules: SmartRules(), order: .recentlyAdded)
                : SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)
        }

        private static func lateNightJazz(unreadRules: Int) -> SavedPlaylist {
            SavedPlaylist(
                name: "Late-night jazz",
                query: SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded),
                unreadRules: unreadRules)
        }
    }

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

    @TableTest("""
        Scenario                          | Screen                       | Change                                                                                 | Edited? | Actions?
        Library without a rule            | library                      | {no change, changes the order}                                                         | false   | []
        Library with a rule chosen        | library                      | {adds a genre rule, adds a rating rule, adds an unplayed-only rule}                    | false   | [saveAsPlaylist]
        Playlist on first opening         | playlist                     | no change                                                                              | false   | []
        Playlist with a rule or order set | playlist                     | {adds a genre rule, adds a rating rule, adds an unplayed-only rule, changes the order} | true    | [revert, saveAsNew, update]
        Playlist stripped of its rules    | playlist                     | removes every rule                                                                     | true    | [revert]
        Unread rule, first opening        | playlist with an unread rule | no change                                                                              | false   | []
        Unread rule, rule or order set    | playlist with an unread rule | {adds a genre rule, adds a rating rule, adds an unplayed-only rule, changes the order} | true    | [revert, saveAsNew]
        Unread rule, rules stripped       | playlist with an unread rule | removes every rule                                                                     | true    | [revert]
        """)
    func offersTheActionsTheScreenRulesGive(
        screen: Screen, change: Change, edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        let open = screen.afterChange(change)
        #expect(open.isEdited == edited)
        #expect(open.actions == actions)
    }
}
