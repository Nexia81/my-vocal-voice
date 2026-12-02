"""Compile an isolated UI fixture with production parser code; never weaken Target in the real APK."""
from pathlib import Path
import os,shutil,sys
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import build
root=build.SOURCE/'local-build/fixture-06'
root.mkdir(exist_ok=True)
for name in ('src','res','assets'):shutil.copytree(build.SOURCE/name,root/name,dirs_exist_ok=True)
old=root/'src/app/blackbubble/reader/OverlayTests.java'
if old.exists():old.unlink()
for p in (build.SOURCE/'tests/fixtures').glob('*.java'):shutil.copyfile(p,root/'src/app/blackbubble/reader'/p.name)
(root/'src/app/blackbubble/reader/Target.java').write_text('''package app.blackbubble.reader;
final class Target {
 static final String APP="app.blackbubble.reader.fixture";
 static boolean installed(android.content.Context c){return true;}
}
''',encoding='utf-8')
# Only the copied fixture uses a no-audio recognition provider and controlled media flag.
p=root/'src/app/blackbubble/reader/DeviceSpeech.java';s=p.read_text(encoding='utf-8').replace('SpeechRecognizer.isOnDeviceRecognitionAvailable(call)','true')
s=s.replace('mic=phoneForCall?SpeechRecognizer.createSpeechRecognizer(call)\n                                         :SpeechRecognizer.createOnDeviceSpeechRecognizer(call);','mic=SpeechRecognizer.createSpeechRecognizer(call,new ComponentName(call,FixtureRecognitionService.class));')
assert 'new ComponentName(call,FixtureRecognitionService.class)' in s
p.write_text(s,encoding='utf-8')
p=root/'src/app/blackbubble/reader/Reader.java';s=p.read_text(encoding='utf-8');start=s.index('    boolean mediaPlaying(){');end=s.index('    private final BroadcastReceiver',start)
s=s[:start]+'    boolean mediaPlaying(){return VoiceFixtureActivity.audioActive;}\n'+s[end:];p.write_text(s,encoding='utf-8')
manifest=(build.SOURCE/'AndroidManifest.xml').read_text(encoding='utf-8').replace('</application>','<activity android:name="app.blackbubble.reader.FixtureActivity" android:exported="true"/></application>')
manifest=manifest.replace('</application>','<receiver android:name="app.blackbubble.reader.FixtureProbe" android:exported="true"/></application>')
manifest=manifest.replace('</application>','<activity android:name="app.blackbubble.reader.VoiceFixtureActivity" android:exported="true"/><receiver android:name="app.blackbubble.reader.VoiceProbe" android:exported="true"/><service android:name="app.blackbubble.reader.FixtureRecognitionService" android:exported="true" android:permission="android.permission.BIND_SPEECH_RECOGNITION_SERVICE"><intent-filter><action android:name="android.speech.RecognitionService"/></intent-filter></service></application>')
manifest=manifest.replace('</manifest>','<instrumentation android:name="app.blackbubble.reader.FixtureTests" android:targetPackage="app.blackbubble.reader.fixture"/></manifest>')
(root/'AndroidManifest.xml').write_text(manifest,encoding='utf-8')
p=root/'res/xml/access.xml';p.write_text(p.read_text(encoding='utf-8').replace('com.openai.chatgpt','app.blackbubble.reader.fixture'),encoding='utf-8')
os.chdir(root)
unsigned=root/'unsigned.apk';apk=root/'fixture.apk'
build.compile_apk(root,unsigned,local_package='app.blackbubble.reader.fixture')
build.run(build.JDK/('java'+build.EXE),'-jar',build.TOOLS/'lib/apksigner.jar','sign','--ks',build.SOURCE/'local-build/same-room-local.p12','--ks-key-alias','same-room','--ks-pass','pass:local-build-only','--out',apk,unsigned)
print(apk)
