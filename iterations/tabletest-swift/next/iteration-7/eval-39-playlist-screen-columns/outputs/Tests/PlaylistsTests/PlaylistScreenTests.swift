import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// The screen the user starts from.
    enum Screen: String {
        case library
        case playlist
        case playlistWithUnreadRule = "playlist with an unread rule"

        var opened: PlaylistScreen {
            switch self {
            case .library: .library(SongQuery(rules: SmartRules(), order: .recentlyAdded))
            case .playlist: .opening(PlaylistScreenTests.lateNightJazz(unreadRules: 0))
            case .playlistWithUnreadRule: .opening(PlaylistScreenTests.lateNightJazz(unreadRules: 1))
            }
        }
    }

    /// What the user does to the rules on screen.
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

    static func lateNightJazz(unreadRules: Int) -> SavedPlaylist {
        SavedPlaylist(
            name: "Late-night jazz",
            query: SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded),
            unreadRules: unreadRules)
    }

    /// Fixture: the library opens with no rule, newest songs first. The smart playlist
    /// "Late-night jazz" holds jazz, most recently added first. A playlist with an unread rule
    /// holds one rule that this app version could not read.
    @TableTest("Offers the actions the rules on screen allow", table: """
        Scenario                         | Screen                       | Change                                                                                  | Actions?
        Library without a rule           | library                      | {no change, changes the order}                                                          | []
        Library with a rule              | library                      | {adds a genre rule, adds a minimum rating, limits to unplayed songs}                    | [saveAsPlaylist]
        Playlist as saved                | playlist                     | no change                                                                               | []
        Playlist keeping a rule          | playlist                     | {adds a genre rule, adds a minimum rating, limits to unplayed songs, changes the order} | [revert, saveAsNew, update]
        Playlist left without a rule     | playlist                     | removes every rule                                                                      | [revert]
        Unread rule, as saved            | playlist with an unread rule | no change                                                                               | []
        Unread rule, keeping a rule      | playlist with an unread rule | {adds a minimum rating, changes the order}                                              | [revert, saveAsNew]
        Unread rule, left without a rule | playlist with an unread rule | removes every rule                                                                      | [revert]
        """)
    func offersTheActions(screen: Screen, change: Change, actions: [PlaylistScreen.Action]) {
        #expect(change.applied(to: screen.opened).actions == actions)
    }

    /// Fixture: the library opens with no rule; the smart playlist "Late-night jazz" holds jazz.
    /// An unread rule on the playlist does not change whether it counts as edited.
    @TableTest("Marks a playlist as edited once its query differs from the saved one", table: """
        Scenario                     | Screen                                   | Change                                            | Edited?
        Library, whatever the change | library                                  | {no change, adds a genre rule, changes the order} | false
        Playlist as saved            | {playlist, playlist with an unread rule} | no change                                         | false
        Playlist, a rule added       | {playlist, playlist with an unread rule} | adds a minimum rating                             | true
        Playlist, order changed      | {playlist, playlist with an unread rule} | changes the order                                 | true
        Playlist, no rule left       | {playlist, playlist with an unread rule} | removes every rule                                | true
        """)
    func marksAPlaylistAsEdited(screen: Screen, change: Change, edited: Bool) {
        #expect(change.applied(to: screen.opened).isEdited == edited)
    }
}
