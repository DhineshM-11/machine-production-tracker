package machine.production.tracker.repository;

import machine.production.tracker.exception.DuplicateEntryException;
import machine.production.tracker.model.Entry;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class DynamoDbEntryRepositoryTest {
        @Test
        void saveUsesConditionalPutToEnforceUniqueHour() {
                DynamoDbClient client = mock(DynamoDbClient.class);
                DynamoDbEntryRepository repo = new DynamoDbEntryRepository(client, "Entries");
                Entry e = Entry.builder().entryId("e1").machineId("IMM-01").shiftDate(LocalDate.of(2026, 12, 1))
                                .hour(10)
                                .producedQty(100).rejectedQty(2).build();
                when(client.putItem(any(PutItemRequest.class)))
                                .thenThrow(ConditionalCheckFailedException.builder().message("exists").build());
                assertThrows(DuplicateEntryException.class, () -> repo.save(e));
                verify(client).putItem(
                                argThat((PutItemRequest r) -> r.conditionExpression()
                                                .contains("attribute_not_exists")));
        }
}
