package machine.production.tracker.repository;

import machine.production.tracker.exception.*;
import machine.production.tracker.model.Entry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import java.time.LocalDate;
import java.util.*;

@Repository
public class DynamoDbEntryRepository implements EntryRepository {
    private final DynamoDbClient client;
    private final String table;

    public DynamoDbEntryRepository(DynamoDbClient client, @Value("${aws.dynamodb.table-name}") String table) {
        this.client = client;
        this.table = table;
    }

    private Map<String, AttributeValue> key(String machineId, String dateHour) {
        return Map.of("machineId", AttributeValue.builder().s(machineId).build(), "dateHour",
                AttributeValue.builder().s(dateHour).build());
    }

    private Map<String, AttributeValue> item(Entry e) {
        Map<String, AttributeValue> m = new HashMap<>(key(e.getMachineId(), e.getDateHour()));
        m.put("entryId", AttributeValue.builder().s(e.getEntryId()).build());
        m.put("shiftDate", AttributeValue.builder().s(e.getShiftDate().toString()).build());
        m.put("hour", AttributeValue.builder().n(e.getHour().toString()).build());
        m.put("producedQty", AttributeValue.builder().n(e.getProducedQty().toString()).build());
        m.put("rejectedQty", AttributeValue.builder().n(e.getRejectedQty().toString()).build());
        return m;
    }

    private Entry map(Map<String, AttributeValue> m) {
        return Entry.builder().entryId(m.get("entryId").s()).machineId(m.get("machineId").s())
                .shiftDate(LocalDate.parse(m.get("shiftDate").s())).hour(Integer.valueOf(m.get("hour").n()))
                .producedQty(Integer.valueOf(m.get("producedQty").n()))
                .rejectedQty(Integer.valueOf(m.get("rejectedQty").n())).build();
    }

    @Override
    public Entry save(Entry e) {
        try {
            client.putItem(PutItemRequest.builder().tableName(table).item(item(e))
                    .conditionExpression("attribute_not_exists(machineId) AND attribute_not_exists(dateHour)").build());
            return e;
        } catch (ConditionalCheckFailedException ex) {
            throw new DuplicateEntryException("An entry already exists for this machine, date and hour");
        }
    }

    @Override
    public List<Entry> findByMachineAndDate(String machineId, LocalDate date) {
        QueryResponse r = client.query(QueryRequest.builder().tableName(table)
                .keyConditionExpression("machineId = :m AND begins_with(dateHour, :d)")
                .expressionAttributeValues(Map.of(":m", AttributeValue.builder().s(machineId).build(), ":d",
                        AttributeValue.builder().s(date + "#").build()))
                .build());
        return r.items().stream().map(this::map).sorted(Comparator.comparing(Entry::getHour)).toList();
    }

    @Override
    public Optional<Entry> findByEntryId(String id) {
        QueryResponse r = client.query(QueryRequest.builder().tableName(table).indexName("GSI1")
                .keyConditionExpression("entryId = :id")
                .expressionAttributeValues(Map.of(":id", AttributeValue.builder().s(id).build())).limit(2).build());
        return r.items().stream().findFirst().map(this::map);
    }

    @Override
    public Entry update(Entry e) {
        Map<String, AttributeValue> values = Map.of(":p",
                AttributeValue.builder().n(e.getProducedQty().toString()).build(), ":r",
                AttributeValue.builder().n(e.getRejectedQty().toString()).build());
        try {
            client.updateItem(UpdateItemRequest.builder().tableName(table).key(key(e.getMachineId(), e.getDateHour()))
                    .updateExpression("SET producedQty = :p, rejectedQty = :r")
                    .conditionExpression("attribute_exists(entryId)").expressionAttributeValues(values).build());
            return e;
        } catch (ConditionalCheckFailedException ex) {
            throw new EntryNotFoundException("Entry not found: " + e.getEntryId());
        }
    }

    @Override
    public void delete(String id) {
        Entry e = findByEntryId(id).orElseThrow(() -> new EntryNotFoundException("Entry not found: " + id));
        client.deleteItem(DeleteItemRequest.builder().tableName(table).key(key(e.getMachineId(), e.getDateHour()))
                .conditionExpression("entryId = :id")
                .expressionAttributeValues(Map.of(":id", AttributeValue.builder().s(id).build())).build());
    }
}
