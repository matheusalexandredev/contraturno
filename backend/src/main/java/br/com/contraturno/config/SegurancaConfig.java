package br.com.contraturno.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
public class SegurancaConfig {

    // Define quem pode acessar cada endereço. As regras são lidas de cima para baixo.
    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        return http
                // O token vai em um cabeçalho, e não em cookie. Sem cookie não há ataque CSRF.
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                // Cada pedido se identifica pelo token. O servidor não guarda sessão.
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(pedidos -> pedidos
                        .requestMatchers(HttpMethod.POST, "/auth/cadastro", "/auth/login").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/aulas").hasAnyRole("PROFESSOR", "ALUNO")
                        .requestMatchers("/alunos/**", "/aulas/**").hasRole("PROFESSOR")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(api -> api.jwt(jwt -> jwt.jwtAuthenticationConverter(perfilDoToken())))
                .build();
    }

    // Lê o "perfil" gravado no token e o transforma em ROLE_PROFESSOR ou ROLE_ALUNO.
    private JwtAuthenticationConverter perfilDoToken() {
        JwtGrantedAuthoritiesConverter perfis = new JwtGrantedAuthoritiesConverter();
        perfis.setAuthoritiesClaimName("perfil");
        perfis.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(perfis);
        return conversor;
    }

    // BCrypt é lento de propósito, o que dificulta descobrir senhas por tentativa.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKey chaveDoToken(@Value("${contraturno.jwt.segredo}") String segredo) {
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SEGREDO precisa ter 32 caracteres ou mais. Confira o local.properties.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    // Cria e assina os tokens.
    @Bean
    JwtEncoder jwtEncoder(SecretKey chaveDoToken) {
        return NimbusJwtEncoder.withSecretKey(chaveDoToken).algorithm(MacAlgorithm.HS256).build();
    }

    // Confere a assinatura e a validade dos tokens recebidos.
    @Bean
    JwtDecoder jwtDecoder(SecretKey chaveDoToken) {
        return NimbusJwtDecoder.withSecretKey(chaveDoToken).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // Por padrão, o navegador bloqueia uma tela que chama uma API de outro endereço.
    // Aqui autorizamos somente a tela do projeto.
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${contraturno.cors.origem}") String origem) {
        CorsConfiguration regras = new CorsConfiguration();
        regras.setAllowedOrigins(List.of(origem));
        regras.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH"));
        regras.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", regras);
        return fonte;
    }
}
