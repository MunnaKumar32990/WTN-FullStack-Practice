package library;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import io.swagger.v3.oas.annotations.security.*;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;

@SpringBootApplication
@SecurityScheme(name="bearer",type=SecuritySchemeType.HTTP,scheme="bearer")
@OpenAPIDefinition(security=@SecurityRequirement(name="bearer"))
public class Library {
 public static void main(String[] args){SpringApplication.run(Library.class,args);}
 @Bean BCryptPasswordEncoder passwords(){return new BCryptPasswordEncoder();}
 @Bean SecretKeySpec key(@Value("${JWT_SECRET}") String secret){
   if(secret.length()<32) throw new IllegalArgumentException("JWT_SECRET requires 32+ characters");
   return new SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8),"HmacSHA256");
 }
 @Bean JwtEncoder encoder(SecretKeySpec key){return new NimbusJwtEncoder(new ImmutableSecret<>(key));}
 @Bean JwtDecoder decoder(SecretKeySpec key){return NimbusJwtDecoder.withSecretKey(key).build();}
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
   return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**").permitAll()
     .requestMatchers("/api/admin/**").hasAuthority("SCOPE_LIBRARIAN")
     .requestMatchers("/api/**").authenticated().anyRequest().permitAll())
    .oauth2ResourceServer(o->o.jwt(j->{})).build();
 }
}
