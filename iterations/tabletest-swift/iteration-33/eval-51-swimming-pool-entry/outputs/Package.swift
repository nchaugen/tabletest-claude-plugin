// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "Pool",
    platforms: [.macOS(.v14)],
    dependencies: [
        .package(url: "https://github.com/nchaugen/tabletest-swift.git", from: "0.5.0"),
    ],
    targets: [
        .target(name: "Pool"),
        .testTarget(
            name: "PoolTests",
            dependencies: ["Pool", .product(name: "TableTest", package: "tabletest-swift")]
        ),
    ]
)
