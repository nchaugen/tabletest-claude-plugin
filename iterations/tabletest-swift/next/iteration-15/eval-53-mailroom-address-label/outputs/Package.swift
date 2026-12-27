// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "Mailroom",
    platforms: [.macOS(.v14)],
    dependencies: [
        .package(url: "https://github.com/nchaugen/tabletest-swift.git", from: "0.5.0"),
    ],
    targets: [
        .target(name: "Mailroom"),
        .testTarget(
            name: "MailroomTests",
            dependencies: ["Mailroom", .product(name: "TableTest", package: "tabletest-swift")]
        ),
    ]
)
