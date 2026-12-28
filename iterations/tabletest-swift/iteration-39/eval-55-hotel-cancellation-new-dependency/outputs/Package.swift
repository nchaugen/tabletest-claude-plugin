// swift-tools-version:6.0
import PackageDescription

let package = Package(
    name: "HotelBooking",
    dependencies: [
        .package(url: "https://github.com/nchaugen/tabletest-swift.git", from: "0.5.0"),
    ],
    targets: [
        .target(name: "HotelBooking"),
        .testTarget(
            name: "HotelBookingTests",
            dependencies: [
                "HotelBooking",
                .product(name: "TableTest", package: "tabletest-swift"),
            ]
        ),
    ]
)
