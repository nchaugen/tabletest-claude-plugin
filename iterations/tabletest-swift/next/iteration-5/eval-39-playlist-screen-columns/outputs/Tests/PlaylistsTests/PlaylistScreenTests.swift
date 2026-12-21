import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// What the user does to the playlist the screen opened. The playlist is the smart playlist
    /// "Late-night jazz": jazz, most recently added first.
    enum Edit: String {
        case none = "no edit"
        case addsARatingRule = "adds a minimum rating"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        static let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)

        var editedQuery: SongQuery {
            switch self {
            case .none: Self.jazz
            case .addsARatingRule: SongQuery(rules: SmartRules(genres: [.jazz], minRating: 4), order: .recentlyAdded)
            case .changesTheOrder: SongQuery(rules: SmartRules(genres: [.jazz]), order: .artist)
            case .removesEveryRule: SongQuery(rules: SmartRules(), order: .recentlyAdded)
            }
        }
    }

    /// The library has no stored rules to compare with, so only the rules on screen decide. The
    /// sort order is not a rule: it varies on every row.
    @TableTest("""
        Scenario                | Genres | Minimum Rating | Unplayed Only | Sort Order              | Actions?
        Nothing chosen          | {}     |                | false         | {recentlyAdded, artist} | []
        Narrowed by genre       | {rock} |                | false         | {recentlyAdded, artist} | [saveAsPlaylist]
        Narrowed by rating      | {}     | 4              | false         | {recentlyAdded, artist} | [saveAsPlaylist]
        Narrowed to fresh songs | {}     |                | true          | {recentlyAdded, artist} | [saveAsPlaylist]
        """)
    func offersToSaveTheLibraryRulesAsAPlaylist(
        genres: Set<Genre>, minimumRating: Int?, unplayedOnly: Bool, sortOrder: SortOrder,
        actions: [PlaylistScreen.Action]
    ) {
        let rules = SmartRules(genres: genres, minRating: minimumRating, unplayedOnly: unplayedOnly)
        let screen = PlaylistScreen.library(SongQuery(rules: rules, order: sortOrder))
        #expect(!screen.isEdited)
        #expect(screen.actions == actions)
    }

    /// A playlist read with unread rules is never written back from here: the write would delete
    /// the rule a newer app version added. Leaving the playlist alone offers nothing.
    @TableTest("""
        Scenario                       | Unread Rules | Edit                  | Edited? | Actions?
        Left as saved                  | {0, 1}       | no edit               | false   | []
        Narrowed, every rule readable  | 0            | adds a minimum rating | true    | [revert, saveAsNew, update]
        Narrowed, a rule unread        | 1            | adds a minimum rating | true    | [revert, saveAsNew]
        Re-sorted, every rule readable | 0            | changes the order     | true    | [revert, saveAsNew, update]
        Re-sorted, a rule unread       | 1            | changes the order     | true    | [revert, saveAsNew]
        Emptied of rules               | {0, 1}       | removes every rule    | true    | [revert]
        """)
    func offersTheActionsAnEditedPlaylistAllows(
        unreadRules: Int, edit: Edit, edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        let playlist = SavedPlaylist(name: "Late-night jazz", query: Edit.jazz, unreadRules: unreadRules)
        let screen = PlaylistScreen(source: .playlist(playlist), query: edit.editedQuery)
        #expect(screen.isEdited == edited)
        #expect(screen.actions == actions)
    }
}
