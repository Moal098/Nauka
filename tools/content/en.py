import sys; import os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *

T = [
("pv", """
odwołać, np. spotkanie | to call off | They called off the meeting at the last minute. | Odwołali spotkanie w ostatniej chwili.
odkładać na później | to put off | Don't put off the inspection any longer. | Nie odkładaj już dłużej przeglądu.
zająć się czymś | to deal with | Who is going to deal with this complaint? | Kto zajmie się tą skargą?
przejąć obowiązki | to take over | Mark will take over the night shift. | Marek przejmie nocną zmianę.
wymyślić rozwiązanie | to come up with | We need to come up with a better route. | Musimy wymyślić lepszą trasę.
przyjrzeć się sprawie | to look into | I'll look into the problem tomorrow. | Przyjrzę się temu problemowi jutro.
poruszyć temat | to bring up | She brought up the budget at the meeting. | Poruszyła temat budżetu na spotkaniu.
wycofać się z umowy | to back out of | The supplier backed out of the deal. | Dostawca wycofał się z umowy.
sprowadzać się do | to boil down to | It all boils down to money. | Wszystko sprowadza się do pieniędzy.
przeprowadzić, zrealizować | to carry out | We carried out a full inspection. | Przeprowadziliśmy pełną kontrolę.
dotrzymać obietnicy, doprowadzić do końca | to follow through on | He never follows through on his promises. | On nigdy nie dotrzymuje obietnic.
wrócić do sprawy, dopilnować | to follow up on | I'll follow up on that tomorrow. | Wrócę do tego jutro.
stopniowo wycofywać | to phase out | We're phasing out the old trucks. | Stopniowo wycofujemy stare śmieciarki.
stopniowo wprowadzać | to phase in | The new rules will be phased in next year. | Nowe zasady będą wprowadzane stopniowo od przyszłego roku.
rozprawić się z czymś | to crack down on | The city is cracking down on illegal dumping. | Miasto rozprawia się z nielegalnym wyrzucaniem odpadów.
rozbić na składniki, rozpisać | to break down | Can you break down the costs? | Możesz rozpisać koszty?
sporządzić dokument | to draw up | Let's draw up a new contract. | Sporządźmy nową umowę.
zrezygnować z czegoś, znieść | to do away with | We should do away with paper forms. | Powinniśmy zrezygnować z papierowych formularzy.
ustąpić, ulec | to give in | Eventually, the client gave in. | W końcu klient ustąpił.
nadrobić, zrekompensować | to make up for | We need to make up for lost time. | Musimy nadrobić stracony czas.
znosić, tolerować | to put up with | I can't put up with these delays any longer. | Nie mogę dłużej znosić tych opóźnień.
zastępować kogoś | to stand in for | Anna will stand in for me next week. | Anna zastąpi mnie w przyszłym tygodniu.
wypracować rozwiązanie | to work out | We'll work out a solution. | Wypracujemy rozwiązanie.
odrzucić ofertę | to turn down | They turned down our offer. | Odrzucili naszą ofertę.
ograniczyć coś | to cut back on | We have to cut back on overtime. | Musimy ograniczyć nadgodziny.
wstępnie zarezerwować termin | to pencil in | I'll pencil you in for Thursday. | Wstępnie zapiszę pana na czwartek.
kończy się zapas czegoś | to run out of | We're running out of spare parts. | Kończą nam się części zamienne.
"""),
("biz", """
porządek obrad | an agenda | Let's stick to the agenda. | Trzymajmy się porządku obrad.
protokół ze spotkania | the minutes | Who's taking the minutes? | Kto prowadzi protokół?
zadania do wykonania po spotkaniu | action items | Let's go over the action items. | Przejdźmy przez zadania do wykonania.
interesariusz | a stakeholder | We need to keep all stakeholders informed. | Musimy informować wszystkich interesariuszy.
traktować priorytetowo | to prioritise | We have to prioritise safety. | Musimy traktować bezpieczeństwo priorytetowo.
delegować | to delegate | A good manager knows how to delegate. | Dobry kierownik umie delegować zadania.
odpowiedzialny, rozliczany z czegoś | accountable | Who is accountable for this? | Kto za to odpowiada?
kamień milowy, etap | a milestone | We've reached an important milestone. | Osiągnęliśmy ważny etap.
wąskie gardło | a bottleneck | The weighbridge is our main bottleneck. | Waga samochodowa to nasze główne wąskie gardło.
obciążenie pracą | a workload | My workload has doubled. | Moje obciążenie pracą się podwoiło.
zwiększyć skalę | to scale up | We plan to scale up the service. | Planujemy rozszerzyć usługę.
wdrożyć | to implement | We implemented a new system last year. | W zeszłym roku wdrożyliśmy nowy system.
usprawnić | to streamline | We need to streamline the process. | Musimy usprawnić ten proces.
kluczowy wskaźnik efektywności | a key performance indicator | Fuel consumption is one of our key performance indicators. | Zużycie paliwa to jeden z naszych kluczowych wskaźników. | KPI
przekroczony budżet | over budget | The project is over budget. | Projekt przekroczył budżet.
zgodnie z planem, na dobrej drodze | on track | We're on track to finish by May. | Jesteśmy na dobrej drodze, by skończyć do maja.
informacja zwrotna | feedback | Thanks for your feedback. | Dziękuję za informację zwrotną.
osiągnąć konsensus | to reach a consensus | We finally reached a consensus. | W końcu osiągnęliśmy konsensus.
odłożyć temat na później | to park something | Let's park that for now. | Odłóżmy to na razie.
podsumowując | to sum up | To sum up, costs went down by ten percent. | Podsumowując, koszty spadły o dziesięć procent.
zgodnie z ustaleniami | as agreed | As agreed, I'm sending you the report. | Zgodnie z ustaleniami przesyłam raport.
w nawiązaniu do | further to | Further to our call, here are the figures. | W nawiązaniu do naszej rozmowy przesyłam liczby.
w załączeniu przesyłam | please find attached | Please find attached the invoice. | W załączeniu przesyłam fakturę.
delikatne przypomnienie | a gentle reminder | Just a gentle reminder about tomorrow's deadline. | Delikatnie przypominam o jutrzejszym terminie.
przełożyć na inny termin | to reschedule | Can we reschedule the meeting? | Czy możemy przełożyć spotkanie?
przewidywać, spodziewać się | to anticipate | We anticipate some delays in December. | Spodziewamy się opóźnień w grudniu.
wykonalny | feasible | Is this plan feasible? | Czy ten plan jest wykonalny?
kompromis, coś za coś | a trade-off | There's always a trade-off between cost and quality. | Zawsze jest coś za coś między kosztem a jakością.
proaktywny | proactive | We need a more proactive approach. | Potrzebujemy bardziej proaktywnego podejścia.
krótki termin, mało czasu | at short notice | Sorry to ask at such short notice. | Przepraszam, że proszę tak w ostatniej chwili.
"""),
("neg", """
przetarg | a tender | We won the tender. | Wygraliśmy przetarg.
złożyć ofertę w przetargu | to submit a bid | We submitted our bid on Monday. | Złożyliśmy ofertę w poniedziałek.
zamówienia publiczne | public procurement | Public procurement rules are very strict. | Zasady zamówień publicznych są bardzo rygorystyczne.
dostawca | a supplier | We're looking for a new supplier. | Szukamy nowego dostawcy.
wycena, oferta cenowa | a quote | Could you send us a quote? | Czy mogą nam państwo przesłać wycenę?
warunki płatności | payment terms | Our payment terms are thirty days. | Nasze warunki płatności to trzydzieści dni.
kara umowna | a contractual penalty | The contract includes a penalty for delays. | Umowa przewiduje karę za opóźnienia.
aneks do umowy | an amendment to the contract | We need to sign an amendment to the contract. | Musimy podpisać aneks do umowy.
wiążący prawnie | legally binding | This agreement is legally binding. | To porozumienie jest prawnie wiążące.
zgodność z przepisami | compliance | Compliance with environmental law is essential. | Zgodność z prawem ochrony środowiska jest kluczowa.
przewaga negocjacyjna | leverage | We don't have much leverage. | Nie mamy dużej przewagi negocjacyjnej.
ustępstwo | a concession | We're not ready to make any more concessions. | Nie jesteśmy gotowi na kolejne ustępstwa.
nie podlegający negocjacjom | non-negotiable | Safety is non-negotiable. | Bezpieczeństwo nie podlega negocjacjom.
przedłużyć umowę | to renew a contract | We decided to renew the contract. | Zdecydowaliśmy się przedłużyć umowę.
rozwiązać umowę | to terminate a contract | They terminated the contract early. | Rozwiązali umowę przed terminem.
roszczenie | a claim | We filed an insurance claim. | Złożyliśmy roszczenie ubezpieczeniowe.
odszkodowanie | compensation | They paid compensation for the damage. | Zapłacili odszkodowanie za szkodę.
faktura korygująca | a credit note | Please issue a credit note. | Proszę wystawić fakturę korygującą.
należyta staranność | due diligence | We did our due diligence before signing. | Przed podpisaniem dochowaliśmy należytej staranności. | due diligence
wymóg | a requirement | The offer meets all the requirements. | Oferta spełnia wszystkie wymogi.
"""),
("ops", """
flota | a fleet | Our fleet consists of sixty vehicles. | Nasza flota liczy sześćdziesiąt pojazdów.
przegląd techniczny | a vehicle inspection | The truck failed its inspection. | Ciężarówka nie przeszła przeglądu.
konserwacja zapobiegawcza | preventive maintenance | Preventive maintenance saves money. | Konserwacja zapobiegawcza oszczędza pieniądze.
przestój | downtime | Unplanned downtime costs us a lot. | Nieplanowane przestoje sporo nas kosztują.
zużycie paliwa | fuel consumption | Fuel consumption went up in winter. | Zimą zużycie paliwa wzrosło.
przebieg | mileage | This van has very high mileage. | Ten bus ma bardzo duży przebieg.
części zamienne | spare parts | We're still waiting for spare parts. | Wciąż czekamy na części zamienne.
awaria | a breakdown | We had three breakdowns this week. | W tym tygodniu mieliśmy trzy awarie.
trasa | a route | The new route saves twenty minutes. | Nowa trasa oszczędza dwadzieścia minut.
harmonogram odbioru | a collection schedule | The collection schedule changes in January. | Harmonogram odbioru zmienia się w styczniu.
odpady zmieszane | residual waste | Residual waste is collected every week. | Odpady zmieszane odbierane są co tydzień.
surowce wtórne | recyclables | Recyclables are collected separately. | Surowce wtórne zbiera się osobno.
składowisko | a landfill | Less waste goes to landfill now. | Teraz mniej odpadów trafia na składowisko.
spalarnia | an incinerator | The incinerator produces electricity. | Spalarnia produkuje energię elektryczną.
pojemnik na odpady | a bin | The bin was overflowing. | Pojemnik był przepełniony.
załoga | a crew | Each crew has a driver and two loaders. | Każda załoga ma kierowcę i dwóch ładowaczy.
zmiana w pracy | a shift | I'm on the early shift this week. | W tym tygodniu jestem na porannej zmianie.
nadgodziny | overtime | Overtime has to be approved. | Nadgodziny muszą być zatwierdzone.
dyspozytor | a dispatcher | Call the dispatcher if you're late. | Zadzwoń do dyspozytora, jeśli się spóźnisz.
wydajność, przepustowość | capacity | We're running at full capacity. | Pracujemy na pełnych obrotach.
czas jazdy kierowcy | driving hours | Drivers must not exceed their driving hours. | Kierowcy nie mogą przekraczać czasu jazdy.
przepisy BHP | health and safety regulations | Everyone must follow health and safety regulations. | Wszyscy muszą przestrzegać przepisów BHP.
zgłoszenie incydentu | an incident report | Please fill in an incident report. | Proszę wypełnić zgłoszenie incydentu.
skarga mieszkańca | a complaint from a resident | We received a complaint from a resident. | Otrzymaliśmy skargę od mieszkańca.
niedobór | a shortage | There's a shortage of drivers. | Brakuje kierowców.
zezwolenie | a permit | We need a permit to operate here. | Potrzebujemy zezwolenia, żeby tu działać.
emisja spalin | emissions | The new trucks cut emissions by half. | Nowe ciężarówki zmniejszają emisję o połowę.
plac, zaplecze | a depot | All vehicles return to the depot at night. | Wszystkie pojazdy wracają na noc do bazy.
"""),
("vrb", """
osiągnąć | to achieve | We achieved our target. | Osiągnęliśmy cel.
ograniczyć ryzyko, złagodzić | to mitigate | How can we mitigate the risk? | Jak możemy ograniczyć ryzyko?
ułatwiać | to facilitate | The new app facilitates communication. | Nowa aplikacja ułatwia komunikację.
zapewnić, dopilnować | to ensure | Please ensure the gate is locked. | Proszę dopilnować, żeby brama była zamknięta.
uzasadnić | to justify | Can you justify the cost? | Czy możesz uzasadnić ten koszt?
ocenić | to assess | We need to assess the damage. | Musimy ocenić szkody.
nie docenić | to underestimate | Never underestimate the weather. | Nigdy nie lekceważ pogody.
przekroczyć | to exceed | Costs exceeded our expectations. | Koszty przekroczyły nasze oczekiwania.
zaniedbać | to neglect | The site has been neglected for years. | Teren był zaniedbany od lat.
przekazać wyżej, eskalować | to escalate | I'll escalate this to management. | Przekażę to kierownictwu.
podważać | to undermine | This undermines our credibility. | To podważa naszą wiarygodność.
utrzymać w dłuższym okresie | to sustain | We can't sustain this pace. | Nie utrzymamy tego tempa.
wyróżniać się | to stand out | Her report really stood out. | Jej raport naprawdę się wyróżniał.
przypisywać czemuś | to attribute | The delay was attributed to bad weather. | Opóźnienie przypisano złej pogodzie.
przeoczyć | to overlook | We overlooked one important detail. | Przeoczyliśmy jeden ważny szczegół.
zakładać | to assume | I assume the report is ready. | Zakładam, że raport jest gotowy.
wahać się | to hesitate | Don't hesitate to call me. | Proszę śmiało dzwonić.
dostosować | to adjust | We adjusted the schedule. | Dostosowaliśmy harmonogram.
zapobiegać | to prevent | Regular checks prevent breakdowns. | Regularne kontrole zapobiegają awariom.
spełniać wymagania | to meet requirements | The offer meets all requirements. | Oferta spełnia wszystkie wymagania.
radzić sobie z czymś | to cope with | We can't cope with this volume. | Nie dajemy rady przy takiej ilości.
odzwierciedlać | to reflect | The figures reflect seasonal changes. | Liczby odzwierciedlają zmiany sezonowe.
rozwiać wątpliwości | to dispel doubts | The report dispelled our doubts. | Raport rozwiał nasze wątpliwości.
pogarszać się | to deteriorate | The road surface has deteriorated. | Nawierzchnia drogi się pogorszyła.
"""),
("adj", """
niezawodny | reliable | We need a reliable supplier. | Potrzebujemy niezawodnego dostawcy.
opłacalny | cost-effective | It's the most cost-effective option. | To najbardziej opłacalna opcja.
zrównoważony, ekologiczny | sustainable | We want a more sustainable fleet. | Chcemy bardziej ekologicznej floty.
kluczowy | crucial | Timing is crucial. | Kluczowy jest czas.
nieunikniony | inevitable | Some delays are inevitable. | Pewne opóźnienia są nieuniknione.
znaczący | significant | There was a significant increase in costs. | Nastąpił znaczący wzrost kosztów.
odpowiedni | suitable | This truck isn't suitable for narrow streets. | Ta ciężarówka nie nadaje się na wąskie ulice.
wymagający | demanding | It's a demanding job. | To wymagająca praca.
nadmierny | excessive | Excessive idling wastes fuel. | Nadmierna praca na biegu jałowym marnuje paliwo.
przestarzały | outdated | Our software is outdated. | Nasze oprogramowanie jest przestarzałe.
obowiązkowy | mandatory | The training is mandatory. | Szkolenie jest obowiązkowe.
tymczasowy | temporary | This is only a temporary solution. | To tylko tymczasowe rozwiązanie.
spójny | consistent | We need consistent data. | Potrzebujemy spójnych danych.
dokładny, precyzyjny | accurate | Are these figures accurate? | Czy te liczby są dokładne?
niejednoznaczny | ambiguous | The wording is ambiguous. | Sformułowanie jest niejednoznaczne.
wiarygodny | credible | We need credible evidence. | Potrzebujemy wiarygodnych dowodów.
rozsądny | reasonable | That's a reasonable price. | To rozsądna cena.
gruntowny, dokładny | thorough | We did a thorough check. | Przeprowadziliśmy gruntowną kontrolę.
nieoczekiwany | unexpected | We had some unexpected costs. | Mieliśmy nieoczekiwane koszty.
dotychczas | to date | To date, we have recycled two thousand tonnes. | Dotychczas poddaliśmy recyklingowi dwa tysiące ton.
w przybliżeniu | approximately | It takes approximately two hours. | Zajmuje to w przybliżeniu dwie godziny.
w dużej mierze | largely | The delay was largely due to the weather. | Opóźnienie wynikało w dużej mierze z pogody.
najprawdopodobniej | most likely | It will most likely rain. | Najprawdopodobniej będzie padać.
zasadniczo | essentially | Essentially, we need more drivers. | Zasadniczo potrzebujemy więcej kierowców.
"""),
("lnk", """
jednakże | however | However, the costs are high. | Jednakże koszty są wysokie.
ponadto | moreover | Moreover, the new trucks are quieter. | Ponadto nowe ciężarówki są cichsze.
mimo że | although | Although it was late, we finished the job. | Mimo że było późno, skończyliśmy pracę.
mimo czegoś | despite | Despite the snow, all routes were completed. | Mimo śniegu wszystkie trasy zostały zrealizowane.
w konsekwencji | consequently | Consequently, we had to change the plan. | W konsekwencji musieliśmy zmienić plan.
natomiast, podczas gdy | whereas | Paper is collected weekly, whereas glass is collected monthly. | Papier odbiera się co tydzień, natomiast szkło co miesiąc.
pod warunkiem że | provided that | We'll finish on Friday, provided that the weather is fine. | Skończymy w piątek, pod warunkiem że pogoda dopisze.
chyba że | unless | We'll go ahead unless you object. | Ruszamy, chyba że masz coś przeciwko.
jeśli chodzi o | as for | As for the budget, it's still under review. | Jeśli chodzi o budżet, wciąż jest analizowany.
z powodu | due to | Due to roadworks, the route has changed. | Z powodu robót drogowych trasa się zmieniła.
innymi słowy | in other words | In other words, we need more time. | Innymi słowy, potrzebujemy więcej czasu.
w rzeczywistości | in fact | In fact, the costs went down. | W rzeczywistości koszty spadły.
w końcu, ostatecznie | eventually | Eventually, we found the problem. | W końcu znaleźliśmy problem. Uwaga: eventually nie znaczy ewentualnie.
tymczasem | in the meantime | In the meantime, please use the old form. | Tymczasem proszę korzystać ze starego formularza.
w związku z czym | therefore | The road is closed, therefore we'll take a detour. | Droga jest zamknięta, w związku z czym pojedziemy objazdem.
"""),
("idi", """
w ostatniej chwili | at the last minute | They changed the plan at the last minute. | Zmienili plan w ostatniej chwili.
wyjść na jaw | to come to light | New facts came to light. | Wyszły na jaw nowe fakty.
lepiej dmuchać na zimne | better safe than sorry | Take a spare tyre, better safe than sorry. | Weź zapasowe koło, lepiej dmuchać na zimne.
mieć na oku | to keep an eye on | Keep an eye on fuel costs. | Miej na oku koszty paliwa.
iść na skróty, oszczędzać na jakości | to cut corners | We can't cut corners on safety. | Nie możemy iść na skróty w kwestii bezpieczeństwa.
to oczywiste, nie trzeba mówić | it goes without saying | It goes without saying that safety comes first. | Oczywiste jest, że bezpieczeństwo jest najważniejsze.
mieć dość czegoś | to be fed up with | I'm fed up with these excuses. | Mam dość tych wymówek.
być w trudnym położeniu | to be in a tight spot | We're in a tight spot without that truck. | Bez tej ciężarówki jesteśmy w trudnym położeniu.
trafić w sedno | to hit the nail on the head | You've hit the nail on the head. | Trafiłeś w sedno.
zacząć od zera | to start from scratch | We had to start from scratch. | Musieliśmy zacząć od zera.
tuż tuż | just around the corner | Winter is just around the corner. | Zima jest tuż tuż.
grać na zwłokę | to stall for time | They're just stalling for time. | Oni po prostu grają na zwłokę.
na pierwszy rzut oka | at first glance | At first glance, the offer looks good. | Na pierwszy rzut oka oferta wygląda dobrze.
w gruncie rzeczy, ostatecznie | at the end of the day | At the end of the day, it's the client's decision. | W gruncie rzeczy to decyzja klienta.
przespać się z czymś, przemyśleć | to sleep on it | Let me sleep on it. | Prześpię się z tym.
rozumieć się tak samo | to be on the same page | Let's make sure we're on the same page. | Upewnijmy się, że tak samo to rozumiemy.
w punkt, idealnie trafny | spot on | Your estimate was spot on. | Twój szacunek był w punkt.
łeb w łeb | neck and neck | The two offers are neck and neck. | Obie oferty idą łeb w łeb.
ugryźć się w język | to bite your tongue | I had to bite my tongue. | Musiałem ugryźć się w język.
nie ma co płakać nad rozlanym mlekiem | no use crying over spilt milk | It's done, no use crying over spilt milk. | Stało się, nie ma co płakać nad rozlanym mlekiem.
"""),
]

