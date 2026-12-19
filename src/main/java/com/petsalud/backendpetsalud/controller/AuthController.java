package com.petsalud.backendpetsalud.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import java.time.Instant;
import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
@RestController @RequestMapping("/api")
public class AuthController {
 private final AuthenticationManager manager; private final JwtEncoder encoder;
 public AuthController(AuthenticationManager manager,JwtEncoder encoder){this.manager=manager;this.encoder=encoder;}
 public record Login(@NotBlank String email,@NotBlank String password){}
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Login body){
 var auth=manager.authenticate(new UsernamePasswordAuthenticationToken(body.email(),body.password()));
 var now=Instant.now(); var claims=JwtClaimsSet.builder().subject(auth.getName()).issuedAt(now).expiresAt(now.plusSeconds(3600)).claim("roles",auth.getAuthorities().stream().map(a->a.getAuthority()).toList()).build();
 return Map.of("token",encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue(),"tokenType","Bearer","expiresIn",3600);
 }
}
