import sys; import os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import *

T = [
("pow", """
cześć | hola | ¡Hola! ¿Qué tal? | Cześć! Co słychać?
dzień dobry, rano | buenos días | Buenos días, señora. | Dzień dobry pani.
dzień dobry, po południu | buenas tardes | Buenas tardes a todos. | Dzień dobry wszystkim.
dobry wieczór, dobranoc | buenas noches | Buenas noches, hasta mañana. | Dobranoc, do jutra.
do widzenia | adiós | Adiós y gracias. | Do widzenia i dziękuję.
dziękuję | gracias | Muchas gracias. | Bardzo dziękuję.
proszę, prosząc o coś | por favor | Un café, por favor. | Kawę, proszę.
proszę, w odpowiedzi na dziękuję | de nada | Gracias. De nada. | Dziękuję. Proszę bardzo.
przepraszam, zaczepiając kogoś | perdone | Perdone, ¿dónde está la estación? | Przepraszam, gdzie jest dworzec?
przykro mi | lo siento | Lo siento, no lo sabía. | Przykro mi, nie wiedziałem.
tak | sí | Sí, claro. | Tak, oczywiście.
nie | no | No, gracias. | Nie, dziękuję.
jak się masz? | ¿cómo estás? | Hola, Carlos, ¿cómo estás? | Cześć Carlos, jak się masz?
dobrze, dziękuję | bien, gracias | Estoy bien, gracias. ¿Y tú? | Mam się dobrze, dziękuję. A ty?
jak masz na imię? | ¿cómo te llamas? | ¿Cómo te llamas? Me llamo Carlos. | Jak masz na imię? Mam na imię Carlos.
miło mi | encantado | Encantado de conocerte. | Miło mi cię poznać.
skąd jesteś? | ¿de dónde eres? | ¿De dónde eres? Soy polaco. | Skąd jesteś? Jestem Polakiem.
do zobaczenia | hasta luego | Hasta luego, nos vemos. | Na razie, do zobaczenia.
smacznego | que aproveche | ¡Que aproveche! | Smacznego!
nie mówię po hiszpańsku | no hablo español | Perdone, no hablo bien español. | Przepraszam, nie mówię dobrze po hiszpańsku.
"""),
("pyt", """
co? | ¿qué? | ¿Qué quieres? | Czego chcesz?
kto? | ¿quién? | ¿Quién es? | Kto to?
gdzie? | ¿dónde? | ¿Dónde vives? | Gdzie mieszkasz?
kiedy? | ¿cuándo? | ¿Cuándo sales? | Kiedy wychodzisz?
dlaczego? | ¿por qué? | ¿Por qué no? | Dlaczego nie?
jak? | ¿cómo? | ¿Cómo se dice en español? | Jak to się mówi po hiszpańsku?
ile? | ¿cuánto? | ¿Cuánto cuesta? | Ile to kosztuje?
który? | ¿cuál? | ¿Cuál prefieres? | Który wolisz?
i | y | Pan y agua, por favor. | Chleb i wodę, proszę.
ale | pero | Es bueno, pero caro. | Jest dobre, ale drogie.
albo, czy | o | ¿Té o café? | Herbata czy kawa?
bardzo | mucho | Me gusta mucho. | Bardzo mi się podoba.
trochę | un poco | Hablo un poco de español. | Mówię trochę po hiszpańsku.
też | también | Yo también. | Ja też.
jeszcze | todavía | Todavía no. | Jeszcze nie.
"""),
("lic", """
jeden | uno
dwa | dos
trzy | tres
cztery | cuatro
pięć | cinco
sześć | seis
siedem | siete
osiem | ocho
dziewięć | nueve
dziesięć | diez
jedenaście | once
dwanaście | doce
piętnaście | quince
dwadzieścia | veinte
dwadzieścia jeden | veintiuno
trzydzieści | treinta
pięćdziesiąt | cincuenta
sto | cien | Cuesta cien euros. | Kosztuje sto euro.
tysiąc | mil
pierwszy | primero | Es la primera vez en España. | To pierwszy raz w Hiszpanii.
"""),
("cza", """
być, cecha stała | ser | Soy polaco. | Jestem Polakiem.
być, stan i miejsce | estar | Estoy en casa. | Jestem w domu.
mieć | tener | Tengo dos hijos. | Mam dwoje dzieci.
robić | hacer | ¿Qué haces esta noche? | Co robisz dziś wieczorem?
iść, jechać | ir | Voy a casa. | Idę do domu.
przychodzić | venir | ¿Vienes conmigo? | Pójdziesz ze mną?
mówić | hablar | Hablo un poco de español. | Mówię trochę po hiszpańsku.
jeść | comer | ¿Dónde podemos comer? | Gdzie możemy zjeść?
pić | beber | ¿Qué quieres beber? | Co chcesz do picia?
chcieć | querer | Quiero un helado. | Chcę lody.
móc | poder | ¿Puedo entrar? | Czy mogę wejść?
musieć | tener que | Mañana tengo que trabajar. | Jutro muszę pracować.
wiedzieć | saber | No lo sé. | Nie wiem.
widzieć | ver | Nos vemos mañana. | Do zobaczenia jutro.
brać, pić coś | tomar | Tomo un café. | Piję kawę.
dawać | dar | ¿Me das la sal? | Podasz mi sól?
mieszkać | vivir | Vivo en Polonia. | Mieszkam w Polsce.
pracować | trabajar | Trabajo en una empresa. | Pracuję w firmie.
rozumieć | entender | ¿Entiendes? | Rozumiesz?
kupować | comprar | Compro el pan. | Kupuję chleb.
płacić | pagar | ¿Puedo pagar con tarjeta? | Czy mogę zapłacić kartą?
czekać | esperar | ¡Espera un momento! | Poczekaj chwilę!
szukać | buscar | Busco un hotel. | Szukam hotelu.
znaleźć | encontrar | No encuentro las llaves. | Nie mogę znaleźć kluczy.
otwierać | abrir | Abre la puerta, por favor. | Otwórz drzwi, proszę.
zamykać | cerrar | La tienda cierra a las ocho. | Sklep zamykają o ósmej.
zaczynać | empezar | La película empieza a las nueve. | Film zaczyna się o dziewiątej.
kończyć | terminar | Termino a las cinco. | Kończę o piątej.
spać | dormir | He dormido bien. | Dobrze spałem.
lubię, podoba mi się | me gusta | Me gusta la paella. | Lubię paellę.
dzwonić | llamar | Te llamo luego. | Zadzwonię później.
pisać | escribir | Escribo un correo. | Piszę maila.
czytać | leer | Leo el periódico. | Czytam gazetę.
słuchać | escuchar | Escucho la radio en el coche. | Słucham radia w samochodzie.
uczyć się | aprender | Estoy aprendiendo español. | Uczę się hiszpańskiego.
wracać | volver | Vuelvo enseguida. | Zaraz wracam.
wychodzić | salir | Salgo a las ocho. | Wychodzę o ósmej.
"""),
("rod", """
mężczyzna | el hombre | Ese hombre es mi jefe. | Ten mężczyzna to mój szef.
kobieta | la mujer | La mujer habla por teléfono. | Kobieta rozmawia przez telefon.
dziecko | el niño | El niño duerme. | Dziecko śpi.
matka | la madre | Mi madre vive en Varsovia. | Moja mama mieszka w Warszawie.
ojciec | el padre | Mi padre está jubilado. | Mój tata jest na emeryturze.
brat | el hermano | Tengo un hermano. | Mam brata.
siostra | la hermana | Mi hermana es más joven. | Moja siostra jest młodsza.
syn | el hijo | Mi hijo va al colegio. | Mój syn chodzi do szkoły.
córka | la hija | Tengo una hija. | Mam córkę.
żona | la esposa | Te presento a mi esposa. | Przedstawiam ci moją żonę.
mąż | el marido | Su marido trabaja en un banco. | Jej mąż pracuje w banku.
przyjaciel | el amigo | Él es mi mejor amigo. | On jest moim najlepszym przyjacielem.
rodzina | la familia | Mi familia es grande. | Moja rodzina jest duża.
rodzice | los padres | Mis padres están de vacaciones. | Moi rodzice są na wakacjach.
kolega z pracy | el compañero de trabajo | Mi compañero de trabajo está enfermo. | Mój kolega z pracy jest chory.
"""),
("czas", """
poniedziałek | el lunes | Los lunes trabajo mucho. | W poniedziałki dużo pracuję.
wtorek | el martes
środa | el miércoles
czwartek | el jueves
piątek | el viernes | El viernes por la noche salgo con amigos. | W piątek wieczorem wychodzę z przyjaciółmi.
sobota | el sábado
niedziela | el domingo | Los domingos descanso. | W niedziele odpoczywam.
dzień | el día | Trabajo ocho horas al día. | Pracuję osiem godzin dziennie.
tydzień | la semana | Trabajo cinco días a la semana. | Pracuję pięć dni w tygodniu.
miesiąc | el mes | El mes que viene voy a España. | W przyszłym miesiącu jadę do Hiszpanii.
rok | el año | Este año estudio español. | W tym roku uczę się hiszpańskiego.
dzisiaj | hoy | Hoy hace calor. | Dzisiaj jest gorąco.
jutro | mañana | Nos vemos mañana. | Do zobaczenia jutro.
wczoraj | ayer | Ayer trabajé mucho. | Wczoraj dużo pracowałem.
rano | por la mañana | Por la mañana tomo un café. | Rano piję kawę.
po południu | por la tarde | Nos vemos por la tarde. | Widzimy się po południu.
noc | la noche | Esta noche estoy en casa. | Dziś wieczorem jestem w domu.
teraz | ahora | Ahora no puedo. | Teraz nie mogę.
która godzina? | ¿qué hora es? | Perdone, ¿qué hora es? Son las tres. | Przepraszam, która godzina? Jest trzecia.
godzina | la hora | El viaje dura una hora. | Podróż trwa godzinę.
minuta | el minuto | Llego en cinco minutos. | Będę za pięć minut.
później | más tarde | Te llamo más tarde. | Zadzwonię do ciebie później.
późno | tarde | Es tarde, tengo que irme. | Jest późno, muszę iść.
wcześnie | temprano | Mañana me levanto temprano. | Jutro wstaję wcześnie.
zawsze | siempre | Él siempre llega tarde. | On zawsze się spóźnia.
nigdy | nunca | Nunca bebo café por la noche. | Nigdy nie piję kawy wieczorem.
"""),
("jed", """
woda | el agua | Quiero un vaso de agua. | Chcę szklankę wody.
kawa | el café | Un café con leche, por favor. | Kawę z mlekiem, proszę.
herbata | el té | Tomo un té con limón. | Piję herbatę z cytryną.
piwo | la cerveza | Una cerveza, por favor. | Piwo, proszę.
wino | el vino | ¿Vino tinto o blanco? | Wino czerwone czy białe?
mleko | la leche | No tomo leche. | Nie piję mleka.
chleb | el pan | El pan está fresco. | Chleb jest świeży.
ser | el queso | Me gusta el queso. | Lubię ser.
mięso | la carne | No como carne. | Nie jem mięsa.
ryba | el pescado | El pescado está muy rico. | Ryba jest bardzo smaczna.
kurczak | el pollo | Pollo con patatas. | Kurczak z ziemniakami.
jajko | el huevo | Dos huevos fritos. | Dwa jajka sadzone.
owoce | la fruta | Como fruta todos los días. | Codziennie jem owoce.
warzywa | la verdura | La verdura es sana. | Warzywa są zdrowe.
jabłko | la manzana | Una manzana al día. | Jedno jabłko dziennie.
ziemniaki | las patatas | Patatas fritas, por favor. | Frytki, proszę.
makaron | la pasta | La pasta está lista. | Makaron jest gotowy.
ryż | el arroz | Arroz con verduras. | Ryż z warzywami.
sól | la sal | ¿Me pasas la sal? | Podasz mi sól?
cukier | el azúcar | El café sin azúcar. | Kawa bez cukru.
śniadanie | el desayuno | El desayuno es a las siete. | Śniadanie jest o siódmej.
obiad, główny posiłek | la comida | La comida es a las dos. | Obiad jest o drugiej.
kolacja | la cena | ¿Salimos a cenar? | Idziemy na kolację na miasto?
karta dań | la carta | La carta, por favor. | Kartę, proszę.
rachunek w restauracji | la cuenta | La cuenta, por favor. | Rachunek, proszę.
stolik dla dwóch osób | una mesa para dos | Quisiera una mesa para dos. | Poproszę stolik dla dwóch osób.
pyszny | riquísimo | ¡La paella está riquísima! | Paella jest pyszna!
jestem głodny | tengo hambre | Tengo hambre, vamos a comer. | Jestem głodny, chodźmy coś zjeść.
chce mi się pić | tengo sed | Tengo sed, ¿hay agua? | Chce mi się pić, jest woda?
"""),
("dom", """
dom | la casa | Mi casa está cerca del centro. | Mój dom jest blisko centrum.
mieszkanie | el piso | Vivo en un piso en el centro. | Mieszkam w mieszkaniu w centrum.
pokój | la habitación | La habitación es pequeña. | Pokój jest mały.
kuchnia | la cocina | Mi esposa está en la cocina. | Moja żona jest w kuchni.
łazienka | el baño | ¿Dónde está el baño? | Gdzie jest łazienka?
sypialnia | el dormitorio | El dormitorio es grande. | Sypialnia jest duża.
drzwi | la puerta | Cierra la puerta, por favor. | Zamknij drzwi, proszę.
okno | la ventana | ¡Abre la ventana! | Otwórz okno!
stół | la mesa | Las llaves están en la mesa. | Klucze są na stole.
krzesło | la silla | Coge una silla. | Weź krzesło.
łóżko | la cama | Me voy a la cama. | Idę do łóżka.
klucz | la llave | He perdido las llaves. | Zgubiłem klucze.
ogród | el jardín | Los niños juegan en el jardín. | Dzieci bawią się w ogrodzie.
schody | las escaleras | Subo por las escaleras. | Wchodzę schodami.
telefon | el teléfono | El teléfono no funciona. | Telefon nie działa.
"""),
("mia", """
miasto | la ciudad | Madrid es una ciudad muy bonita. | Madryt to bardzo ładne miasto.
ulica | la calle | Vivo en la calle Mayor. | Mieszkam przy ulicy Mayor.
plac | la plaza | Nos vemos en la plaza. | Spotkajmy się na placu.
dworzec | la estación | ¿Dónde está la estación? | Gdzie jest dworzec?
sklep | la tienda | La tienda está cerrada. | Sklep jest zamknięty.
supermarket | el supermercado | Voy al supermercado. | Idę do supermarketu.
apteka | la farmacia | ¿Hay una farmacia cerca? | Czy jest tu w pobliżu apteka?
szpital | el hospital | El hospital está lejos. | Szpital jest daleko.
bank | el banco | El banco abre a las nueve. | Bank otwierają o dziewiątej.
poczta | la oficina de correos | Busco la oficina de correos. | Szukam poczty.
kościół | la iglesia | La iglesia está en el centro. | Kościół jest w centrum.
hotel | el hotel | El hotel está cerca de la playa. | Hotel jest blisko plaży.
restauracja | el restaurante | ¿Conoces un buen restaurante? | Znasz dobrą restaurację?
gdzie jest? | ¿dónde está? | ¿Dónde está el baño? | Gdzie jest łazienka?
w lewo | a la izquierda | Gire a la izquierda en el semáforo. | Proszę skręcić w lewo na światłach.
w prawo | a la derecha | El bar está a la derecha. | Bar jest po prawej.
prosto | todo recto | Siga todo recto. | Proszę jechać cały czas prosto.
blisko | cerca | La estación está cerca. | Dworzec jest blisko.
daleko | lejos | ¿Está lejos de aquí? | Czy to daleko stąd?
tutaj | aquí | Espero aquí. | Czekam tutaj.
tam | allí | El aparcamiento está allí. | Parking jest tam.
skrzyżowanie | el cruce | En el próximo cruce, gire a la derecha. | Na następnym skrzyżowaniu proszę skręcić w prawo.
światła drogowe | el semáforo | El semáforo está en rojo. | Światło jest czerwone.
"""),
("tra", """
samochód | el coche | El coche está en el garaje. | Samochód jest w garażu.
autobus | el autobús | Cojo el autobús número tres. | Jadę autobusem numer trzy.
pociąg | el tren | El tren sale a las nueve. | Pociąg odjeżdża o dziewiątej.
samolot | el avión | El avión llega con retraso. | Samolot jest opóźniony.
lotnisko | el aeropuerto | ¿Cómo llego al aeropuerto? | Jak dojadę na lotnisko?
bilet | el billete | Un billete para Madrid, por favor. | Bilet do Madrytu, proszę.
kierowca | el conductor | El conductor es muy bueno. | Kierowca jest bardzo dobry.
prowadzić samochód | conducir | Conduzco todos los días. | Prowadzę codziennie.
parking | el aparcamiento | ¿Hay un aparcamiento cerca? | Czy jest w pobliżu parking?
benzyna | la gasolina | Lleno de gasolina, por favor. | Do pełna benzyną, proszę.
olej napędowy | el gasóleo | Este coche es de gasóleo. | Ten samochód jeździ na olej napędowy.
stacja benzynowa | la gasolinera | ¿Hay una gasolinera cerca de aquí? | Czy jest tu w pobliżu stacja benzynowa?
autostrada | la autopista | Vamos por la autopista. | Jedziemy autostradą.
korek uliczny | el atasco | Hay un atasco en la autopista. | Na autostradzie jest korek.
koło, opona | la rueda | Tengo una rueda pinchada. | Mam przebitą oponę.
wypadek | el accidente | Ha habido un accidente. | Był wypadek.
podróż | el viaje | ¡Buen viaje! | Szerokiej drogi!
walizka | la maleta | Mi maleta pesa mucho. | Moja walizka jest bardzo ciężka.
odjazd | la salida | La salida es a las ocho. | Odjazd jest o ósmej.
przyjazd | la llegada | La llegada es a las diez. | Przyjazd jest o dziesiątej.
ciężarówka | el camión | El camión es demasiado grande. | Ciężarówka jest za duża.
śmieciarka | el camión de la basura | El camión de la basura pasa los martes. | Śmieciarka przyjeżdża we wtorki.
"""),
("prz", """
duży | grande | La casa es grande. | Dom jest duży.
mały | pequeño | Una habitación pequeña. | Mały pokój.
dobry | bueno | Un buen café. | Dobra kawa.
zły | malo | Hace mal tiempo. | Jest zła pogoda.
ładny | bonito | ¡Qué día tan bonito! | Jaki ładny dzień!
brzydki | feo | El edificio es feo. | Budynek jest brzydki.
nowy | nuevo | Tengo un coche nuevo. | Mam nowy samochód.
stary | viejo | El camión es viejo. | Ciężarówka jest stara.
młody | joven | Mi jefe es joven. | Mój szef jest młody.
drogi | caro | Es demasiado caro. | To za drogie.
tani | barato | Este hotel es barato. | Ten hotel jest tani.
gorąco, o pogodzie | hace calor | Hoy hace calor. | Dzisiaj jest gorąco.
zimny | frío | Hoy hace frío. | Dzisiaj jest zimno.
szybki | rápido | El tren es rápido. | Pociąg jest szybki.
powolny | lento | El tráfico es lento. | Ruch jest powolny.
łatwy | fácil | El español es fácil. | Hiszpański jest łatwy.
trudny | difícil | Es un trabajo difícil. | To trudna praca.
zmęczony | cansado | Hoy estoy muy cansado. | Dzisiaj jestem bardzo zmęczony.
zadowolony | contento | Estoy contento de verte. | Cieszę się, że cię widzę.
chory | enfermo | Mi hijo está enfermo. | Mój syn jest chory.
wolny, niezajęty | libre | ¿Está libre este asiento? | Czy to miejsce jest wolne?
zajęty | ocupado | El baño está ocupado. | Łazienka jest zajęta.
otwarty | abierto | La tienda está abierta. | Sklep jest otwarty.
zamknięty | cerrado | El museo está cerrado los lunes. | Muzeum jest zamknięte w poniedziałki.
pełny | lleno | El depósito está lleno. | Bak jest pełny.
pusty | vacío | El contenedor está vacío. | Kontener jest pusty.
"""),
("zak", """
ile kosztuje? | ¿cuánto cuesta? | ¿Cuánto cuesta esto? | Ile to kosztuje?
chciałbym | quisiera | Quisiera esto, por favor. | Chciałbym to, proszę.
pieniądze | el dinero | No tengo dinero. | Nie mam pieniędzy.
karta płatnicza | la tarjeta | ¿Puedo pagar con tarjeta? | Czy mogę zapłacić kartą?
gotówką | en efectivo | Pago en efectivo. | Płacę gotówką.
paragon | el recibo | Aquí tiene el recibo. | Oto paragon.
kasa | la caja | Se paga en la caja. | Płaci się przy kasie.
zniżka | el descuento | ¿Hay descuento? | Czy jest zniżka?
rozmiar | la talla | ¿Qué talla tiene? | Jaki ma pan rozmiar?
za dużo, zbyt | demasiado | Es demasiado grande. | To jest za duże.
"""),
("pra", """
praca | el trabajo | Voy al trabajo a las ocho. | Idę do pracy o ósmej.
biuro | la oficina | Estoy en la oficina. | Jestem w biurze.
szef | el jefe | El jefe está en una reunión. | Szef jest na spotkaniu.
spotkanie | la reunión | Tengo una reunión a las diez. | Mam spotkanie o dziesiątej.
firma | la empresa | Trabajo en una empresa grande. | Pracuję w dużej firmie.
pracownik | el empleado | La empresa tiene cien empleados. | Firma ma stu pracowników.
e-mail | el correo electrónico | Te mando un correo electrónico. | Wyślę ci maila.
komputer | el ordenador | El ordenador va muy lento. | Komputer działa bardzo wolno.
problem | el problema | ¡No hay problema! | Żaden problem!
zmiana w pracy | el turno | Hoy tengo el turno de noche. | Dzisiaj mam nocną zmianę.
urlop, wakacje | las vacaciones | Me voy de vacaciones en agosto. | W sierpniu jadę na urlop.
odpady | los residuos | Los residuos se recogen por la mañana. | Odpady odbierane są rano.
recykling | el reciclaje | El reciclaje es muy importante. | Recykling jest bardzo ważny.
"""),
]

