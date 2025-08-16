package epam.repostiory;

import epam.entity.TrainerWorkload;

public interface TrainerWorkloadRepository{

    TrainerWorkload findTrainerWorkloadByTrainerUsername(String trainerUsername, String status);


    TrainerWorkload save(TrainerWorkload trainerWorkload);
}

