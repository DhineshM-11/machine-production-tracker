aws dynamodb create-table --table-name Entries --attribute-definitions 
AttributeName=machineId,
AttributeType=S AttributeName=dateHour,
AttributeType=S AttributeName=entryId,
AttributeType=S --key-schema AttributeName=machineId,
KeyType=HASH AttributeName=dateHour,
KeyType=RANGE --global-secondary-indexes
 '[{"IndexName":"GSI1","KeySchema":[{"AttributeName":"entryId","KeyType":"HASH"},
 {"AttributeName":"machineId","KeyType":"RANGE"}],
 "Projection":{"ProjectionType":"ALL"},"ProvisionedThroughput":{"ReadCapacityUnits":5,"WriteCapacityUnits":5}}]'
  --provisioned-throughput ReadCapacityUnits=5,
  WriteCapacityUnits=5 --endpoint-url http://localhost:8000 --region us-east-1
