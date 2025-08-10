package epam.messaging.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import epam.aop.Logging;
import epam.dto.response_dto.TrainerWorkloadResponseDTO;
import epam.dto.request_dto.TrainerWorkloadRequestDTO;
import epam.service.TrainerWorkloadService;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrainerActionConsumer {

    private final TrainerWorkloadService trainerWorkloadService;
    private final ObjectMapper objectMapper;

    @SqsListener(queueNames = "${sqs.trainer-workload-queue}")
    public void receiveActionMessage(
            Message<String> message,
            @Header(value = "X-Transaction-ID", required = false) String transactionId) throws JsonProcessingException {

        try {
            initializeTransactionId(transactionId);

            log.info("Processing SQS message with transaction ID: {}", Logging.getTransactionId());

            TrainerWorkloadRequestDTO request = objectMapper.readValue(
                    message.getPayload(),
                    TrainerWorkloadRequestDTO.class
            );

            TrainerWorkloadResponseDTO response = trainerWorkloadService.actionOn(request);

            log.info("Successfully processed trainer action: {}", response);

        } catch (JsonProcessingException e) {
            log.error("Failed to parse message payload: {}", message.getPayload(), e);
            throw e;
        } catch (Exception e) {
            log.error("Error processing trainer workload message", e);
            throw new RuntimeException("Failed to process trainer workload message", e);
        }
    }

    private void initializeTransactionId(String transactionId) {
        ThreadLocal<String> local = new ThreadLocal<>();

        String txId = (transactionId != null && !transactionId.trim().isEmpty())
                ? transactionId
                : generateTransactionId();

        local.set(txId);
        Logging.setTransactionId(local);

        log.debug("Initialized transaction ID: {}", txId);
    }

    private String generateTransactionId() {
        return UUID.randomUUID().toString().substring(4, 16);
    }
}