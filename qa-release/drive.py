#!/usr/bin/env python3
"""QA throwaway driver: drives the installed Unlock Docs build on an emulator through adb + uiautomator."""
import os, re, subprocess, sys, time
import xml.etree.ElementTree as ET

OUT = sys.argv[1] if len(sys.argv) > 1 else "release-e2e"
os.makedirs(OUT, exist_ok=True)
LOG = open(os.path.join(OUT, "driver-log.txt"), "a")

def log(*a):
    s = " ".join(str(x) for x in a)
    print(s, flush=True)
    LOG.write(s + "\n"); LOG.flush()

def adb(*args, timeout=120, binary=False):
    r = subprocess.run(["adb", *args], capture_output=True, timeout=timeout)
    return r.stdout if binary else r.stdout.decode("utf-8", "replace")

def dump():
    for _ in range(5):
        adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        xml = adb("shell", "cat", "/sdcard/ui.xml")
        try:
            return ET.fromstring(xml)
        except Exception:
            time.sleep(1)
    raise RuntimeError("uiautomator dump failed")

def bounds(n):
    m = list(map(int, re.findall(r"-?\d+", n.get("bounds"))))
    return m

def center(n):
    x1, y1, x2, y2 = bounds(n)
    return (x1 + x2) // 2, (y1 + y2) // 2

def nodes(root=None):
    root = root if root is not None else dump()
    return list(root.iter("node"))

def find(text=None, desc=None, contains=False, root=None, cls=None):
    res = []
    for n in nodes(root):
        t, d = n.get("text", ""), n.get("content-desc", "")
        ok = True
        if text is not None:
            ok = (text in t) if contains else (t == text)
        if desc is not None:
            ok = ok and ((desc in d) if contains else (d == desc))
        if cls is not None:
            ok = ok and n.get("class") == cls
        if ok:
            res.append(n)
    return res

def wait_for(text=None, desc=None, contains=False, timeout=20):
    end = time.time() + timeout
    while time.time() < end:
        f = find(text=text, desc=desc, contains=contains)
        if f:
            return f
        time.sleep(1)
    return []

def tap_node(n):
    x, y = center(n)
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(0.8)

def tap(text=None, desc=None, contains=False, index=0, timeout=15):
    f = wait_for(text=text, desc=desc, contains=contains, timeout=timeout)
    if not f:
        shot("missing-" + str(text or desc).replace(" ", "_").replace("/", "_"))
        raise RuntimeError(f"not found: text={text} desc={desc}")
    tap_node(f[index])
    return f[index]

def shot(name):
    data = adb("exec-out", "screencap", "-p", binary=True)
    with open(os.path.join(OUT, name + ".png"), "wb") as f:
        f.write(data)

def texts():
    return [n.get("text") for n in nodes() if n.get("text")]

def launch(clear=False):
    if clear:
        adb("shell", "pm", "clear", "com.unlock.docs.unlockdocs")
    adb("shell", "am", "start", "-W", "-n", "com.unlock.docs.unlockdocs/.MainActivity")
    time.sleep(2)

def pick_document(name):
    """Open SAF picker from the target file field and choose a file in Download."""
    tap(desc="Select file")
    time.sleep(2.5)
    # DocumentsUI: open roots drawer if Download not visible
    if not find(text="Download", contains=True) and not find(text="Downloads", contains=True):
        roots = find(desc="Show roots")
        if roots:
            tap_node(roots[0]); time.sleep(1.5)
    cand = find(text="Download") or find(text="Downloads")
    if cand:
        tap_node(cand[0]); time.sleep(2)
    # find file; scroll if needed
    for _ in range(6):
        f = find(text=name)
        if f:
            tap_node(f[0]); time.sleep(3)
            # Make sure the picker closed and the app is back in front.
            for _ in range(4):
                if find(text="Start") or find(text="Stop"):
                    return True
                time.sleep(1.5)
            shot("picker-stuck-" + name)
            return False
        adb("shell", "input", "swipe", "540", "1700", "540", "700", "300"); time.sleep(1)
    shot("picker-missing-" + name)
    adb("shell", "input", "keyevent", "4")
    return False

def set_mode(mode):
    tap(text=mode)

def choose_wordlist(name="wordlist.txt"):
    tap(desc="Local file")
    time.sleep(2.5)
    if not find(text="Download") and not find(text="Downloads"):
        roots = find(desc="Show roots")
        if roots:
            tap_node(roots[0]); time.sleep(1.5)
    cand = find(text="Download") or find(text="Downloads")
    if cand:
        tap_node(cand[0]); time.sleep(2)
    for _ in range(6):
        f = find(text=name)
        if f:
            tap_node(f[0]); time.sleep(2)
            return True
        adb("shell", "input", "swipe", "540", "1700", "540", "700", "300"); time.sleep(1)
    shot("wl-missing-" + name)
    adb("shell", "input", "keyevent", "4")
    return False

def set_field(label, value):
    # find the EditText whose label/text matches; Compose text fields expose label as text or hint
    root = dump()
    edits = [n for n in nodes(root) if n.get("class") == "android.widget.EditText"]
    target = None
    for e in edits:
        if label in (e.get("text") or "") or label in (e.get("content-desc") or ""):
            target = e
    if target is None:
        # fall back: label node then nearest EditText below
        lab = find(text=label, root=root)
        if lab:
            lx, ly = center(lab[0])
            best = None
            for e in edits:
                ex, ey = center(e)
                if ey >= ly - 20 and (best is None or abs(ey - ly) < abs(center(best)[1] - ly)):
                    best = e
            target = best
    if target is None:
        raise RuntimeError("field not found " + label)
    tap_node(target)
    # select all + delete
    adb("shell", "input", "keycombination", "113", "29")
    adb("shell", "input", "keyevent", "67")
    adb("shell", "input", "text", value)
    time.sleep(0.5)
    adb("shell", "input", "keyevent", "111")  # escape closes keyboard
    time.sleep(0.5)

def wait_result(timeout=180):
    end = time.time() + timeout
    while time.time() < end:
        ts = texts()
        for t in ts:
            if t and ("Password found" in t or "Password not found" in t or "Unsupported" in t):
                return t
        time.sleep(1.5)
    return None

def dismiss_result():
    for label in ("Ok", "OK"):
        f = find(text=label)
        if f:
            tap_node(f[0]); time.sleep(1); return
    adb("shell", "input", "keyevent", "4"); time.sleep(1)
