// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "Campsite",
    platforms: [.macOS(.v14)],
    dependencies: [
        .package(url: "https://github.com/nchaugen/tabletest-swift.git", from: "0.5.0"),
    ],
    targets: [
        .target(name: "Campsite"),
        .testTarget(
            name: "CampsiteTests",
            dependencies: ["Campsite", .product(name: "TableTest", package: "tabletest-swift")]
        ),
    ]
)
