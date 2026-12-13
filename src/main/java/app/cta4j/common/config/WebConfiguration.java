package app.cta4j.common.config;

import app.cta4j.common.config.properties.CorsProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfiguration implements WebMvcConfigurer {
    private final CorsProperties corsProperties;

    @Autowired
    public WebConfiguration(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] allowedOrigins = this.corsProperties.getAllowedOrigins()
                                                     .toArray(String[]::new);
        String[] allowedMethods = this.corsProperties.getAllowedMethods()
                                                     .toArray(String[]::new);
        String[] allowedHeaders = this.corsProperties.getAllowedHeaders()
                                                     .toArray(String[]::new);

        registry.addMapping("/**")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods(allowedMethods)
                .allowedHeaders(allowedHeaders)
                .allowCredentials(false)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        var interceptor = new HandlerInterceptor() {
            @Override
            public boolean preHandle(
                @NonNull HttpServletRequest request,
                HttpServletResponse response,
                @NonNull Object handler
            ) {
                response.setHeader("X-Robots-Tag", "noindex");

                return true;
            }
        };

        registry.addInterceptor(interceptor).addPathPatterns("/api/**");
    }
}