L = [
("g01", "1. Wymowa – jak czytać po hiszpańsku", """
P Hiszpański czyta się bardzo regularnie. Poznaj kilka różnic w stosunku do polskiego.
P Litera h jest zawsze niema.
T hola, hotel, hablar
P Litera j, a także g przed e oraz i, brzmią jak mocne polskie ch.
T jamón, Juan, gente, girar
P Podwójne l czytamy podobnie do polskiego j.
T llamar, calle, paella
P Litera ñ to polskie ń.
T España, mañana, niño
P C przed e oraz i, a także z, w Hiszpanii wymawiamy jak angielskie th, z językiem między zębami.
T cena, gracias, zapato
P W pozostałych przypadkach c to k. Qu przed e oraz i to też k.
T casa, queso, aquí
P Pojedyncze r jest krótkie, a podwójne r albo r na początku słowa mocno wibruje. Porównaj.
T pero, perro. rápido.
P Litery v i b brzmią niemal tak samo.
T vaso, bueno, vino
P Kreska nad samogłoską pokazuje, którą sylabę akcentujemy.
T café, teléfono, inglés
P Teraz powtarzaj za lektorem.
R Hola, ¿qué tal?
R Me llamo Juan.
R La calle está cerca.
P Koniec wykładu.
"""),
("g02", "2. Rodzajniki i liczba mnoga", """
P Rodzajniki określone w hiszpańskim to el dla rodzaju męskiego i la dla żeńskiego.
T el coche, la casa
P W liczbie mnogiej: los i las.
T los coches, las casas
P Liczbę mnogą tworzymy, dodając s po samogłosce albo es po spółgłosce.
T el tren, los trenes. la calle, las calles.
P Rodzajniki nieokreślone to un i una, a w liczbie mnogiej unos i unas.
T un coche, una casa, unos amigos
P Wyjątek: agua jest rodzaju żeńskiego, ale mówimy el agua, bo słowo zaczyna się od akcentowanego a.
T el agua fría
Q Sprawdź się. Ulice.
T las calles
Q Pociągi.
T los trenes
Q Jakiś dom.
T una casa
P Koniec wykładu.
"""),
("g03", "3. Ser czy estar?", """
P Ser i estar – oba czasowniki znaczą być. Ser opisuje cechy stałe: kim ktoś jest, skąd pochodzi, jaki ma zawód, jaka jest rzecz.
T Soy polaco. Soy ingeniero. La casa es grande.
P Estar opisuje stany chwilowe i położenie.
T Estoy cansado. Estoy en el coche. El café está frío.
P Odmiana ser.
T yo soy, tú eres, él es, nosotros somos, vosotros sois, ellos son
P Odmiana estar.
T yo estoy, tú estás, él está, nosotros estamos, vosotros estáis, ellos están
Q Sprawdź się. Jestem w pracy.
T Estoy en el trabajo.
Q Jestem Polakiem.
T Soy polaco.
Q Kawa jest zimna.
T El café está frío.
P Koniec wykładu.
"""),
("g04", "4. Tener i hay – mieć i jest", """
P Tener znaczy mieć. To czasownik nieregularny.
T yo tengo, tú tienes, él tiene, nosotros tenemos, vosotros tenéis, ellos tienen
T Tengo dos hijos. ¿Tienes tiempo?
P Hiszpanie mają głód, pragnienie, zimno i lata.
T Tengo hambre. Tengo sed. Tengo frío. Tengo treinta años.
P Tener que z bezokolicznikiem znaczy musieć.
T Tengo que trabajar mañana.
P Hay znaczy jest albo są, w sensie: coś się gdzieś znajduje.
T Hay un bar aquí cerca. Hay muchos coches.
Q Sprawdź się. Mam samochód.
T Tengo un coche.
Q Jestem głodny.
T Tengo hambre.
Q Czy jest tu apteka?
T ¿Hay una farmacia aquí?
Q Muszę pracować.
T Tengo que trabajar.
P Koniec wykładu.
"""),
("g05", "5. Czasowniki regularne na -ar", """
P Hiszpańskie czasowniki dzielą się na trzy grupy: ar, er oraz ir. Najliczniejsza jest grupa ar, na przykład hablar, czyli mówić.
T yo hablo, tú hablas, él habla, nosotros hablamos, vosotros habláis, ellos hablan
P Zaimki zwykle pomijamy, bo końcówka mówi, kto działa.
T Hablo español. Trabajamos juntos.
P Tak samo odmieniają się trabajar, comprar, escuchar, llegar i tomar.
T Escucho la radio. Llegamos a las ocho.
Q Sprawdź się. Pracuję w biurze.
T Trabajo en una oficina.
Q Mówisz po angielsku?
T ¿Hablas inglés?
Q Oni kupują chleb.
T Compran pan.
P Koniec wykładu.
"""),
("g06", "6. Czasowniki na -er i -ir", """
P Grupa er: comer, czyli jeść.
T como, comes, come, comemos, coméis, comen
P Grupa ir: vivir, czyli mieszkać.
T vivo, vives, vive, vivimos, vivís, viven
P Końcówki er oraz ir różnią się tylko w formach my i wy.
T Comemos a las dos. Vivimos en Polonia.
P Tak odmieniają się też beber, leer, aprender, escribir i abrir.
T Bebo agua. Leo el periódico.
Q Sprawdź się. Mieszkam w Polsce.
T Vivo en Polonia.
Q Co pijesz?
T ¿Qué bebes?
Q Jemy o drugiej.
T Comemos a las dos.
P Koniec wykładu.
"""),
("g07", "7. Przeczenie i pytania", """
P Przeczenie: no przed czasownikiem.
T No entiendo. Hoy no trabajo.
P Tak jak w polskim, podwójne przeczenie jest poprawne.
T No bebo nunca café. No hay nadie.
P Pytanie zaznaczamy intonacją. W piśmie Hiszpanie stawiają też odwrócony znak zapytania na początku zdania.
T Hablas español. ¿Hablas español?
P Słowa pytające to qué, quién, dónde, cuándo, por qué, cómo i cuánto.
T ¿Dónde vives? ¿Cuándo llegas? ¿Cuánto cuesta?
P Odpowiedź na pytanie dlaczego zaczynamy od porque, pisanego razem.
T ¿Por qué? Porque estoy cansado.
Q Sprawdź się. Nie rozumiem.
T No entiendo.
Q Gdzie pracujesz?
T ¿Dónde trabajas?
Q Kiedy przyjeżdżasz?
T ¿Cuándo llegas?
P Koniec wykładu.
"""),
("g08", "8. Przymiotniki", """
P Przymiotnik zgadza się z rzeczownikiem w rodzaju i liczbie i zwykle stoi po nim.
T un coche rojo, una casa roja, coches rojos, casas rojas
P Przymiotniki zakończone na e albo na spółgłoskę mają tę samą formę dla obu rodzajów.
T un hombre amable, una mujer amable, un examen difícil
P Liczba mnoga: s po samogłosce, es po spółgłosce.
T amables, difíciles
P Bardzo to muy.
T La casa es muy grande.
Q Sprawdź się. Czerwony samochód.
T un coche rojo
Q Nowe domy.
T casas nuevas
Q To jest bardzo drogie.
T Es muy caro.
P Koniec wykładu.
"""),
("g09", "9. Najważniejsze czasowniki nieregularne", """
P Ir, czyli iść albo jechać.
T voy, vas, va, vamos, vais, van
P Hacer, czyli robić.
T hago, haces, hace, hacemos, hacéis, hacen
P W części czasowników samogłoska w temacie się zmienia. Querer, czyli chcieć: e zmienia się w ie.
T quiero, quieres, quiere, queremos, queréis, quieren
P Poder, czyli móc: o zmienia się w ue.
T puedo, puedes, puede, podemos, podéis, pueden
P Venir, czyli przychodzić.
T vengo, vienes, viene, venimos, venís, vienen
T Quiero comer. ¿Puedo entrar? Voy a casa.
Q Sprawdź się. Jadę do domu.
T Voy a casa.
Q Co robisz?
T ¿Qué haces?
Q Czy możemy zapłacić kartą?
T ¿Podemos pagar con tarjeta?
P Koniec wykładu.
"""),
("g10", "10. Me gusta – jak mówić, co lubimy", """
P Lubić po hiszpańsku to gustar, ale konstrukcja jest odwrócona: coś mi się podoba.
T Me gusta el café. Me gusta viajar.
P Gdy lubimy wiele rzeczy: me gustan.
T Me gustan las películas españolas.
P Te gusta to lubisz, le gusta to on albo ona lubi, nos gusta to lubimy.
T ¿Te gusta el vino? Nos gusta el mar.
P Przeczenie: no me gusta.
T No me gusta el café frío.
Q Sprawdź się. Lubię kawę.
T Me gusta el café.
Q Lubisz piłkę nożną?
T ¿Te gusta el fútbol?
Q Nie lubię korków.
T No me gustan los atascos.
P Koniec wykładu.
"""),
("g11", "11. Przyszłość z ir a", """
P Najprostszy sposób, by mówić o przyszłości: ir a i bezokolicznik. To jak polskie zamierzam albo będę.
T Voy a trabajar. Vamos a comer.
T Mañana voy a llamar al cliente. ¿Qué vas a hacer el sábado?
Q Sprawdź się. Zamierzam kupić samochód.
T Voy a comprar un coche.
Q Jutro będziemy pracować.
T Mañana vamos a trabajar.
Q Co będziesz robić w sobotę?
T ¿Qué vas a hacer el sábado?
P Koniec wykładu.
"""),
("g12", "12. Czas przeszły pretérito perfecto", """
P Pretérito perfecto to czas przeszły, którego w Hiszpanii używamy dla wydarzeń z dzisiaj, z tego tygodnia albo bez podanego momentu. Tworzymy go z czasownika haber i imiesłowu.
T he, has, ha, hemos, habéis, han
P Imiesłów: ar zmienia się w ado, a er oraz ir w ido.
T hablar, hablado. comer, comido. vivir, vivido.
T Hoy he trabajado mucho. ¿Has comido?
P Częste imiesłowy nieregularne to hecho, dicho, visto, escrito i vuelto.
T ¿Qué has hecho? He visto a Carlos.
Q Sprawdź się. Dzisiaj dużo pracowałem.
T Hoy he trabajado mucho.
Q Zjedliście?
T ¿Habéis comido?
Q Co zrobiłeś?
T ¿Qué has hecho?
P Koniec wykładu.
"""),
]

levels = {k: "A1" for k, _ in T}
lectures = [parse_lecture(i, t, txt, "es") for i, t, txt in L]
write("es", "Hiszpański", "es-ES", add_number_accepts(parse_cards("es", T, levels)), lectures, sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../app/src/main/assets/courses"))
