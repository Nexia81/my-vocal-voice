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
# Test the existing result-based policy with a live configurable threshold.
probe('start',('--ez','compact','true','--ei','progress','-1'))
wait(lambda s:s.get('ready')=='true')
probe('pause',('--ei','seconds','15'))
for event in ('begin','end','final'):probe('speech',('--es','event',event))
wait(lambda s:int(s.get('starts'))>=2 and s.get('ready')=='true')
time.sleep(.5);assert probe().get('step')=='LISTEN'
probe('pause',('--ei','seconds','2'))
wait(lambda s:s.get('step')=='DRAFT',seconds=5)
probe('end');s=probe()
assert s.get('traceFinal')=='true' and s.get('traceDraft')=='true' and s.get('traceLeakedWords')=='false',s.attrib
print('PASS: live shortening applies without reinstall; diagnosis traces callbacks/draft without words')
probe('start',('--ez','compact','true','--ei','progress','-1'))
wait(lambda s:s.get('ready')=='true')
probe('pause',('--ei','seconds','2'))
for event in ('begin','end','final'):probe('speech',('--es','event',event))
wait(lambda s:int(s.get('starts'))>=2 and s.get('ready')=='true')
probe('pause',('--ei','seconds','15'))
time.sleep(2.5);assert probe().get('step')=='LISTEN'
print('PASS: live lengthening postpones the old deadline')
probe('end');probe('pause',('--ei','seconds','2'))
