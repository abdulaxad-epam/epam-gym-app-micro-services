package epam.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.util.List;

@Setter
@Getter
@Builder
@ToString
@DynamoDbBean
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyWorkload {

    private Integer month;

    private Integer monthlyTrainingDuration;

    private List<DailyWorkload> days;
}
