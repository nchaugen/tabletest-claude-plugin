// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "Slope",
    platforms: [.macOS(.v14)],
    dependencies: [
        .package(url: "https://github.com/nchaugen/tabletest-swift.git", from: "0.5.0"),
    ],
    targets: [
        .target(name: "Slope"),
        .testTarget(
            name: "SlopeTests",
            dependencies: ["Slope", .product(name: "TableTest", package: "tabletest-swift")]
        ),
    ]
)
