#!/usr/bin/env python3
import sys, time, os, json
sys.path.insert(0, os.path.dirname(__file__))
from drive import *

RESULTS = {}
def rec(k, v):
    RESULTS[k] = v
    log("RESULT", k, "=>", v)

def unlock_wordlist(target, wl="wordlist.txt", tag=""):
    launch()
    ok = pick_document(target)
    log("picked", target, ok, texts())
    set_mode("Wordlist")
    choose_wordlist(wl)
    shot(f"{tag}-before-start")
    tap(text="Start")
    res = wait_result()
    shot(f"{tag}-result")
    log("result", target, res)
    return res

def dismiss_any():
    dismiss_result()

def main():
    launch(clear=True)
    shot("release-main-launch")
    # 1. wordlist unlocks
    for target in ["aes.zip", "zipcrypto.zip", "enc.xlsx", "enc.docx"]:
        try:
            res = unlock_wordlist(target, tag="wl-" + target)
            rec("wordlist-" + target, res)
        except Exception as e:
            rec("wordlist-" + target, "ERROR " + str(e)); launch()
        dismiss_any()
    # wrong wordlist should not find
    try:
        res = unlock_wordlist("aes.zip", wl="wordlist-wrong.txt", tag="wl-wrong-aes")
        rec("wordlist-wrong-aes.zip", res)
    except Exception as e:
        rec("wordlist-wrong-aes.zip", "ERROR " + str(e)); launch()
    dismiss_any()

    # 2. pattern mode: password pw42 -> pattern digits? password is pw42 letters+digits. Use pattern of known charset.
    # Use a numeric-only password file for pattern mode instead.
    for target, pw in [("digits-aes.zip", "4242"), ("digits-enc.xlsx", "4242")]:
        try:
            launch()
            pick_document(target)
            set_mode("Pattern")
            set_field("Pattern", "0123456789")
            set_field("Min length", "4")
            set_field("Max length", "4")
            shot(f"pattern-{target}-before-start")
            tap(text="Start")
            res = wait_result(timeout=240)
            shot(f"pattern-{target}-result")
            rec("pattern-" + target, res)
            # copy
            if res and "Password found" in res and target == "digits-aes.zip":
                c = find(text="Copy")
                if c:
                    tap_node(c[0]); time.sleep(1)
                    rec("copy-button", "tapped")
                else:
                    rec("copy-button", "not found")
            dismiss_any()
        except Exception as e:
            rec("pattern-" + target, "ERROR " + str(e)); launch()
    json.dump(RESULTS, open(os.path.join(OUT, "results-unlock.json"), "w"), indent=1)

if __name__ == "__main__":
    main()
