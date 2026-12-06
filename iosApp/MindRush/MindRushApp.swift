import SwiftUI
import UIKit
import ComposeApp

struct ComposeMultiplatformContainerView: UIViewControllerRepresentable {
    typealias UIViewControllerType = UIViewController

    func makeUIViewController(
        context: UIViewControllerRepresentableContext<ComposeMultiplatformContainerView>
    ) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(
        _ uiViewController: UIViewController,
        context: UIViewControllerRepresentableContext<ComposeMultiplatformContainerView>
    ) {}
}

@main
struct MindRushIOSApp: App {
    init() {
        AdMobManager.shared.registerBridge(iosBridge: IosAdMobBridgeImpl.shared)
    }

    var body: some Scene {
        WindowGroup {
            ComposeMultiplatformContainerView()
                .ignoresSafeArea(.all)
        }
    }
}
