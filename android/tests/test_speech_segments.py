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
# An endpoint result is a segment; honor the pause and wait for recognition to reopen.
probe('start',('--ez','compact','true','--ei','progress','-1'))
wait(lambda s:s.get('ready')=='true')
probe('speech',('--es','event','begin'))
probe('speech',('--es','event','end'))
probe('speech',('--es','event','final'))
wait(lambda s:int(s.get('starts'))>=2 and s.get('ready')=='true')
time.sleep(.3);s=probe();assert s.get('step')=='LISTEN',s.attrib
# Resume before the pause expires; keep speaking longer than the old send deadline.
probe('speech',('--es','event','begin'))
time.sleep(2.5);s=probe();assert s.get('step')=='LISTEN',s.attrib
print('PASS: new speech blocks sending beyond the previous segment deadline')
probe('speech',('--es','event','end'))
probe('speech',('--es','event','final'))
wait(lambda s:int(s.get('starts'))>=3 and s.get('ready')=='true')
time.sleep(.3);s=probe();assert s.get('step')=='LISTEN',s.attrib
s=wait(lambda s:s.get('step')=='DRAFT')
assert s.get('active')=='true'
print('PASS: final segments wait for microphone readiness and a full pause before drafting')
probe('end')
