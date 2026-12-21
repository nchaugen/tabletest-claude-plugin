import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// What the user does to the rules on screen after opening the playlist.
    enum Change: String {
        case nothing = "no change"
        case addsARule = "adds a rule"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        func applied(to query: SongQuery) -> SongQuery {
            switch self {
            case .nothing: query
            case .addsARule: SongQuery(rules: SmartRules(genres: query.rules.genres, minRating: 4), order: query.order)
            case .changesTheOrder: SongQuery(rules: query.rules, order: .artist)
            case .removesEveryRule: SongQuery(rules: SmartRules(), order: query.order)
            }
        }
    }

    static let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)

    /// The library is a view, not a playlist: it is never edited, and it offers saving
    /// only when rules choose its songs. The order does not matter.
    @TableTest("""
        Scenario                 | Genres | Minimum Rating | Unplayed Only | Order                   | Edited? | Actions?
        Every song shown         | {}     |                | false         | {recentlyAdded, artist} | false   | []
        Songs chosen by genre    | {rock} |                | false         | {recentlyAdded, artist} | false   | [saveAsPlaylist]
        Songs chosen by rating   | {}     | 4              | false         | {recentlyAdded, artist} | false   | [saveAsPlaylist]
        Songs chosen by play log | {}     |                | true          | {recentlyAdded, artist} | false   | [saveAsPlaylist]
        """)
    func offersToSaveALibraryViewThatHasRules(
        genres: Set<Genre>, minimumRating: Int?, unplayedOnly: Bool, order: SortOrder,
        edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        let screen = PlaylistScreen.library(
            SongQuery(rules: SmartRules(genres: genres, minRating: minimumRating, unplayedOnly: unplayedOnly),
                      order: order))
        #expect(screen.isEdited == edited)
        #expect(screen.actions == actions)
    }

    /// Fixture: the playlist "Late-night jazz" holds jazz, most recently added first. "Adds a rule"
    /// sets a minimum rating of 4. An unread rule is one that a newer app version wrote to the
    /// library file and this version could not read.
    @TableTest("""
        Scenario                     | Unread Rules | Change                           | Edited? | Actions?
        Opened and not touched       | {0, 1}       | no change                        | false   | []
        Edited, every rule readable  | 0            | {adds a rule, changes the order} | true    | [revert, saveAsNew, update]
        Edited, a newer rule in file | 1            | {adds a rule, changes the order} | true    | [revert, saveAsNew]
        Playlist left without a rule | {0, 1}       | removes every rule               | true    | [revert]
        """)
    func offersEditActionsForAnOpenPlaylist(
        unreadRules: Int, change: Change, edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        let saved = SavedPlaylist(name: "Late-night jazz", query: Self.jazz, unreadRules: unreadRules)
        let screen = PlaylistScreen(source: .playlist(saved), query: change.applied(to: saved.query))
        #expect(screen.isEdited == edited)
        #expect(screen.actions == actions)
    }
}
