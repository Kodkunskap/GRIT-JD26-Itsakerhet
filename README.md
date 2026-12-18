# GRIT-JD26 – IT-säkerhet

Kodexempel och övningar till kursen i IT-säkerhet för JD26. Varje mapp är ett eget
Maven-projekt som du öppnar och kör separat.

## Innehåll

| Projekt | Ämne | Vad du gör |
|---|---|---|
| [`SqlInjection`](SqlInjection) | SQL-injektion (övning 2.2) | Utnyttjar en sårbar inloggning och skriver sedan om den så att den blir säker. |
| [`BruteForce`](BruteForce) | Knäcka lösenord | Skriver en lösenordslista och testar den mot kursens övningssajt. |
| [`JWT_Demo`](JWT_Demo) | JWT, SBOM och sårbara beroenden | Gör klart verifieringen av JWT-token och skannar projektets beroenden. |

Leta efter kommentarer som börjar med **`Att fixa`** – där finns det du ska göra.

## Förberedelser

Du behöver:

- **JDK 25** (projekten är satta till Java 25)
- **Maven 3.9+** – eller använd IntelliJ IDEA, som har Maven inbyggt
- **Git**
- För `JWT_Demo`: en servletcontainer med stöd för Jakarta Servlet 6.1, till exempel **Tomcat 11**, samt **Postman** (eller `curl`)

Hämta repot:

```bash
git clone <repo-url>
cd GRIT-JD26-Itsakerhet
```

Öppna sedan den projektmapp du ska jobba med (inte hela repot) i IntelliJ, så hittas `pom.xml` direkt.

Du kan köra de olika projekten med hjälp av maven (mvn) alternativt att du öppnar och kör projekt via intellij. 

---

## SqlInjection

En enkel konsolinloggning mot en H2-databas som körs i minnet – ingen databasserver behövs.
Programmet skriver ut den SQL-fråga som körs (`[DEBUG] SQL: ...`), så att du kan se vad som händer med din inmatning.

**Kör:** starta `se.apiva.App` i IntelliJ, eller från terminalen:

```bash
cd SqlInjection
mvn compile exec:java -Dexec.mainClass=se.apiva.App
```

**Uppgift:**

1. Försök logga in utan att känna till något lösenord genom att skriva SQL i inmatningsfälten. Titta på debugutskriften – varför fungerar det?
2. Skriv om metoden `login` så att den använder `PreparedStatement` med parametrar (`?`).
3. Testa din attack igen och kontrollera att den inte längre fungerar, men att vanlig inloggning gör det.

> Lösenorden lagras i klartext i exemplet för enkelhetens skull. Gör aldrig så i riktiga system.

## BruteForce

En klient som skickar inloggningsförsök, ett lösenord i taget, till kursens övningssajt
`https://hackme.apiva.se`.

**Uppgift:**

1. Fyll i `src/main/resources/passwords.txt` med lösenord att testa – ett per rad. Fundera på vad du vet om användaren och hur människor brukar välja lösenord.
2. Kör `se.apiva.App` och studera svaren från servern.
3. Diskutera: vilka skydd hade gjort attacken svårare (rate limiting, kontolåsning, MFA, lösenordspolicy …)?

```bash
cd BruteForce
mvn compile exec:java -Dexec.mainClass=se.apiva.App
```

> **Viktigt:** Ta inte bort fördröjningen (`DELAY_MS`) mellan försöken, och kör bara klienten mot
> kursens övningssajt. Att testa lösenord mot system du inte har tillstånd att testa är dataintrång
> (BrB 4 kap. 9 c §).

## JWT_Demo

Ett litet REST-API (`GET /api/hello`) som skyddas av ett servletfilter. Filtret kräver en giltig
JWT i headern `Authorization: Bearer <token>`.

**Uppgift 1 – gör klart verifieringen**

I `security/JwtVerifier.java` finns två ställen markerade `Att fixa`:

1. Skapa en `JwtParser` som verifierar signaturen med nyckeln och kräver rätt `issuer` och `audience`.
2. Använd parsern för att läsa ut `Claims` ur tokenet.

Tips: läs dokumentationen för biblioteket [JJWT](https://github.com/jwtk/jjwt).

**Uppgift 2 – testa**

1. Bygg projektet (`./mvnw package`) och driftsätt `target/JWT_Demo-1.0-SNAPSHOT.war` i Tomcat (eller kör via IntelliJ med en Tomcat-konfiguration).
2. Skapa ett HS256-token på [jwt.io](https://jwt.io) med exempel-payloaden och hemligheten som finns i `JwtAuthFilter.java`.
3. Anropa API:t från Postman eller `curl`:

   ```bash
   curl -H "Authorization: Bearer <ditt-token>" http://localhost:8080/JWT_Demo-1.0-SNAPSHOT/api/hello
   ```

4. Prova att ändra något i tokenet (t.ex. `sub`, `aud` eller `exp`) eller signera med fel hemlighet. Får du `401 Unauthorized`?

**Uppgift 3 – SBOM och sårbarhetsskanning**

```bash
cd JWT_Demo
./mvnw package                      # skapar en SBOM i target/bom.json (CycloneDX)
./mvnw dependency-check:check       # skannar beroenden, rapport i target/dependency-check-report.html
```

- Första skanningen laddar ner NVD-databasen och kan ta lång tid. Skaffa en gratis
  [NVD API-nyckel](https://nvd.nist.gov/developers/request-an-api-key) och lägg den i miljövariabeln
  `NVD_API_KEY` så går det betydligt snabbare.
- Bygget stoppas om ett beroende har en sårbarhet med CVSS 7 eller högre.
- Läs kommentaren i `pom.xml` om Jackson-versionen. Prova att ta bort `dependencyManagement`-blocket och skanna igen – vad hittas då?

> Hemligheten är hårdkodad i exemplet. I ett riktigt system läses den från miljövariabler eller en
> hemlighetshanterare och checkas aldrig in i Git.

---

## Vanliga problem

- **`release version 25 not supported`** – du kör en äldre JDK. Kontrollera med `java -version` och `mvn -version`, och välj JDK 25 under *Project Structure* i IntelliJ.
- **`Hittar inte passwords.txt`** – filen måste ligga i `BruteForce/src/main/resources/`.
- **`NullPointerException` i `JwtVerifier`** – du har inte gjort klart `Att fixa`-stegen än.
- **404 från JWT_Demo** – kontrollera att sökvägen innehåller rätt kontextnamn (namnet på war-filen) följt av `/api/hello`.

## Etik och juridik

Teknikerna i kursen används för att förstå hur attacker går till så att du kan skydda dig mot dem.
Använd dem bara mot dina egna system eller mot system där du uttryckligen har fått tillstånd att testa.
