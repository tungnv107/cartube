import {readFileSync,writeFileSync,mkdirSync} from 'node:fs';
import {createHash} from 'node:crypto';
const root='apps/ios';
const id=name=>createHash('sha1').update(name).digest('hex').slice(0,24).toUpperCase();
const q=JSON.stringify;
const sources=['CarTube/CarTubeApp.swift','CarTube/AppStore.swift','CarTube/ContentView.swift','CarTube/WebViews.swift'];
const resources=['CarTube/Resources/youtube-player.html','CarTube/Resources/cartube-poc.mp4','CarTube/Resources/PrivacyInfo.xcprivacy'];
const carSources=['CarPlay/CarPlaySceneDelegate.swift'];
let objects=[];
const add=(key,body)=>objects.push(`${id(key)} = { ${body} };`);
for(const path of [...sources,...carSources,...resources]) add('file:'+path,`isa = PBXFileReference; path = ${q(path)}; sourceTree = "<group>"; lastKnownFileType = ${path.endsWith('.swift')?'sourcecode.swift':path.endsWith('.html')?'text.html':path.endsWith('.mp4')?'file':'text.xml'};`);
add('mainGroup',`isa = PBXGroup; children = (${[...sources,...carSources,...resources].map(p=>id('file:'+p)).join(',')},${id('products')}); sourceTree = "<group>";`);
add('products',`isa = PBXGroup; name = Products; children = (${id('product:Mobile')},${id('product:CarPlay')}); sourceTree = "<group>";`);
add('package','isa = XCLocalSwiftPackageReference; relativePath = ".";');
for(const target of ['Mobile','CarPlay']) {
  const list=target==='Mobile'?sources:[...sources,...carSources];
  for(const file of [...list,...resources]) add(`build:${target}:${file}`,`isa = PBXBuildFile; fileRef = ${id('file:'+file)};`);
  add('dep:'+target,`isa = XCSwiftPackageProductDependency; package = ${id('package')}; productName = CarTubeCore;`);
  add('link:'+target,`isa = PBXBuildFile; productRef = ${id('dep:'+target)};`);
  add('sources:'+target,`isa = PBXSourcesBuildPhase; buildActionMask = 2147483647; files = (${list.map(f=>id(`build:${target}:${f}`)).join(',')}); runOnlyForDeploymentPostprocessing = 0;`);
  add('resources:'+target,`isa = PBXResourcesBuildPhase; buildActionMask = 2147483647; files = (${resources.map(f=>id(`build:${target}:${f}`)).join(',')}); runOnlyForDeploymentPostprocessing = 0;`);
  add('frameworks:'+target,`isa = PBXFrameworksBuildPhase; buildActionMask = 2147483647; files = (${id('link:'+target)}); runOnlyForDeploymentPostprocessing = 0;`);
  add('product:'+target,`isa = PBXFileReference; explicitFileType = wrapper.application; path = ${q('CarTube'+target+'.app')}; sourceTree = BUILT_PRODUCTS_DIR; includeInIndex = 0;`);
  for(const config of ['Debug','Release']) add(`config:${target}:${config}`,`isa = XCBuildConfiguration; name = ${config}; buildSettings = {
    PRODUCT_NAME = ${q('CarTube'+target)}; PRODUCT_BUNDLE_IDENTIFIER = ${q(target==='Mobile'?'com.cartube.mobile':'com.cartube.carplay')};
    INFOPLIST_FILE = ${q(`Config/${target}-Info.plist`)}; GENERATE_INFOPLIST_FILE = NO;
    IPHONEOS_DEPLOYMENT_TARGET = ${target==='Mobile'?'16.0':'27.0'}; SDKROOT = iphoneos;
    TARGETED_DEVICE_FAMILY = "1,2"; SUPPORTED_PLATFORMS = "iphoneos iphonesimulator";
    SWIFT_VERSION = 5.0; SWIFT_OPTIMIZATION_LEVEL = ${q(config==='Debug'?'-Onone':'-O')};
    SWIFT_ACTIVE_COMPILATION_CONDITIONS = ${q((config==='Debug'?'DEBUG ':'')+(target==='CarPlay'?'CARTUBE_CARPLAY':''))};
    CODE_SIGN_STYLE = Automatic;${target==='CarPlay'?' CODE_SIGN_ENTITLEMENTS = "$(CARTUBE_CARPLAY_ENTITLEMENTS)";':''}
    ENABLE_USER_SCRIPT_SANDBOXING = YES; LD_RUNPATH_SEARCH_PATHS = "$(inherited) @executable_path/Frameworks";
  };`);
  add('configs:'+target,`isa = XCConfigurationList; buildConfigurations = (${id(`config:${target}:Debug`)},${id(`config:${target}:Release`)}); defaultConfigurationIsVisible = 0; defaultConfigurationName = Release;`);
  add('target:'+target,`isa = PBXNativeTarget; name = ${target}; productName = ${q('CarTube'+target)}; productType = "com.apple.product-type.application"; productReference = ${id('product:'+target)}; buildConfigurationList = ${id('configs:'+target)}; buildPhases = (${id('sources:'+target)},${id('frameworks:'+target)},${id('resources:'+target)}); buildRules = (); dependencies = (); packageProductDependencies = (${id('dep:'+target)});`);
  const scheme=`<?xml version="1.0" encoding="UTF-8"?><Scheme LastUpgradeVersion="2700" version="1.3"><BuildAction parallelizeBuildables="YES" buildImplicitDependencies="YES"><BuildActionEntries><BuildActionEntry buildForTesting="YES" buildForRunning="YES" buildForProfiling="YES" buildForArchiving="YES" buildForAnalyzing="YES"><BuildableReference BuildableIdentifier="primary" BlueprintIdentifier="${id('target:'+target)}" BuildableName="CarTube${target}.app" BlueprintName="${target}" ReferencedContainer="container:CarTube.xcodeproj"/></BuildActionEntry></BuildActionEntries></BuildAction><LaunchAction buildConfiguration="Debug" selectedDebuggerIdentifier="Xcode.DebuggerFoundation.Debugger.LLDB" selectedLauncherIdentifier="Xcode.IDEFoundation.Launcher.LLDB" launchStyle="0" useCustomWorkingDirectory="NO" ignoresPersistentStateOnLaunch="NO" debugDocumentVersioning="YES" allowLocationSimulation="NO"><BuildableProductRunnable runnableDebuggingMode="0"><BuildableReference BuildableIdentifier="primary" BlueprintIdentifier="${id('target:'+target)}" BuildableName="CarTube${target}.app" BlueprintName="${target}" ReferencedContainer="container:CarTube.xcodeproj"/></BuildableProductRunnable></LaunchAction><ArchiveAction buildConfiguration="Release" revealArchiveInOrganizer="YES"/></Scheme>`;
  mkdirSync(`${root}/CarTube.xcodeproj/xcshareddata/xcschemes`,{recursive:true});writeFileSync(`${root}/CarTube.xcodeproj/xcshareddata/xcschemes/${target}.xcscheme`,scheme);
}
for(const config of ['Debug','Release']) add('projectConfig:'+config,`isa = XCBuildConfiguration; name = ${config}; buildSettings = { CLANG_ENABLE_MODULES = YES; };`);
add('projectConfigs',`isa = XCConfigurationList; buildConfigurations = (${id('projectConfig:Debug')},${id('projectConfig:Release')}); defaultConfigurationIsVisible = 0; defaultConfigurationName = Release;`);
add('project',`isa = PBXProject; buildConfigurationList = ${id('projectConfigs')}; compatibilityVersion = "Xcode 14.0"; developmentRegion = en; knownRegions = (en,vi,Base); mainGroup = ${id('mainGroup')}; productRefGroup = ${id('products')}; projectDirPath = ""; projectRoot = ""; packageReferences = (${id('package')}); targets = (${id('target:Mobile')},${id('target:CarPlay')}); attributes = { LastUpgradeCheck = 2700; };`);
writeFileSync(`${root}/CarTube.xcodeproj/project.pbxproj`,`// !$*UTF8*$!\n{ archiveVersion = 1; classes = {}; objectVersion = 56; objects = {\n${objects.join('\n')}\n}; rootObject = ${id('project')}; }\n`);
const mobile=readFileSync(`${root}/Config/Mobile-Info.plist`,'utf8');
const manifest='<key>UIApplicationSceneManifest</key><dict><key>UIApplicationSupportsMultipleScenes</key><true/><key>UISceneConfigurations</key><dict><key>CPTemplateApplicationSceneSessionRoleApplication</key><array><dict><key>UISceneClassName</key><string>CPTemplateApplicationScene</string><key>UISceneConfigurationName</key><string>CarPlay</string><key>UISceneDelegateClassName</key><string>$(PRODUCT_MODULE_NAME).CarPlaySceneDelegate</string></dict></array></dict></dict>';
writeFileSync(`${root}/Config/CarPlay-Info.plist`,mobile.replace('<key>UIApplicationSceneManifest</key><dict><key>UIApplicationSupportsMultipleScenes</key><false/></dict>',manifest));
console.log('Generated Xcode project with separate Mobile and conditional CarPlay schemes. Xcode build not run.');
