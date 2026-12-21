import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// Where the screen starts. The library has no rule and is sorted by recently added. The
    /// smart playlist "Late-night jazz" holds jazz, most recently added first.
    enum Opened: String {
        case library
        case playlist
        case playlistWithAnUnreadRule = "playlist with an unread rule"

        var screen: PlaylistScreen {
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

    /// What the user does to the rules or the order on screen.
    enum Change: String {
        case none = "no change"
        case addsAGenreRule = "adds a genre rule"
        case addsAMinimumRating = "adds a minimum rating"
        case limitsToUnplayedSongs = "limits to unplayed songs"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        func applied(to screen: PlaylistScreen) -> PlaylistScreen {
            var changed = screen
            switch self {
            case .none: break
            case .addsAGenreRule: changed.query.rules.genres.insert(.rock)
            case .addsAMinimumRating: changed.query.rules.minRating = 4
            case .limitsToUnplayedSongs: changed.query.rules.unplayedOnly = true
            case .changesTheOrder: changed.query.order = .artist
            case .removesEveryRule: changed.query.rules = SmartRules()
            }
            return changed
        }
    }

    /// The library is never edited. A playlist is offered actions only once its rules or order
    /// differ from the stored ones, and a playlist needs a rule. A playlist with an unread rule
    /// is never offered "update": writing it back would delete that rule.
    @TableTest("Offers the actions the screen rules give", table: """
        Scenario                    | Opened                       | Change                                                               | Edited? | Actions?
        Library without rules       | library                      | {no change, changes the order, removes every rule}                   | false   | []
        Library with rules          | library                      | {adds a genre rule, adds a minimum rating, limits to unplayed songs} | false   | [saveAsPlaylist]
        Playlist as stored          | playlist                     | no change                                                            | false   | []
        Playlist with a rule added  | playlist                     | {adds a genre rule, adds a minimum rating, limits to unplayed songs} | true    | [revert, saveAsNew, update]
        Playlist in another order   | playlist                     | changes the order                                                    | true    | [revert, saveAsNew, update]
        Playlist left without rules | playlist                     | removes every rule                                                   | true    | [revert]
        Unread rule, as stored      | playlist with an unread rule | no change                                                            | false   | []
        Unread rule, a rule added   | playlist with an unread rule | {adds a genre rule, adds a minimum rating, limits to unplayed songs} | true    | [revert, saveAsNew]
        Unread rule, another order  | playlist with an unread rule | changes the order                                                    | true    | [revert, saveAsNew]
        Unread rule, no rules left  | playlist with an unread rule | removes every rule                                                   | true    | [revert]
        """)
    func offersTheActions(opened: Opened, change: Change, edited: Bool, actions: [PlaylistScreen.Action]) {
        let screen = change.applied(to: opened.screen)
        #expect(screen.isEdited == edited)
        #expect(screen.actions == actions)
    }
}
