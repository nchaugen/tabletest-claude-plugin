import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// The screens a user can open. The library starts with no rule, sorted by recently added.
    /// The playlist "Late-night jazz" holds jazz, most recently added first; the second playlist
    /// is the same, but its file also holds one rule this app version could not read.
    enum Screen: String {
        case library
        case playlist
        case playlistWithUnreadRule = "playlist with an unread rule"

        func opened() -> PlaylistScreen {
            let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)
            switch self {
            case .library:
                return .library(SongQuery(rules: SmartRules(), order: .recentlyAdded))
            case .playlist:
                return .opening(SavedPlaylist(name: "Late-night jazz", query: jazz, unreadRules: 0))
            case .playlistWithUnreadRule:
                return .opening(SavedPlaylist(name: "Late-night jazz", query: jazz, unreadRules: 1))
            }
        }
    }

    /// What the user does to the rules or the order on screen.
    enum Change: String {
        case none = "no change"
        case addsAGenreRule = "adds a genre rule"
        case addsARatingRule = "adds a rating rule"
        case limitsToUnplayedSongs = "limits to unplayed songs"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        func applied(to screen: PlaylistScreen) -> PlaylistScreen {
            var changed = screen
            switch self {
            case .none: break
            case .addsAGenreRule: changed.query.rules.genres.insert(.rock)
            case .addsARatingRule: changed.query.rules.minRating = 4
            case .limitsToUnplayedSongs: changed.query.rules.unplayedOnly = true
            case .changesTheOrder: changed.query.order = .artist
            case .removesEveryRule: changed.query.rules = SmartRules()
            }
            return changed
        }
    }

    @TableTest("Offers the actions the rules on screen allow", table: """
        Scenario                         | Screen                                            | Change                                                                               | Edited? | Actions?
        Screen as opened                 | {library, playlist, playlist with an unread rule} | no change                                                                            | false   | []
        Only the sort differs            | library                                           | changes the order                                                                    | false   | []
        Rules chosen on the library      | library                                           | {adds a genre rule, adds a rating rule, limits to unplayed songs}                    | false   | [saveAsPlaylist]
        Playlist keeps a rule            | playlist                                          | {adds a genre rule, adds a rating rule, limits to unplayed songs, changes the order} | true    | [revert, saveAsNew, update]
        Unread rule would be overwritten | playlist with an unread rule                      | {adds a genre rule, adds a rating rule, limits to unplayed songs, changes the order} | true    | [revert, saveAsNew]
        Playlist left without a rule     | {playlist, playlist with an unread rule}          | removes every rule                                                                   | true    | [revert]
        """)
    func offersTheActions(screen: Screen, change: Change, edited: Bool, actions: [PlaylistScreen.Action]) {
        let shown = change.applied(to: screen.opened())
        #expect(shown.isEdited == edited)
        #expect(shown.actions == actions)
    }
}
