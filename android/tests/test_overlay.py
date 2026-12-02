"""Exercise the fixture's real overlay using coordinates from its own exported View tree."""
from pathlib import Path
import os,subprocess,re,base64,time,xml.etree.ElementTree as ET
adb=Path(os.environ['ANDROID_HOME'])/'platform-tools'/('adb.exe' if os.name=='nt' else 'adb')
def run(*args):return subprocess.check_output([str(adb),'-s','emulator-5554',*args],text=True)
def probe(action='dump'):
 raw=run('shell','am','broadcast','-n','app.blackbubble.reader.fixture/app.blackbubble.reader.FixtureProbe','--es','action',action)
 value=re.search(r'data="([^"]*)"',raw).group(1)
 if value=='unbound':return None
 return ET.fromstring(base64.b64decode(value))
def node(tree,label):
 found=[n for n in tree.iter('node') if n.get('label')==label]
 assert len(found)==1,(label,len(found));return found[0]
def center(n):return (int(n.get('x'))+int(n.get('w'))//2,int(n.get('y'))+int(n.get('h'))//2)
def click(tree,label):run('shell','input','tap',*map(str,center(node(tree,label))))
def top(tree):return int(tree.find('overlay/node').get('y'))
for _ in range(10):
 s=probe()
 if s is not None:break
 time.sleep(.2)
assert s is not None,'fixture service unbound'
probe('show');s=probe();before=top(s)
assert node(s,'Restore listening').get('enabled')=='true'
mic=node(s,'Restore listening');nav=node(s,'Browse ChatGPT');end_call=node(s,'End call')
left_gap=int(nav.get('x'))-int(mic.get('x'))-int(mic.get('w'))
right_gap=int(end_call.get('x'))-int(nav.get('x'))-int(nav.get('w'))
assert left_gap>0 and right_gap>0 and abs(left_gap-right_gap)<=2,'call controls need equal visible gaps'
start=center(node(s,'Drag window'));end=(start[0]+30,start[1]+(-450 if before>900 else 450))
run('shell','input','swipe',*map(str,(*start,*end,400)))
after=probe();assert abs(top(after)-before)>100,'drag did not move window'
saved=float(after.get('position'));assert 0<=saved<=1
click(after,'Browse ChatGPT');navigation=probe();assert abs(top(navigation)-top(after))<100
copy=node(navigation,'Copy');copy_y=center(copy)[1]
overlay=navigation.find('overlay/node');assert not (int(overlay.get('y'))<=copy_y<=int(overlay.get('y'))+int(overlay.get('h')))
old=int(navigation.find('app').get('clicks'));click(navigation,'Copy');outside=probe()
assert int(outside.find('app').get('clicks'))==old+1,'outside tap swallowed'
assert outside.find('overlay/node') is not None,'navigation ended session'
probe('end');probe('show');restored=probe();assert abs(top(restored)-top(after))<100,'position not restored'
probe('end')
print('PASS: overlay microphone, drag, saved position, navigation, outside touch and position restoration')
