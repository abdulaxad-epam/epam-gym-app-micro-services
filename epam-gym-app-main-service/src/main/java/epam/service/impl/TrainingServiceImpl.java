package epam.service.impl;

import epam.dto.response_dto.TrainerWorkloadResponseDTO;
import epam.client.service.TrainerWorkloadService;
import epam.dto.request_dto.TrainingRequestDTO;
import epam.dto.response_dto.TrainingResponseDTO;
import epam.entity.Training;
import epam.exception.exception.TraineeNotFoundException;
import epam.exception.exception.TrainerNotFoundException;
import epam.exception.exception.TrainingNotFoundException;
import epam.exception.exception.UserNotAuthenticated;
import epam.mapper.TrainingMapper;
import epam.repository.TraineeRepository;
import epam.repository.TrainerRepository;
import epam.repository.TrainingRepository;
import epam.service.TraineeTrainerService;
import epam.service.TrainingService;
import epam.service.TrainingTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final TrainingRepository trainingRepository;
    private final TrainingMapper trainingMapper;
    private final TrainingTypeService trainingTypeService;

    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    private final TrainerWorkloadService trainerWorkloadService;

    private final TraineeTrainerService traineeTrainerService;

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public TrainingResponseDTO createTraining(TrainingRequestDTO trainingRequestDTO, Authentication connectedUser) {

        authenticate(trainingRequestDTO, connectedUser);

        Training training = trainingMapper.toTraining(
                trainingRequestDTO,
                trainingTypeService.getTrainingByTrainingName(trainingRequestDTO.getTrainingType()),
                trainerRepository.findTrainerByUser_Username(trainingRequestDTO.getTrainerUsername())
                        .orElseThrow(
                                () -> new TrainerNotFoundException("Trainer with username " + trainingRequestDTO.getTrainerUsername() + " not found")
                        ),
                traineeRepository.findTraineeByUser_Username(trainingRequestDTO.getTraineeUsername())
                        .orElseThrow(
                                () -> new TraineeNotFoundException("Trainee with username " + trainingRequestDTO.getTraineeUsername() + " not found")
                        )
        );

        traineeTrainerService.assignTrainerToTrainee(trainingRequestDTO.getTraineeUsername(), trainingRequestDTO.getTrainerUsername());

        TrainerWorkloadResponseDTO trainerWorkloadResponseDTO = trainerWorkloadService.actionOnADD(training);
        log.info("Trainer workload response on ADD: {}", trainerWorkloadResponseDTO);
        trainingRepository.save(training);

        return trainingMapper.toTrainingResponseDTO(training);
    }

    @Override
    @Transactional
    public String deleteTraining(UUID trainingId, Authentication connectedUser) {
        authenticate(trainingId, connectedUser);
        return trainingRepository.findTrainingByTrainingId(trainingId)
                .map(this::tripleDeletion).orElseThrow(
                        () -> new TrainingNotFoundException("Training with training id " + trainingId + " not found")
                );
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('TRAINER')")
    public String deleteTraining(Training training, String username) {
        return tripleDeletion(training);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('TRAINER')")
    @Override
    public List<Training> getTrainerTrainings(String username) {
        return trainingRepository.findTrainingsByTrainer_User_Username(username);
    }

    private String tripleDeletion(Training training) {
        TrainerWorkloadResponseDTO trainerWorkloadResponseDTO = trainerWorkloadService.actionOnDELETE(training);
        log.info("Trainer workload response on DELETE: {}", trainerWorkloadResponseDTO);
        traineeTrainerService.unassignTrainerFromTrainee(training);
        trainingRepository.deleteTrainingByTrainingId(training.getTrainingId());
        return "Training with id " + training.getTrainingId() + " deleted successfully";
    }


    private void authenticate(TrainingRequestDTO trainingRequestDTO, Authentication connectedUser) {
        UserDetails principal = (UserDetails) connectedUser.getPrincipal();
        String username = principal.getUsername();
        if (!(trainingRequestDTO.getTraineeUsername().equals(username) || trainingRequestDTO.getTrainerUsername().equals(username))) {
            throw new UserNotAuthenticated("Unauthorized access");
        }
    }

    private void authenticate(UUID trainingId, Authentication connectedUser) {
        UserDetails principal = (UserDetails) connectedUser.getPrincipal();
        String username = principal.getUsername();
        if (trainingRepository.existsByTrainingIdAndUsername(trainingId, username) == 0L) {
            throw new TrainingNotFoundException("Training not found");
        }
    }

}