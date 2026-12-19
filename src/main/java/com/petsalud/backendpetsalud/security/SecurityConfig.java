package com.petsalud.backendpetsalud.security;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.password.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean SecretKey jwtKey(){ String value=System.getenv("PETSALUD_JWT_SECRET"); byte[] key; if(value==null){key=new byte[32];new SecureRandom().nextBytes(key);}else{key=Base64.getDecoder().decode(value);} if(key.length<32)throw new IllegalArgumentException("JWT secret requiere 32 bytes"); return new SecretKeySpec(key,"HmacSHA256"); }
 @Bean JwtEncoder jwtEncoder(SecretKey key){return new NimbusJwtEncoder(new ImmutableSecret<>(key));}
 @Bean JwtDecoder jwtDecoder(SecretKey key){return NimbusJwtDecoder.withSecretKey(key).build();}
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
  JwtGrantedAuthoritiesConverter roles=new JwtGrantedAuthoritiesConverter();roles.setAuthoritiesClaimName("roles");roles.setAuthorityPrefix("");
  JwtAuthenticationConverter converter=new JwtAuthenticationConverter();converter.setJwtGrantedAuthoritiesConverter(roles);
  return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/swagger-ui.html","/swagger-ui/**","/v3/api-docs/**").permitAll()
   .requestMatchers(HttpMethod.POST,"/api/login","/api/usuarios/registro").permitAll()
   .requestMatchers(HttpMethod.GET,"/api/usuarios","/api/ventas").hasAuthority("ADMIN")
   .requestMatchers(HttpMethod.GET,"/api/productos/**").authenticated()
   .requestMatchers("/api/productos/**").hasAuthority("ADMIN")
   .requestMatchers(HttpMethod.POST,"/api/recompensas/**","/api/notificaciones/**").hasAuthority("ADMIN")
   .requestMatchers(HttpMethod.DELETE,"/api/usuarios/**","/api/recompensas/**","/api/expedientes/**").hasAuthority("ADMIN")
   .requestMatchers(HttpMethod.POST,"/api/expedientes/**").hasAnyAuthority("ADMIN","VETERINARIO")
   .requestMatchers(HttpMethod.PUT,"/api/citas/*/estado").hasAnyAuthority("ADMIN","VETERINARIO")
   .anyRequest().authenticated()).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))).build();
 }
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration c)throws Exception{return c.getAuthenticationManager();}
}
