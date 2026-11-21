package kamil.dev.taskservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import kamil.dev.common.api.UserClient;
import kamil.dev.common.http.GlobalExceptionHandler;
import kamil.dev.common.http.QueryParamConverters;

@SpringBootApplication
@Import({GlobalExceptionHandler.class, UserClient.class, QueryParamConverters.class})
public class TaskServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskServiceApplication.class, args);
    }

}
