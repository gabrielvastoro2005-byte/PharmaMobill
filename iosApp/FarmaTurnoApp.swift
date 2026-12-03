import Shared
import SwiftUI
import UIKit

@main
struct FarmaTurnoApp: App {
    var body: some Scene {
        WindowGroup { InventoryView() }
    }
}

struct InventoryView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
