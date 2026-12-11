![Build](https://github.com/kitty365/cylo/actions/workflows/ci-badge.yml/badge.svg)
![Coverage](.github/badges/jacoco.svg)
![Branches](.github/badges/branches.svg)

# Cylo
Dein achtsamer Zyklusbegleiter

**Live Demo:** [cylo.onrender.com](https://cylo.onrender.com)
**Repository:** [github.com/kitty365/cylo-public](https://github.com/kitty365/cylo-public)

# Inhaltsverzeichnis
- [Einleitung](#einleitung)
    - [Explore-Board](#explore-board)
    - [Create-Board](#create-board)
    - [Evaluate-Board](#evaluate-board)
    - [Diskussion Feedback Pitch](#diskussion-feedback-pitch)
- [Anforderungen](#anforderungen)
    - [Use-Case Diagramm](#use-case-diagramm)
    - [Use-Case Beschreibung](#use-case-beschreibung)
    - [Fachliches Datenmodell](#fachliches-datenmodell)
    - [Erläuterungen zum Datenmodell](#erläuterungen-zum-datenmodell)
    - [Zustandsdiagramm](#zustandsdiagramm)
    - [UI-Mockup](#ui-mockup)
- [Implementation](#implementation)
    - [Frontend](#frontend)
    - [KI-Funktionen](#ki-funktionen)
- [Fazit](#fazit)
    - [Stand der Implementation](#stand-der-implementation)
    
# Einleitung
Cylo ist eine innovative Web-Applikation, die entwickelt wurde, um Menschen bei der Nachverfolgung und dem Verständnis ihres Menstruationszyklus zu unterstützen. In einer Zeit, in der natürliche Verhütungsmethoden immer beliebter werden und das Bewusstsein für körperliche Gesundheit steigt, bietet Cylo nicht nur Tracking-Funktionalitäten, sondern auch eine Community-Plattform und KI-gestützte Empfehlungen.
Die Anwendung richtet sich an zwei Hauptnutzergruppen: Personen, die ihren Zyklus tracken möchten, und Personen, die keinen Zyklus tracken, aber ihre Freunde und Partner besser verstehen und unterstützen wollen. Cylo soll dazu beitragen, das Thema Menstruationszyklus zu enttabuisieren und ein offenes Gespräch zu fördern.

## Explore-Board
Während der Explorationsphase wurden verschiedene Aspekte des Themas untersucht. Besonders hervorzuheben sind folgende Erkenntnisse:

### TRENDS & TECHNOLOGIE

- Es ist ein verstärkter Trend vorhanden, natürlich zu verhüten.
- Es gibt zwar Zyklus-Log App's aber keine, von denen man KI-generierte, abgestimmte Inputs über Ernährung und oder Sport erhält weder noch sich verbinden kann mit Gleichgesinnten.
- Mit Uhren, oder Temperaturmesser könnte sich die App verbinden lassen und direkt eine Temeperatur-Messung gespeichert werden. 
- Menschen wollen Statistiken über sich selbst, der Gesundheitstrend ist im vollen Gange. 
- Trend, dass auch Männer offen sind für solche Themen und aber auch, dass Frauen sich nicht mehr verstecken. 
- In Fribourg, gibt es sogar "Menstruationsurlaub" für wenn eine Frau ihre Tage hat. Die Gesellschaft wird offener.
- In Social Media ist es längst kein Tabu-Thema mehr.

### POTENTIELLE PARTNER & WETTBEWERB

- Staatliche Gesundheitsförderungsprogramme könnten die App als präventives Gesundheitsinstrument unterstützen
- Krankenkassen, da natürliche Verhütungsmethoden möglicherweise langfristige gesundheitliche Vorteile bieten können im Vergleich zu den hormonellen MEthoden mit teils unklasen und aber auch schwerweigenden Nebewirkungen... + Förderung eines gesundes Lebesnstil -> Sport, Ernährung und Wohlbefinden...
- Wettbewerber sind bestehende Zyklus-Apps, die schon viele User haben. User, die auch schon seit Jahren ihren Zyklus eintragen zu animieren auf eine neue App zu wechseln ist eine Herausforderung.
- Partnerschaften mit bestehenden Apps eingehen und Teile dieser Idee als Erweiterungen anbieten. 

### FAKTEN
> Fakten ist gewissermassen unser Joker. Hier steht alles, was sich in den anderen Feldern nicht einordnen lässt, aber irgendwie mit unserem Recherchethema zu tun hat.

- Der weibliche Zyklus beeinflusst nicht nur die Fruchtbarkeit, sondern auch das allgemeine Wohlbefinden, die Leistungsfähigkeit und die emotionale Stimmung.
- Viele Frauen haben wenig Wissen über die verschiedenen Zyklusphasen und deren Auswirkungen.
- Hormonelle Verhütung kann Nebenwirkungen wie Stimmungsschwankungen, Gewichtszunahme oder Libidoverlust haben.

### POTENZIALFELDER
> Unter Potentialfelder notieren wir wiederkehrende Themenschwerpunkte, die unsere User beschäftigen. Diese sind erste Hinweise auf konkrete Bedürfnisse und entpuppen sich oftmals als Vorstufe von Ideen, die wir später mithilfe des CREATE-Moduls und seiner Methoden herausarbeiten können.

- Natürliche Verhütung wird bei den Jungen ein immer weiterverbreitetes Thema. Sie sind sich den starken Nebenwirkungen bewusst und wollen andere Möglichkeiten.
- Die Aufklärung über den weiblichen Zyklus ist noch lange nicht vollendet, weder wie wir untereinander egal ob Mann oder Frau mit diesem Thema umgehen können. 
- Männer stärker in das Thema einbeziehen, um mehr Verständnis und Unterstützung zu fördern.
- Möglichkeit, Zyklusdaten mit medizinischem Fachpersonal zu teilen, um gesundheitliche Probleme frühzeitig zu erkennen.
- Individualisierung!! Alle mögen es persönlich. Jeder Zyklus ist anders, GPT hat da grosses Potenzial über die Zeit Muster zu erkennen

### USER
> Enthält die Merkmale unseren künftigen Usern. Da die Informationen in diesem Bereich eng mit unseren Notizen in den Feldern Erkenntnisse, Bedürfnisse und Touchpoints zusammenhängen, teilen sich diese vier Rubriken den größten Abschnitt des EXPLORE-Moduls.

- Eigentlich alle Menschen aber es gibt wie 2 Arten von Benutzer

Beide können:
- Profile von Freunden sehen, sich mit ihnen verbinden
- Communities erstellen, beitreten, löschen
- In Communities interagieren und "posten"
- Tipps von GPT erhalten, wie sie ihre Freunde unterstützen können.

- User, die ihren Zyklus eintragen wollen:
    - Haben Übersicht über ihren Zyklus (Tag und welche Phase)
    - Bekommen Tipps von GPT über Ernährung und Aktivitäten
    - Können Status "posten"
- User, die keinen Zyklus eintragen wollen aber connecten.
    - Haben Basic Profil ohne weiteren Funktionen

### BEDÜRFNISSE
> Was wir unter Bedürfnisse notieren, müssen wir mit unserer Innovation (auf)lösen. Die Kombination von User und Bedürfnis ist der Fixpunkt für die Entwicklung von neuen digitalen Produkten und Services.

- Seinen Zyklus kennenzulernen und verstehen. 
- Mit Freunden über den Zyklus reden können, Tabu-Thema normalisieren.

### ERKENNTNISSE
> Enthält Informationen, die sowohl die physische als auch die emotionale Lebenswelt unserer User betreffen. Hier notieren wir auch passende Analogien, die uns eine neue Perspektive für unser Recherchethema ermöglichen. Oder Analogien, die unsere Empathie für das Recherchethema vertiefen.

- Viele Frauen wissen gar nicht wo anfangen oder wurden nie ausreichend über ihren Zyklus informiert.
- Es gibt einen starken Wunsch nach Austausch mit Gleichgesinnten, um Erfahrungen zu teilen und voneinander zu lernen. Dies fällt einem allenfalls auch einfacher in einem Forum, man kann einen Schritt zurücktreten und muss dem Gegenüber nicht in die Augen schauen aber trotzdem weiss man mehr Bescheid voneinander, was langfristig angenehmer wird.
- Männer sind oft unsicher, wie sie Frauen während des Zyklus unterstützen können, würden aber gerne mehr wissen.
- Zyklus-Tracking ist oft mühsam und wird nicht konsequent durchgezogen – Automatisierung könnte helfen.

### TOUCHPOINTS
> Listet die Berührungspunkte auf, die User mit einem Service oder Produkt haben.

- Mobile App (Hauptplattform für Tracking und Community-Interaktion).
- Social Media (Aufklärung, Community-Aufbau, Erfahrungsberichte).
- Wearables (Synchronisierung mit Smartwatches, Temperaturmessern etc.).
- Gesundheitsblogs und Podcasts (Experteninterviews, Tipps und Erfahrungsberichte).
- Arztpraxen und Hebammen (Beratung zu natürlicher Verhütung und Zyklusgesundheit).

### WIE KÖNNEN WIR?
> Aus den Informationen über User, Bedürfnisse, Erkenntnisse und Touchpoints entwickeln wir eine Wie-können wir- Frage, die ein ungelöstes Problem für User beschreibt.

- Wie können wir den Zyklus und seine Auswirkungen für Frauen und ihre Partner/Freunde verständlicher machen?
- Wie können wir eine Community schaffen, in der sich Frauen und Männer über den Zyklus austauschen können, ohne Scham oder Tabus?
- Wie können wir den Gesundheits- und Wellbeing-Aspekt in die natürliche Verhütung integrieren?
- Wie können wir User dazu motivieren, langfristig dranzubleiben und ihre Daten regelmässig zu pflegen?
- Wie können wir das Thema Zyklus auch zu einem Potenzial machen? 
- Wie können wir Frauen ihren Alltag erleichtern, anhanddessen, dass sie über ihren Zyklus Bescheid wissen?

## Create-Board
### IDEEN-BESCHREIBUNG
> Kern unserer Idee. Sie sollte sich auf einen klaren Anwendungsfall fokussieren und diesen beschreiben.

- Die Idee ist, dass eine Frau ihren Zyklus, wie auch ihre damit verbunden Gefühlen tracken kann. GPT soll ihr dementsprechend Tipps oder motivierende/informative Inputs bezüglich Sport, Aktivitäten und Ernährung geben. Eine Community soll in der App helfen, seinem Zyklus anhand anderen Erfahrungsberichten näher zu kommen. Man kann sich mit Freunden verbinden und bei Bedarf sehen, in welcher Phase sich diese befinden. Ein weiterer User (meist ein Mann), der sein Zyklus nicht tracken kann/möchte hat die Möglichkeit, den Zyklus seiner Freundinnen besser zu verstehen und ebenfalls von GPT Inputs zu erhalten.

### ADRESSIERTE NUTZER
> Details und Besonderheiten zu den NutzerInnen auf, für die wir unsere Lösungsidee entwickeln.

1. Personen, die ihren Zyklus tracken möchten (meist Frauen)
    - Erhalten eine detaillierte Übersicht über ihre aktuelle Zyklusphase.
    - Bekommen GPT Tipps zu Ernährung, Sport und Aktivitäten.
    - Können ihren Status teilen und Erfahrungen in einer Community austauschen.
2. Personen, die keinen Zyklus tracken (meist Männer oder nicht menstruierende Personen)
    - Haben ein Basisprofil ohne Tracking-Funktionen.
    - Können sich mit Freunden verbinden und deren Zyklusphase einsehen.
    - Erhalten GPT-gestützte Inputs, um ihre Freundinnen besser zu verstehen und zu unterstützen.


### ADRESSIERTE BEDÜRFNISSE
> Bedürfnisse der NutzerInnen, die wir mit unserer Idee erfüllen wollen.

- Zyklus verstehen und bewusst erleben. User möchten ihren Zyklus und die damit verbundenen körperlichen und emotionalen Veränderungen besser nachvollziehen.
- Personalisierte Unterstützung. Individuelle Tipps zu Ernährung, Sport und Aktivitäten je nach Zyklusphase helfen, sich wohler zu fühlen.
- Austausch und Community. Das Bedürfnis, sich mit anderen auszutauschen, Erfahrungsberichte zu lesen und sich verstanden zu fühlen.
- Enttabuisierung und Akzeptanz. Frauen wollen offen über ihren Zyklus sprechen können, ohne Scham oder gesellschaftliche Stigmatisierung.
- Unterstützung durch das Umfeld. Männer und nicht menstruierende Personen möchten lernen, den Zyklus ihrer Freundinnen besser zu verstehen und unterstützend zu agieren.
- Alltagsintegration und Einfachheit. Die App soll einfach nutzbar sein und sich mühelos in den Alltag integrieren lassen, ohne zusätzlichen Stress zu erzeugen.

### PROBLEME
> Ein bis drei drängendsten Probleme, die mit diesen Bedürfnissen zu tun haben.

- Das mangelnde Wissen und Bewusstsein. Viele Frauen wissen nicht wo anfangen oder wie ein Zyklus überhaupt aufgebaut ist. Der Zusammenhang eines Zyklus mit dem Wohlbefinden, der körperlichen wie auch mentaler Kraft einer Frau versteht die Mehrheit nicht. (weder Mann noch Frau)
- Frauen erhalten wenig bis keine Externe Unterstützung und Verständnis, weder ist das Thema normalisiert.
- Zyklus tracken kann sich mühsam anfühlen und in den meisten Apps werden nur die Basics übermittelt und diese werden nicht zeitgemäss aktualisiert.

### IDEENPOTENZIAL
Mehrwert: Mückenstich vs. Hai-Attacke

🔵🔵🔵🔵🔵🔵⚪️⚪️⚪️⚪️

Die Idee bietet echten Mehrwert für Frauen, die ihren Zyklus besser verstehen wollen. Es ist ein wichtiges Thema, aber für viele nicht sofort lebensbedrohlich oder akut. Die App hat jedoch Potenzial, das Wohlbefinden zu steigern.

Übertragbarkeit: Robinson Crusoe vs. die Welt

🔵🔵🔵🔵🔵⚪️⚪️⚪️⚪️⚪️

Das Konzept ist spezifisch für Frauen, aber die Möglichkeit, auch Männer einzubeziehen, erhöht die Übertragbarkeit. Es könnte in verschiedenen Kontexten angewendet werden, bleibt aber in erster Linie eine Lösung für einen bestimmten Personenkreis.

Machbarkeit: Hammer vs. Raumschiff

🔵🔵🔵🔵🔵🔵🔵⚪️⚪️⚪️

Die Umsetzung ist relativ machbar. Es können bestehende Technologien genutzt werden, aber komplexere Funktionen erfordern mehr Entwicklungsaufwand. Es bleibt jedoch eine realisierbare Softwarelösung.

### DAS WOW
> Detail unserer Lösungsidee, für das wir in der Presse gefeiert werden wollen.

- Die App revolutioniert das Zyklustracking, indem sie nicht nur datenbasiert funktioniert, sondern durch KI personalisierte Empfehlungen zu Sport, Ernährung und Wohlbefinden gibt – alles in einer interaktiven, unterstützenden Community. Wir normalisieren den Zyklus, indem wir auch Männer und nicht menstruierende Personen einbinden.

### HIGH-LEVEL-KONZEPT
> Eine griffige Analogie, mit der wir unsere Lösungsidee beschreiben könnten.

- Die App ist wie ein digitales Tagebuch für den Zyklus, das nicht nur dokumentiert, sondern mitdenkt – mit personalisierten Tipps, Unterstützung aus der Community und einem offenen Austausch für alle.

### WERTVERSPRECHEN
> Unsere Lösungshypothese. Sie ist die Synthese aus Idee, NutzerIn, Bedürfnis und Ideenpotenzial. Und sie ist unsere Antwort auf die Wie-können-wir-Frage aus den EXPLORE-BOARD.

- Unsere App hilft menstruierenden Menschen, ihren Zyklus bewusst zu erleben, sich durch KI-gestützte Empfehlungen gesünder, ausgewogener und verstanden zu fühlen und mit Gleichgesinnten auszutauschen. Gleichzeitig ermöglicht sie es nicht menstruierenden Personen, den Zyklus ihrer Freundinnen besser zu verstehen und unterstützend zu agieren – für mehr Wissen, Akzeptanz und Wohlbefinden im Alltag.

## Evaluate-Board
### KANÄLE
> Vertriebs- und Marketingkanäle, über welche die NutzerInnen erreicht werden sollen. Beispiel: TikTok, E-Mail, Flyer etc.

- Social Media, Werbung auf Insta, TikTok, YouTube
- Influencer, so Koorperationen machen
- App Store pushen bei Keywords
- Klassische Plakate, (in Schulen beispielsweise)

### UNFAIRER VORTEIL
> Faktoren der Lösung, die nur schwer oder gar nicht kopierbar sind. Diese Faktoren machen es schwierig, ein Konkurrenzprodukt deiner Lösung zu lancieren. 

- Personalisierte KI zum Zyklus
- Eine Community über Zyklus, hat eigetnlich keine App.
- Das Verknüpfen mit Freunden. Das wirklich Freunde gegenseitig ihre Zyklen sehen können. + dazu dann Prompts bekommen.
(- Sicherheit -> wir geben nichts an Drittanbieter weiter.)

### KPI
> Messgrössen, mit denen sich der Erfolg deiner Lösung messen lässt. Beispiele: Anzahl Verkäufe, Anzahl Kunden, Anzahl Transaktionen, Umsatz...

- App Downloads
- Aktive Nutzer
- Retention Rate 
- Nutzer Statistiken, wie sich die Kunden auf der App verhalten, wie lange sie darauf verbringen / wie oft
- Bewertungen im App Store
- Umfragen nach Test Usern

### EINNAHMEQUELLEN
> Wie mit deiner Lösung Geld verdient werden soll. Wo und durch wen werden Einnahmen generiert? Hinweis: die Einnahmen müssen nicht unbedingt von den NutzerInnen stammen. Es kann auch eine Trägerschaft wie z.B. ein Verein mit Mitgliederbeiträgen, Spenden oder ähnlichem gewählt werden.
1. Freemium-Modell + In-App Käufe

Kostenlose Grundfunktionen: App ausprobieren ohne Hürden.
Premium-Abo: Zugang zu personalisierten KI-Analysen und individuellen Ernährungs- sowie Trainingsplänen.
In-App Käufe: Personalisierte Pläne passend zu Zyklusphasen für Gesundheit und Fitness.

2. Partnerschaften und Sponsoring

Markenkooperationen: Zusammenarbeit mit Sportmarken und Nahrungsergänzungsherstellern.
Werbung und Produktplatzierungen: Relevante Marken innerhalb der App.

3. Events und Community

Zyklusspezifische Webinare: Online-Workshops und Events rund um Fitness und Gesundheit.
Exklusive Inhalte: Premium-Videos und interaktive Workshops gegen Gebühr oder im Abo.

## Diskussion Feedback Pitch
Das erhaltene Feedback aus dem Pitch hat mir verdeutlicht, dass insbesondere mein Finanzierungskonzept bisher noch nicht ausreichend durchdacht war. Die Frage, woher konkret Einnahmen generiert werden sollen, blieb offen und wäre noch suaber auszuarbeiten.
Ein weiterer zentraler Punkt aus dem Feedback betraf das Thema Datenschutz und Vertrauen. Gerade bei einer Anwendung mit sensiblen Gesundheitsdaten ist es entscheidend, dass User sich sicher fühlen und genau wissen, wie ihre Daten verarbeitet werden. Das Vertrauen der User bildet somit eine essenzielle Grundlage für den Erfolg der App und wäre künftig einen wichtiger Fokus.

# Anforderungen
## Use-Case Diagramm
![UseCaseDiagram](/doc/UseCase.svg)

## Use-Case Beschreibung

>### Zyklus anlegen
| Attribut           | Beschreibung                                                                 |
|--------------------|------------------------------------------------------------------------------|
| **Use Case ID**    | UC1                                                                          |
| **Titel**          | Zyklus anlegen                                                               |
| **Akteure**        | User                                                                         |
| **Vorbedingungen** | Der User ist eingeloggt und hat keinen aktiven Zyklus                        |
| **Nachbedingungen**| Ein neuer Zyklus mit Startdatum und Länge wurde gespeichert                 |
| **Standardablauf**         | 1. User klickt auf „Zyklus anlegen“<br>2. System fragt Startdatum <br>3. User gibt Datum in Kalender an<br>4. System speichert den Zyklus und setzt ihn als "CURRENT" (Laufend) |
| **Data Definitions** | Startdatum (LocalDate), UserID (String)                                 |


>### Im Forum Beitrag erfassen
| Attribut           | Beschreibung                                                                 |
|--------------------|------------------------------------------------------------------------------|
| **Use Case ID**    | UC2                                                                          |
| **Titel**          | Beitrag erfassen                                                             |
| **Akteure**        | User                                                                         |
| **Vorbedingungen** | User ist eingeloggt und befindet sich im Forumbereich                        |
| **Nachbedingungen**| Ein neuer Beitrag wurde im Forum gespeichert und ist sichtbar               |
| **Standardablauf**         | 1. User klickt ins Textfeld<br>2. User gibt seinen Text ein<br>3. User klickt auf "Posten"<br>4. System speichert Beitrag mit User-ID, Zyklusphase, Zyklustag und Datum <br>5. Beitrag erscheint in Forum-Übersicht |
| **Ausnahmen**      | - Bei leerem Textfeld wird kein Beitrag erstellt. |
| **Data Definitions** | Text (String), UserID (String), Zyklusphase (Enum), Zyklustag (Integer), Datum (String) |

>### Tipp des Tages anzeigen & mit GPT chatten 
| Attribut       |      Beschreibung                                                                                                           
-----------------|------------------------------------------------------------------------|
| **Use Case ID**      | UC3                                                                        |
| **Titel**            | Tipp des Tages anzeigen & mit GPT chatten                                |
| **Akteure**          | User, System GPT                                    |
| **Vorbedingungen**   | User ist eingeloggt und hat mindestens einen aktiven Zyklus und Logdaten vorhanden                 |
| **Nachbedingungen**  | Individuelle Tipps wurde angezeigt und/oder ein Chat mit GPT wurde gestartet                     |
| **Standardablauf**           | 1. User klickt auf „Tipps*  <br>2. System analysiert Zyklusphase und Logdaten  <br>3. GPT generiert 3 Tipps und zeigt sie an  <br>4. (Optional) User klickt auf „Mit GPT chatten“  <br>5. GPT beantwortet individuelle Fragen zur aktuellen Phase |
| **Ausnahmen**        | - Wenn kein Zyklus vorhanden, erschienen keine Tipps.        |
| **Data Definitions** | Input: UserID (String), Zyklusphase (Enum), Logdaten <br>Output: Tipp (Text), GPT-Antwort (Text)            |


>### Freunde finden und folgen
| Attribut           | Beschreibung                                                                                      |
|--------------------|---------------------------------------------------------------------------------------------------|
| **Use Case ID**    | UC4                                                                                              |
| **Titel**          | Freunde finden und folgen                                                                         |
| **Akteure**        | User                                                                                              |
| **Vorbedingungen** | User ist eingeloggt                                                                               |
| **Nachbedingungen**| Eine neue Freundschaftsanfrage wurde gesendet oder 2 User folgen sich gegenseitig erfolgreich     |
| **Standardablauf**         | 1. User gibt Namen/Nickname in Suchfeld ein<br>2. System zeigt passende Suchergebnisse<br>3. User klickt auf „Folgen“<br>4. System speichert Beziehung (z. B. folgt, angefragt)<br>5. Ziel-User erhält Freundschaftsanfrage, kann Anfrage annehmen |
| **Ausnahmen**      | - User kann sich nicht selbst folgen. |
| **Data Definitions** | Suchbegriff (String), UserID (String), TargetUserID (String),  |

>### Status setzen
| Attribut             | Beschreibung                                                                                                            |
|----------------------|-------------------------------------------------------------------------------------------------------------------------|
| **Use Case ID**      | UC5                                                                                                                     |
| **Titel**            | Status setzen                                                                                                           |
| **Akteure**          | User                                                                                                                    |
| **Vorbedingungen**   | User ist eingeloggt und hat ein Profil                                         |
| **Nachbedingungen**  | Der neue Status wurde im Profil gespeichert und ist für andere sichtbar                                                 |
| **Standardablauf**           | 1. User navigiert zum eigenen Profil <br>2. User gibt neuen Status ein <br>3. System speichert und zeigt den neuen Status |
| **Data Definitions** | Input: UserID (String), Status (String) <br>Output: Bestätigung, aktualisierter Status                              |

>### Beiträge löschen & Nutzerübersicht     
| Attribut          | Beschreibung                       |
|----------------------|-------------------------------------------------------------------------------------------------------------|
| **Use Case ID**      | UC7                                                                           |
| **Titel**            | Admin-Funktion – Beiträge löschen & Nutzerübersicht                                                             |
| **Akteure**          | Admin                                                                                                  |
| **Vorbedingungen**   | Admin ist eingeloggt                                                  |
| **Nachbedingungen**  | Ein Beitrag wurde gelöscht                  |
| **Standardablauf**           | 1. Admin loggt sich ein <br>2. System zeigt alle Nutzer und Beiträge <br>3. Admin klickt auf „Löschen“ bei betroffenem Beitrag<br>4. System entfernt Beitrag aus Datenbank <br>5. Admin kann durch Nutzerliste scrollen |
| **Ausnahmen**        | - Kein Admin-Login: Zugriff verweigert <br>- Beitrag bereits gelöscht: Fehlermeldung                             |
| **Data Definitions** | Input: BeitragID (String), UserID (String) <br>Output: Bestätigung der Löschung, Nutzerliste                   |

## Fachliches Datenmodell 
![Datenmodell](/doc/ER.svg)


## Erläuterungen zum Datenmodell 

>### Entitäten und Attribute
| Entität       | Attribute                                                                                              |
|--------------|---------------------------------------------------------------------------------------------------------|
| **User**     | Name, Nickname, E-Mail, Profilbild, Status, Passwort                                                |
| **Zyklus**   | Start-Datum, Zykluslänge, Zyklus-Status, Momentane Phase                                 |
| **Log**      | Start-Datum, Zykluslänge, Zyklus-Phase, EnergieLevel, Moods, Aktivität, Gedanken                   |
| **Tipp**     | Text, Kategorie, Datum, Zyklus-Tag, Zyklus-Phase                                           |
| **Content**  | Text, Datum, Zyklus-Tag, Zyklus-Phase, Nickname                                        |
| **Kommentar**| Vererbt von Content                                                                          |
| **Forumsbeitrag** | Vererbt von Content                                                                   |
| **Admin**    | E-Mail & Passwort                                                                            |

>### Beziehungen
| Beziehung                             | Beschreibung                                                                 |
|--------------------------------------|------------------------------------------------------------------------------|
| User erstellt Zyklus                 | 1:N Beziehung – ein User kann mehrere Zyklen erstellen                       |
| Zyklus beinhaltet Log                | 1:N Beziehung – ein Zyklus enthält mehrere Logs                              |
| User erhält Tipp                     | 1:N Beziehung – ein User erhält mehrere Tipps                                |
| User erstellt Content                | 1:N Beziehung – ein User kann viele Inhalte (Posts, Kommentare) erstellen    |
| Admin kann Content löschen           | 1:N Beziehung – ein Admin kann beliebige Inhalte löschen                     |
| Content is-a Kommentar/Forumsbeitrag | Vererbung – Content ist entweder ein Kommentar oder ein Forumsbeitrag        |
| Forumsbeitrag enthält Kommentar      | 1:N Beziehung – ein Beitrag enthält mehrere Kommentare                       |
| User folgt User                      | N:M Beziehung – User können sich gegenseitig folgen                          |

## Zustandsdiagramm
![Zustandsdiagramm](/doc/Zyklus_Zustand.svg)

## UI-Mockup 
> Mockup oder Skizze des UIs

# Implementation
## Frontend
> Beschreibung des Frontends mit Screenshots der fertigen Applikation. Alle Teile des GUIs, die bewertet werden sollen, müssen abgebildet sein.

## KI-Funktionen
> Aufgaben und Funktionen des eingebundenen KI-Modells.

Das integrierte KI-Modell (GPT-basiert) unterstützt die Nutzerinnen in Cylo mit personalisierten Inhalten rund um den Zyklus. Zu den zentralen Funktionen gehören:
Tipp des Tages: Die KI analysiert die aktuelle Zyklusphase und gespeicherte Logdaten (z. B. Stimmung, Energielevel) und gibt einen passenden, alltagstauglichen Tipp.
Mehrere Tipps nach Kategorie: Nutzerinnen können zusätzlich gezielte Empfehlungen zu Kategorien wie Ernährung, Bewegung oder Achtsamkeit abrufen.
Interaktive Chatfunktion: Über einen KI-Chat können Fragen gestellt werden, z. B. zu Beschwerden oder Bedürfnissen, wobei die Antworten individuell auf die Zyklusphase abgestimmt sind.
Die KI sorgt so für ein persönliches, unterstützendes und zyklusgerechtes Nutzungserlebnis.

# Fazit
Insgesamt bin ich mit dem bisherigen Stand meines Projekts sehr zufrieden. Natürlich gibt es immer Verbesserungspotenzial, und nicht alles konnte in der Tiefe umgesetzt werden, wie ursprünglich geplant – gerade Themen wie Admin-Funktionalitäten oder Freundschaftslogik rückten stellenweise etwas in den Hintergrund. Dennoch bin ich mit dem entstandenen Mockup sehr glücklich. Die Entwicklung war spannend und lehrreich, insbesondere im Zusammenspiel zwischen Frontend, Backend und KI-Komponenten. Ich konnte wertvolle Erfahrungen sammeln und wichtige Erkenntnisse gewinnen, die ich in künftige Projekte mitnehmen werde.

## Stand der Implementation
> Stand der Implementation, nächste Schritte (mit Referenz auf den Backlog).
Eigentlich schon sehr weit aber was noch am ehesten fehlt ist eine noch stärkere Verbindung zu Freunden und eben dann auch zu Partner. Im jetzigen Stand konnte ich vorallem die impelemntiereung GPT sehr gut miteinbinden, jedoch fehlt noch, das mit dem Partner, dass dieser dann auch Tipps bekommt, bezüglich seiner Partnerin.

Auf der Startseite fehlt ausserdem, dass das Froum un die Freunde korrekt geladen werden, dazu hatte ich leider keine Zeit mehr. 