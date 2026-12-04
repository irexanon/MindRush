import SwiftUI
import UIKit
import ComposeApp

struct ComposeMultiplatformContainerView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

@main
struct MindRushIOSApp: App {
    var body: some Scene {
        WindowGroup {
            ComposeMultiplatformContainerView()
                .ignoresSafeArea(.all)
        }
    }
}
