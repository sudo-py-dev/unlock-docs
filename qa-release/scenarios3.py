#!/usr/bin/env python3
"""Stop + resume (advanced rules on) checks on the installed build."""
import sys, time, os, json
sys.path.insert(0, os.path.dirname(__file__))
from drive import *

R = {}
def rec(k, v):
    R[k] = v; log("RESULT", k, "=>", v)

def toggle(label):
    # settings row: find label, tap the switch on the same row (right side)
    lab = wait_for(text=label, timeout=10)
    if not lab:
        raise RuntimeError("setting not found " + label)
    x1, y1, x2, y2 = bounds(lab[0])
    switches = [n for n in nodes() if n.get("class") == "android.widget.Switch" or n.get("checkable") == "true"]
    ly = (y1 + y2) // 2
    best = None
    for s in switches:
        sy = center(s)[1]
        if best is None or abs(sy - ly) < abs(center(best)[1] - ly):
            best = s
    if best is not None and abs(center(best)[1] - ly) < 80:
        state = best.get("checked")
        tap_node(best)
        return state
    adb("shell", "input", "tap", "900", str(ly)); time.sleep(0.8)
    return None

def progress_texts():
    return [t for t in texts() if t]

def main():
    launch(clear=True)
    # enable advanced rules (session resumption is on by default)
    tap(desc="Settings"); time.sleep(1.5)
    before = toggle("Advanced rules")
    shot("resume-settings")
    rec("advanced-rules-before", before)
    adb("shell", "input", "keyevent", "4"); time.sleep(1.5)
    if not find(text="Start"):
        tap(desc="Back"); time.sleep(1.5)

    pick_document("aes.zip")
    set_mode("Wordlist")
    choose_wordlist("wordlist-long.txt")
    tap(text="Start")
    time.sleep(25)
    shot("resume-running-before-kill")
    rec("running-texts", [t for t in texts() if t and ("/" in t or "%" in t or t in ("Stop",))])
    adb("shell", "am", "force-stop", "com.unlock.docs.unlockdocs")
    time.sleep(2)
    adb("root"); time.sleep(2)
    sess = adb("shell", "cat", "/data/data/com.unlock.docs.unlockdocs/files/../shared_prefs 2>/dev/null; ls -laR /data/data/com.unlock.docs.unlockdocs/ 2>&1")
    open(os.path.join(OUT, "resume-appdata-listing.txt"), "w").write(sess)
    launch()
    time.sleep(2)
    shot("resume-after-relaunch")
    pick_document("aes.zip")
    set_mode("Wordlist")
    choose_wordlist("wordlist-long.txt")
    shot("resume-before-start")
    tap(text="Start")
    time.sleep(2)
    shot("resume-dialog")
    dlg = find(text="Resume session?")
    rec("resume-dialog-shown", bool(dlg))
    rec("resume-dialog-texts", texts())
    if dlg:
        tap(text="Resume")
        time.sleep(6)
        shot("resume-after-resume")
        rec("after-resume-texts", texts())
        st = find(text="Stop")
        if st:
            tap_node(st[0]); time.sleep(2)
        shot("resume-after-stop")
        rec("after-stop-texts", texts())
    json.dump(R, open(os.path.join(OUT, "results-3.json"), "w"), indent=1)

if __name__ == "__main__":
    main()
