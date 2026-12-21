import TableTest
import Testing
@testable import Playlists

/// Fixture: the library opens with no rules, most recently added first. The smart playlist
/// "Late-night jazz" holds jazz, most recently added first; the same playlist with an unread rule
/// is one that a newer app version added a rule to. A change is made to the query on screen.
struct PlaylistScreenTests {

    /// Where the screen starts, before the user changes anything.
    enum Screen: String {
        case library
        case playlist
        case playlistWithAnUnreadRule = "playlist with an unread rule"

        var opened: PlaylistScreen {
            switch self {
            case .library: .library(SongQuery(rules: SmartRules(), order: .recentlyAdded))
            case .playlist: .opening(Self.lateNightJazz(unreadRules: 0))
            case .playlistWithAnUnreadRule: .opening(Self.lateNightJazz(unreadRules: 1))
            }
        }

        private static func lateNightJazz(unreadRules: Int) -> SavedPlaylist {
            SavedPlaylist(name: "Late-night jazz",
                          query: SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded),
                          unreadRules: unreadRules)
        }
    }

    /// What the user does to the rules or the order on screen.
    enum Change: String {
        case none = "no change"
        case addsARatingRule = "adds a rating rule"
        case limitsToUnplayedSongs = "limits to unplayed songs"
        case sortsByArtist = "sorts by artist"
        case removesEveryRule = "removes every rule"

        func applied(to query: SongQuery) -> SongQuery {
            var changed = query
            switch self {
            case .none: break
            case .addsARatingRule: changed.rules.minRating = 4
            case .limitsToUnplayedSongs: changed.rules.unplayedOnly = true
            case .sortsByArtist: changed.order = .artist
            case .removesEveryRule: changed.rules = SmartRules()
            }
            return changed
        }
    }

    /// A playlist needs a rule. A playlist with an unread rule is never written back from here.
    @TableTest("Offers the actions the changed query allows", table: """
        Scenario                                   | Screen                                            | Change                                         | Edited? | Actions?
        Screen as opened                           | {library, playlist, playlist with an unread rule} | no change                                      | false   | []
        Library order changed with no rule         | library                                           | sorts by artist                                | false   | []
        Library gains its first rule               | library                                           | {adds a rating rule, limits to unplayed songs} | false   | [saveAsPlaylist]
        Playlist query departs from the stored one | playlist                                          | {adds a rating rule, sorts by artist}          | true    | [revert, saveAsNew, update]
        Playlist left without any rule             | {playlist, playlist with an unread rule}          | removes every rule                             | true    | [revert]
        Unread rule on file, query edited          | playlist with an unread rule                      | {adds a rating rule, sorts by artist}          | true    | [revert, saveAsNew]
        """)
    func offersTheActions(screen: Screen, change: Change, edited: Bool, actions: [PlaylistScreen.Action]) {
        var onScreen = screen.opened
        onScreen.query = change.applied(to: onScreen.query)
        #expect(onScreen.isEdited == edited)
        #expect(onScreen.actions == actions)
    }
}
