package sn.edu.ept.milia.ScolariteApi.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(Integer.MIN_VALUE)
@Component
public class Demarrage implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        System.out.println("Démarrage du serveur");
        System.out.println("MIN_VALUE="+Integer.MIN_VALUE);
    }
}
