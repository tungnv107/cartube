// swift-tools-version: 5.9
import PackageDescription
let package = Package(name: "CarTubeCore", platforms: [.iOS(.v16), .macOS(.v13)], products: [
    .library(name: "CarTubeCore", targets: ["CarTubeCore"])
], targets: [
    .target(name: "CarTubeCore", path: "Core"),
    .testTarget(name: "CarTubeCoreTests", dependencies: ["CarTubeCore"], path: "Tests")
])
