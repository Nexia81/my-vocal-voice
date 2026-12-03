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
# Silence can finish each recognizer attempt before the configured pause.
probe('start',('--ez','compact','true','--ei','progress','-1','--ez','silenceCycles','true'))
wait(lambda s:s.get('ready')=='true')
probe('speech',('--es','event','begin'))
probe('speech',('--es','event','end'))
probe('speech',('--es','event','final'))
s=wait(lambda s:s.get('step')=='DRAFT',seconds=8)
assert s.get('active')=='true'
print('PASS: repeated short no-match cycles do not postpone a completed draft forever')
probe('end')
