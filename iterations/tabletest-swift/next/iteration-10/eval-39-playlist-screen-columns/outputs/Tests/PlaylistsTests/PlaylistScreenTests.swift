import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// Where the screen was opened from.
    enum Opening: String {
        case library = "the library"
        case playlist = "a playlist"
        case playlistWithUnreadRule = "a playlist with an unread rule"

        static let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)

        var screen: PlaylistScreen {
            switch self {
            case .library:
                .library(SongQuery(rules: SmartRules(), order: .recentlyAdded))
            case .playlist:
                .opening(SavedPlaylist(name: "Late-night jazz", query: Self.jazz, unreadRules: 0))
            case .playlistWithUnreadRule:
                .opening(SavedPlaylist(name: "Late-night jazz", query: Self.jazz, unreadRules: 1))
            }
        }
    }

    /// What the user does to the rules on screen after opening it.
    enum Change: String {
        case none = "no change"
        case addsAGenreRule = "adds a genre rule"
        case addsARatingRule = "adds a rating rule"
        case restrictsToUnplayedSongs = "restricts to unplayed songs"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        func applied(to screen: PlaylistScreen) -> PlaylistScreen {
            var changed = screen
            switch self {
            case .none: break
            case .addsAGenreRule: changed.query.rules.genres.insert(.rock)
            case .addsARatingRule: changed.query.rules.minRating = 4
            case .restrictsToUnplayedSongs: changed.query.rules.unplayedOnly = true
            case .changesTheOrder: changed.query.order = .artist
            case .removesEveryRule: changed.query.rules = SmartRules()
            }
            return changed
        }
    }

    /// Fixture: the library starts with no rule, most recently added first. The playlist
    /// "Late-night jazz" holds jazz, most recently added first. Adding a rating rule asks for a
    /// minimum rating of 4. A playlist with an unread rule holds a rule that this app version
    /// could not read.
    @TableTest("Offers the actions the rules on screen give", table: """
        Scenario                                | Opened From                    | Change                                                               | Edited? | Actions?
        Library as opened                       | the library                    | no change                                                            | false   | []
        Library with a first rule               | the library                    | {adds a genre rule, adds a rating rule, restricts to unplayed songs} | false   | [saveAsPlaylist]
        Library sorted differently              | the library                    | changes the order                                                    | false   | []
        Playlist as saved                       | a playlist                     | no change                                                            | false   | []
        Playlist with a rule added              | a playlist                     | adds a rating rule                                                   | true    | [revert, saveAsNew, update]
        Playlist sorted differently             | a playlist                     | changes the order                                                    | true    | [revert, saveAsNew, update]
        Playlist left without a rule            | a playlist                     | removes every rule                                                   | true    | [revert]
        Unread rule, playlist as saved          | a playlist with an unread rule | no change                                                            | false   | []
        Unread rule, playlist with a rule added | a playlist with an unread rule | adds a rating rule                                                   | true    | [revert, saveAsNew]
        """)
    func offersTheActionsTheRulesOnScreenGive(
        opening: Opening, change: Change, edited: Bool, actions: [PlaylistScreen.Action]
    ) {
        let screen = change.applied(to: opening.screen)
        #expect(screen.isEdited == edited)
        #expect(screen.actions == actions)
    }
}
