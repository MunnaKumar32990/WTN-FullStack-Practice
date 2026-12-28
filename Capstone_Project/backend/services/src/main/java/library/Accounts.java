package library;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.time.Instant;
import java.util.*;
import java.security.Principal;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.dao.DataIntegrityViolationException;

@RestControllerAdvice class Errors {
 @ExceptionHandler({IllegalArgumentException.class,NoSuchElementException.class,DataIntegrityViolationException.class,MethodArgumentNotValidException.class})
 ResponseEntity<?> invalid(Exception ex){
  String msg=ex instanceof IllegalArgumentException?ex.getMessage():ex instanceof NoSuchElementException?"Record missing":ex instanceof DataIntegrityViolationException?"Record already exists":"Check all required fields and formats";
  return ResponseEntity.badRequest().body(Map.of("message",msg));
 }
}
@RestController @Profile({"demo","auth"})
@RequestMapping("/api/auth")
record Accounts(Members members, BCryptPasswordEncoder passwords, JwtEncoder encoder){
 record Signup(@NotBlank @Size(max=80) String name,@Email @NotBlank String email,@Size(min=8,max=72) @NotBlank String password,@Pattern(regexp="STUDENT|FACULTY") @NotNull String role){}
 record Login(@NotBlank String email,@NotBlank String password){}
 @PostMapping("/register") Member register(@Valid @RequestBody Signup s){
  Member m=new Member(); m.name=s.name.trim(); m.email=s.email.toLowerCase(Locale.ROOT);
  m.role=s.role; m.hash=passwords.encode(s.password);return members.save(m);
 }
 @PostMapping("/login") Map<String,Object> login(@Valid @RequestBody Login l){
  Member m=members.findByEmail(l.email.toLowerCase(Locale.ROOT)).filter(x->passwords.matches(l.password,x.hash))
    .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Incorrect email or password"));
  Instant now=Instant.now();
  var claims=JwtClaimsSet.builder().subject(m.id.toString()).issuedAt(now).expiresAt(now.plusSeconds(14400)).claim("scope",m.role).build();
  var token=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims));
  return Map.of("token",token.getTokenValue(),"user",m);
 }
}
@RestController @Profile({"demo","user"})
record Users(Members members){
 @GetMapping("/api/me") Member me(Principal p){return members.findById(Long.valueOf(p.getName())).orElseThrow();}
 @GetMapping("/api/admin/users") List<Member> users(){return members.findAll();}
}
