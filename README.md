# LinguaDrive – nauka języków w samochodzie

Aplikacja audio na Androida, widoczna w Android Auto jako odtwarzacz (tak jak Spotify).
Uczy słówek metodą „pytanie → pauza na odpowiedź → poprawna wersja → przykład”
i odtwarza krótkie wykłady z gramatyki z pytaniami kontrolnymi.

**Przyciski na kierownicy = oceny:**

| Przycisk | Na karcie ze słówkiem | Na wykładzie |
|---|---|---|
| ⏭ Dalej | Umiem (słówko wróci za kilka dni) | następny wykład |
| ⏮ Wstecz | Nie umiem (wróci za 4 karty i jutro) | od początku |
| brak reakcji | „trudne” (wróci szybciej niż znane) | – |

Powtórki układa uproszczony algorytm SM-2 (jak w Anki). Postęp jest zapisywany osobno dla każdego języka.
Na ekranie auta nie wyświetla się słówko: „Słówko 3 z 22”. Kierowca ma słuchać, nie czytać.

## 1. Uruchomienie

1. Zainstaluj **Android Studio** (dowolna aktualna wersja) → *Open* → wskaż folder `LinguaDrive`.
   Poczekaj na synchronizację Gradle. Jeśli Studio zaproponuje aktualizację wtyczki Android Gradle Plugin, możesz ją przyjąć.
2. Na telefonie włącz *Opcje programisty* i *Debugowanie USB*. Podłącz telefon kablem i kliknij ▶ *Run*.
3. **Głosy:** w aplikacji kliknij *Ustawienia syntezy mowy*. Jako silnik wybierz „Usługi mowy od Google” i pobierz głosy:
   polski, angielski, włoski i hiszpański. Jakość „wysoka” brzmi znacznie lepiej.
4. Kliknij *Sprawdź dostępność głosów*. Wszystkie języki powinny mieć status OK.
5. Na Wi-Fi kliknij *Przygotuj audio offline*. Od tej chwili aplikacja działa w aucie bez internetu i startuje natychmiast.

## 2. Android Auto

Aplikacja zainstalowana spoza Sklepu Play pojawi się w Android Auto dopiero po włączeniu nieznanych źródeł:

1. Otwórz ustawienia Android Auto na telefonie (Ustawienia → Połączone urządzenia → Android Auto; ścieżka zależy od producenta).
2. Przewiń na sam dół i stuknij 10 razy w *Wersja*. Potwierdź włączenie trybu programisty.
3. Menu ⋮ → *Ustawienia programisty* → zaznacz **Nieznane źródła**.
4. Podłącz telefon do auta. Ikona LinguaDrive pojawi się wśród aplikacji multimedialnych.
   Kursy widoczne są jako zakładki: Angielski / Włoski / Hiszpański.

Wygodne skróty:
- Po wejściu do auta wystarczy wcisnąć ▶. Ruszy powtórka ostatnio używanego kursu.
- Komunikat nawigacji **pauzuje** lekcję, zamiast ją ściszać, a potem lekcja wraca.
- Komenda głosowa w stylu „puść włoski w LinguaDrive” powinna uruchomić powtórkę włoskiego. Zależy to od tego, jak Gemini przekaże polecenie.

**Test bez auta:** przyciski *✓ Umiem / ✗ Nie umiem* w aplikacji albo słuchawki Bluetooth z przyciskami.
Opcjonalnie emulator ekranu auta *Desktop Head Unit* (Android Studio → SDK Manager → SDK Tools → Android Auto Desktop Head Unit Emulator).

## 3. Treści – zakres, format i dodawanie

| Kurs | Słówka | Wykłady z gramatyki |
|---|---|---|
| Włoski | 272, od zera (A1): powitania, pytania, liczby, czasowniki, rodzina, czas, jedzenie, dom, miasto, transport, przymiotniki, zakupy, praca | 12: wymowa → rodzajniki → liczba mnoga → odmiana → przeczenia i pytania → przymiotniki → nieregularne → mi piace → passato prossimo |
| Hiszpański | 271, od zera (A1), te same tematy | 12: wymowa → rodzajniki → ser/estar → tener/hay → odmiana → przeczenia i pytania → przymiotniki → nieregularne → me gusta → ir a → pretérito perfecto |
| Angielski | 188, B2–C1: phrasal verbs, spotkania i zarządzanie, przetargi i umowy, flota i operacje, czasowniki i przymiotniki zaawansowane, łączniki, idiomy (tematy przeplatane) | 12, od podstaw: to be → Present Simple/Continuous → Past Simple → Present Perfect → przyszłość → przedimki → modalne → warunkowe → strona bierna → mowa zależna → phrasal verbs |

Nowe słówka wchodzą w kolejności z pliku, po 10 na sesję. Włoski i hiszpański idą tematycznie, od najprostszych.

**Edycja treści:** pliki JSON w `app/src/main/assets/courses/` są generowane skryptami z `tools/content/`.
Dopisz wiersze w `it.py`, `es.py` lub `en.py` i uruchom `python3 it.py` (albo `es.py`, `en.py`).

Format słówka – jedna linia: `polski | obcy | przykład | tłumaczenie przykładu` (przykład można pominąć).

