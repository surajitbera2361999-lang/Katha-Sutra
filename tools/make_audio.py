#!/usr/bin/env python3
"""
gita.json-er sompurno byakkha o boro golpo theke ElevenLabs-er nijer kontho
(jemon: Subhajit - Grounded Bengali Storyteller, s50_sim75) diye lambaa mp3 banay.

Lagbe:  Python 3, internet, ElevenLabs API key, ar tomar Voice ID
        (ElevenLabs > Voices > Subhajit - Grounded Bengali Storyteller > Voice ID copy koro).
Chalano:
    set ELEVENLABS_API_KEY=...
    python tools/make_audio.py --chapter 1 --voice-id YOUR_VOICE_ID --set-both

Ei script-e:
- Voice settings matching Subhajit sample: stability=0.50, similarity_boost=0.75, style=0.25
- Full extended audio script (~6-9 min per shloka):
  Shloka Porichoy -> Artho -> Prekhapot -> Boro Golpo -> Adhyatmik -> Byaktigoto, Paribarik o Kormojibon
- --set-both dile audioMale o audioFemale duitai ekoi voice-e set hobe (shob voice ekrokom).
- --overwrite dile ager chhoto mp3 abar boro kore banabe.
"""
import argparse, json, os, sys, urllib.request, urllib.error

ROOT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets")
PATH = os.path.join(ROOT, "gita.json")
OUT = os.path.join(ROOT, "audio")

def build_narration(v, ch_n):
    parts = [f"অধ্যায় {v['section']}, শ্লোক {ch_n}।"]
    if v.get("artho"):
        parts.append(f"সহজ অর্থ। ... {v['artho']}")
    if v.get("context"):
        parts.append(f"প্রেক্ষাপট। ... {v['context']}")
    if v.get("story"):
        parts.append(f"এবার আসুন, গল্প ও গভীর বিশ্লেষণে। ... {v['story']}")
    if v.get("spiritual"):
        parts.append(f"আধ্যাত্মিক শিক্ষা। ... {v['spiritual']}")
    life_parts = []
    if v.get("personal"):
        life_parts.append(f"ব্যক্তিগত জীবনে: {v['personal']}")
    if v.get("family"):
        life_parts.append(f"পরিবার ও সমাজে: {v['family']}")
    if v.get("professional"):
        life_parts.append(f"কর্মক্ষেত্রে: {v['professional']}")
    if life_parts:
        parts.append("আজকের জীবনে প্রয়োগ। ... " + "\n\n".join(life_parts))
    return "\n\n".join(parts)

def tts(text, voice, key, fmt, model_id, stability, similarity_boost, style):
    body = json.dumps({
        "text": text,
        "model_id": model_id,
        "voice_settings": {
            "stability": stability,
            "similarity_boost": similarity_boost,
            "style": style,
            "use_speaker_boost": True
        }
    }).encode()
    req = urllib.request.Request(
        f"https://api.elevenlabs.io/v1/text-to-speech/{voice}?output_format={fmt}",
        data=body,
        headers={
            "xi-api-key": key,
            "content-type": "application/json",
            "accept": "audio/mpeg"
        }
    )
    with urllib.request.urlopen(req, timeout=300) as r:
        return r.read()

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--chapter", type=int, required=True)
    ap.add_argument("--voice-id", required=True)
    ap.add_argument("--who", choices=["male", "female"], default="male")
    ap.add_argument("--set-both", action="store_true", help="audioMale ar audioFemale duitai ekoi voice file-e set korbe")
    ap.add_argument("--from", dest="a", type=int, default=1)
    ap.add_argument("--to", dest="b", type=int, default=999)
    ap.add_argument("--base-url", default="")
    ap.add_argument("--format", default="mp3_44100_64")
    ap.add_argument("--model", default="eleven_multilingual_v2")
    ap.add_argument("--stability", type=float, default=0.50)
    ap.add_argument("--similarity", type=float, default=0.75)
    ap.add_argument("--style", type=float, default=0.25)
    ap.add_argument("--overwrite", action="store_true")
    args = ap.parse_args()

    key = os.environ.get("ELEVENLABS_API_KEY") or sys.exit("ELEVENLABS_API_KEY set kora nei.")
    os.makedirs(OUT, exist_ok=True)
    d = json.load(open(PATH, encoding="utf-8"))
    field = "audioMale" if args.who == "male" else "audioFemale"
    tag = "m" if args.who == "male" else "f"

    ch_seen = {}
    for v in d["verses"]:
        ch = v["section"]
        ch_seen[ch] = ch_seen.get(ch, 0) + 1
        ch_n = ch_seen[ch]
        if ch != args.chapter or not (args.a <= ch_n <= args.b) or not v.get("story"):
            continue
        name = f"g{ch}_{ch_n}_{tag}.mp3"
        path = os.path.join(OUT, name)
        if args.overwrite or not os.path.exists(path):
            text = build_narration(v, ch_n)
            try:
                audio_bytes = tts(
                    text, args.voice_id, key, args.format,
                    args.model, args.stability, args.similarity, args.style
                )
                open(path, "wb").write(audio_bytes)
            except urllib.error.HTTPError as e:
                print("ERROR", name, e.code, e.read()[:200])
                continue
        url_val = (args.base_url.rstrip("/") + "/" + name) if args.base_url else name
        v[field] = url_val
        if args.set_both:
            v["audioMale"] = url_val
            v["audioFemale"] = url_val
        json.dump(d, open(PATH, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
        print(f"ok {name} ({len(build_narration(v, ch_n).split())} words)")

if __name__ == "__main__":
    main()
