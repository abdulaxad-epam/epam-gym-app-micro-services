package epam.client.messaging.consumer.impl;

import epam.client.messaging.consumer.TrainerWorkloadSummaryMessageConsumer;
import epam.dto.response_dto.TrainerWorkloadSummaryResponseDTO;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class TrainerWorkloadSummaryMessageConsumerImpl implements TrainerWorkloadSummaryMessageConsumer {

    private final Map<String, Map<Integer, Map<Integer, TrainerWorkloadSummaryResponseDTO>>> trainerWorkloadSummaryPool = new ConcurrentHashMap<>();

    @Override
    public TrainerWorkloadSummaryResponseDTO getTrainerWorkloadSummary(String trainerUsername, Integer year, Integer month) {
        Map<Integer, Map<Integer, TrainerWorkloadSummaryResponseDTO>> yearsMap = trainerWorkloadSummaryPool.get(trainerUsername);
        if (yearsMap == null) {
            return null;
        }
        Map<Integer, TrainerWorkloadSummaryResponseDTO> monthsMap = yearsMap.get(year);
        if (monthsMap == null) {
            return null;
        }
        return monthsMap.get(month);
    }

    @SqsListener(value = "trainer_workload_daily_summary_queue")
    public void consumeOnAction(TrainerWorkloadSummaryResponseDTO incomingDtoFromMessage,
                                @Header("year") int year,
                                @Header("month") int month) {

        log.info("Consuming trainer workload summary: {}", incomingDtoFromMessage);

        String trainerUsername = incomingDtoFromMessage.getUsername();

        Map<Integer, Map<Integer, TrainerWorkloadSummaryResponseDTO>> trainerYearsMap =
                trainerWorkloadSummaryPool.computeIfAbsent(trainerUsername, k -> new ConcurrentHashMap<>());

        Map<Integer, TrainerWorkloadSummaryResponseDTO> yearMonthsMap =
                trainerYearsMap.computeIfAbsent(year, k -> new ConcurrentHashMap<>());

        yearMonthsMap.put(month, incomingDtoFromMessage);

    }

}