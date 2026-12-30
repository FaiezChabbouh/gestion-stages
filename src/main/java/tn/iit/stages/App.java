package tn.iit.stages;
import org.springframework.boot.*; import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean; import tn.iit.stages.service.GestionService;
import tn.iit.stages.service.AuthService;
@SpringBootApplication
public class App {
  public static void main(String[] args) { SpringApplication.run(App.class, args); }
  @Bean
  @ConditionalOnBean({GestionService.class, AuthService.class})
  CommandLineRunner demo(GestionService s, AuthService auth) {
    return args -> {
      s.demo();
      auth.initialiser();
    };
  }
}
