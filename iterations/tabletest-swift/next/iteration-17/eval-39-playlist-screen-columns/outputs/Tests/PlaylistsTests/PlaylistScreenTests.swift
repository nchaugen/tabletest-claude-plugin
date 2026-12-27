import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// The library lists every song until the user sets a rule. The sort order is not a rule.
    @TableTest("""
        Scenario            | Genres | Minimum Rating | Unplayed Only | Order                   | Actions?
        No rule set         | {}     |                | false         | {recentlyAdded, artist} | []
        Genre rule          | {rock} |                | false         | {recentlyAdded, artist} | [saveAsPlaylist]
        Minimum rating rule | {}     | 4              | false         | {recentlyAdded, artist} | [saveAsPlaylist]
        Unplayed songs only | {}     |                | true          | {recentlyAdded, artist} | [saveAsPlaylist]
        """)
    func offersToSaveTheLibraryRulesAsAPlaylist(
        genres: Set<Genre>, minRating: Int?, unplayedOnly: Bool, order: SortOrder, actions: [PlaylistScreen.Action]
    ) {
        let rules = SmartRules(genres: genres, minRating: minRating, unplayedOnly: unplayedOnly)
        #expect(PlaylistScreen.library(SongQuery(rules: rules, order: order)).actions == actions)
    }

    /// The smart playlist "Late-night jazz" holds jazz, most recently added first. The user edits
    /// the songs on screen; the saved playlist stays as it was read from the library file.
    @TableTest("""
        Scenario                     | Playlist                         | Change                           | Edited? | Actions?
        Songs as the playlist stores | {all rules read, an unread rule} | no change                        | false   | []
        Rules remain after the edit  | all rules read                   | {adds a rule, changes the order} | true    | [revert, saveAsNew, update]
        Rules remain, a rule unread  | an unread rule                   | {adds a rule, changes the order} | true    | [revert, saveAsNew]
        Last rule removed            | {all rules read, an unread rule} | removes every rule               | true    | [revert]
        """)
    func offersTheActionsAnEditedPlaylistCanTake(
        playlist: SavedPlaylistState, change: Edit, edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        let saved = playlist.saved
        let screen = PlaylistScreen(source: .playlist(saved), query: change.applied(to: saved.query))
        #expect(screen.isEdited == edited)
        #expect(screen.actions == actions)
    }

    @TableTest("""
        Scenario           | Genres | Unplayed Only | Order                   | Edited?
        Library with rules | {rock} | {true, false} | {recentlyAdded, artist} | false
        """)
    func neverMarksTheLibraryAsEdited(genres: Set<Genre>, unplayedOnly: Bool, order: SortOrder, edited: Bool) {
        let rules = SmartRules(genres: genres, unplayedOnly: unplayedOnly)
        #expect(PlaylistScreen.library(SongQuery(rules: rules, order: order)).isEdited == edited)
    }

    /// How much of the saved playlist this app version could read.
    enum SavedPlaylistState: String {
        case allRulesRead = "all rules read"
        case anUnreadRule = "an unread rule"

        var saved: SavedPlaylist {
            let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)
            return SavedPlaylist(name: "Late-night jazz", query: jazz, unreadRules: self == .anUnreadRule ? 1 : 0)
        }
    }

    /// What the user does to the songs on screen.
    enum Edit: String {
        case none = "no change"
        case addsARule = "adds a rule"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        func applied(to query: SongQuery) -> SongQuery {
            switch self {
            case .none: query
            case .addsARule: SongQuery(rules: SmartRules(genres: query.rules.genres, minRating: 4), order: query.order)
            case .changesTheOrder: SongQuery(rules: query.rules, order: .artist)
            case .removesEveryRule: SongQuery(rules: SmartRules(), order: query.order)
            }
        }
    }
}
