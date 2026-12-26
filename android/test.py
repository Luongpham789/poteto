"""Bấm thử app trên máy ảo (chạy trên GitHub Actions)."""
import os, re, subprocess, sys, time
import xml.etree.ElementTree as ET

PKG = 'vn.poteto.app'
os.makedirs('shots', exist_ok=True)

def adb(*a, check=True):
    return subprocess.run(['adb', *a], check=check, capture_output=True, timeout=180).stdout

def nodes():
    adb('shell', 'rm', '-f', '/sdcard/u.xml', check=False)  # không đọc lại màn hình cũ
    adb('shell', 'uiautomator', 'dump', '/sdcard/u.xml', check=False)
    x = adb('exec-out', 'cat', '/sdcard/u.xml', check=False)
    try:
        return list(ET.fromstring(x).iter('node'))
    except ET.ParseError:
        return []

def label(n):
    return (n.get('text') or '') + ' ' + (n.get('content-desc') or '')

def find(pattern, wait=40):
    end = time.time() + wait
    while True:
        ns = nodes()
        hits = [n for n in ns if re.search(pattern, label(n), re.I)]
        if hits:  # tiêu đề và nút có thể trùng chữ: ưu tiên nút
            return next((n for n in hits if 'Button' in n.get('class', '')), hits[0])
        for n in ns:  # hộp "không phản hồi" của máy ảo chậm
            if n.get('text') == 'Wait':
                tap_node(n)
        if time.time() > end:
            return None
        time.sleep(2)

def tap_node(n):
    a, b, c, d = map(int, re.findall(r'\d+', n.get('bounds')))
    adb('shell', 'input', 'tap', str((a + c) // 2), str((b + d) // 2))
    time.sleep(2)

def shot(name):
    open(f'shots/{name}.png', 'wb').write(adb('exec-out', 'screencap', '-p'))

def need(pattern, name, wait=40):
    n = find(pattern, wait)
    shot(name)
    if n is None:
        print('MÀN HÌNH:', [label(x) for x in nodes() if label(x).strip()])
        sh = lambda *a: adb('shell', *a, check=False).decode('utf-8', 'replace')
        print('FOCUS', [l.strip() for l in sh('dumpsys', 'window').splitlines() if 'mCurrentFocus' in l or 'mFocusedApp' in l])
        log = sh('logcat', '-d', '-t', '6000')
        for l in [x for x in log.splitlines() if re.search(r'poteto|chromium|ActivityTaskManager|PackageInstaller|packageinstaller|FATAL|ANR in|am_kill|lowmemorykiller', x)][-60:]:
            print('LOG', l[:260])
        print('PID', sh('pidof', PKG).strip() or 'app không chạy')
        print('EXIT', ' | '.join(l.strip() for l in sh('dumpsys', 'activity', 'exit-info', PKG).splitlines() if 'reason' in l or 'description' in l)[:1200])
        for l in [x for x in sh('logcat', '-d', '-b', 'events').splitlines() if re.search(r'am_kill|am_proc_died|am_crash', x) and re.search(r'poteto|webview', x)][-10:]:
            print('EVENT', l[:260])
        sys.exit(f'FAIL {name}: không thấy {pattern!r}')
    print('PASS', name)
    return n

def tap(pattern, name, wait=40):
    tap_node(need(pattern, name, wait))

def launch():
    adb('shell', 'am', 'start', '-W', '-n', f'{PKG}/.MainActivity')

def version():
    return int(re.search(rb'versionCode=(\d+)', adb('shell', 'dumpsys', 'package', PKG)).group(1))

def smoke():
    adb('install', 'out/new.apk')
    launch()
    need(r'Chào bạn', '00-chao', 90)  # đợi trang nạp xong rồi mới vuốt
    tap(r'Tạo lộ trình cho riêng tôi', '00-nut-phong-van')
    need(r'Bạn muốn đạt điều gì', '00-cau-hoi-1')
    adb('shell', 'input', 'keyevent', 'BACK')
    time.sleep(2)
    tap(r'Tự chọn mục theo dõi', '00-tu-chon')
    for _ in range(15):  # nút Bắt đầu nằm cuối màn tự chọn
        if find(r'^Bắt đầu ?$', 0):
            break
        adb('shell', 'input', 'swipe', '1040', '1900', '1040', '600', '200')
        time.sleep(1)
    tap(r'^Bắt đầu ?$', '00-man-chao')
    tap(r'\+250', '01-mo-app')
    need(r'250 ml', '02-ghi-nuoc')
    adb('install', '-r', 'out/next.apk')
    launch()
    need(r'250 ml', '03-cai-de-con-so-lieu')
    tap(r'Hồ sơ', '04-tab-ho-so')
    tap(r'^Sao lưu ?$', '05-nut-sao-luu')
    tap(r'^save ?$', '06-hop-luu-tep')
    need(r'Sao lưu gần nhất: \d', '07-da-luu')
    tap(r'Khôi phục', '08-nut-khoi-phuc')
    tap(r'^poteto-sao-luu', '09-chon-tep')
    tap(r'^(OK|đồng ý) ?$', '10-xac-nhan')
    need(r'250 ml', '11-khoi-phuc-xong')
    tap(r'Checklist', '12-mo-muc')
    adb('shell', 'input', 'keyevent', 'BACK')
    time.sleep(2)
    need(r'\+250', '13-nut-back')
    adb('shell', 'svc', 'wifi', 'disable')
    adb('shell', 'svc', 'data', 'disable')
    adb('shell', 'am', 'force-stop', PKG)
    launch()
    need(r'250 ml', '14-mat-mang')

def update(ver):
    adb('install', 'out/old.apk')
    adb('shell', 'appops', 'set', PKG, 'REQUEST_INSTALL_PACKAGES', 'allow')
    for lan in range(1, 5):  # app chỉ hỏi bản mới lúc mở: hỏi hụt thì đóng rồi mở lại
        launch()
        if find(r'Tải và cài', 60) is not None:
            print('HOP BAO O LAN MO', lan)
            break
        print('LAN MO', lan, 'khong co hop bao;', adb('shell', 'ping', '-c', '1', '-W', '5', 'github.com', check=False).decode('utf-8', 'replace')[:120].replace(chr(10), ' '))
        adb('shell', 'am', 'force-stop', PKG)
    tap(r'Tải và cài', '01-bao-co-ban-moi', 30)
    time.sleep(10)
    again = find(r'Tải và cài', 0)
    if again is not None:  # máy ảo chậm nuốt mất lần bấm đầu
        print('BẤM LẠI')
        tap_node(again)
    tap(r'^(update|install) ?$', '02-man-cai-dat', 180)
    for _ in range(60):
        if version() == ver:
            break
        time.sleep(2)
    shot('03-sau-cai')
    assert version() == ver, f'phiên bản vẫn là {version()}'
    print('PASS tự cập nhật lên', ver)

# Màn hình chính của máy ảo hay treo, hộp 'isn't responding' đè lên app và nuốt cú bấm.
adb('shell', 'settings', 'put', 'global', 'hide_error_dialogs', '1')
update(int(sys.argv[2])) if sys.argv[1] == 'update' else smoke()
