package epam.messaging.producer;

import epam.dto.response_dto.TrainerWorkloadSummaryResponseDTO;

public interface TrainerActionProducer {
    void produceOnAction(int year, int month,TrainerWorkloadSummaryResponseDTO trainerWorkloadRequestDTO);
}
