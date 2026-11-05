// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "TRYON",
    defaultLocalization: "az",
    platforms: [
        .iOS(.v17),
        .macOS(.v14)
    ],
    products: [
        .library(
            name: "TRYONCore",
            targets: ["TRYON"]
        )
    ],
    targets: [
        .target(
            name: "TRYON",
            path: "TRYON",
            exclude: ["Info.plist"]
        ),
        .testTarget(
            name: "TRYONTests",
            dependencies: ["TRYON"],
            path: "TRYONTests"
        )
    ]
)
