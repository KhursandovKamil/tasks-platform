package kamil.dev.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import kamil.dev.common.http.GlobalExceptionHandler;
import kamil.dev.common.http.QueryParamConverters;

@SpringBootApplication
@Import({GlobalExceptionHandler.class, QueryParamConverters.class})
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

}
