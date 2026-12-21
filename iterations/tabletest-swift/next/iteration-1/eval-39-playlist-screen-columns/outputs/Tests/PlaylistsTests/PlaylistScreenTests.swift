import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// Where the user opened the screen. The library starts with no rule, ordered by recently added.
    /// The smart playlist "Late-night jazz" holds jazz, most recently added first; the file of the
    /// playlist with an unread rule also holds one rule that this app version could not read.
    enum OpenedFrom: String {
        case library = "the library"
        case playlist = "a playlist"
        case playlistWithAnUnreadRule = "a playlist with an unread rule"

        static let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)

        var screen: PlaylistScreen {
            switch self {
            case .library:
                .library(SongQuery(rules: SmartRules(), order: .recentlyAdded))
            case .playlist:
                .opening(SavedPlaylist(name: "Late-night jazz", query: Self.jazz, unreadRules: 0))
            case .playlistWithAnUnreadRule:
                .opening(SavedPlaylist(name: "Late-night jazz", query: Self.jazz, unreadRules: 1))
            }
        }
    }

    /// What the user does to the rules and the order on screen.
    enum Change: String {
        case none = "no change"
        case addsARatingRule = "adds a rating rule"
        case limitsToUnplayedSongs = "limits to unplayed songs"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        func applied(to query: SongQuery) -> SongQuery {
            var changed = query
            switch self {
            case .none: break
            case .addsARatingRule: changed.rules.minRating = 4
            case .limitsToUnplayedSongs: changed.rules.unplayedOnly = true
            case .changesTheOrder: changed.order = .artist
            case .removesEveryRule: changed.rules = SmartRules()
            }
            return changed
        }
    }

    /// The order and the kind of rule do not matter to a library: it offers to save any rule.
    /// A playlist is edited by any change to its query. A playlist needs a rule to be saved, and
    /// one with an unread rule is never updated in place.
    @TableTest("""
        Scenario                        | Opened From                    | Change                                         | Edited? | Actions?
        Library as opened               | the library                    | no change                                      | false   | []
        Library with a rule             | the library                    | {adds a rating rule, limits to unplayed songs} | false   | [saveAsPlaylist]
        Library in another order        | the library                    | changes the order                              | false   | []
        Playlist as saved               | a playlist                     | no change                                      | false   | []
        Playlist reshaped on screen     | a playlist                     | {adds a rating rule, changes the order}        | true    | [revert, saveAsNew, update]
        Playlist emptied of rules       | a playlist                     | removes every rule                             | true    | [revert]
        Unread rule, as saved           | a playlist with an unread rule | no change                                      | false   | []
        Unread rule, reshaped on screen | a playlist with an unread rule | adds a rating rule                             | true    | [revert, saveAsNew]
        """)
    func offersTheActionsTheScreenRulesGive(
        openedFrom: OpenedFrom, change: Change, edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        var screen = openedFrom.screen
        screen.query = change.applied(to: screen.query)
        #expect(screen.isEdited == edited)
        #expect(screen.actions == actions)
    }
}
