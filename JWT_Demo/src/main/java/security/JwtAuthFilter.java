package security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*

Exempel payload på JWT-token - kan användas i t.ex. Postman

{
  "name": "Martin",
  "iss": "https://issuer.example",
  "aud": "my-api",
  "sub": "martin.haagen",
  "exp": 1893456000
}

exp är en Unix-tidsstämpel (sekunder sedan 1970-01-01). 1893456000 = 2030-01-01.
Skapa ett HS256-token på https://jwt.io med payloaden ovan och hemligheten nedan.


 */

import java.io.IOException;

@WebFilter(urlPatterns = "/api/*")
public class JwtAuthFilter implements Filter {

    private JwtVerifier verifier;

    @Override
    public void init(FilterConfig filterConfig) {
        // I verkligheten: läs från env/konfig, inte hårdkodat.
        String secret = "CHANGE_ME_TO_A_LONG_RANDOM_SECRET_AT_LEAST_32_BYTES!";
        String issuer = "https://issuer.example";
        String audience = "my-api";
        this.verifier = new JwtVerifier(secret, issuer, audience);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            unauthorized(response, "Missing Bearer token");
            return;
        }

        String token = auth.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            unauthorized(response, "Empty token");
            return;
        }

        try {
            Claims claims = verifier.verify(token);

            // Lägg gärna info på requesten så servleten kan använda den.
            request.setAttribute("jwt.claims", claims);
            request.setAttribute("jwt.subject", claims.getSubject());

            chain.doFilter(request, response);
        } catch (JwtException e) {
            unauthorized(response, "Invalid token");
        }
    }

    private void unauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json; charset=UTF-8");
        response.getWriter().write("{\"error\":\"unauthorized\",\"message\":\"" + escapeJson(message) + "\"}");
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}