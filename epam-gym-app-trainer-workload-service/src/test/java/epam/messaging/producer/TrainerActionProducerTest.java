package epam.messaging.producer;

import epam.dto.response_dto.TrainerWorkloadSummaryInYearsResponseDTO;
import epam.dto.response_dto.TrainerWorkloadSummaryResponseDTO;
import epam.messaging.producer.impl.TrainerActionProducerImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;

import java.util.Collections;

@ExtendWith(MockitoExtension.class)
public class TrainerActionProducerTest {

    @Value("${spring.activemq.trainer-workload-summary-queue}")
    private String trainerWorkloadSummaryQueue;

//    @Mock
//    private JmsTemplate jmsTemplate;
//
//    @Mock
//    private MessagePostProcessor messagePostProcessor;

    @InjectMocks
    private TrainerActionProducerImpl trainerActionProducer;

    private TrainerWorkloadSummaryResponseDTO testSummaryResponseDTO;

    @BeforeEach
    void setUp() {
        TrainerWorkloadSummaryInYearsResponseDTO yearSummary = TrainerWorkloadSummaryInYearsResponseDTO.builder()
                .year(2023)
                .workloadSummaryInMonths(Collections.emptyList())
                .build();

        testSummaryResponseDTO = TrainerWorkloadSummaryResponseDTO.builder()
                .username("john.doe")
                .firstName("John")
                .lastName("Doe")
                .status(true)
                .workloadSummaryInYears(Collections.singletonList(yearSummary))
                .build();
    }


//    @Test
//    void testProduceOnAction() {
//        trainerActionProducer.produceOnAction(messagePostProcessor, testSummaryResponseDTO);
//
//        verify(jmsTemplate, times(1)).convertAndSend(
//                eq(trainerWorkloadSummaryQueue),
//                eq(testSummaryResponseDTO),
//                eq(messagePostProcessor)
//        );
//
//        verifyNoMoreInteractions(jmsTemplate);
//        verifyNoInteractions(messagePostProcessor);
//    }
}
