#!/usr/bin/env python3
"""
Bangla artho, 6-stor-er gobhir byakkha, ar boro golpo (900-1200 shobdo, ~6-8 minute audio)
toiri kore gita.json-e likhe.

Lagbe:  Python 3, internet, Anthropic API key (console.anthropic.com).
Chalano:
    set ANTHROPIC_API_KEY=sk-ant-...        (Windows)    ba   export ANTHROPIC_API_KEY=...  (Mac/Linux)
    python tools/generate_content.py --chapter 1
    python tools/generate_content.py --chapter 1 --from 1 --to 47 --min-words 800
    python tools/generate_content.py --all  (shob 18 odhyay ekshathe — batch kore chalano bhalo)

Note: gita.json-e v["number"] holo global index (1..701). Ei script nijeder bhitor
chapter-er bhitorer shloka number (1..47, 1..72, ...) calculate kore prompt-e pathay.
"""
import argparse, json, os, sys, time, urllib.request, urllib.error

PATH = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "gita.json")
MODEL = "claude-sonnet-4-6"

PROMPT = """তুমি একজন অভিজ্ঞ গীতা-শিক্ষক ও শান্ত, আন্তরিক, বাস্তবমুখী বাঙালি গল্পকথক।
তোমার লেখা পড়ে শোনানো হবে ধীর, গম্ভীর ও আন্তরিক কথ্য বাংলায়।

কঠোর নিয়ম:
- শ্লোকের আসল অর্থ থেকে সরবে না। যা শ্লোকে নেই, তা শ্লোকের কথা বলে চালাবে না।
- কোনো ঘটনা, নাম বা উদ্ধৃতি বানিয়ে বলবে না। মহাভারতের যে ঘটনা সুপরিচিত, শুধু সেটাই উল্লেখ করবে।
- সংস্কৃত শ্লোক নিজে থেকে আবার লিখবে না।
- ভাষা হবে সহজ, কথ্য, উষ্ণ ও হৃদয়স্পর্শী—যাতে শুনে খুব সহজে বোঝা যায়। কঠিন সাধু ভাষা এড়াও।

শ্লোক: অধ্যায় {ch}, শ্লোক {ch_n}
সংস্কৃত:
{sa}

ইংরেজি অনুবাদ:
{en}

শুধু একটি JSON অবজেক্ট ফেরত দাও, অন্য কিছু নয়, কোনো ``` চিহ্নও নয়। কী-গুলো:
"artho": ৩-৪ বাক্যে সহজ ও স্পষ্ট বাংলা অর্থ।
"context": প্রেক্ষাপট ও পটভূমি (৪-৬ বাক্য)।
"spiritual": আধ্যাত্মিক ব্যাখ্যা ও গভীর দর্শন (৬-৮ বাক্য)।
"personal": ব্যক্তিগত জীবনে প্রয়োগ (৪-৫ বাক্য)।
"family": পরিবার ও সমাজে প্রয়োগ (৪-৫ বাক্য)।
"professional": শিক্ষা, কর্মজীবন ও কর্মক্ষেত্রে প্রয়োগ (৪-৫ বাক্য)।
"story": গল্পের ঢঙে দীর্ঘ বিশ্লেষণমূলক বর্ণনা, ৯০০ থেকে ১২০০ শব্দ (যাতে ৬-৮ মিনিটের অডিও হয়)। ছোট প্যারাগ্রাফে লেখো। শুরুতে যুদ্ধক্ষেত্র বা দৃশ্যপটের প্রাণবন্ত বর্ণনা, তারপর শ্লোকের মূল শব্দ ও ভাব ধরে ধরে গভীর বিশ্লেষণ, তারপর আজকের সাধারণ জীবনের বাস্তব উদাহরণ, এবং শেষে মন ছুঁয়ে যাওয়া শান্ত অথচ গভীর জীবনশিক্ষা।
"""

def call(prompt, key):
    body = json.dumps({
        "model": MODEL,
        "max_tokens": 8192,
        "messages": [{"role": "user", "content": prompt}]
    }).encode()
    req = urllib.request.Request(
        "https://api.anthropic.com/v1/messages",
        data=body,
        headers={
            "x-api-key": key,
            "anthropic-version": "2023-06-01",
            "content-type": "application/json"
        }
    )
    with urllib.request.urlopen(req, timeout=300) as r:
        data = json.load(r)
    return "".join(b.get("text", "") for b in data["content"])

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--chapter", type=int, help="Ekta nirdishto odhyay (1-18)")
    ap.add_argument("--all", action="store_true", help="Shob 18 odhyay")
    ap.add_argument("--from", dest="a", type=int, default=1, help="Chapter-er bhitorer shloka number theke")
    ap.add_argument("--to", dest="b", type=int, default=999, help="Chapter-er bhitorer shloka number porjonto")
    ap.add_argument("--min-words", type=int, default=800, help="Er cheye kom shobder story abar boro kore likhbe")
    ap.add_argument("--force", action="store_true", help="Shob shloka noton kore likhbe")
    args = ap.parse_args()

    if not args.chapter and not args.all:
        sys.exit("--chapter <N> ba --all dao.")
    key = os.environ.get("ANTHROPIC_API_KEY")
    if not key:
        sys.exit("ANTHROPIC_API_KEY set kora nei.")

    d = json.load(open(PATH, encoding="utf-8"))
    # Build (verse, chapter_verse_number) pairs
    ch_seen = {}
    items = []
    for v in d["verses"]:
        ch = v["section"]
        ch_seen[ch] = ch_seen.get(ch, 0) + 1
        ch_n = ch_seen[ch]
        if args.chapter and ch != args.chapter:
            continue
        if not (args.a <= ch_n <= args.b):
            continue
        story_words = len((v.get("story") or "").split())
        if args.force or not v.get("story") or story_words < args.min_words:
            items.append((v, ch_n))

    print(f"{len(items)} ta shloka process hobe (target: 900-1200 word story)")
    for v, ch_n in items:
        for attempt in range(3):
            try:
                txt = call(PROMPT.format(ch=v["section"], ch_n=ch_n, sa=v["sanskrit"], en=v["english"]), key).strip()
                if txt.startswith("```"):
                    txt = txt.strip("`").removeprefix("json").strip()
                out = json.loads(txt)
                for k in ("artho", "context", "spiritual", "personal", "family", "professional", "story"):
                    v[k] = out[k].strip()
                break
            except (urllib.error.URLError, json.JSONDecodeError, KeyError) as e:
                print("  abar chesta...", e)
                time.sleep(5)
        else:
            print(f"  SKIP {v['section']}.{ch_n}")
            continue
        json.dump(d, open(PATH, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
        print(f"ok {v['section']}.{ch_n} (global {v['number']}): {len(v['story'].split())} shobdo")

if __name__ == "__main__":
    main()
