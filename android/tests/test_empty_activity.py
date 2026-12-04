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
# The A55 report: confirmed text followed by beginnings, duplicate endings and NO_MATCH.
probe('start',('--ez','compact','true','--ei','progress','-1','--ez','emptyActivityCycles','true'))
wait(lambda s:s.get('ready')=='true')
probe('pause',('--ei','seconds','5'))
for event in ('begin','end','final'):probe('speech',('--es','event',event))
s=wait(lambda s:s.get('step')=='DRAFT',seconds=10)
assert s.get('active')=='true'
print('PASS: empty recognition cycles with begin/end/NO_MATCH do not renew the five-second deadline')
probe('end');probe('pause',('--ei','seconds','2'))
