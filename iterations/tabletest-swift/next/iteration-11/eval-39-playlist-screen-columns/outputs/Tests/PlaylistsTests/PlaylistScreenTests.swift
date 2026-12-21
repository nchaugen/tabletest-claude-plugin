import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// Where the user is: the library, or the playlist "Late-night jazz" (jazz, most recently added
    /// first), saved with or without a rule this app version could not read.
    enum Screen: String {
        case library
        case playlist
        case playlistWithAnUnreadRule = "playlist with an unread rule"

        func shown(after change: Change) -> PlaylistScreen {
            switch self {
            case .library:
                PlaylistScreen.library(change.applied(to: Self.allSongs))
            case .playlist:
                PlaylistScreen(source: .playlist(Self.lateNightJazz(unreadRules: 0)),
                               query: change.applied(to: Self.jazz))
            case .playlistWithAnUnreadRule:
                PlaylistScreen(source: .playlist(Self.lateNightJazz(unreadRules: 1)),
                               query: change.applied(to: Self.jazz))
            }
        }

        private static let allSongs = SongQuery(rules: SmartRules(), order: .recentlyAdded)
        private static let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)

        private static func lateNightJazz(unreadRules: Int) -> SavedPlaylist {
            SavedPlaylist(name: "Late-night jazz", query: jazz, unreadRules: unreadRules)
        }
    }

    /// What the user does to the query the screen starts with.
    enum Change: String {
        case none = "no change"
        case changesTheOrder = "changes the order"
        case addsAGenre = "adds a genre rule"
        case addsAMinimumRating = "adds a minimum rating"
        case limitsToUnplayedSongs = "limits to unplayed songs"
        case removesEveryRule = "removes every rule"

        func applied(to query: SongQuery) -> SongQuery {
            var changed = query
            switch self {
            case .none: break
            case .changesTheOrder: changed.order = .artist
            case .addsAGenre: changed.rules.genres.insert(.rock)
            case .addsAMinimumRating: changed.rules.minRating = 4
            case .limitsToUnplayedSongs: changed.rules.unplayedOnly = true
            case .removesEveryRule: changed.rules = SmartRules()
            }
            return changed
        }
    }

    /// Fixture: the library starts with every song, most recently added first. The library is
    /// offered for saving only with a rule on screen; a saved playlist is offered changes only
    /// once the query on screen differs from the stored one.
    @TableTest("""
        Scenario                      | Screen                       | Change                                                                                  | Edited? | Actions?
        Library without a rule        | library                      | {no change, changes the order}                                                          | false   | []
        Library with a rule           | library                      | {adds a genre rule, adds a minimum rating, limits to unplayed songs}                    | false   | [saveAsPlaylist]
        Playlist as saved             | playlist                     | no change                                                                               | false   | []
        Playlist with another query   | playlist                     | {changes the order, adds a genre rule, adds a minimum rating, limits to unplayed songs} | true    | [revert, saveAsNew, update]
        Playlist with every rule gone | playlist                     | removes every rule                                                                      | true    | [revert]
        Unread rule, as saved         | playlist with an unread rule | no change                                                                               | false   | []
        Unread rule, another query    | playlist with an unread rule | {changes the order, adds a genre rule, adds a minimum rating, limits to unplayed songs} | true    | [revert, saveAsNew]
        Unread rule, every rule gone  | playlist with an unread rule | removes every rule                                                                      | true    | [revert]
        """)
    func offersActionsForTheQueryOnScreen(
        screen: Screen, change: Change, edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        let shown = screen.shown(after: change)
        #expect(shown.isEdited == edited)
        #expect(shown.actions == actions)
    }
}
