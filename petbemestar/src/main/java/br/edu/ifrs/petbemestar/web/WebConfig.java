package br.edu.ifrs.petbemestar.web;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;
    private final String pastaUploads;

    public WebConfig(LoginInterceptor loginInterceptor,
            @Value("${petbemestar.uploads.dir:uploads}") String pastaUploads) {
        this.loginInterceptor = loginInterceptor;
        this.pastaUploads = pastaUploads;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**") 
                .excludePathPatterns(   
                        "/login", 
                        "/cadastro",
                        "/css/**",          
                        "/img/**",          
                        "/error"            
                );
    }

    // Serve as fotos do mural: /uploads/arquivo.jpg -> pasta de uploads no disco
    // (continua protegido pelo LoginInterceptor)
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String local = Paths.get(pastaUploads).toAbsolutePath().normalize().toUri().toString();
        if (!local.endsWith("/")) {
            local += "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(local);
    }
}
