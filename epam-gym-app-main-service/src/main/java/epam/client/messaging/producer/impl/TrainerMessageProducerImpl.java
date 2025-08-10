package epam.client.messaging.producer.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import epam.aop.Logging;
import epam.client.messaging.producer.TrainerMessageProducer;
import epam.dto.request_dto.TrainerWorkloadRequestDTO;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerMessageProducerImpl implements TrainerMessageProducer {

    @Value("${sqs.queueName}")
    private String trainerWorkloadQueue;

    private final SqsTemplate sqsTemplate;

    private final ObjectMapper objectMapper;

    @Override
    public void produceOnAction(TrainerWorkloadRequestDTO dto) {
        log.info("Trainer workload queue is called : {}", dto.toString());

        try {
            String jsonPayload = objectMapper.writeValueAsString(dto);

            Map<String, Object> headers = Collections.singletonMap("X-Transaction-ID", Logging.getTransactionId());

            sqsTemplate.send(sqsSendOptions -> sqsSendOptions
                    .queue(trainerWorkloadQueue)
                    .payload(jsonPayload)
                    .headers(headers)
            );
        } catch (Exception e) {
            log.error("Error serializing TrainerWorkloadRequestDTO to JSON", e);
            throw new RuntimeException("Failed to send message", e);
        }
    }
}