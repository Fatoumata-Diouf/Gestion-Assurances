package GestionAssurances.sn.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    /*
        http://localhost:8080/swagger-ui/index.html
     */
    
    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gestion Assurances SecureLife")
                        .description("Liste des API de la gestion des assurances (Automobile-Habitat-Vie de SecureLife")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Fatoumata Diouf")
                                .email("fatoumatadioufkm@groupeisi.com"))
                );
    }
}
