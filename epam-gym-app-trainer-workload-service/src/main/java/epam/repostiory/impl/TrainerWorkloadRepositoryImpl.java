package epam.repostiory.impl;

import epam.entity.TrainerWorkload;
import epam.repostiory.TrainerWorkloadRepository;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;


@Component
public class TrainerWorkloadRepositoryImpl implements TrainerWorkloadRepository {

    private final DynamoDbTable<TrainerWorkload> table;

    public TrainerWorkloadRepositoryImpl() {
        DynamoDbClient dynamoDbClient = DynamoDbClient.create();

        DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();

        this.table = enhancedClient.table(TrainerWorkload.class.getSimpleName(),
                TableSchema.fromBean(TrainerWorkload.class));
    }

    public TrainerWorkload save(TrainerWorkload trainerWorkload) {
        table.putItem(trainerWorkload);
        return table.getItem(trainerWorkload);
    }


    @Override
    public TrainerWorkload findTrainerWorkloadByTrainerUsername(String trainerUsername, String status) {
        return table.getItem(k -> k.key(Key.builder().partitionValue(trainerUsername).sortValue(status).build()));
    }
}

