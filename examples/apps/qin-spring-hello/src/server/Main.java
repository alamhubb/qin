package demo;

import com.qin.runtime.spring.QinSpringHostSupport;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

import java.nio.file.Path;
import java.util.Map;

@SpringBootConfiguration
@EnableAutoConfiguration
public class Main {
    public static void main(String[] args) throws Exception {
        SpringApplication application = new SpringApplication(Main.class);
        application.setDefaultProperties(Map.of("server.port", "19328"));
        QinSpringHostSupport.run(application, Main.class.getClassLoader(), args,
                Path.of("src/server/HelloController.qin"));
    }
}
