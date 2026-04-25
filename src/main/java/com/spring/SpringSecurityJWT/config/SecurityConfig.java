package com.spring.SpringSecurityJWT.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Autowired
	private UserDetailsService userDetailsService1;
	
	@Autowired 
	private JwtFilter jwtFilter1;
	
	@Bean
	public BCryptPasswordEncoder getPasswordEncoderBcrypt() {
		return new BCryptPasswordEncoder(12); // 2 to the power 12 times it runs md5 or sha256 algorithm
	}
	
	@Bean
	public AuthenticationProvider authProvider() {
		
		/*
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		
		provider.setUserDetailsService(userDetailsService1);
		*/
		
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService1);
		
		// provider.setPasswordEncoder(NoOpPasswordEncoder.getInstance()); // this checks with plain text password
		
		BCryptPasswordEncoder encode1 = new BCryptPasswordEncoder(12);
		
		provider.setPasswordEncoder(encode1);
		
		
		return provider;
		
	}
	
	@Bean 
	public AuthenticationManager authManager(AuthenticationConfiguration config) {
		return config.getAuthenticationManager();
	}
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) {
		
		/*
		
		Customizer<CsrfConfigurer<HttpSecurity>> custCsrf = new Customizer<CsrfConfigurer<HttpSecurity>> () {
			
			@Override
			public void customize(CsrfConfigurer<HttpSecurity> configurer) {
				configurer.disable();
			}
		};
		
		http.csrf(custCsrf); 
		
		Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry> custHttp;
		
		custHttp = new Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry> () {
			
			@Override 
			public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
				registry.anyRequest().authenticated();
			}
		};
		
		http.authorizeHttpRequests(custHttp);
		
		// and so on 
		
		return http.build();
		
		*/
		
		 
		http.csrf(customizer -> customizer.disable());
		http.authorizeHttpRequests(request -> request.requestMatchers("/register","/login").permitAll().anyRequest().authenticated());
		// http.formLogin(Customizer.withDefaults());
		http.httpBasic(Customizer.withDefaults());
		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		http.addFilterBefore(jwtFilter1, UsernamePasswordAuthenticationFilter.class);
		
		return http.build();
		
		/*
		 *   //http uses builder pattern
		 *   
		 *   http.csrf(customizer -> customizer.disable())
		         .authorizeHttpRequests(request -> request.anyRequest().authenticated())
		         .httpBasic(Customizer.withDefaults());
		         .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		         
		     return http.build();
		
		 */
		
	}
	
	/*
	
	@Bean
	public UserDetailsService userDetailsService() {
		
		UserDetails user = User.withDefaultPasswordEncoder()
				                   .username("secuser1")
				                   .password("mypass1234")
				                   .roles("USER").build();
		
		UserDetails user2 = User.withDefaultPasswordEncoder()
                .username("secuser2")
                .password("mypass1234_2")
                .roles("USER").build();
		
		UserDetails admin = User.withDefaultPasswordEncoder()
                .username("admin")
                .password("admin@123")
                .roles("ADMIN").build();
		
		return new InMemoryUserDetailsManager(user,user2,admin);
	}
	
	*/

}
