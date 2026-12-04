"""Exercise real call states and SpeechRecognizer callbacks with an isolated fake provider."""
from pathlib import Path
import os,subprocess,re,base64,time,xml.etree.ElementTree as ET
adb=Path(os.environ['ANDROID_HOME'])/'platform-tools'/('adb.exe' if os.name=='nt' else 'adb')
def run(*args):return subprocess.check_output([str(adb),'-s','emulator-5554',*args],text=True)
def probe(action='status',extra=()):
 raw=run('shell','am','broadcast','-n','app.blackbubble.reader.fixture/app.blackbubble.reader.VoiceProbe','--es','action',action,*extra)
 value=re.search(r'data="([^"]*)"',raw).group(1)
 if value=='unbound':return None
 if value.startswith('error:'):raise AssertionError(value)
 return ET.fromstring(base64.b64decode(value))
def wait(predicate,seconds=8):
 until=time.monotonic()+seconds;s=None
 while time.monotonic()<until:
  s=probe()
  if s is not None and predicate(s):return s
  time.sleep(.15)
 raise AssertionError(ET.tostring(s,encoding='unicode') if s is not None else 'unbound')
run('shell','input','keyevent','KEYCODE_WAKEUP');run('shell','wm','dismiss-keyguard')
run('shell','pm','grant','app.blackbubble.reader.fixture','android.permission.RECORD_AUDIO')
run('shell','am','start','-n','app.blackbubble.reader.fixture/app.blackbubble.reader.VoiceFixtureActivity')
wait(lambda s:True)
probe('start',('--ez','compact','true','--ei','progress','-1'))
wait(lambda s:s.get('ready')=='true')
s=probe();gear=[n for n in s.iter('node') if n.get('label')=='Settings'];assert len(gear)==1
n=gear[0];run('shell','input','tap',str(int(n.get('x'))+int(n.get('w'))//2),str(int(n.get('y'))+int(n.get('h'))//2))
wait(lambda s:s.get('settingsVisible')=='true')
time.sleep(3);s=probe();assert s.get('active')=='true' and s.get('settingsVisible')=='true',s.attrib
print('PASS: tapping the real gear keeps the call and its settings open beyond the focus timeout')
# Dismiss through the actual dialog control.
close=[n for n in s.find('settings').iter('node') if n.get('text')=='Close'];assert len(close)==1
n=close[0];run('shell','input','tap',str(int(n.get('x'))+int(n.get('w'))//2),str(int(n.get('y'))+int(n.get('h'))//2))
s=wait(lambda s:s.get('settingsVisible')=='false');assert s.get('active')=='true'
print('PASS: closing settings preserves the current call')
probe('end')
