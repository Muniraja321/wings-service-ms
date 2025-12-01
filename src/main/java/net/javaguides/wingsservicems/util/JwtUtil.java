package net.javaguides.wingsservicems.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

@Component
public class JwtUtil {

    private final static String SECRET_KEY = "ThisIsASecretKeyThisIsASecretKeyThisIsASecretKey";
    private final static long EXPIRATION = 24*60*60* 1000L;
// Decoding/parsing
    public Claims extractAllClaims(String token){
        return Jwts.parser().setSigningKey(SECRET_KEY).build().parseClaimsJws(token).getBody();
    }

    public String extractUsername(String token){

        Claims claims = extractAllClaims(token);
        return claims.getSubject();
    }

    public Date extractExpiry(String token){
        Claims claims = extractAllClaims(token);
        return claims.getExpiration();

    }

    // Encoding/Generation
    public String generateToken(UserDetails user){
        return Jwts.builder()
                .signWith(SignatureAlgorithm.HS256,SECRET_KEY)
                .addClaims(new HashMap<>())
                .setSubject(user.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+ + EXPIRATION))
                .compact();
    }

    //Validate
    public boolean validate(String token, UserDetails user){
        String username =extractUsername(token);
        Date expiry = extractExpiry(token);

        return username.equals(user.getUsername()) && expiry.after(new Date(System.currentTimeMillis()));

        }

//        public static void main(String[] args){
//        UserDetails user = new User("muni","123", List.of(new SimpleGrantedAuthority("ADMIN")));
//        JwtUtil jwtUtil = new JwtUtil();
//        String token = jwtUtil.generateToken(user);
//        System.err.println("Token "+ token);
//        System.err.println("User "+ jwtUtil.extractUsername(token));
//        System.err.println("expiry "+ jwtUtil.extractExpiry(token));
//        System.err.println("validate "+ jwtUtil.validate(token,user));
//    }


}
