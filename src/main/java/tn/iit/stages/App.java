package tn.iit.stages;
import org.springframework.boot.*; import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean; import tn.iit.stages.service.GestionService;
@SpringBootApplication
public class App {
  public static void main(String[] args) { SpringApplication.run(App.class, args); }
  @Bean CommandLineRunner demo(GestionService s) { return args -> s.demo(); }
}
