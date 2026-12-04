package in.coderarmy.gatekeeper.managment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor   // This will generate a constructor with all final fields -> @Autowired
public class HealthService {

    private final JdbcTemplate jdbcTemplate;

    public String getHealth() {
        String dataBaseStatus = "Down";

        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1" , Integer.class);

            if(Integer.valueOf(1).equals(result)){
                dataBaseStatus = "UP";
            }
        } catch (Exception e) {
            System.out.println("Mysql Health check failed "+e.getMessage());
        }

        return dataBaseStatus;
    }

}
