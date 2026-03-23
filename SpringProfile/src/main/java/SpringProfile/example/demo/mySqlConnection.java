package SpringProfile.example.demo;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class mySqlConnection {

    @Value("${db.username}")
    public String username;

    @Value("${password}")
    public String password;

    @PostConstruct
    public void printCredential(){
        System.out.println("User name is "+username+ " password is "+password);
    }
}
