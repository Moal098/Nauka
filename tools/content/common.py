import json

def parse_cards(prefix, topics, level_by_topic):
    """topics: list of (topic_code, text). Każda linia: pl | target | example | examplePl ('-' = brak)."""
    cards, seen = [], set()
    for topic, text in topics:
        n = 0
        for line in text.strip().splitlines():
            line = line.strip()
            if not line:
                continue
            parts = [p.strip() for p in line.split(" | ")]
            if len(parts) == 2:
                parts += ["-", "-"]
            assert len(parts) == 4, f"Zły wiersz: {line}"
            pl, target, ex, expl = parts
            n += 1
            cid = f"{prefix}-{topic}-{n:02d}"
            assert cid not in seen
            seen.add(cid)
            c = {"id": cid, "pl": pl, "target": target}
            if ex != "-": c["example"] = ex
            if expl != "-": c["examplePl"] = expl
            c["level"] = level_by_topic.get(topic, "")
            cards.append(c)
    return cards

def parse_lecture(lid, title, text, target_lang):
    """P = polski (500 ms), Q = pytanie (3500 ms), T = język obcy (900 ms), R = powtórz za lektorem (3500 ms)."""
    segs = []
    for line in text.strip().splitlines():
        line = line.strip()
        if not line:
            continue
        kind, body = line[0], line[2:].strip()
        if kind == "P": segs.append({"lang": "pl", "text": body, "pause": 500})
        elif kind == "Q": segs.append({"lang": "pl", "text": body, "pause": 3500})
        elif kind == "T": segs.append({"lang": target_lang, "text": body, "pause": 900})
        elif kind == "R": segs.append({"lang": target_lang, "text": body, "pause": 3500})
        else: raise ValueError(line)
    return {"id": lid, "title": title, "segments": segs}

def write(code, name, locale, cards, lectures, outdir):
    data = {"name": name, "locale": locale, "cards": cards, "lectures": lectures}
    with open(f"{outdir}/{code}.json", "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
    print(f"{code}: {len(cards)} kart, {len(lectures)} wykładów")
