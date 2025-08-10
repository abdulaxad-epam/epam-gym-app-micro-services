package epam.messaging.producer.impl;

import epam.aop.Logging;
import epam.dto.response_dto.TrainerWorkloadSummaryResponseDTO;
import epam.messaging.producer.TrainerActionProducer;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrainerActionProducerImpl implements TrainerActionProducer {

    private final SqsTemplate sqsTemplate;

    @Value("${sqs.trainer-workload-summary-queue}")
    private String trainerWorkloadSummaryQueue;

    @Override
    public void produceOnAction(int year, int month, TrainerWorkloadSummaryResponseDTO summaryResponseDTO) {

        Map<String, Object> header = getHeaders(year, month);

        sqsTemplate.send(sqsSendOptions -> sqsSendOptions
                .queue(trainerWorkloadSummaryQueue)

                .payload(summaryResponseDTO)
                .headers(header)
        );
    }

    private Map<String, Object> getHeaders(int year, int month) {
        return Map.of(
                "X-Transaction-ID", Logging.getTransactionId(),
                "year", String.valueOf(year),
                "month", String.valueOf(month)
        );
    }
}