package security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class JwtVerifier {

    private final JwtParser parser;

    public JwtVerifier(String hmacSecret, String expectedIssuer, String expectedAudience) {
        Objects.requireNonNull(hmacSecret, "hmacSecret");
        Objects.requireNonNull(expectedIssuer, "expectedIssuer");
        Objects.requireNonNull(expectedAudience, "expectedAudience");

        // För HS256 behöver secret vara tillräckligt långt (minst 256 bit = 32 bytes).
        SecretKey key = Keys.hmacShaKeyFor(hmacSecret.getBytes(StandardCharsets.UTF_8));

        // Parsern verifierar signaturen, exp och nbf automatiskt.
        // requireIssuer/requireAudience kräver exakt matchning (inte "innehåller").
        this.parser = null; // // Att fixa (null) - skapa en JwtParser här - den behöver använda din hemliga nyckel (SecretKey key)
    }

    /**
     * Verifierar signatur, issuer, audience och giltighetstid.
     * Returnerar Claims om allt är OK, annars kastas JwtException.
     */
    public Claims verify(String jwt) throws JwtException {

        Claims claims = null; // Att fixa (null) - använd din parser för att parsa jwt-tokenet här

        // JJWT kontrollerar exp om det finns, men kräver inte att det finns.
        // Ett token utan exp skulle gälla för alltid - därför kräver vi det.
        if (claims.getExpiration() == null) {
            throw new JwtException("Token saknar exp (utgångstid)");
        }

        return claims;
    }
}
