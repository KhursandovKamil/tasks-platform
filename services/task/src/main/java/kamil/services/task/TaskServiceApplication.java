package kamil.services.task;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import kamil.common.api.UserClient;
import kamil.common.http.GlobalExceptionHandler;
import kamil.common.http.QueryParamConverters;

@SpringBootApplication
@Import({ GlobalExceptionHandler.class, UserClient.class, QueryParamConverters.class })
public class TaskServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskServiceApplication.class, args);
    }

}
