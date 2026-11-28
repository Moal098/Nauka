import sys; import os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *

T = [
("pow", """
cześć (na powitanie i pożegnanie) | ciao | Ciao, come stai? | Cześć, jak się masz?
dzień dobry | buongiorno | Buongiorno, signora! | Dzień dobry pani!
dobry wieczór | buonasera | Buonasera a tutti. | Dobry wieczór wszystkim.
dobranoc | buonanotte | Buonanotte, a domani. | Dobranoc, do jutra.
do widzenia | arrivederci | Arrivederci e grazie. | Do widzenia i dziękuję.
dziękuję | grazie | Grazie mille! | Bardzo dziękuję!
proszę, prosząc o coś | per favore | Un caffè, per favore. | Kawę, proszę.
proszę, w odpowiedzi na dziękuję | prego | Grazie! Prego. | Dziękuję! Proszę.
przepraszam, zaczepiając kogoś | scusi | Scusi, dov'è la stazione? | Przepraszam, gdzie jest dworzec?
przykro mi | mi dispiace | Mi dispiace, non lo sapevo. | Przykro mi, nie wiedziałem.
tak | sì | Sì, certo. | Tak, oczywiście.
nie | no | No, grazie. | Nie, dziękuję.
jak się masz? | come stai? | Ciao Marco, come stai? | Cześć Marco, jak się masz?
dobrze, dziękuję | bene, grazie | Sto bene, grazie. E tu? | Mam się dobrze, dziękuję. A ty?
jak masz na imię? | come ti chiami? | Come ti chiami? Mi chiamo Marco. | Jak masz na imię? Mam na imię Marco.
miło mi | piacere | Piacere, sono Anna. | Miło mi, jestem Anna.
skąd jesteś? | di dove sei? | Di dove sei? Sono polacco. | Skąd jesteś? Jestem Polakiem.
do zobaczenia wkrótce | a presto | Ci sentiamo, a presto! | Odezwiemy się, do zobaczenia!
smacznego | buon appetito | Buon appetito a tutti! | Smacznego wszystkim!
nie mówię po włosku | non parlo italiano | Scusi, non parlo bene italiano. | Przepraszam, nie mówię dobrze po włosku.
"""),
("pyt", """
co? | che cosa? | Che cosa vuoi? | Czego chcesz?
kto? | chi? | Chi è? | Kto to?
gdzie? | dove? | Dove abiti? | Gdzie mieszkasz?
kiedy? | quando? | Quando parti? | Kiedy wyjeżdżasz?
dlaczego? | perché? | Perché no? | Dlaczego nie?
jak? | come? | Come si dice in italiano? | Jak to się mówi po włosku?
ile? | quanto? | Quanto costa? | Ile to kosztuje?
który? | quale? | Quale preferisci? | Który wolisz?
i | e | Pane e acqua, per favore. | Chleb i wodę, proszę.
ale | ma | È buono, ma caro. | Jest dobre, ale drogie.
albo, czy | o | Tè o caffè? | Herbata czy kawa?
bardzo | molto | Mi piace molto. | Bardzo mi się podoba.
trochę | un po' | Parlo un po' di italiano. | Mówię trochę po włosku.
też | anche | Anch'io. | Ja też.
jeszcze | ancora | Ancora un caffè, per favore. | Jeszcze jedną kawę, proszę.
"""),
("lic", """
jeden | uno
dwa | due
trzy | tre
cztery | quattro
pięć | cinque
sześć | sei
siedem | sette
osiem | otto
dziewięć | nove
dziesięć | dieci
jedenaście | undici
dwanaście | dodici
piętnaście | quindici
dwadzieścia | venti
dwadzieścia jeden | ventuno
trzydzieści | trenta
pięćdziesiąt | cinquanta
sto | cento | Costa cento euro. | Kosztuje sto euro.
tysiąc | mille
pierwszy | primo | È la prima volta in Italia. | To pierwszy raz we Włoszech.
"""),
("cza", """
być | essere | Sono polacco. | Jestem Polakiem.
mieć | avere | Ho due figli. | Mam dwoje dzieci.
robić | fare | Cosa fai stasera? | Co robisz dziś wieczorem?
iść, jechać | andare | Vado a casa. | Idę do domu.
przychodzić | venire | Vieni con me? | Pójdziesz ze mną?
mówić | parlare | Parlo un po' di italiano. | Mówię trochę po włosku.
jeść | mangiare | Dove possiamo mangiare? | Gdzie możemy zjeść?
pić | bere | Cosa vuoi bere? | Co chcesz do picia?
chcieć | volere | Voglio un gelato. | Chcę lody.
móc | potere | Posso entrare? | Czy mogę wejść?
musieć | dovere | Domani devo lavorare. | Jutro muszę pracować.
wiedzieć | sapere | Non lo so. | Nie wiem.
widzieć | vedere | Ci vediamo domani. | Do zobaczenia jutro.
brać, wziąć | prendere | Prendo un caffè. | Wezmę kawę.
dawać | dare | Mi dai il sale? | Podasz mi sól?
mieszkać | abitare | Abito in Polonia. | Mieszkam w Polsce.
pracować | lavorare | Lavoro in un'azienda. | Pracuję w firmie.
rozumieć | capire | Capisci? | Rozumiesz?
kupować | comprare | Compro il pane. | Kupuję chleb.
płacić | pagare | Posso pagare con la carta? | Czy mogę zapłacić kartą?
czekać | aspettare | Aspetta un momento! | Poczekaj chwilę!
szukać | cercare | Cerco un albergo. | Szukam hotelu.
znaleźć | trovare | Non trovo le chiavi. | Nie mogę znaleźć kluczy.
otwierać | aprire | Apri la porta, per favore. | Otwórz drzwi, proszę.
zamykać | chiudere | Il negozio chiude alle otto. | Sklep zamykają o ósmej.
zaczynać | cominciare | Il film comincia alle nove. | Film zaczyna się o dziewiątej.
kończyć | finire | Finisco alle cinque. | Kończę o piątej.
spać | dormire | Ho dormito bene. | Dobrze spałem.
lubię, podoba mi się | mi piace | Mi piace la pizza. | Lubię pizzę.
dzwonić, wołać | chiamare | Ti chiamo dopo. | Zadzwonię później.
pisać | scrivere | Scrivo una mail. | Piszę maila.
czytać | leggere | Leggo il giornale. | Czytam gazetę.
słuchać | ascoltare | Ascolto la radio in macchina. | Słucham radia w samochodzie.
uczyć się | imparare | Sto imparando l'italiano. | Uczę się włoskiego.
wracać | tornare | Torno subito. | Zaraz wracam.
wychodzić | uscire | Esco alle otto. | Wychodzę o ósmej.
"""),
("rod", """
mężczyzna | l'uomo | Quell'uomo è il mio capo. | Ten mężczyzna to mój szef.
kobieta | la donna | La donna parla al telefono. | Kobieta rozmawia przez telefon.
dziecko | il bambino | Il bambino dorme. | Dziecko śpi.
matka | la madre | Mia madre abita a Varsavia. | Moja mama mieszka w Warszawie.
ojciec | il padre | Mio padre è in pensione. | Mój tata jest na emeryturze.
brat | il fratello | Ho un fratello. | Mam brata.
siostra | la sorella | Mia sorella è più giovane. | Moja siostra jest młodsza.
syn | il figlio | Mio figlio va a scuola. | Mój syn chodzi do szkoły.
córka | la figlia | Ho una figlia. | Mam córkę.
żona | la moglie | Ti presento mia moglie. | Przedstawiam ci moją żonę.
mąż | il marito | Suo marito lavora in banca. | Jej mąż pracuje w banku.
przyjaciel | l'amico | Lui è il mio migliore amico. | On jest moim najlepszym przyjacielem.
rodzina | la famiglia | La mia famiglia è grande. | Moja rodzina jest duża.
rodzice | i genitori | I miei genitori sono in vacanza. | Moi rodzice są na wakacjach.
kolega z pracy | il collega | Il mio collega è malato. | Mój kolega z pracy jest chory.
"""),
("czas", """
poniedziałek | il lunedì | Il lunedì lavoro molto. | W poniedziałki dużo pracuję.
wtorek | il martedì
środa | il mercoledì
czwartek | il giovedì
piątek | il venerdì | Venerdì sera esco con gli amici. | W piątek wieczorem wychodzę z przyjaciółmi.
sobota | il sabato
niedziela | la domenica | La domenica riposo. | W niedzielę odpoczywam.
dzień | il giorno | Lavoro otto ore al giorno. | Pracuję osiem godzin dziennie.
tydzień | la settimana | Lavoro cinque giorni alla settimana. | Pracuję pięć dni w tygodniu.
miesiąc | il mese | Il mese prossimo vado in Italia. | W przyszłym miesiącu jadę do Włoch.
rok | l'anno | Quest'anno studio l'italiano. | W tym roku uczę się włoskiego.
dzisiaj | oggi | Oggi fa caldo. | Dzisiaj jest gorąco.
jutro | domani | Ci vediamo domani. | Do zobaczenia jutro.
wczoraj | ieri | Ieri ho lavorato tanto. | Wczoraj dużo pracowałem.
rano | la mattina | La mattina bevo un caffè. | Rano piję kawę.
popołudnie | il pomeriggio | Ci vediamo nel pomeriggio. | Widzimy się po południu.
wieczór | la sera | Stasera sono a casa. | Dziś wieczorem jestem w domu.
noc | la notte | Di notte dormo poco. | W nocy mało śpię.
teraz | adesso | Adesso non posso. | Teraz nie mogę.
która godzina? | che ore sono? | Scusi, che ore sono? Sono le tre. | Przepraszam, która godzina? Jest trzecia.
godzina | l'ora | Il viaggio dura un'ora. | Podróż trwa godzinę.
minuta | il minuto | Arrivo tra cinque minuti. | Będę za pięć minut.
później | più tardi | Ti chiamo più tardi. | Zadzwonię do ciebie później.
późno | tardi | È tardi, devo andare. | Jest późno, muszę iść.
wcześnie | presto | Domani mi alzo presto. | Jutro wstaję wcześnie.
zawsze | sempre | Lui è sempre in ritardo. | On zawsze się spóźnia.
nigdy | mai | Non bevo mai caffè la sera. | Nigdy nie piję kawy wieczorem.
"""),
("jed", """
woda | l'acqua | Vorrei un bicchiere d'acqua. | Poproszę szklankę wody.
kawa | il caffè | Un caffè, per favore. | Kawę, proszę.
herbata | il tè | Prendo un tè al limone. | Wezmę herbatę z cytryną.
piwo | la birra | Una birra media, per favore. | Średnie piwo, proszę.
wino | il vino | Vino rosso o bianco? | Wino czerwone czy białe?
mleko | il latte | Un caffè con latte. | Kawa z mlekiem.
chleb | il pane | Il pane è fresco. | Chleb jest świeży.
ser | il formaggio | Mi piace il formaggio. | Lubię ser.
mięso | la carne | Non mangio carne. | Nie jem mięsa.
ryba | il pesce | Il pesce è buonissimo qui. | Ryba jest tu pyszna.
kurczak | il pollo | Pollo con patate. | Kurczak z ziemniakami.
jajko | l'uovo | Un uovo, due uova. | Jedno jajko, dwa jajka.
owoce | la frutta | Mangio frutta ogni giorno. | Codziennie jem owoce.
warzywa | la verdura | La verdura fa bene. | Warzywa są zdrowe.
jabłko | la mela | Una mela al giorno. | Jedno jabłko dziennie.
ziemniaki | le patate | Patate fritte, per favore. | Frytki, proszę.
makaron | la pasta | La pasta è pronta. | Makaron jest gotowy.
ryż | il riso | Riso con verdure. | Ryż z warzywami.
sól | il sale | Mi passi il sale? | Podasz mi sól?
cukier | lo zucchero | Il caffè senza zucchero. | Kawa bez cukru.
śniadanie | la colazione | Faccio colazione alle sette. | Jem śniadanie o siódmej.
obiad, posiłek w południe | il pranzo | Il pranzo è all'una. | Obiad jest o pierwszej.
kolacja | la cena | Andiamo a cena fuori? | Idziemy na kolację na miasto?
karta dań | il menù | Il menù, per favore. | Kartę, proszę.
rachunek w restauracji | il conto | Il conto, per favore. | Rachunek, proszę.
stolik dla dwóch osób | un tavolo per due | Vorrei un tavolo per due. | Poproszę stolik dla dwóch osób.
pyszny | buonissimo | La pizza è buonissima! | Pizza jest pyszna!
jestem głodny | ho fame | Ho fame, andiamo a mangiare. | Jestem głodny, chodźmy coś zjeść.
chce mi się pić | ho sete | Ho sete, c'è dell'acqua? | Chce mi się pić, jest woda?
"""),
("dom", """
dom | la casa | La mia casa è vicino al centro. | Mój dom jest blisko centrum.
mieszkanie | l'appartamento | Abito in un appartamento. | Mieszkam w mieszkaniu.
pokój | la stanza | La stanza è piccola. | Pokój jest mały.
kuchnia | la cucina | Mia moglie è in cucina. | Moja żona jest w kuchni.
łazienka | il bagno | Dov'è il bagno? | Gdzie jest łazienka?
sypialnia | la camera da letto | La camera da letto è grande. | Sypialnia jest duża.
drzwi | la porta | Chiudi la porta, per favore. | Zamknij drzwi, proszę.
okno | la finestra | Apri la finestra! | Otwórz okno!
stół | il tavolo | Le chiavi sono sul tavolo. | Klucze są na stole.
krzesło | la sedia | Prendi una sedia. | Weź krzesło.
łóżko | il letto | Vado a letto. | Idę do łóżka.
klucz | la chiave | Ho perso le chiavi. | Zgubiłem klucze.
ogród | il giardino | I bambini giocano in giardino. | Dzieci bawią się w ogrodzie.
schody | le scale | Prendo le scale. | Pójdę schodami.
telefon | il telefono | Il telefono non funziona. | Telefon nie działa.
"""),
("mia", """
miasto | la città | Roma è una città bellissima. | Rzym to piękne miasto.
ulica, przy adresie | la via | Abito in via Roma. | Mieszkam przy ulicy Roma.
droga | la strada | Questa strada è chiusa. | Ta droga jest zamknięta.
plac | la piazza | Ci vediamo in piazza. | Spotkajmy się na placu.
dworzec | la stazione | Dov'è la stazione? | Gdzie jest dworzec?
sklep | il negozio | Il negozio è chiuso. | Sklep jest zamknięty.
supermarket | il supermercato | Vado al supermercato. | Idę do supermarketu.
apteka | la farmacia | C'è una farmacia qui vicino? | Czy jest tu w pobliżu apteka?
szpital | l'ospedale | L'ospedale è lontano. | Szpital jest daleko.
bank | la banca | La banca apre alle nove. | Bank otwierają o dziewiątej.
poczta | l'ufficio postale | Cerco l'ufficio postale. | Szukam poczty.
kościół | la chiesa | La chiesa è in centro. | Kościół jest w centrum.
hotel | l'albergo | L'albergo è vicino al mare. | Hotel jest blisko morza.
restauracja | il ristorante | Conosci un buon ristorante? | Znasz dobrą restaurację?
gdzie jest? | dov'è? | Dov'è il bagno? | Gdzie jest łazienka?
w lewo | a sinistra | Giri a sinistra al semaforo. | Proszę skręcić w lewo na światłach.
w prawo | a destra | Il bar è a destra. | Bar jest po prawej.
prosto | dritto | Vada sempre dritto. | Proszę jechać cały czas prosto.
blisko | vicino | La stazione è vicino. | Dworzec jest blisko.
daleko | lontano | È lontano da qui? | Czy to daleko stąd?
tutaj | qui | Aspetto qui. | Czekam tutaj.
tam | lì | Il parcheggio è lì. | Parking jest tam.
skrzyżowanie | l'incrocio | Al prossimo incrocio giri a destra. | Na następnym skrzyżowaniu proszę skręcić w prawo.
światła drogowe | il semaforo | Il semaforo è rosso. | Światło jest czerwone.
"""),
("tra", """
samochód | la macchina | La macchina è nel garage. | Samochód jest w garażu.
autobus | l'autobus | Prendo l'autobus numero tre. | Jadę autobusem numer trzy.
pociąg | il treno | Il treno parte alle nove. | Pociąg odjeżdża o dziewiątej.
samolot | l'aereo | L'aereo è in ritardo. | Samolot jest opóźniony.
lotnisko | l'aeroporto | Come arrivo all'aeroporto? | Jak dojadę na lotnisko?
bilet | il biglietto | Un biglietto per Milano, per favore. | Bilet do Mediolanu, proszę.
kierowca | l'autista | L'autista è molto bravo. | Kierowca jest bardzo dobry.
prowadzić samochód | guidare | Guido ogni giorno. | Prowadzę codziennie.
parking | il parcheggio | C'è un parcheggio qui vicino? | Czy jest tu w pobliżu parking?
benzyna | la benzina | Il pieno di benzina, per favore. | Do pełna benzyną, proszę.
olej napędowy | il gasolio | Questa macchina va a gasolio. | Ten samochód jeździ na olej napędowy.
stacja benzynowa | il distributore | C'è un distributore qui vicino? | Czy jest tu w pobliżu stacja benzynowa?
autostrada | l'autostrada | Prendiamo l'autostrada. | Jedźmy autostradą.
korek uliczny | l'ingorgo | C'è un ingorgo sull'autostrada. | Na autostradzie jest korek.
opona | la gomma | Ho una gomma bucata. | Mam przebitą oponę.
wypadek | l'incidente | C'è stato un incidente. | Był wypadek.
podróż | il viaggio | Buon viaggio! | Szerokiej drogi!
walizka | la valigia | La mia valigia è pesante. | Moja walizka jest ciężka.
odjazd | la partenza | La partenza è alle otto. | Odjazd jest o ósmej.
przyjazd | l'arrivo | L'arrivo è previsto alle dieci. | Przyjazd planowany jest na dziesiątą.
ciężarówka | il camion | Il camion è troppo grande. | Ciężarówka jest za duża.
śmieciarka | il camion della spazzatura | Il camion della spazzatura passa il martedì. | Śmieciarka przyjeżdża we wtorek.
"""),
("prz", """
duży | grande | La casa è grande. | Dom jest duży.
mały | piccolo | Una birra piccola. | Małe piwo.
dobry | buono | Un buon caffè. | Dobra kawa.
zły, niedobry | cattivo | Il tempo è cattivo. | Pogoda jest zła.
piękny | bello | Che bella giornata! | Jaki piękny dzień!
brzydki | brutto | Oggi fa brutto tempo. | Dzisiaj jest brzydka pogoda.
nowy | nuovo | Ho una macchina nuova. | Mam nowy samochód.
stary | vecchio | Il camion è vecchio. | Ciężarówka jest stara.
młody | giovane | Il mio capo è giovane. | Mój szef jest młody.
drogi | caro | È troppo caro. | To za drogie.
tani | economico | Questo albergo è economico. | Ten hotel jest tani.
gorący, ciepły | caldo | Oggi fa caldo. | Dzisiaj jest gorąco.
zimny | freddo | Oggi fa freddo. | Dzisiaj jest zimno.
szybki | veloce | Il treno è veloce. | Pociąg jest szybki.
powolny | lento | Il traffico è lento. | Ruch jest powolny.
łatwy | facile | L'italiano è facile. | Włoski jest łatwy.
trudny | difficile | È un lavoro difficile. | To trudna praca.
zmęczony | stanco | Oggi sono molto stanco. | Dzisiaj jestem bardzo zmęczony.
zadowolony | contento | Sono contento di vederti. | Cieszę się, że cię widzę.
chory | malato | Mio figlio è malato. | Mój syn jest chory.
wolny, niezajęty | libero | Questo posto è libero? | Czy to miejsce jest wolne?
zajęty | occupato | Il bagno è occupato. | Łazienka jest zajęta.
otwarty | aperto | Il negozio è aperto. | Sklep jest otwarty.
zamknięty | chiuso | Il museo è chiuso il lunedì. | Muzeum jest zamknięte w poniedziałki.
pełny | pieno | Il serbatoio è pieno. | Bak jest pełny.
pusty | vuoto | Il cassonetto è vuoto. | Kontener jest pusty.
"""),
("zak", """
ile kosztuje? | quanto costa? | Quanto costa questo? | Ile to kosztuje?
chciałbym | vorrei | Vorrei questo, per favore. | Chciałbym to, proszę.
pieniądze | i soldi | Non ho soldi. | Nie mam pieniędzy.
karta płatnicza | la carta | Posso pagare con la carta? | Czy mogę zapłacić kartą?
gotówka | i contanti | Pago in contanti. | Płacę gotówką.
paragon | lo scontrino | Ecco lo scontrino. | Oto paragon.
kasa | la cassa | Si paga alla cassa. | Płaci się przy kasie.
zniżka | lo sconto | C'è uno sconto? | Czy jest zniżka?
rozmiar | la taglia | Che taglia porta? | Jaki rozmiar pan nosi?
za dużo, zbyt | troppo | È troppo grande. | To jest za duże.
"""),
("pra", """
praca | il lavoro | Vado al lavoro alle otto. | Idę do pracy o ósmej.
biuro | l'ufficio | Sono in ufficio. | Jestem w biurze.
szef | il capo | Il capo è in riunione. | Szef jest na spotkaniu.
spotkanie | la riunione | Ho una riunione alle dieci. | Mam spotkanie o dziesiątej.
firma | l'azienda | Lavoro in una grande azienda. | Pracuję w dużej firmie.
pracownik | il dipendente | L'azienda ha cento dipendenti. | Firma ma stu pracowników.
e-mail | la mail | Ti mando una mail. | Wyślę ci maila.
komputer | il computer | Il computer è lento. | Komputer jest wolny.
problem | il problema | Nessun problema! | Żaden problem!
zmiana w pracy | il turno | Oggi faccio il turno di notte. | Dzisiaj mam nocną zmianę.
urlop | le ferie | Vado in ferie ad agosto. | W sierpniu idę na urlop.
odpady | i rifiuti | Dove si buttano i rifiuti? | Gdzie się wyrzuca odpady?
segregacja odpadów | la raccolta differenziata | La raccolta differenziata è obbligatoria. | Segregacja odpadów jest obowiązkowa.
"""),
]

