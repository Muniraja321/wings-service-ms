package net.javaguides.wingsservicems.util;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.javaguides.wingsservicems.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class AuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserService userService;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // extracting header from incoming request
        String authHeader = request.getHeader("Authorization");

        if(authHeader == null && !authHeader.startsWith("Bearer ")){
            //proceed with remaining filters
            filterChain.doFilter(request,response);
        }

        //jwt purpose
        String jwtToken = authHeader.substring(7);
        // extract username
        String username = jwtUtil.extractUsername(jwtToken);

        // user not authenticated
        if(username != null && SecurityContextHolder.getContext().getAuthentication()==null){
            UserDetails userDB = userService.loadUserByUsername(username);
            // validate token
            if(userDB != null && jwtUtil.validate(jwtToken,userDB)){
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        userDB,null,userDB.getAuthorities()
                );

                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                // update my user as valid user
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }

        // continue filter chain
        filterChain.doFilter(request,response);

    }
}
