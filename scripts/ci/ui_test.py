"""Drives the debug app in an emulator, takes screenshots and checks the main flows."""
import io, re, subprocess, sys, time, xml.etree.ElementTree as ET
from pathlib import Path
from PIL import Image, ImageDraw

PKG = 'com.lithium.launcher.debug'
OUT = Path('screens'); OUT.mkdir(exist_ok=True)
results = []

def adb(*args, check=False):
    return subprocess.run(['adb', *args], capture_output=True, check=check).stdout

def nodes():
    for _ in range(5):
        adb('shell', 'uiautomator', 'dump', '/sdcard/ui.xml')
        raw = adb('exec-out', 'cat', '/sdcard/ui.xml')
        try:
            return list(ET.fromstring(raw).iter('node'))
        except ET.ParseError:
            time.sleep(2)
    return []

def find(key):
    for n in nodes():
        if n.get('resource-id', '').endswith('/' + key) or n.get('text', '') == key:
            return n
    return None

def tap(key, wait=2.5):
    for attempt in range(4):
        n = find(key)
        if n is not None:
            x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
            adb('shell', 'input', 'tap', str((x1 + x2) // 2), str((y1 + y2) // 2))
            time.sleep(wait)
            return True
        adb('shell', 'input', 'swipe', '500', '1500', '500', '800', '300')
        time.sleep(1)
    results.append(('FAIL', 'element not found: ' + key))
    return False

def shot(name):
    png = adb('exec-out', 'screencap', '-p')
    image = Image.open(io.BytesIO(png)).convert('RGB')
    image.thumbnail((1100, 1100))
    image.save(OUT / (name + '.png'))

def expect(label, ok):
    results.append(('PASS' if ok else 'FAIL', label))

def texts():
    return ' | '.join(n.get('text', '') for n in nodes() if n.get('text'))

def type_into(key, value):
    tap(key, 1)
    adb('shell', 'input', 'text', value)
    time.sleep(1)
    adb('shell', 'input', 'keyevent', '111')  # close the keyboard
    time.sleep(1)

def test_skin():
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    def box(x, y, w, h, c): d.rectangle([x, y, x + w - 1, y + h - 1], fill=c)
    box(0, 8, 32, 8, (198, 140, 100, 255)); box(9, 11, 2, 1, (40, 60, 160, 255)); box(13, 11, 2, 1, (40, 60, 160, 255))
    box(8, 8, 8, 2, (80, 50, 20, 255))
    box(16, 20, 24, 12, (40, 150, 140, 255)); box(40, 20, 16, 12, (230, 180, 60, 255)); box(32, 52, 16, 12, (200, 70, 70, 255))
    box(0, 20, 16, 12, (60, 60, 170, 255)); box(16, 52, 16, 12, (110, 60, 160, 255))
    img.save('test_skin.png')

def run():
    adb('shell', 'monkey', '-p', PKG, '-c', 'android.intent.category.LAUNCHER', '1')
    time.sleep(40)
    shot('01_home_empty')
    expect('launcher opens', find('play_button') is not None)
    tap('play_button'); shot('02_play_without_account')

    tap('nav_accounts'); shot('03_accounts_empty')
    tap('accounts_add'); shot('04_add_account')
    tap('button_elyby_authentication'); shot('05_elyby_login')
    type_into('ely_user', 'lithium-ci-test@example.invalid')
    type_into('ely_password', 'not-a-real-password')
    tap('ely_login_button', 8); shot('06_elyby_rejected')
    status = find('ely_status')
    message = status.get('text', '') if status is not None else ''
    expect('Ely.by rejects a fake login and the message is shown: ' + message, bool(message) and 'Signing' not in message)

    tap('nav_accounts'); tap('accounts_add'); tap('button_local_authentication')
    type_into('login_edit_email', 'LithiumTester')
    tap('login_button', 4)
    tap('nav_accounts'); shot('07_accounts_offline')
    expect('offline profile saved and listed', 'LithiumTester' in texts())

    test_skin()
    adb('push', 'test_skin.png', '/data/local/tmp/test_skin.png')
    adb('shell', 'run-as', PKG, 'mkdir', '-p', 'lithium_skins')
    adb('shell', 'run-as', PKG, 'cp', '/data/local/tmp/test_skin.png', 'lithium_skins/skin_1.png')
    tap('nav_skins'); tap('Skin 1'); shot('08_skin_preview')
    tap('skin_apply'); shot('09_skin_applied')
    expect('offline avatar applied', 'avatar updated' in texts())

    tap('nav_versions'); shot('10_versions')
    tap('versions_new'); shot('11_profile_types')
    tap('nav_settings'); shot('12_settings')
    tap('Java and memory'); shot('13_settings_java')
    tap('nav_settings'); tap('Video and renderer'); shot('13b_settings_video')
    tap('nav_settings'); tap('Control customization'); shot('13c_settings_controls')
    tap('nav_settings'); tap('About and licences'); shot('13d_about')
    adb('shell', 'input', 'keyevent', '4'); time.sleep(2)
    tap('nav_versions'); tap('versions_new'); tap('vanilla_profile'); shot('16_profile_editor')
    tap('vprof_editor_version_button'); shot('17_version_picker')
    adb('shell', 'input', 'keyevent', '4'); time.sleep(2)
    tap('nav_home', 8); shot('14_home')
    tap('mc_version_spinner'); shot('15_version_list')
    adb('shell', 'input', 'keyevent', '4'); time.sleep(2)

    tap('nav_home'); tap('controller_button'); shot('18_gamepad')
    tap('nav_home'); tap('custom_control_button', 8); shot('19_touch_controls')
    adb('shell', 'input', 'keyevent', '4'); time.sleep(3)
    shot('19b_touch_controls_menu')
    adb('shell', 'am', 'force-stop', PKG)
    adb('shell', 'monkey', '-p', PKG, '-c', 'android.intent.category.LAUNCHER', '1')
    time.sleep(20)

    adb('shell', 'settings', 'put', 'system', 'accelerometer_rotation', '0')
    adb('shell', 'settings', 'put', 'system', 'user_rotation', '1')
    time.sleep(10)
    shot('20_land_home')
    tap('nav_accounts'); shot('21_land_accounts')
    tap('accounts_add'); shot('22_land_add_account')
    tap('nav_skins'); shot('23_land_skins')
    tap('nav_settings'); shot('24_land_settings')

adb('install', '-r', sys.argv[1], check=True)
adb('logcat', '-c')
try:
    run()
except Exception as e:
    results.append(('FAIL', 'test script: %r' % e))
lines = adb('logcat', '-d').decode('utf-8', 'replace').splitlines()
crashes = [i for i, line in enumerate(lines) if 'FATAL EXCEPTION' in line]
expect('no crash in logcat', not crashes)
(OUT / 'crash.txt').write_text('\n'.join('\n'.join(lines[i:i + 40]) for i in crashes[:3]))
(OUT / 'results.txt').write_text('\n'.join(f'{a} {b}' for a, b in results) + '\n')
print((OUT / 'results.txt').read_text())
