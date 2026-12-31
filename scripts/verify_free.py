#!/usr/bin/env python3
"""Audit the standalone source boundary and, with --apk, both final Android packages."""
import argparse
import hashlib
import os
from pathlib import Path
import re
import subprocess
import xml.etree.ElementTree as ET
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
ANDROID = '{http://schemas.android.com/apk/res/android}'
PACKAGE = 'com.kail.location'
PERMISSIONS = {'ACCESS_MOCK_LOCATION', 'ACCESS_COARSE_LOCATION', 'FOREGROUND_SERVICE',
               'FOREGROUND_SERVICE_LOCATION', 'POST_NOTIFICATIONS'}


def require(ok, message):
    if not ok:
        raise SystemExit(message)


def permissions(manifest, package=None):
    expected = {'android.permission.' + p for p in PERMISSIONS}
    if package:
        expected.add(package + '.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION')
    actual = {p.get(ANDROID + 'name') for p in manifest if p.tag.startswith('uses-permission')}
    require(actual == expected, f'Unexpected permission delta: {actual ^ expected}')
    require(manifest.find('queries') is None, 'Unexpected package visibility queries')
    app = manifest.find('application')
    require(app.get(ANDROID + 'allowBackup') == 'false', 'Backup must stay off')
    require(app.get(ANDROID + 'usesCleartextTraffic') == 'false', 'Cleartext must stay off')
    service, = app.findall('service')
    # apkanalyzer may render ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION numerically.
    require(service.get(ANDROID + 'name') in {'.free.PlaybackService', PACKAGE + '.free.PlaybackService'} and
            service.get(ANDROID + 'exported') == 'false' and
            service.get(ANDROID + 'stopWithTask') == 'true' and
            service.get(ANDROID + 'foregroundServiceType') in {'location', '0x8', '8'}, 'Unexpected service')
    for component in app:
        if component.get(ANDROID + 'exported') == 'true':
            name = component.get(ANDROID + 'name')
            require(name in {'.free.MainActivity', PACKAGE + '.free.MainActivity'} or
                    (name == 'androidx.profileinstaller.ProfileInstallReceiver' and
                     component.get(ANDROID + 'permission') == 'android.permission.DUMP'),
                    f'Unexpected exported component: {name}')


def sources():
    main = ROOT / 'standalone/src/main'
    permissions(ET.parse(main / 'AndroidManifest.xml').getroot())
    shared = ROOT / 'app/src/main/java/com/kail/location'
    paths = [p for d in ('geo', 'views/theme') for p in (shared / d).rglob('*') if p.is_file()]
    require({p.relative_to(shared).as_posix() for p in paths} == {
        'geo/GeoMath.kt', 'geo/GeoPredict.kt', 'views/theme/Color.kt', 'views/theme/Theme.kt',
    }, 'Review new upstream shared sources before including them')
    for path in paths + list(main.rglob('*.kt')):
        require(not re.search(r'AuthManager|UsageManager|RuoYiClient|SponsorActivity|CheckoutWebView|'
                              r'com\.(baidu|google\.firebase|stripe)|System\.loadLibrary|Runtime\.getRuntime',
                              path.read_text()), f'Unexpected dependency in {path.name}')
    print('Source and permission checks passed')


def verify_apk(debug):
    sdk = Path(os.environ['ANDROID_HOME'])
    variant = 'debug' if debug else 'release'
    apk, = (ROOT / 'standalone/build/outputs/apk' / variant).glob('*.apk')
    package = PACKAGE + ('.debug' if debug else '')
    analyzer = sdk / 'cmdline-tools/latest/bin/apkanalyzer'
    manifest = ET.fromstring(subprocess.check_output([analyzer, 'manifest', 'print', apk]))
    require(manifest.get('package') == package and manifest.get(ANDROID + 'versionCode') == '47'
            and manifest.get(ANDROID + 'versionName') == '1.7.2-free.1', 'Unexpected identity')
    uses_sdk = manifest.find('uses-sdk')
    require(uses_sdk.get(ANDROID + 'minSdkVersion') == '27' and
            uses_sdk.get(ANDROID + 'targetSdkVersion') == '36', 'Unexpected SDK range')
    permissions(manifest, package)
    with ZipFile(apk) as archive:
        natives = {Path(n).name for n in archive.namelist() if n.endswith('.so')}
        require(natives <= {'libandroidx.graphics.path.so'}, f'Review native libraries: {natives}')
        for name in archive.namelist():
            if name.startswith('assets/'):
                require(name in {'assets/dexopt/baseline.prof', 'assets/dexopt/baseline.profm'},
                        f'Unexpected asset: {name}')
            if name.endswith('.dex'):
                require(re.fullmatch(r'classes\d*\.dex', name), f'Unexpected DEX {name}')
                data = archive.read(name)
                require(not re.search(rb'Lcom/kail/location/(?!free/|geo/|views/theme/|R[;$])|'
                                      rb'L(com/(baidu|stripe|google/firebase)/|de/robv/android/xposed/)', data),
                        f'Unexpected package reference in {name}')
    signer = sdk / 'build-tools/36.0.0/apksigner'
    result = subprocess.run([signer, 'verify', '--verbose', apk], text=True,
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    if debug:
        require(result.returncode == 0, result.stdout)
    else:
        require(result.returncode != 0 and 'Missing META-INF/MANIFEST.MF' in result.stdout,
                f'Expected unsigned release, got: {result.stdout}')
    print(f'{apk.name}: {package}, {apk.stat().st_size} bytes, native={sorted(natives)}, '
          f'signed={debug}, sha256={hashlib.sha256(apk.read_bytes()).hexdigest()}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apk', action='store_true')
    args = parser.parse_args()
    sources()
    if args.apk:
        verify_apk(True)
        verify_apk(False)
