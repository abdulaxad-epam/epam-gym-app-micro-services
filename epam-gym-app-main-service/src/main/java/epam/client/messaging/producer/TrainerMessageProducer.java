package epam.client.messaging.producer;

import epam.dto.request_dto.TrainerWorkloadRequestDTO;

public interface TrainerMessageProducer {
    void produceOnAction(TrainerWorkloadRequestDTO dto);
}