L = [
("g01", "1. To be – być", """
P Czasownik to be, czyli być, ma w czasie teraźniejszym trzy formy: am, is oraz are.
T I am. You are. He is, she is, it is. We are. They are.
P W mowie prawie zawsze używamy skrótów.
T I'm tired. She's at work. They're late.
P Przeczenie: dodajemy not.
T I'm not ready. He isn't here. We aren't sure.
P Pytanie: zamieniamy kolejność podmiotu i czasownika.
T Are you ready? Is he at work?
P W czasie przeszłym: was dla I, he, she oraz it, a were dla you, we oraz they.
T I was busy yesterday. Were you at the meeting?
Q Sprawdź się. Jestem zmęczony.
T I'm tired.
Q Czy on jest w biurze?
T Is he in the office?
Q Byliśmy spóźnieni.
T We were late.
P Koniec wykładu.
"""),
("g02", "2. Present Simple", """
P Present Simple opisuje rzeczy stałe, zwyczaje i fakty.
T I work in an office. We start at six.
P W trzeciej osobie liczby pojedynczej dodajemy końcówkę s.
T He works nights. The bus leaves at eight.
P Przeczenia i pytania tworzymy z do oraz does.
T I don't drive to work. Does she speak Italian?
P Słowa częstotliwości stoją przed czasownikiem: always, usually, often, sometimes, never.
T I usually take the bus. He never drinks coffee.
Q Sprawdź się. Ona pracuje w banku.
T She works in a bank.
Q Nie pijam kawy.
T I don't drink coffee.
Q Czy on prowadzi ciężarówkę?
T Does he drive a truck?
P Koniec wykładu.
"""),
("g03", "3. Present Continuous", """
P Present Continuous opisuje to, co dzieje się teraz albo w tym okresie. Budowa: am, is lub are oraz czasownik z końcówką ing.
T I'm driving. She's talking on the phone.
P Porównaj z Present Simple.
T I usually drive to work, but today I'm taking the train.
P Używamy go też do ustalonych planów.
T I'm meeting the client on Friday.
P Czasowniki stanu, takie jak know, want, like i need, zwykle nie występują z końcówką ing.
T I know. I need help.
Q Sprawdź się. Teraz prowadzę.
T I'm driving now.
Q Zwykle zaczynam o szóstej, ale dziś zaczynam o ósmej.
T I usually start at six, but today I'm starting at eight.
Q W piątek spotykam się z szefem.
T I'm meeting my boss on Friday.
P Koniec wykładu.
"""),
("g04", "4. Past Simple", """
P Past Simple opisuje zakończone wydarzenia w przeszłości. Czasowniki regularne dostają końcówkę ed.
T worked, finished, called
P Czasowniki nieregularne trzeba zapamiętać. Najczęstsze to:
T go, went. have, had. make, made. take, took. see, saw. get, got.
P Przeczenie i pytanie tworzymy z did, a czasownik wraca do formy podstawowej.
T I didn't see him. Did you call the supplier?
P Typowe określenia czasu to yesterday, last week oraz ago.
T We finished the job two days ago.
Q Sprawdź się. Wczoraj zadzwoniłem do klienta.
T I called the client yesterday.
Q Nie widziałem go.
T I didn't see him.
Q Czy wziąłeś klucze?
T Did you take the keys?
P Koniec wykładu.
"""),
("g05", "5. Present Perfect czy Past Simple?", """
P Past Simple używamy, gdy mówimy o zakończonym momencie w przeszłości, zwykle z określeniem czasu.
T I sent the report yesterday.
P Present Perfect używamy, gdy liczy się skutek teraz albo okres jeszcze trwa. Nie podajemy konkretnego momentu.
T I have sent the report. You can check it now.
P Słowa sygnałowe dla Present Perfect to między innymi already, yet, just, ever, never, so far i this week.
T Have you finished yet? We have already fixed three trucks this week.
P Słowa sygnałowe dla Past Simple to yesterday, last week, ago oraz konkretny rok.
T The truck broke down two days ago.
Q Sprawdź się. Już skończyłem.
T I have already finished.
Q Wczoraj skończyłem raport.
T I finished the report yesterday.
Q Czy kiedykolwiek byłeś we Włoszech?
T Have you ever been to Italy?
P Koniec wykładu.
"""),
("g06", "6. Przyszłość: will, going to i plany", """
P Will używamy do decyzji podjętych w chwili mówienia, obietnic i przewidywań.
T I'll call you back. It will rain tomorrow.
P Going to stosujemy, gdy mamy zamiar albo widzimy oznaki.
T I'm going to buy a new car. Look at those clouds, it's going to rain.
P Present Continuous wybieramy dla ustalonych planów z konkretnym terminem.
T I'm flying to Rome on Monday.
P Po when, if oraz as soon as, w zdaniu o przyszłości, używamy czasu teraźniejszego.
T I'll call you when I arrive.
Q Sprawdź się. Oddzwonię do ciebie.
T I'll call you back.
Q Zamierzam zmienić pracę.
T I'm going to change jobs.
Q Zadzwonię, jak tylko skończę.
T I'll call you as soon as I finish.
P Koniec wykładu.
"""),
("g07", "7. Przedimki a, an, the", """
P Przedimek a albo an stawiamy przed rzeczownikiem policzalnym w liczbie pojedynczej, gdy mówimy o czymś po raz pierwszy. An stosujemy przed samogłoską w wymowie.
T a truck, an hour, an email
P The stosujemy, gdy wiadomo, o który przedmiot chodzi.
T I bought a truck. The truck is red.
P Bez przedimka mówimy ogólnie o rzeczach w liczbie mnogiej albo niepoliczalnych.
T Trucks are expensive. Safety is important.
P The stoi przy rzeczach jedynych w swoim rodzaju.
T the sun, the internet
P Bez przedimka używamy nazw miast, większości krajów i posiłków.
T I live in Poland. Let's have lunch.
Q Sprawdź się. Mam pomysł.
T I have an idea.
Q Ten pomysł jest dobry.
T The idea is good.
Q Bezpieczeństwo jest najważniejsze.
T Safety comes first.
P Koniec wykładu.
"""),
("g08", "8. Czasowniki modalne", """
P Czasowniki modalne stoją przed bezokolicznikiem bez to i nie dostają końcówki s.
P Can znaczy umieć albo móc. Could to grzeczna prośba albo możliwość.
T I can drive a truck. Could you help me?
P Must wyraża przekonanie mówiącego albo nakaz. Have to to konieczność narzucona z zewnątrz.
T I must call my mother. Drivers have to take a break.
P Uwaga: mustn't znaczy nie wolno, a don't have to znaczy nie trzeba.
T You mustn't smoke here. You don't have to come.
P Should to rada: powinieneś.
T You should check the tyres.
Q Sprawdź się. Czy mógłbyś przesłać raport?
T Could you send the report?
Q Nie musisz przychodzić.
T You don't have to come.
Q Nie wolno tu parkować.
T You mustn't park here.
P Koniec wykładu.
"""),
("g09", "9. Zdania warunkowe", """
P Typ zerowy opisuje prawdy ogólne: if i Present Simple w obu częściach.
T If you heat water, it boils.
P Typ pierwszy to realna przyszłość: if i Present Simple, a potem will.
T If it rains, we'll finish later.
P Typ drugi to sytuacje nierealne teraz: if i Past Simple, a potem would.
T If I had more time, I would learn Italian.
P Typ trzeci to nierealna przeszłość: if i had z trzecią formą, a potem would have.
T If we had left earlier, we wouldn't have missed the train.
P Zwrot gdybym był tobą:
T If I were you, I'd take the job.
Q Sprawdź się. Jeśli spadnie śnieg, zaczniemy wcześniej.
T If it snows, we'll start earlier.
Q Gdybym miał pieniądze, kupiłbym dom.
T If I had the money, I'd buy a house.
Q Gdybyśmy zamówili części, ciężarówka byłaby gotowa.
T If we had ordered the parts, the truck would have been ready.
P Koniec wykładu.
"""),
("g10", "10. Strona bierna", """
P Strona bierna skupia się na tym, co się dzieje, a nie na tym, kto to robi. Budowa: to be w odpowiednim czasie i trzecia forma czasownika.
T The waste is collected every Monday.
T The contract was signed last week.
T The trucks have been serviced.
T The new route will be introduced in January.
P Wykonawcę czynności, jeśli trzeba, dodajemy za pomocą by.
T The report was prepared by the operations team.
Q Sprawdź się. Pojemniki są opróżniane codziennie.
T The bins are emptied every day.
Q Umowa została podpisana wczoraj.
T The contract was signed yesterday.
Q Problem zostanie rozwiązany.
T The problem will be solved.
P Koniec wykładu.
"""),
("g11", "11. Mowa zależna", """
P Mowa zależna to relacjonowanie czyichś słów. Po said czas zwykle cofa się o jeden krok w przeszłość. Zdanie I'm tired w mowie zależnej brzmi:
T He said he was tired.
P Will zmienia się w would, a can w could.
T She said she would call. He said he could help.
P Pytania w mowie zależnej mają szyk zdania twierdzącego.
T She asked where I lived. He asked if I was ready.
P Po tell podajemy osobę, a po say nie.
T He told me he was busy. He said he was busy.
Q Sprawdź się. Powiedział, że zadzwoni.
T He said he would call.
Q Zapytała, czy jestem gotowy.
T She asked if I was ready.
Q Powiedział mi, że jest zajęty.
T He told me he was busy.
P Koniec wykładu.
"""),
("g12", "12. Phrasal verbs – rozdzielne i nierozdzielne", """
P Phrasal verbs to czasowniki z partykułą. Część z nich jest rozdzielna: dopełnienie może stać po partykule albo w środku.
T Call off the meeting. Call the meeting off.
P Jeśli dopełnieniem jest zaimek, na przykład it albo them, musi stać w środku.
T Call it off. Fill it in.
P Inne są nierozdzielne: partykuła zawsze stoi tuż przy czasowniku.
T I'll look into it. Who will deal with it?
Q Sprawdź się. Odwołaj to.
T Call it off.
Q Wypełnij go. Chodzi o formularz.
T Fill it in.
Q Zajmę się tym jutro.
T I'll deal with it tomorrow.
P Koniec wykładu.
"""),
]

levels = {"pv": "B2", "biz": "B2", "neg": "C1", "ops": "B2", "vrb": "C1", "adj": "C1", "lnk": "B2", "idi": "C1"}
lectures = [parse_lecture(i, t, txt, "en") for i, t, txt in L]
cards = parse_cards("en", T, levels)
# przeplatamy tematy, żeby sesja nie składała się z samych phrasal verbs
groups = {}
for c in cards:
    groups.setdefault(c["id"].split("-")[1], []).append(c)
mixed = []
while any(groups.values()):
    for k in list(groups):
        if groups[k]:
            mixed.append(groups[k].pop(0))
write("en", "Angielski", "en-GB", mixed, lectures, sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../app/src/main/assets/courses"))
