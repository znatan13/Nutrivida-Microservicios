package com.nutrivida.backend.config;
import jakarta.servlet.*;import jakarta.servlet.http.*;import org.springframework.context.annotation.*;import org.springframework.http.HttpMethod;import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;import org.springframework.security.config.annotation.web.builders.HttpSecurity;import org.springframework.security.config.http.SessionCreationPolicy;import org.springframework.security.core.authority.SimpleGrantedAuthority;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.security.web.SecurityFilterChain;import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;import org.springframework.web.cors.*;import java.io.IOException;import java.util.*;
@Configuration @EnableMethodSecurity public class SecurityConfig {
 @Bean SecurityFilterChain chain(HttpSecurity http, TokenService tokens) throws Exception { return http.csrf(c->c.disable()).cors(cors -> cors.configurationSource(corsConfigurationSource())).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers(HttpMethod.OPTIONS,"/**").permitAll().requestMatchers("/api/auth/**","/actuator/**").permitAll().requestMatchers(HttpMethod.POST,"/api/mensajes","/api/registros").permitAll().requestMatchers(HttpMethod.GET,"/api/servicios/**","/api/trabajadores/**").permitAll().anyRequest().authenticated()).addFilterBefore(new TokenFilter(tokens),UsernamePasswordAuthenticationFilter.class).build(); }
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean CorsConfigurationSource corsConfigurationSource(){
  CorsConfiguration c=new CorsConfiguration();
  c.setAllowedOrigins(List.of("http://localhost:5173","http://127.0.0.1:5173"));
  c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
  c.setAllowedHeaders(List.of("*"));
  c.setExposedHeaders(List.of("Authorization"));
  c.setAllowCredentials(false);
  c.setMaxAge(3600L);
  UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource();
  s.registerCorsConfiguration("/**",c);
  return s;
 }
}
@Component class TokenService { @org.springframework.beans.factory.annotation.Value("${app.jwt.secret}") String secret; public String[] leer(String token){try{String[] p = token.split("\\.");if(p.length!=3)return null;javax.crypto.Mac m=javax.crypto.Mac.getInstance("HmacSHA256");m.init(new javax.crypto.spec.SecretKeySpec(java.util.Base64.getDecoder().decode(secret),"HmacSHA256"));String sig=Base64.getUrlEncoder().withoutPadding().encodeToString(m.doFinal((p[0]+"."+p[1]).getBytes(java.nio.charset.StandardCharsets.UTF_8)));if(!sig.equals(p[2]))return null;var n=new tools.jackson.databind.ObjectMapper().readTree(Base64.getUrlDecoder().decode(p[1]));if(n.path("exp").asLong()<=System.currentTimeMillis()/1000)return null;return new String[]{n.path("sub").asString(""),n.path("rol").asString("USER")};}catch(Exception e){return null;}} }
class TokenFilter extends OncePerRequestFilter {private final TokenService tokens;TokenFilter(TokenService t){tokens=t;}protected void doFilterInternal(HttpServletRequest r,HttpServletResponse s,FilterChain c)throws ServletException,IOException{String h=r.getHeader("Authorization");if(h!=null&&h.startsWith("Bearer ")){String[] v=tokens.leer(h.substring(7));if(v!=null)SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(v[0],null,List.of(new SimpleGrantedAuthority("ROLE_"+v[1]))));}c.doFilter(r,s);}}
