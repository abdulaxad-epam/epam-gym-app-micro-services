package epam.service;

import epam.dto.request_dto.TrainerWorkloadRequestDTO;
import epam.dto.response_dto.TrainerWorkloadResponseDTO;
import epam.enums.ActionType;

public interface TrainerWorkloadService {
    TrainerWorkloadResponseDTO actionOn(TrainerWorkloadRequestDTO trainerWorkloadRequestDTO);

    TrainerWorkloadResponseDTO actionOnADD(TrainerWorkloadRequestDTO trainerWorkloadRequestDTO);

    TrainerWorkloadResponseDTO actionOnDELETE(TrainerWorkloadRequestDTO requestDTO);

    TrainerWorkloadResponseDTO updateExistingTrainerWorkload(TrainerWorkloadRequestDTO trainerWorkloadRequestDTO, ActionType actionType);

}