L = [
("g01", "1. Wymowa – jak czytać po włosku", """
P Wymowa włoska jest prosta i regularna. Czytamy prawie tak, jak piszemy. Kilka zasad różni się jednak od polskiego.
P Litera c przed a, o oraz u brzmi jak k.
T casa, come, cuore
P Ale przed e oraz i litera c brzmi jak polskie cz.
T cena, ciao, cinque
P Jeśli chcemy twarde k przed e albo i, piszemy ch.
T che, chiave, chiesa
P Podobnie g: przed e oraz i brzmi jak dż, a gh czytamy jak twarde g.
T gelato, giorno, spaghetti
P Połączenie gn czytamy jak polskie ń.
T bagno, lasagne, signora
P Połączenie gli brzmi podobnie do polskiego li w słowie liść.
T famiglia, figlio, aglio
P Sc przed e oraz i czytamy jak sz.
T pesce, uscita, scienza
P Litery h nie wymawiamy nigdy.
T ho, hanno, hotel
P Bardzo ważne są podwójne spółgłoski: wymawiamy je dłużej. Porównaj.
T pena, penna. caro, carro.
P Akcent pada zwykle na przedostatnią sylabę. Jeśli pada na ostatnią, nad samogłoską jest znak akcentu.
T caffè, città, perché
P Teraz powtarzaj za lektorem.
R Buongiorno, signora.
R La famiglia è in cucina.
R Ciao, grazie mille!
P Koniec wykładu.
"""),
("g02", "2. Rodzajniki określone", """
P Rodzajniki określone w języku włoskim. Rodzajnik stoi przed rzeczownikiem i zależy od rodzaju, liczby oraz od tego, na jaką literę zaczyna się słowo.
P Rodzaj męski, przed większością spółgłosek: il.
T il libro, il treno, il lavoro
P W liczbie mnogiej il zamienia się w i.
T i libri, i treni
P Przed samogłoską używamy l z apostrofem. Przed literą s, po której stoi spółgłoska, oraz przed literą z, używamy lo.
T l'aeroporto, lo studente, lo zaino
P Liczba mnoga dla obu tych form to gli.
T gli aeroporti, gli studenti
P Rodzaj żeński: la, przed samogłoską l z apostrofem, a w liczbie mnogiej le.
T la casa, l'acqua, le case
Q Sprawdź się. Jak powiesz: pociągi?
T i treni
Q Domy?
T le case
Q Lotnisko?
T l'aeroporto
P Koniec wykładu.
"""),
("g03", "3. Rodzaj i liczba mnoga rzeczowników", """
P Każdy włoski rzeczownik ma rodzaj: męski albo żeński. Najczęściej poznasz go po końcówce.
P Rzeczowniki zakończone na o są zwykle męskie. W liczbie mnogiej o zmienia się w i.
T un libro, due libri. un treno, due treni.
P Rzeczowniki zakończone na a są zwykle żeńskie. W liczbie mnogiej a zmienia się w e.
T una casa, due case. una macchina, due macchine.
P Rzeczowniki zakończone na e mogą być męskie albo żeńskie. W liczbie mnogiej e zmienia się w i.
T il padre, i padri. la chiave, le chiavi.
P Rzeczowniki z akcentem na końcu i słowa obce się nie zmieniają.
T un caffè, due caffè. un bar, due bar.
P Uwaga na słowo problema: kończy się na a, ale jest męskie.
T il problema, i problemi
Q Sprawdź się. Jak powiesz: dwa samochody?
T due macchine
Q Dwa klucze?
T due chiavi
Q Trzy kawy?
T tre caffè
P Koniec wykładu.
"""),
("g04", "4. Rodzajniki nieokreślone", """
P Rodzajnik nieokreślony odpowiada słowom jakiś albo jeden. Używamy go, gdy mówimy o czymś po raz pierwszy.
P Rodzaj męski: un.
T un libro, un amico, un treno
P Przed s ze spółgłoską oraz przed z: uno.
T uno studente, uno zaino
P Rodzaj żeński: una.
T una casa, una birra
P A przed samogłoską w rodzaju żeńskim: un z apostrofem.
T un'amica, un'ora
P Przykładowe zdanie: mam brata i siostrę.
T Ho un fratello e una sorella.
Q Sprawdź się. Jedno piwo, proszę.
T Una birra, per favore.
Q Jeden student.
T uno studente
Q Godzina.
T un'ora
P Koniec wykładu.
"""),
("g05", "5. Essere i avere – być i mieć", """
P Dwa najważniejsze czasowniki: essere, czyli być, oraz avere, czyli mieć. Najpierw essere.
T io sono, tu sei, lui è, noi siamo, voi siete, loro sono
P Przykład: jestem zmęczony.
T Sono stanco.
P Teraz avere. Uwaga: litery h nie wymawiamy.
T io ho, tu hai, lui ha, noi abbiamo, voi avete, loro hanno
P Przykład: mam samochód.
T Ho una macchina.
P Po włosku wiek się ma, a nie jest. Mam trzydzieści lat to:
T Ho trent'anni.
P Bardzo przydatne: c'è znaczy jest albo znajduje się, a ci sono znaczy są.
T C'è un bar qui vicino? Ci sono due camere.
Q Sprawdź się. Jesteśmy w domu.
T Siamo a casa.
Q Oni mają czas.
T Loro hanno tempo.
Q Czy jest tu apteka?
T C'è una farmacia qui?
P Koniec wykładu.
"""),
("g06", "6. Czasowniki regularne na -are", """
P Włoskie czasowniki dzielą się na trzy grupy według końcówki bezokolicznika: are, ere oraz ire. Zacznijmy od największej grupy: are.
P Weźmy czasownik parlare, czyli mówić. Odcinamy are i dodajemy końcówki.
T io parlo, tu parli, lui parla, noi parliamo, voi parlate, loro parlano
P Zwróć uwagę: w formie oni akcent pada na początek słowa.
P Zaimki osobowe zwykle pomijamy, bo końcówka już mówi, kto działa.
T Parlo italiano. Lavoriamo insieme.
P Tak samo odmieniają się: lavorare, abitare, mangiare, comprare, ascoltare.
T Abito in Polonia. Ascoltiamo la radio.
Q Sprawdź się. Pracuję w biurze.
T Lavoro in ufficio.
Q Mówisz po angielsku?
T Parli inglese?
Q Oni mieszkają w Rzymie.
T Abitano a Roma.
P Koniec wykładu.
"""),
("g07", "7. Czasowniki na -ere i -ire", """
P Druga grupa to czasowniki na ere, na przykład prendere, czyli brać.
T io prendo, tu prendi, lui prende, noi prendiamo, voi prendete, loro prendono
P Trzecia grupa to czasowniki na ire, na przykład dormire, czyli spać.
T io dormo, tu dormi, lui dorme, noi dormiamo, voi dormite, loro dormono
P Część czasowników na ire dodaje wstawkę isc. Na przykład finire, czyli kończyć.
T io finisco, tu finisci, lui finisce, noi finiamo, voi finite, loro finiscono
P Tak odmieniają się też capire i preferire.
T Capisco. Preferisco il tè.
Q Sprawdź się. Biorę taksówkę.
T Prendo un taxi.
Q Rozumiesz?
T Capisci?
Q Kończymy o piątej.
T Finiamo alle cinque.
P Koniec wykładu.
"""),
("g08", "8. Przeczenie i pytania", """
P Przeczenie jest bardzo proste: przed czasownikiem stawiamy non.
T Non capisco. Oggi non lavoro.
P Włosi chętnie używają podwójnego przeczenia, tak jak my.
T Non bevo mai caffè. Non c'è nessuno.
P Pytanie tworzymy samą intonacją. Szyk zdania się nie zmienia. Posłuchaj różnicy.
T Parli italiano. Parli italiano?
P Najważniejsze słowa pytające: che cosa, chi, dove, quando, perché, come, quanto.
T Dove abiti? Quando arrivi? Quanto costa?
P Perché znaczy dlaczego, ale też ponieważ.
T Perché no? Perché sono stanco.
Q Sprawdź się. Nie mówię po włosku.
T Non parlo italiano.
Q Gdzie pracujesz?
T Dove lavori?
Q Dlaczego jesteś zmęczony?
T Perché sei stanco?
P Koniec wykładu.
"""),
("g09", "9. Przymiotniki", """
P Przymiotnik zgadza się z rzeczownikiem w rodzaju i liczbie. Zwykle stoi po rzeczowniku.
P Przymiotniki na o mają cztery formy.
T un ragazzo alto, una ragazza alta, ragazzi alti, ragazze alte
P Przymiotniki na e mają tylko dwie formy: e w liczbie pojedynczej oraz i w mnogiej.
T un uomo gentile, una donna gentile, persone gentili
P Kilka częstych przymiotników stoi przed rzeczownikiem, na przykład bello, buono, grande i piccolo.
T una bella giornata, un buon caffè
P Bardzo to molto. Dom jest bardzo duży.
T La casa è molto grande.
Q Sprawdź się. Czerwony samochód.
T una macchina rossa
Q Nowe samochody.
T macchine nuove
Q Piękny dzień.
T una bella giornata
P Koniec wykładu.
"""),
("g10", "10. Najważniejsze czasowniki nieregularne", """
P Najczęstsze czasowniki są nieregularne, więc warto osłuchać się z nimi jak z piosenką. Andare, czyli iść albo jechać.
T vado, vai, va, andiamo, andate, vanno
P Fare, czyli robić.
T faccio, fai, fa, facciamo, fate, fanno
P Venire, czyli przychodzić.
T vengo, vieni, viene, veniamo, venite, vengono
P Volere, czyli chcieć.
T voglio, vuoi, vuole, vogliamo, volete, vogliono
P Potere, czyli móc.
T posso, puoi, può, possiamo, potete, possono
P Dovere, czyli musieć. Po tych trzech czasownikach stawiamy bezokolicznik.
T devo, devi, deve, dobbiamo, dovete, devono
T Voglio mangiare. Posso entrare? Devo lavorare.
Q Sprawdź się. Jadę do domu.
T Vado a casa.
Q Co robisz?
T Che cosa fai?
Q Muszę iść.
T Devo andare.
Q Czy możemy zapłacić kartą?
T Possiamo pagare con la carta?
P Koniec wykładu.
"""),
("g11", "11. Mi piace – jak mówić, co lubimy", """
P Po włosku nie mówimy ja lubię, tylko coś mi się podoba: mi piace.
T Mi piace la pizza. Mi piace viaggiare.
P Gdy lubimy wiele rzeczy, piace zmienia się w piacciono.
T Mi piacciono i film italiani.
P Ti piace to lubisz, gli piace to on lubi, a le piace to ona lubi.
T Ti piace il vino? Le piace il mare.
P Przeczenie: non mi piace.
T Non mi piace il caffè freddo.
Q Sprawdź się. Lubię kawę.
T Mi piace il caffè.
Q Lubisz piłkę nożną?
T Ti piace il calcio?
Q Nie lubię korków.
T Non mi piacciono gli ingorghi.
P Koniec wykładu.
"""),
("g12", "12. Czas przeszły passato prossimo", """
P Passato prossimo to podstawowy czas przeszły. Składa się z dwóch części: czasownika avere albo essere w czasie teraźniejszym oraz imiesłowu.
P Imiesłów tworzymy tak: are zmienia się w ato, ere w uto, a ire w ito.
T parlare, parlato. avere, avuto. dormire, dormito.
P Większość czasowników łączy się z avere.
T Ho mangiato. Abbiamo lavorato tutto il giorno.
P Czasowniki ruchu i zmiany stanu, takie jak andare, venire, arrivare i partire, łączą się z essere. Wtedy imiesłów zgadza się z podmiotem.
T Sono andato a Roma. Lei è arrivata ieri.
P Częste imiesłowy nieregularne to fatto, detto, preso, visto i scritto.
T Ho fatto la spesa. Hai visto Marco?
Q Sprawdź się. Wczoraj pracowałem.
T Ieri ho lavorato.
Q Zjedliśmy pizzę.
T Abbiamo mangiato la pizza.
Q Ona pojechała do Mediolanu.
T È andata a Milano.
P Koniec wykładu.
"""),
]

levels = {k: "A1" for k, _ in T}
lectures = [parse_lecture(i, t, txt, "it") for i, t, txt in L]
write("it", "Włoski", "it-IT", add_number_accepts(parse_cards("it", T, levels)), lectures, sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../app/src/main/assets/courses"))
