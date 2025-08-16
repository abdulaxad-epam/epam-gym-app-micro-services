package epam.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.util.List;


@Data
@Builder
@DynamoDbBean
@AllArgsConstructor
@NoArgsConstructor
public class TrainerWorkload {

    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    private String traineeStatus;
    private List<YearlyWorkload> years;

    @DynamoDbPartitionKey
    public String getTrainerUsername() {
        return trainerUsername;
    }

    @DynamoDbSortKey
    public String getTraineeStatus() {
        return traineeStatus;
    }

    // GSI keys
    @DynamoDbSecondaryPartitionKey(indexNames = "TrainerName-Index")
    public String getTrainerFirstName() {
        return trainerFirstName;
    }

    @DynamoDbSecondarySortKey(indexNames = "TrainerName-Index")
    public String getTrainerLastName() {
        return trainerLastName;
    }
}