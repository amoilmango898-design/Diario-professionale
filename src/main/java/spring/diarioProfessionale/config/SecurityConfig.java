package spring.diarioProfessionale.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

import spring.diarioProfessionale.model.Utente;
import spring.diarioProfessionale.repository.UtenteRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(
	        HttpSecurity http) throws Exception {

	    http.authorizeHttpRequests(auth -> auth

	            // Pagine pubbliche
	            .requestMatchers(
	                    "/",
	                    "/login",
	                    "/registrazione",
	                    "/css/**",
	                    "/js/**",
	                    "/images/**"
	            )
	            .permitAll()

	            // Operazioni amministrative
	            .requestMatchers(
	            		"/admin/**",
	                    "/dashboard",
	                    "/lista",
	                    "/nuovo",
	                    "/salva",
	                    "/modifica/**",
	                    "/elimina/**"
	            )
	            .hasRole("ADMIN")

	            // Profilo e diario dell'utente
	            .requestMatchers(
	                    "/profilo",
	                    "/profilo/**"
	            )
	            .hasRole("GUEST")

	            // Tutte le altre richieste richiedono il login
	            .anyRequest()
	            .authenticated()
	    )

	    .formLogin(form -> form
	            .loginPage("/login")
	            .loginProcessingUrl("/login")
	            .successHandler(
	                    (request, response, authentication) -> {

	                        boolean admin =
	                                authentication.getAuthorities()
	                                        .stream()
	                                        .anyMatch(autorita ->
	                                                autorita.getAuthority()
	                                                        .equals("ROLE_ADMIN")
	                                        );

	                        if (admin) {
	                            response.sendRedirect("/");
	                        } else {
	                            response.sendRedirect("/profilo/dashboard");
	                        }
	                    }
	            )
	            .failureUrl("/login?error")
	            .permitAll()
	    )

	    .rememberMe(remember -> remember
	            .key("chiaveSegretaDiarioProfessionale2026")
	            .tokenValiditySeconds(60 * 60 * 24 * 14)
	            .rememberMeParameter("remember-me")
	    )

	    .logout(logout -> logout
	            .logoutUrl("/logout")
	            .logoutSuccessUrl("/login?logout")
	            .invalidateHttpSession(true)
	            .clearAuthentication(true)
	            .deleteCookies("JSESSIONID", "remember-me")
	            .permitAll()
	    );

	    return http.build();
	}

	@Bean
	public UserDetailsService userDetailsService(UtenteRepository ur, PasswordEncoder passwordEncoder) {

		return username -> {

			// Manteniamo l'admin fisso in memoria
			if (username.equals("admin")) {

				return User.withUsername("admin").password(passwordEncoder.encode("admin123")).roles("ADMIN").build();
			}

			// Gli utenti registrati vengono cercati nel database
			Utente utente = ur.findByUsername(username)
					.orElseThrow(() -> new UsernameNotFoundException("Utente non trovato: " + username));

			return User.withUsername(utente.getUsername()).password(utente.getPassword())
					.roles(utente.getRuolo().name()).build();
		};
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
