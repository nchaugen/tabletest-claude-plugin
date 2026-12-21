import TableTest
import Testing
@testable import Playlists

struct PlaylistScreenTests {

    /// What the user has open. The library starts with no rules, most recently added first.
    /// The smart playlist "Late-night jazz" holds jazz, most recently added first. The other
    /// playlist is the same, and its file holds one rule that this app version could not read.
    enum Screen: String {
        case library
        case playlist
        case playlistWithUnreadRule = "playlist with an unread rule"

        static let jazz = SongQuery(rules: SmartRules(genres: [.jazz]), order: .recentlyAdded)

        func opened() -> PlaylistScreen {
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

    /// What the user does to the rules or the order on screen.
    enum Change: String {
        case none = "no change"
        case addsAGenre = "adds a genre"
        case addsARatingRule = "adds a rating rule"
        case addsAnUnplayedOnlyRule = "adds an unplayed-only rule"
        case changesTheOrder = "changes the order"
        case removesEveryRule = "removes every rule"

        func applied(to screen: PlaylistScreen) -> PlaylistScreen {
            var changed = screen
            switch self {
            case .none: break
            case .addsAGenre: changed.query.rules.genres.insert(.rock)
            case .addsARatingRule: changed.query.rules.minRating = 4
            case .addsAnUnplayedOnlyRule: changed.query.rules.unplayedOnly = true
            case .changesTheOrder: changed.query.order = .artist
            case .removesEveryRule: changed.query.rules = SmartRules()
            }
            return changed
        }
    }

    /// A playlist needs a rule to be saved. A playlist with an unread rule is never written back
    /// from here, so it cannot be updated.
    @TableTest("Offers the actions that fit the rules on screen", table: """
        Scenario                          | Screen                       | Change                                                                            | Edited? | Actions?
        Library with no rule chosen       | library                      | no change                                                                         | false   | []
        Library with a rule chosen        | library                      | {adds a genre, adds a rating rule, adds an unplayed-only rule}                    | false   | [saveAsPlaylist]
        Library sorted differently        | library                      | changes the order                                                                 | false   | []
        Playlist as opened                | playlist                     | no change                                                                         | false   | []
        Playlist with a rule or order set | playlist                     | {adds a genre, adds a rating rule, adds an unplayed-only rule, changes the order} | true    | [revert, saveAsNew, update]
        Playlist with every rule dropped  | playlist                     | removes every rule                                                                | true    | [revert]
        Unread rule, as opened            | playlist with an unread rule | no change                                                                         | false   | []
        Unread rule, rule or order set    | playlist with an unread rule | {adds a genre, adds a rating rule, adds an unplayed-only rule, changes the order} | true    | [revert, saveAsNew]
        Unread rule, every rule dropped   | playlist with an unread rule | removes every rule                                                                | true    | [revert]
        """)
    func offersTheActions(screen: Screen, change: Change, edited: Bool, actions: [PlaylistScreen.Action]) {
        let onScreen = change.applied(to: screen.opened())
        #expect(onScreen.isEdited == edited)
        #expect(onScreen.actions == actions)
    }
}
