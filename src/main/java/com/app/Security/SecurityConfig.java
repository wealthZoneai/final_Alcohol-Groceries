package com.app.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.app.service.UserDetailsServiceImpl;
import com.app.service.UserService;


import lombok.RequiredArgsConstructor;
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsServiceImpl userDetailsService;
    private final BCryptPasswordEncoder passwordEncoder;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
           // .cors(cors -> cors.configure(http))
            .authorizeHttpRequests(auth -> auth

                // PUBLIC ENDPOINTS
                .requestMatchers(
                		
                		
          
                		
                        "/api/Alcohols/auth/register/**",
                        "/api/Alcohols/auth/verify/**",
                        "/api/Alcohols/auth/login/**",
                        "/api/Alcohols/auth/forgot-password/**",
                        "/api/Alcohols/auth/reset-password/**",
                        "/alcohol/**",
                        "/alcohol/items/**",
                       
                        "/checkout.html",
                        "/payment-success.html",
                        "/payment-failed.html",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        
                        
                   	 "/api/categories/getAllCategories",
                     "/api/categories/details",
                     "/api/items/searchItems",
                     "/api/items/getAllItems",
                     "/api/items/getItemsBySubCategoryId",
                     "/api/categories/getSubCategoryById",

                     
                     "/api/profile/orders/by-status",
                     "/api/profile/setStatus"
                 
                ).permitAll()

                // USER ONLY
                .requestMatchers(
                		 "/Cart/**",
                        "/api/reviews/**",
                        "/api/profile/**",
                        "/api/items/setFavorite",
                        "/api/items/isFavorite",
                        "/api/checkout/**"
                ).hasRole("USER")

                // ADMIN ONLY
                .requestMatchers(
                		
                		//categories
                		"/api/categories/createCategory",
                		"/api/categories/updateCategory",
                		"/api/categories/deleteCategory",
                		
                		//subCategories
                		"/api/subcategories/updateSubcategor",
                		"/api/subcategories/createSubCategory",
                		"/api/subcategories/deleteCategory",
                		
                		//items
                        "/api/items/createItem",
                        "/api/items/updateItem",
                        "/api/items/deleteItem",
                        "/api/items/upload-excel-zip"
    
                ).hasRole("ADMIN")

                // anything else must be authenticated
                .anyRequest().authenticated()
            )

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

