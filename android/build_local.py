"""Build a separately signed local variant; never use the author's detached signature."""
import os
from pathlib import Path
import subprocess
import sys
import build

os.chdir(build.SOURCE)
build.run(sys.executable, build.SOURCE / "localize.py")
out = build.SOURCE / "local-build"
out.mkdir(exist_ok=True)
key = out / "same-room-local.p12"
if not key.exists():
    build.run(build.JDK / ("keytool" + build.EXE), "-genkeypair", "-keystore", key,
              "-storetype", "PKCS12", "-storepass", "local-build-only", "-keypass", "local-build-only",
              "-alias", "same-room", "-keyalg", "RSA", "-keysize", "3072", "-validity", "3650",
              "-dname", "CN=Same Room Local Build")
unsigned = out / "unsigned.apk"
apk = out / "My-vocal-voice-0.12.apk"
build.compile_apk(build.SOURCE, unsigned, local_package="app.blackbubble.reader.local")
build.run(build.JDK / ("java" + build.EXE), "-jar", build.TOOLS / "lib/apksigner.jar", "sign",
          "--ks", key, "--ks-key-alias", "same-room", "--ks-pass", "pass:local-build-only",
          "--out", apk, unsigned)
build.run(build.JDK / ("java" + build.EXE), "-jar", build.TOOLS / "lib/apksigner.jar", "verify", "--verbose", "--print-certs", apk)
print(build.hash_of(apk.read_bytes()), apk)
