import CarPlay

/// Compiled only by the CarPlay target. No YouTube or generic web rendering is exposed.
@available(iOS 27.0, *)
final class CarPlaySceneDelegate: UIResponder, CPTemplateApplicationSceneDelegate {
    private var session:CPSessionConfiguration?
    func templateApplicationScene(_ templateApplicationScene:CPTemplateApplicationScene,didConnect interfaceController:CPInterfaceController) {
        let config=CPSessionConfiguration(delegate:self)
        session=config
        let capable=config.supportsVideoPlayback
        let capability=CPListItem(text:"CarTube · Video in Car",detailText:capable ? "Capability detected; playback permission is separate." : "This session does not support video.")
        capability.isEnabled=false
        let youtube=CPListItem(text:"YouTube · NOT_SUPPORTED",detailText:"External output disabled pending provider and safety verification.")
        youtube.isEnabled=false
        let poc=CPListItem(text:"AirPlay PoC",detailText:"Use the licensed clip on iPhone only after confirming a supported parked vehicle.")
        poc.isEnabled=false
        let root=CPListTemplate(title:"CarTube",sections:[CPListSection(items:[capability,youtube,poc])])
        interfaceController.setRootTemplate(root,animated:false,completion:nil)
    }
    func templateApplicationScene(_ templateApplicationScene:CPTemplateApplicationScene,didDisconnectInterfaceController interfaceController:CPInterfaceController) {session=nil}
}
@available(iOS 27.0, *)
extension CarPlaySceneDelegate:CPSessionConfigurationDelegate {
    func sessionConfiguration(_ sessionConfiguration:CPSessionConfiguration,limitedUserInterfacesChanged limitedUserInterfaces:CPLimitableUserInterface) {}
}
