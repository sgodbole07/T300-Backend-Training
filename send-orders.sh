PROJECT=/Users/shrirang.godbole/Desktop/BackendTraining/restaurant-kafka
M2=$HOME/.m2/repository

CP="$PROJECT/target/classes"
CP="$CP:$M2/org/apache/kafka/kafka-clients/3.8.1/kafka-clients-3.8.1.jar"
CP="$CP:$M2/com/github/luben/zstd-jni/1.5.6-4/zstd-jni-1.5.6-4.jar"
CP="$CP:$M2/org/lz4/lz4-java/1.8.0/lz4-java-1.8.0.jar"
CP="$CP:$M2/org/xerial/snappy/snappy-java/1.1.10.5/snappy-java-1.1.10.5.jar"
CP="$CP:$M2/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.jar"
CP="$CP:$M2/org/slf4j/slf4j-simple/1.7.36/slf4j-simple-1.7.36.jar"
CP="$CP:$M2/com/fasterxml/jackson/core/jackson-databind/2.17.2/jackson-databind-2.17.2.jar"
CP="$CP:$M2/com/fasterxml/jackson/core/jackson-annotations/2.17.2/jackson-annotations-2.17.2.jar"
CP="$CP:$M2/com/fasterxml/jackson/core/jackson-core/2.17.2/jackson-core-2.17.2.jar"

send() {
java -Dorg.slf4j.simpleLogger.defaultLogLevel=warn -cp "$CP" org.example.producer.OrderProducer "$@"
}

send --restaurant RESTAURANT-102 --customer "Ayush"  --items "Butter Naan,Daal tadka, Paneer"
send --restaurant RESTAURANT-102 --customer "Nachiket" --items "Paneer butter masala"
send --restaurant RESTAURANT-101 --customer "Sangam" --items "ShevBhaji,Fresh lime soda"
send --restaurant RESTAURANT-102 --customer "Himanshu" --items "Biryani,Dahi"