Format wykładu – każda linia zaczyna się od litery:
- `P` – tekst po polsku,
- `T` – tekst w języku obcym,
- `Q` – pytanie kontrolne (3,5 s pauzy na odpowiedź),
- `R` – „powtórz za lektorem” (3,5 s pauzy).

Zasady:
- ID kart powstają z tematu i numeru (np. `it-jed-05`). Nowe słówka dopisuj **na końcu tematu**, żeby nie przesunąć numeracji, bo po ID zapisywany jest postęp.
- Po zmianie treści zbuduj aplikację ponownie i kliknij *Przygotuj audio offline*.
- Pierwsze przygotowanie audio dla całości (ok. 2500 fragmentów) trwa kilkanaście minut. Nie wychodź wtedy z ekranu aplikacji. Jeśli przerwiesz, kliknij ponownie: gotowe fragmenty są pomijane.

**Prompt do wygenerowania kolejnych słówek (np. w Claude):**

> Wygeneruj 50 kolejnych słówek do nauki języka włoskiego, poziom A2, temat: [np. pogoda / zdrowie / samochód].
> Format: jedna linia na słówko: `polski | włoski | krótkie naturalne zdanie po włosku | tłumaczenie zdania`.
> Rzeczowniki podawaj z rodzajnikiem. Nie powtarzaj słów z listy: [wklej istniejące].


## Tryb głosowy – aplikacja sama ocenia odpowiedzi

Włączasz go przełącznikiem **🎤 Odpowiedzi głosowe** w aplikacji na telefonie. Za pierwszym razem trzeba zgodzić się na mikrofon.

Jak to działa przy każdej karcie:
1. Słyszysz polskie słowo, a potem krótki sygnał.
2. Mówisz odpowiedź na głos. Masz na to do ok. 6 sekund.
3. Aplikacja ocenia odpowiedź i daje sygnał:
   - wysoki dźwięk – dobrze (zapisane jako „umiem”),
   - podwójny dźwięk – prawie, np. bez rodzajnika albo z innym rodzajnikiem (zapisane jako „trudne”),
   - niski dźwięk albo cisza – źle (słówko wróci za kilka kart).
4. Od razu słyszysz poprawną wersję i przykład.

Uwagi:
- Przyciski ⏭/⏮ nadal działają i mają pierwszeństwo.
- Ocena jest wyrozumiała: ignoruje akcenty i interpunkcję, toleruje drobne przekłamania rozpoznawania. Krótkie słowa ocenia surowiej, żeby np. *cosa* nie zaliczało się jako *casa*.
- **Przed jazdą włącz tryb głosowy na telefonie.** Android pozwala uruchomić mikrofon w tle tylko z otwartej aplikacji. Później działa już przy wygaszonym ekranie i w Android Auto, a w powiadomieniach widać „Odpowiedzi głosowe włączone”.
- Mikrofon słucha wyłącznie w kilkusekundowym oknie na odpowiedź.
- Rozpoznawaniem zajmuje się usługa mowy Google. Bez internetu działa, jeśli w ustawieniach Google pobrane są języki offline: angielski, włoski, hiszpański.
- Ostatni wynik rozpoznawania (co aplikacja usłyszała) widać w karcie *Odtwarzacz* na telefonie. Przydaje się do sprawdzenia, czy mikrofon dobrze słyszy w aucie.
- W Android Auto aplikacja korzysta z mikrofonu telefonu, nie auta. Telefon w uchwycie blisko kierowcy sprawdza się najlepiej.

## Postępy

Ekran główny pokazuje serię dni nauki z rzędu, dzisiejszą liczbę powtórek, trafność z 7 dni, wykres 14 dni oraz pasek postępu przy każdym kursie. Na pasku zielony kolor oznacza opanowane, niebieski – w nauce.

Alternatywne poprawne odpowiedzi możesz dopisać w skryptach treści jako piąte pole wiersza, rozdzielając je średnikiem:
`kluczowy wskaźnik | a key performance indicator | przykład | tłumaczenie | KPI`

## 4. Strojenie

Wszystkie parametry są w `Config.kt`: liczba nowych słówek na sesję (10), długość sesji (40),
czas na odpowiedź (4 s), tempo mowy lektora obcego (0,9), podpowiedź o przyciskach na starcie.

## 5. Architektura w skrócie

- `service/LinguaService` – `MediaLibraryService` (Media3): drzewo menu dla Android Auto, budowanie kolejki, wznawianie.
- `playback/LessonPlayer` – nakładka na ExoPlayer: zamienia ⏭/⏮ na oceny i dokłada trudne karty z powrotem do kolejki.
- `audio/LessonMediaSourceFactory` – skleja nagrania i ciszę w jedną ścieżkę na kartę.
- `tts/TtsRenderer` – systemowa synteza mowy do plików WAV z cache (offline, bez kosztów).
- `srs/SrsStore` – algorytm powtórek i zapis postępu (`srs_<język>.json`).
- `model/Course` – wczytywanie kursów z JSON.

## 6. Możliwe kolejne kroki

- Import talii z pliku/linku bez przebudowy aplikacji.
- Kierunek odwrotny (obcy → polski) dla części kart.
- Lepsze głosy: pliki audio generowane wcześniej w chmurze (Azure / ElevenLabs) zamiast syntezy na telefonie.
- Etap 2: tryb „egzaminator” – rozpoznawanie mowy + ocena odpowiedzi przez model językowy.
