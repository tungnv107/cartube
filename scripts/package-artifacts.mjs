import {copyFileSync, mkdirSync, readFileSync, writeFileSync, statSync} from 'node:fs';
import {createHash} from 'node:crypto';

const output='artifacts';
mkdirSync(output,{recursive:true});
const inputs=[
  ['mobile','apps/android/app-mobile/build/outputs/apk/debug/app-mobile-debug.apk'],
  ['aaos','apps/android/app-automotive-video/build/outputs/apk/debug/app-automotive-video-debug.apk']
];
const artifacts=inputs.map(([platform,source])=>{
  const file=`CarTube-${platform}-0.1.0-debug.apk`;
  const bytes=readFileSync(source);
  copyFileSync(source,`${output}/${file}`);
  return {platform,file,bytes:bytes.length,sha256:createHash('sha256').update(bytes).digest('hex'),source,builtAt:statSync(source).mtime.toISOString()};
});
const manifest={version:'0.1.0',kind:'development-debug',releaseReady:false,packagedAt:new Date().toISOString(),
  verification:'See docs/TEST_MATRIX.md. Emulator results are not stock-device or Mazda certification.',artifacts};
writeFileSync(`${output}/manifest.json`,JSON.stringify(manifest,null,2)+'\n');
writeFileSync(`${output}/SHA256SUMS.txt`,artifacts.map(a=>`${a.sha256}  ${a.file}`).join('\n')+'\n');
writeFileSync(`${output}/README.md`,'# CarTube development artifacts\n\nThese APKs use development signing. They are not a production release.\n\n- mobile: ordinary Android phone application.\n- aaos: native Android Automotive OS only; does not add video to Android Auto or Mazda CarPlay.\n\nNo iOS binary is included: macOS/Xcode/signing verification remains blocked.\nSee ../docs/TEST_MATRIX.md and ../docs/POC_RESULTS.md for observed results and limits.\n');
console.log(JSON.stringify(manifest,null,2));
