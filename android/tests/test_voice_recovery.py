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
# The reported state: named slider, transport not recognized, no audio seen in this call.
probe('start');s=wait(lambda s:s.get('ready')=='true')
assert s.get('closes')=='1' and s.get('status')=='Hearing you.'
print('PASS: completed bar with unknown transport closes and actual recognizer becomes ready')
probe('start',('--ei','progress','92'));wait(lambda s:s.get('step')=='PLAYER')
probe('mic');s=wait(lambda s:s.get('ready')=='true');assert s.get('closes')=='1'
print('PASS: emergency closes verified idle bar without needing a transport label')
# Reproduce an internal LISTEN state whose recognition provider never sent onReady.
probe('start',('--ez','stall','true'));wait(lambda s:s.get('starts')=='1' and s.get('ready')=='false')
probe('mic');s=wait(lambda s:s.get('ready')=='true');assert int(s.get('starts'))>=2
print('PASS: emergency recreates recognizer even while internal state is LISTEN')
# An emergency request must not close a player while media remains active.
probe('start',('--ei','progress','50','--ez','audio','true'));wait(lambda s:s.get('step')=='PLAYER')
probe('mic');time.sleep(.7);s=probe();assert s.get('closes')=='0' and s.get('starts')=='0'
probe('finishAudio');s=wait(lambda s:s.get('ready')=='true');assert s.get('closes')=='1'
print('PASS: queued emergency waits for media to stop before closing/reopening')
probe('start',('--ez','compact','true','--ei','progress','-1'))
s=wait(lambda s:s.get('ready')=='true');assert s.get('closes')=='0' and s.get('status')=='Hearing you.'
print('PASS: new header voice + compact composer + bottom navigation starts real recognition callbacks')
probe('start',('--ez','compact','true'))
s=wait(lambda s:s.get('ready')=='true');assert s.get('closes')=='1'
print('PASS: new composer resumes listening after closing a completed audio bar')
probe('end')
