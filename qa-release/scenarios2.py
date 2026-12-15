#!/usr/bin/env python3
import sys, time, os, json
sys.path.insert(0, os.path.dirname(__file__))
from drive import *

R = {}
def rec(k, v):
    R[k] = v; log("RESULT", k, "=>", v)

def home_state():
    launch()
    time.sleep(1)

def wl_unlock(target, wl, tag):
    home_state()
    ok = pick_document(target)
    log("picked", target, ok)
    if not ok:
        rec(tag, "PICK FAILED"); return None
    set_mode("Wordlist")
    choose_wordlist(wl)
    shot(tag + "-before")
    tap(text="Start")
    res = wait_result(timeout=200)
    shot(tag + "-result")
    rec(tag, res)
    dismiss_result()
    return res

def pattern_unlock(target, tag, timeout=600):
    home_state()
    ok = pick_document(target)
    if not ok:
        rec(tag, "PICK FAILED"); return None
    set_mode("Pattern")
    set_field("Pattern", "0123456789")
    set_field("Min length", "4")
    set_field("Max length", "4")
    shot(tag + "-before")
    tap(text="Start")
    res = wait_result(timeout=timeout)
    shot(tag + "-result")
    rec(tag, res)
    dismiss_result()
    return res

def open_settings_toggle(label_text):
    tap(desc="Settings")
    time.sleep(1.5)

def main():
    launch(clear=True)
    # wordlist mode
    wl_unlock("zipcrypto.zip", "wordlist.txt", "wl-zipcrypto.zip")
    wl_unlock("aes.zip", "wordlist.txt", "wl-aes.zip")
    wl_unlock("enc.docx", "wordlist-wrong.txt", "wl-wrong-enc.docx")
    # pattern mode
    pattern_unlock("zipcrypto.zip".replace("zipcrypto.zip","digits-zipcrypto.zip"), "pattern-digits-zipcrypto.zip", timeout=300)
    pattern_unlock("digits-enc.xlsx", "pattern-digits-enc.xlsx", timeout=720)
    pattern_unlock("digits-enc.docx", "pattern-digits-enc.docx", timeout=720)

    # Stop: long run in wordlist mode with big candidate list
    try:
        home_state()
        pick_document("aes.zip")
        set_mode("Wordlist")
        choose_wordlist("wordlist-long.txt")
        tap(text="Start")
        time.sleep(4)
        shot("stop-running")
        st = find(text="Stop")
        rec("stop-button-visible", bool(st))
        if st:
            tap_node(st[0]); time.sleep(2)
        shot("stop-after")
        ts = texts()
        rec("stop-after-texts", [t for t in ts if t in ("Start", "Stop")] )
        rec("stop-progress-visible", any(t and t.startswith("Progress") for t in ts))
    except Exception as e:
        rec("stop", "ERROR " + str(e))
    json.dump(R, open(os.path.join(OUT, "results-2.json"), "w"), indent=1)

if __name__ == "__main__":
    main()
