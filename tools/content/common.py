import json

def parse_cards(prefix, topics, level_by_topic):
    """topics: list of (topic_code, text).
    Każda linia: pl | target | example | examplePl | akceptowane;odpowiedzi ('-' = brak, ostatnie pola opcjonalne)."""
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
            if len(parts) == 4:
                parts.append("-")
            assert len(parts) == 5, f"Zły wiersz: {line}"
            pl, target, ex, expl, acc = parts
            n += 1
            cid = f"{prefix}-{topic}-{n:02d}"
            assert cid not in seen
            seen.add(cid)
            c = {"id": cid, "pl": pl, "target": target}
            if ex != "-": c["example"] = ex
            if expl != "-": c["examplePl"] = expl
            c["level"] = level_by_topic.get(topic, "")
            if acc != "-": c["accept"] = [a.strip() for a in acc.split(";") if a.strip()]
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


NUMBERS = ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "15", "20", "21", "30", "50", "100", "1000"]

def add_number_accepts(cards):
    """Rozpoznawanie mowy często zapisuje liczby cyframi – akceptujemy oba zapisy."""
    for c in cards:
        if "-lic-" in c["id"]:
            i = int(c["id"].rsplit("-", 1)[1]) - 1
            if i < len(NUMBERS):
                c.setdefault("accept", []).append(NUMBERS[i])
    return cards
