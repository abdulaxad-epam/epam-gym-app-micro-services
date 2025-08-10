package epam.service;

import epam.dto.response_dto.TrainerWorkloadResponseDTO;

public interface TrainerWorkloadSummaryService {

    void produce(TrainerWorkloadResponseDTO trainerWorkloadResponseDTO, boolean status);
}
