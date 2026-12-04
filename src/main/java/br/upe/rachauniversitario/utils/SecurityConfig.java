package br.upe.rachauniversitario.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ADMIN = "ADMINISTRADOR";

    private final SecurityFilter securityFilter;

    /*
     * Níveis de acesso:
     *  1. Público: sem token. Só login e cadastro.
     *  2. Qualquer usuário autenticado (USUARIO ou ADMINISTRADOR): consultas do jogo e
     *     a escalação do próprio time.
     *  3. Somente ADMINISTRADOR: tudo que altera o campeonato (rodadas, jogadores, temporadas)
     *     e a gestão de usuários e times.
     *
     * A ordem importa: regras mais específicas primeiro, e anyRequest() por último.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults()) // deixa o preflight (OPTIONS) do CorsConfig passar
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize

                        // 1. Público
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/cadastro").permitAll()

                        // Página de erro do Spring. Sem isso, qualquer erro (404, 409, 500)
                        // vira 401 porque o redirecionamento para /error chega sem autenticação.
                        .requestMatchers("/error").permitAll()

                        // 3. Administrador: área administrativa inteira
                        .requestMatchers("/api/admin/**").hasRole(ADMIN)

                        // 3. Administrador: gestão de jogadores, temporadas, times e usuários
                        .requestMatchers(HttpMethod.POST, "/api/jogadores", "/api/jogadores/bulk").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/jogadores/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/temporadas").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/times/**").hasRole(ADMIN)
                        // Usuário logado vê o próprio perfil (o service confere se é o dono).
                        // Antes desta regra, /api/usuarios/** cai na regra de admin abaixo.
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/*").authenticated()
                        .requestMatchers("/api/usuarios/**").hasRole(ADMIN)

                        // 2. Qualquer usuário logado: consultas do jogo
                        .requestMatchers(HttpMethod.GET, "/api/cartas/**", "/api/jogadores/**",
                                "/api/rodadas/**", "/api/temporadas/**", "/api/times/**").authenticated()

                        // 2. Qualquer usuário logado: escalação do próprio time
                        .requestMatchers("/api/escalacoes/**").authenticated()

                        // Qualquer outra rota exige login
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }
}
