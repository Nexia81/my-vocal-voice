"""Compile My vocal voice. Use build_local.py to create a locally signed APK."""
from pathlib import Path
import hashlib
import os
import subprocess
import tempfile
import zipfile

SOURCE = Path(__file__).resolve().parent
SDK = Path(os.environ["ANDROID_HOME"])
JDK = Path(os.environ["JAVA_HOME"]) / "bin"
TOOLS = SDK / "build-tools" / "35.0.0"
PLATFORM = SDK / "platforms" / "android-35" / "android.jar"
EXE = ".exe" if os.name == "nt" else ""

def run(*args):
    subprocess.run(list(map(str, args)), check=True)

def canonical_zip(path, entries):
    with zipfile.ZipFile(path, "w", compression=zipfile.ZIP_STORED) as archive:
        for name, data in sorted(entries.items()):
            entry = zipfile.ZipInfo(name, (2000, 1, 1, 0, 0, 0))
            entry.create_system = 0
            entry.external_attr = 32
            archive.writestr(entry, data)

def compile_apk(root, output, local_package=None):
    with tempfile.TemporaryDirectory() as directory:
        work = Path(directory)
        classes, dex, generated = [work / name for name in ("classes", "dex", "generated")]
        for folder in (classes, dex, generated):
            folder.mkdir()
        aapt = TOOLS / ("aapt2" + EXE)
        res = []
        if (root / "res").exists():
            run(aapt, "compile", "--dir", "res", "-o", work / "resources.zip")
            res.append(work / "resources.zip")
        renamed = ["--rename-manifest-package", local_package] if local_package else []
        run(aapt, "link", "-I", PLATFORM, "--manifest", "AndroidManifest.xml", "--java", generated,
            "-o", work / "base.apk", *renamed, *res)
        sources = sorted((root / "src").rglob("*.java")) + sorted(generated.rglob("*.java"))
        run(JDK / ("javac" + EXE), "-encoding", "UTF-8", "-g:none", "-source", "8", "-target", "8",
            "-bootclasspath", str(TOOLS / "core-lambda-stubs.jar") + os.pathsep + str(PLATFORM), "-classpath", PLATFORM, "-d", classes, *sources)
        canonical_zip(work / "classes.jar", {f.relative_to(classes).as_posix(): f.read_bytes()
                                             for f in classes.rglob("*.class")})
        run(JDK / ("java" + EXE), "-cp", TOOLS / "lib/d8.jar", "com.android.tools.r8.D8",
            "--release", "--min-api", "33", "--lib", PLATFORM, "--output", dex, work / "classes.jar")
        with zipfile.ZipFile(work / "base.apk") as base:
            parts = {name: base.read(name) for name in base.namelist()}
        for name in ("CormorantGaramond-Italic.ttf","OFL.txt","THIRD_PARTY_NOTICES.txt","UPSTREAM_LICENSE.txt"):
            asset=root/"assets"/name
            if asset.is_file():parts["assets/"+name]=asset.read_bytes()
        parts["classes.dex"] = (dex / "classes.dex").read_bytes()
        canonical_zip(work / "canonical.apk", parts)
        run(TOOLS / ("zipalign" + EXE), "-f", "4", work / "canonical.apk", output)

def hash_of(data):
    return hashlib.sha256(data).hexdigest()
