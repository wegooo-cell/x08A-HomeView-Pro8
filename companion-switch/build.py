"""Build the HV Switch floating launcher switcher APK."""
import hashlib, json, os, shutil, subprocess, sys, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent
SDK = Path(os.environ['ANDROID_HOME'])
JDK = Path(os.environ['JAVA_HOME'])
BT = SDK / 'build-tools' / '35.0.0'
JAR = SDK / 'platforms' / 'android-28' / 'android.jar'
EXE = '.exe' if os.name == 'nt' else ''

work = ROOT / 'build'
if work.exists(): shutil.rmtree(work)
work.mkdir()
classes = work / 'classes'; classes.mkdir()
dex = work / 'dex'; dex.mkdir()

def run(*args):
    print('>', ' '.join(str(a) for a in args)[:140])
    p = subprocess.run([str(a) for a in args], capture_output=True, text=True, encoding='utf-8', errors='replace')
    if p.returncode:
        print(p.stdout[-2000:]); print(p.stderr[-2000:]); raise SystemExit('failed')

res = ROOT / 'res'
gen = work / 'gen'; gen.mkdir()
link = [BT / ('aapt2' + EXE), 'link', '--manifest', ROOT / 'AndroidManifest.xml', '-I', JAR,
        '--java', gen, '-o', work / 'unsigned.apk']
if res.is_dir():
    run(BT / ('aapt2' + EXE), 'compile', '--dir', res, '-o', work / 'res.zip')
    link += ['-R', work / 'res.zip']
run(*link)
sources = sorted(str(p) for p in (ROOT / 'src').rglob('*.java'))
sources += sorted(str(p) for p in gen.rglob('*.java'))
run(JDK / 'bin' / ('javac' + EXE), '-encoding', 'UTF-8', '--release', '8', '-cp', JAR,
    '-d', classes, *sources)
run(JDK / 'bin' / ('java' + EXE), '-cp', BT / 'lib' / 'd8.jar', 'com.android.tools.r8.D8',
    '--min-api', '26', '--lib', JAR, '--output', dex, *[str(p) for p in classes.rglob('*.class')])
with zipfile.ZipFile(work / 'unsigned.apk', 'a', compression=zipfile.ZIP_DEFLATED) as z:
    z.write(dex / 'classes.dex', 'classes.dex')
run(BT / ('zipalign' + EXE), '-f', '4', work / 'unsigned.apk', work / 'aligned.apk')

ks = ROOT / 'hvswitch.jks'
if not ks.exists():
    run(JDK / 'bin' / ('keytool' + EXE), '-genkeypair', '-keystore', ks, '-alias', 'hvswitch',
        '-keyalg', 'RSA', '-keysize', '2048', '-validity', '3650',
        '-storepass', 'hvswitch123', '-keypass', 'hvswitch123', '-dname', 'CN=HV Switch')

target = ROOT / 'HVSwitch.apk'
run(BT / 'apksigner.bat', 'sign', '--ks', ks, '--ks-key-alias', 'hvswitch',
    '--ks-pass', 'pass:hvswitch123', '--key-pass', 'pass:hvswitch123',
    '--out', target, work / 'aligned.apk')
run(BT / 'apksigner.bat', 'verify', '--print-certs', target)
print(json.dumps({'apk': str(target), 'bytes': target.stat().st_size,
                  'sha256': hashlib.sha256(target.read_bytes()).hexdigest()}))
