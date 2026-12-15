import hashlib,json,os,re,subprocess,sys,zipfile,xml.etree.ElementTree as ET
from pathlib import Path
from urllib.request import Request,urlopen
import time
assets=Path('app/src/main/assets')
model=assets/'hand_landmarker.task'
digest='fbc2a30080c3c557093b5ddfc334698132eb341044ccee322ccf8bcf3607cde1'
card='https://huggingface.co/litert-community/MediaPipe-HandLandmarker-Full'
url='https://storage.googleapis.com/mediapipe-models/hand_landmarker/hand_landmarker/float16/1/hand_landmarker.task'
def get(url,data=None):
    for i in range(3):
        try:
            with urlopen(Request(url,data=data,headers={'Content-Type':'application/json'}),timeout=55) as f:return f.read()
        except OSError:
            if i==2:raise
            time.sleep(3)
def require(test,why):
    if not test:raise RuntimeError(why)
if sys.argv[1]=='prepare':
    assets.mkdir(exist_ok=True,parents=True)
    md=get(card+'/raw/main/README.md').decode()
    require(re.search(r'(?im)^license:\s*apache-2\.0\s*$',md) and digest in md,'Check model license and digest')
    data=get(url)
    require(hashlib.sha256(data).hexdigest()==digest,'Unexpected model')
    model.write_bytes(data)
    license=get('https://www.apache.org/licenses/LICENSE-2.0.txt').decode()
    require('END OF TERMS AND CONDITIONS' in license,'License unavailable')
    (assets/'NOTICE.txt').write_text('Google MediaPipe Hand Landmarker Full v1 (unchanged)\n'+card+'\n'+url+'\nSHA256 '+digest+'\n'+license)
elif sys.argv[1]=='dependencies':
    cache=Path(os.environ['GRADLE_USER_HOME'])/'caches/modules-2/files-2.1'
    def licenses(g,a,v,depth=0):
        if depth>7:return []
        files=list((cache/g/a/v).glob('*/*.pom'))
        if not files and re.fullmatch(r'[\w.-]+',g+a+v):
            for host in ('https://repo.maven.apache.org/maven2/','https://dl.google.com/dl/android/maven2/'):
                try:
                    pom=get(host+g.replace('.','/')+'/'+a+'/'+v+'/'+a+'-'+v+'.pom')
                    target=Path('build/studio-poms')/(g+'-'+a+'-'+v+'.pom')
                    target.parent.mkdir(exist_ok=True,parents=True)
                    target.write_bytes(pom);files=[target];break
                except OSError:pass
        for file in files:
            root=ET.parse(file).getroot()
            for e in root.iter():e.tag=e.tag.split('}')[-1]
            names=[(e.findtext('name') or e.findtext('url') or '').strip() for e in root.findall('licenses/license')]
            if any(names):return names
            parent=root.find('parent')
            if parent is not None:return licenses(*(parent.findtext(k,'') for k in ('groupId','artifactId','version')),depth+1)
        return []
    deps=sorted(set(Path('studio-deps').read_text().splitlines()))
    require(any(x=='com.google.guava:guava:33.7.2-android' for x in deps) and any(x.startswith('com.google.protobuf:protobuf-') and x.endswith(':4.27.5') for x in deps),'Dependency pins missing')
    queries=[];issues=[];notices=[]
    for d in deps:
        g,a,v=d.split(':')
        names=licenses(g,a,v)
        if not names or any('$' in n for n in names):issues.append('Missing license '+d)
        notices.append(d+'   '+', '.join(names))
        queries.append({'package':{'ecosystem':'Maven','name':g+':'+a},'version':v})
    res=json.loads(get('https://api.osv.dev/v1/querybatch',json.dumps({'queries':queries}).encode()))['results']
    require(len(res)==len(deps),'Incomplete OSV response')
    for d,r in zip(deps,res):
        require(isinstance(r,dict) and 'error' not in r,'Invalid OSV response')
        if r.get('vulns'):issues.append(d+' '+str([x['id'] for x in r['vulns']]))
    require(not issues,issues)
    with (assets/'NOTICE.txt').open('a') as f:f.write('\n\n'+'\n'.join(notices))
    print(len(deps),'Maven components | license metadata present | no OSV matches')
else:
    apk=sys.argv[2]
    with zipfile.ZipFile(apk) as z:
        require(hashlib.sha256(z.read('assets/'+model.name)).hexdigest()==digest,'Packaged model')
        require(z.read('assets/NOTICE.txt')==(assets/'NOTICE.txt').read_bytes(),'Notices')
        for name in z.namelist():
            require(not re.search(r'(?i)\.(onnx|tflite|pt|np[yz]|pkl|csv|pem|keystore|jks|task|mp4|webm|zip)$',name) or name=='assets/'+model.name,name)
    perms=subprocess.check_output([sys.argv[3],'dump','permissions',apk],text=True)
    names=set(re.findall(r"uses-permission[^:]*: name='([^']+)'",perms))
    require('android.permission.CAMERA' in names and names<={'android.permission.CAMERA','org.signcore.oss.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION','android.permission.WAKE_LOCK','android.permission.FOREGROUND_SERVICE','android.permission.ACCESS_NETWORK_STATE'},perms)
    manifests=list(Path('app/build/intermediates/packaged_manifests').rglob('AndroidManifest.xml'))
    require(len(manifests)==1,'Expected one packaged manifest')
    app=ET.parse(manifests[0]).getroot().find('application')
    ns='{http://schemas.android.com/apk/res/android}'
    require(app.get(ns+'allowBackup')=='false','Backup enabled')
    for e in app:
        if e.get(ns+'exported')=='true':
            require(e.get(ns+'name') in ('org.signcore.oss.MainActivity','.MainActivity') or e.get(ns+'permission')=='android.permission.DUMP',e.attrib)
    print('Verified model hash, notices, exported components and permissions')
