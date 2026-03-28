package scheduler;

import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class ConfiguredMissionScheduler {

    private final TaskScheduler scheduler;
    private final MissionProperties missionProp;
    private final  RestClient client;

    public ConfiguredMissionScheduler(TaskScheduler scheduler, MissionProperties missionProp) {
        this.scheduler = scheduler;
        this.missionProp = missionProp;
        this.client = RestClient.builder().baseUrl(missionProp.url()).build();
    }

    @PostConstruct
    public void sheldureAllMissions(){

        for(MissionProperties.MissionConfig mission : missionProp.missions()){

            scheduler.schedule(() -> {
                System.out.println("Запуск команды на миссию " + mission.constellationName());
                try {
                    Map<String, String> requestBody = Map.of("constellationName", mission.constellationName());

                    client.post()
                            .uri("/missions")
                            .body(requestBody)
                            .retrieve()
                            .toBodilessEntity();
                    System.out.println("POST запрос отправлен");
                }
                catch (Exception e){
                    System.out.println("Ошибка при Post Запросе");
                }
            }, new CronTrigger(mission.cron()));
            System.out.println("Запланирована новая миссия группировки " + mission.constellationName());
        }
    }
}
