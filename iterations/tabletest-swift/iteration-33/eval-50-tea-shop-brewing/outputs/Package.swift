// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "TeaShop",
    platforms: [.macOS(.v14)],
    dependencies: [
        .package(url: "https://github.com/nchaugen/tabletest-swift.git", from: "0.5.0"),
    ],
    targets: [
        .target(name: "TeaShop"),
        .testTarget(
            name: "TeaShopTests",
            dependencies: ["TeaShop", .product(name: "TableTest", package: "tabletest-swift")]
        ),
    ]
)
